"""WD-32 throwaway prototype: merge the chosen free sources and render random
draws as cards, to see what a user would actually swipe through.

Sources merged: OpenStreetMap (places), Overture Maps (extra places), Wikimedia
Commons (linked photo, Wikidata photo, or a photo found within 30 m), Wikivoyage
(introductions). Not app code and not the card design: a data viewer only.

Needs DuckDB (for Overture) and the files written by photo_text_check.py osm and
overture_check.py fetch in --out.

Usage: python card_preview.py --out <dir>      # writes <dir>/card-preview.html
"""

import argparse, html, json, math, random, re, sys, time, urllib.parse, urllib.request

UA = {"User-Agent": "osm-data-check/0.1 (one-off research script)"}
COMMONS = "https://commons.wikimedia.org/w/api.php"
WIKIDATA = "https://www.wikidata.org/w/api.php"
CITIES = {"kuala-lumpur": ("吉隆坡", 3.1478, 101.6953), "guilin": ("桂林", 25.2736, 110.2900)}
RANGE_M = 3000
CARDS = 24            # random draws per city and category
NEARBY_M = 30         # a Commons photo this close counts as a "nearby photo"
SEED = 3212

# Overture basic categories accepted for each card category (from the WD-32 category counts).
OV_FOOD = {"restaurant", "cafe", "casual_eatery", "coffee_shop", "bar", "fast_food_restaurant",
           "non_alcoholic_beverage_venue", "food_truck_stand", "lounge", "food_and_drink",
           "smoothie_juice_bar"}
OV_GO = {"historic_site", "park", "museum", "art_gallery", "monument", "mountain", "beach", "lake",
         "amusement_park", "garden", "public_plaza", "river", "land_feature", "place_of_worship",
         "buddhist_place_of_worship", "hindu_place_of_worship", "muslim_place_of_worship",
         "christian_place_of_worship"}
SMALL_MEMORIALS = {"plaque", "blue_plaque", "stolperstein", "bench", "stone", "ghost_bike", "tree"}

WORDS = {  # category in words, shown when there is no introduction (P-03)
    "restaurant": "餐厅", "cafe": "咖啡馆", "coffee_shop": "咖啡馆", "fast_food": "快餐",
    "fast_food_restaurant": "快餐", "bar": "酒吧", "pub": "酒馆", "lounge": "酒廊",
    "food_court": "美食广场", "ice_cream": "冰淇淋店", "casual_eatery": "小吃店",
    "food_truck_stand": "小吃摊", "non_alcoholic_beverage_venue": "饮品店",
    "smoothie_juice_bar": "果汁店", "food_and_drink": "餐饮",
    "attraction": "景点", "museum": "博物馆", "gallery": "美术馆", "art_gallery": "美术馆",
    "viewpoint": "观景点", "artwork": "艺术品", "zoo": "动物园", "theme_park": "主题乐园",
    "amusement_park": "游乐园", "aquarium": "水族馆", "park": "公园", "garden": "花园",
    "historic_site": "古迹", "monument": "纪念碑", "memorial": "纪念物", "mountain": "山",
    "lake": "湖", "river": "河", "beach": "海滩", "public_plaza": "广场", "land_feature": "自然景观",
    "place_of_worship": "宗教场所", "buddhist_place_of_worship": "佛寺",
    "hindu_place_of_worship": "印度教寺庙", "muslim_place_of_worship": "清真寺",
    "christian_place_of_worship": "教堂", "castle": "城堡", "tomb": "墓", "ruins": "遗址",
}


def get(url, params, tries=(10, 30, 60)):
    url += "?" + urllib.parse.urlencode(params)
    for wait in tries:
        try:
            with urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=90) as r:
                return json.loads(r.read().decode("utf-8"))
        except Exception as e:
            print("retry", url[:60], repr(e), flush=True)
            time.sleep(wait)
    return {}


def dist_m(a, b):
    lat1, lon1, lat2, lon2 = map(math.radians, (*a, *b))
    h = math.sin((lat2 - lat1) / 2) ** 2 + math.cos(lat1) * math.cos(lat2) * math.sin((lon2 - lon1) / 2) ** 2
    return 6_371_000 * 2 * math.asin(math.sqrt(h))


def norm(s):
    return re.sub(r"[\W_]+", "", (s or "").lower())


def similar(a, b):
    a, b = norm(a), norm(b)
    return bool(a and b) and (a in b or b in a or a[:6] == b[:6])


def load_places(out, city, centre):
    osm = json.load(open(f"{out}/osm-{city}.json", encoding="utf-8"))
    places = []
    for p in osm:
        if p["historic"] == "memorial" and (p["memorial"] in SMALL_MEMORIALS or
                                            (not p["memorial"] and not p["wikidata"])):
            continue  # small memorials left out of 耍起 (owner's question, WD-30)
        places.append({**p, "source": "OSM"})
    import duckdb
    q = duckdb.sql(f"SELECT name, basic_category, confidence, operating_status, lat, lon "
                   f"FROM '{out}/overture-{city}.parquet' WHERE confidence >= 0.7")
    added = []
    for name, bc, conf, status, lat, lon in q.fetchall():
        cat = "food" if bc in OV_FOOD else "go" if bc in OV_GO else None
        if not cat or not name or status not in (None, "open") or dist_m(centre, (lat, lon)) > RANGE_M:
            continue
        pos = (lat, lon)
        if any(dist_m(pos, (p["lat"], p["lon"])) <= 60 and (similar(name, p["name"]) or similar(name, p.get("name_zh")))
               for p in places + added):
            continue  # duplicate of an OpenStreetMap place or of another Overture place
        added.append({"id": None, "cat": cat, "name": name, "name_zh": None, "lat": lat, "lon": lon,
                      "kind": bc, "wikidata": None, "commons": None, "hours": None, "source": "Overture"})
    return places + added


def voyage_listings(city):
    pages = {"kuala-lumpur": [("en", "Kuala Lumpur/Golden Triangle"), ("en", "Kuala Lumpur/City Centre"),
                              ("en", "Kuala Lumpur/Chinatown"), ("zh", "吉隆坡")],
             "guilin": [("en", "Guilin"), ("zh", "桂林")]}[city]
    rx = re.compile(r"\{\{\s*(see|do|eat|drink|listing)\s*\|(.*?)\}\}", re.S | re.I)
    rows = []
    for lang, title in pages:
        d = get(f"https://{lang}.wikivoyage.org/w/api.php",
                {"action": "parse", "page": title, "prop": "wikitext", "format": "json", "redirects": 1})
        text = d.get("parse", {}).get("wikitext", {}).get("*", "")
        for _, body in rx.findall(text):
            f = dict((k.strip().lower(), v.strip()) for k, s, v in (x.partition("=") for x in body.split("|")) if s)
            try:
                rows.append({"name": f.get("name", ""), "pos": (float(f["lat"]), float(f["long"])),
                             "text": re.sub(r"\[\[(?:[^|\]]*\|)?([^\]]*)\]\]", r"\1", f.get("content", "")),
                             "url": f"https://{lang}.wikivoyage.org/wiki/{urllib.parse.quote(title)}"})
            except (KeyError, ValueError):
                pass
        time.sleep(30)  # Wikivoyage asks for about one page every 30 s
    return rows


def wikidata_files(qids):
    out = {}
    qids = sorted(set(q for q in qids if q))
    for i in range(0, len(qids), 50):
        d = get(WIKIDATA, {"action": "wbgetentities", "ids": "|".join(qids[i:i + 50]), "props": "claims", "format": "json"})
        for qid, ent in d.get("entities", {}).items():
            c = ent.get("claims", {}).get("P18", [])
            if c and c[0]["mainsnak"].get("datavalue"):
                out[qid] = "File:" + c[0]["mainsnak"]["datavalue"]["value"]
        time.sleep(2)
    return out


def nearby_file(lat, lon):
    d = get(COMMONS, {"action": "query", "list": "geosearch", "gsnamespace": 6, "gscoord": f"{lat}|{lon}",
                      "gsradius": NEARBY_M, "gslimit": 10, "format": "json", "maxlag": 5})
    time.sleep(3)
    for h in d.get("query", {}).get("geosearch", []):
        if re.search(r"\.(jpe?g|png|webp)$", h["title"], re.I):
            return h["title"], round(h["dist"])
    return None, None


def file_info(files):
    out = {}
    files = sorted(set(f for f in files if f))
    for i in range(0, len(files), 40):
        d = get(COMMONS, {"action": "query", "titles": "|".join(files[i:i + 40]), "prop": "imageinfo",
                          "iiprop": "url|extmetadata", "iiurlwidth": 480, "format": "json", "maxlag": 5})
        norm_map = {n["to"]: n["from"] for n in d.get("query", {}).get("normalized", [])}
        for page in d.get("query", {}).get("pages", {}).values():
            info = (page.get("imageinfo") or [None])[0]
            if info:
                meta = info.get("extmetadata", {})
                artist = re.sub(r"<[^>]+>", "", meta.get("Artist", {}).get("value", "")).strip()
                out[norm_map.get(page["title"], page["title"])] = {
                    "thumb": info.get("thumburl"), "page": info.get("descriptionurl"),
                    "author": artist[:40] or "?", "licence": meta.get("LicenseShortName", {}).get("value", "?")}
        time.sleep(3)
    return out


def card_html(c):
    word = WORDS.get(c["kind"] or "", c["kind"] or "")
    intro = html.escape(c["intro"][:120] + ("…" if len(c["intro"]) > 120 else "")) if c["intro"] else html.escape(f"一家{word}" if c["cat"] == "food" else word)
    zh = f'<div class="zh">{html.escape(c["name_zh"])}</div>' if c.get("name_zh") and c["name_zh"] != c["name"] else ""
    if c.get("photo"):
        ph = c["photo"]
        kind = "关联照片" if c["photo_kind"] == "linked" else f'附近照片 {c["photo_m"]} m'
        bg = f'style="background-image:url(\'{html.escape(ph["thumb"])}\')"'
        credit = f'<div class="credit">📷 {html.escape(ph["author"])} · {html.escape(ph["licence"])} · Wikimedia Commons</div>'
        cls = "card photo"
    else:
        kind, bg, credit, cls = "无照片 → 分类插画", "", "", f'card none {c["cat"]}'
    art = "" if c.get("photo") else f'<div class="art">{"🍜" if c["cat"] == "food" else "🏛️"}<span>{html.escape(word)}（插画占位）</span></div>'
    return (f'<div class="{cls}" {bg}>{art}<div class="tags"><span>{c["source"]}</span><span>{kind}</span>'
            f'{"<span>Wikivoyage 介绍</span>" if c["intro"] else ""}</div>'
            f'<div class="info"><div class="name">{html.escape(c["name"] or "")}</div>{zh}'
            f'<div class="meta">{html.escape(word)} · {c["dist"]} m</div><div class="intro">{intro}</div>{credit}</div></div>')


CSS = """body{font-family:system-ui,'Microsoft YaHei',sans-serif;background:#f4efe6;margin:24px;color:#222}
h1{font-size:22px}h2{margin-top:36px;font-size:18px}.sum{font-size:13px;color:#555;margin:4px 0 12px}
.grid{display:flex;flex-wrap:wrap;gap:14px}.card{width:200px;height:356px;border-radius:16px;position:relative;
overflow:hidden;background:#ccc center/cover no-repeat;box-shadow:0 2px 8px #0003}
.card.none.food{background:linear-gradient(160deg,#f6c28b,#e07a5f)}.card.none.go{background:linear-gradient(160deg,#9ad1d4,#3d8eb9)}
.art{position:absolute;top:70px;width:100%;text-align:center;font-size:64px}.art span{display:block;font-size:12px;color:#fff;opacity:.9}
.tags{position:absolute;top:8px;left:8px;right:8px;display:flex;flex-wrap:wrap;gap:4px}
.tags span{background:#000a;color:#fff;font-size:10px;padding:2px 6px;border-radius:8px}
.info{position:absolute;bottom:0;left:0;right:0;padding:40px 10px 8px;background:linear-gradient(transparent,#000c);color:#fff}
.name{font-weight:700;font-size:15px}.zh{font-size:12px;opacity:.9}.meta{font-size:11px;opacity:.85;margin:2px 0}
.intro{font-size:11px;line-height:1.35;opacity:.95}.credit{font-size:9px;opacity:.75;margin-top:4px}
.note{font-size:13px;background:#fff;padding:10px 14px;border-radius:10px;max-width:900px}"""


def main(out):
    rng = random.Random(SEED)
    sections, stats = [], {}
    for city, (label, lat, lon) in CITIES.items():
        centre = (lat, lon)
        places = load_places(out, city, centre)
        listings = voyage_listings(city)
        for cat, cat_label in (("food", "饭点"), ("go", "耍起")):
            pool = [p for p in places if p["cat"] == cat]
            draw = rng.sample(pool, min(CARDS, len(pool)))
            for c in draw:
                c["dist"] = round(dist_m(centre, (c["lat"], c["lon"])))
                lst = next((l for l in listings if dist_m(l["pos"], (c["lat"], c["lon"])) <= 100 and
                            (similar(l["name"], c["name"]) or similar(l["name"], c.get("name_zh")))), None)
                c["intro"] = lst["text"] if lst and len(lst["text"]) > 10 else ""
            qfiles = wikidata_files([c["wikidata"] for c in draw if not (c.get("commons") or "").startswith("File:")])
            for c in draw:
                f = c["commons"] if (c.get("commons") or "").startswith("File:") else qfiles.get(c.get("wikidata"))
                c["file"], c["photo_kind"], c["photo_m"] = f, ("linked" if f else None), None
                if not f:
                    c["file"], c["photo_m"] = nearby_file(c["lat"], c["lon"])
                    c["photo_kind"] = "nearby" if c["file"] else None
            info = file_info([c["file"] for c in draw])
            for c in draw:
                c["photo"] = info.get(c["file"]) if c["file"] else None
                if c["photo"] and not c["photo"]["thumb"]:
                    c["photo"] = None
            n = len(draw)
            s = {"pool": len(pool), "pool_overture": sum(p["source"] == "Overture" for p in pool),
                 "cards": n, "linked": sum(bool(c["photo"]) and c["photo_kind"] == "linked" for c in draw),
                 "nearby": sum(bool(c["photo"]) and c["photo_kind"] == "nearby" for c in draw),
                 "intro": sum(bool(c["intro"]) for c in draw)}
            s["none"] = n - s["linked"] - s["nearby"]
            stats[f"{city}-{cat}"] = s
            print(city, cat, s, flush=True)
            sections.append(
                f'<h2>{label} · {cat_label}</h2><div class="sum">可抽地点 {s["pool"]} 个（其中 Overture 补充 {s["pool_overture"]} 个）；'
                f'随机抽 {n} 张：关联照片 {s["linked"]}，附近照片 {s["nearby"]}，无照片 {s["none"]}，有 Wikivoyage 介绍 {s["intro"]}</div>'
                f'<div class="grid">{"".join(card_html(c) for c in draw)}</div>')
    page = (f'<!DOCTYPE html><html lang="zh"><head><meta charset="utf-8"><title>WD-32 卡片预览</title>'
            f'<style>{CSS}</style></head><body><h1>WD-32 卡片预览：合并免费数据源后随机抽到的卡片</h1>'
            f'<div class="note">数据：OpenStreetMap + Overture Maps（地点），Wikimedia Commons（照片：地点关联的照片，或 {NEARBY_M} 米内的照片），'
            f'Wikivoyage（介绍）。起点为市中心，范围 3 公里，每类随机抽 {CARDS} 张。这是数据预览，不是卡片设计；'
            f'"附近照片"不一定拍的是这个地点，请逐张看。照片版权归各自作者，许可见每张卡片底部。</div>'
            f'{"".join(sections)}</body></html>')
    open(f"{out}/card-preview.html", "w", encoding="utf-8").write(page)
    json.dump(stats, open(f"{out}/card-preview-stats.json", "w", encoding="utf-8"), indent=1)
    print("wrote", f"{out}/card-preview.html")


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", required=True)
    a = ap.parse_args()
    sys.stdout.reconfigure(encoding="utf-8")
    main(a.out.replace("\\", "/"))
