"""WD-32 throwaway check: how many food places have a KartaView street photo
close by, whether the camera faces the place, and a contact sheet to judge them.

KartaView images are CC BY-SA 4.0, credit "© Grab and KartaView Contributors"
(kartaview.org/terms). Public API, no account: api.kartaview.org/2.0/photo/.
Reads osm-<city>.json from --out (written by photo_text_check.py osm).

Usage: python3 kartaview_check.py --out <dir>   # writes kartaview-summary.json and kartaview-sheet.html
"""
import argparse, base64, html, json, math, random, sys, time, urllib.parse, urllib.request

UA = {"User-Agent": "osm-data-check/0.1 (one-off research script)"}
API = "https://api.kartaview.org/2.0/photo/"
CITIES = ("kuala-lumpur", "guilin")
SAMPLE = 50
RADIUS = 60          # metres searched around each place
FACING_DEG = 45      # a flat photo "faces" the place if the place is within this angle of its heading
SHEET = 16           # photos shown per city on the contact sheet
SEED = 3232


def get_json(params):
    url = API + "?" + urllib.parse.urlencode(params)
    for wait in (5, 20):
        try:
            with urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=60) as r:
                return json.loads(r.read().decode("utf-8"))
        except Exception as e:
            print("retry", repr(e), flush=True); time.sleep(wait)
    return {}


def get_bytes(url):
    # The storage hosts resolve to a private address; KartaView's own site loads photos
    # through its image proxy with the storage URL base64url-encoded, so do the same.
    url = "https://cdn.kartaview.org/insecure/" + base64.urlsafe_b64encode(url.encode()).decode().rstrip("=")
    try:
        with urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=60) as r:
            return r.read()
    except Exception as e:
        print("image fail", repr(e), flush=True)
        return None


def dist_m(a, b):
    lat1, lon1, lat2, lon2 = map(math.radians, (*a, *b))
    h = math.sin((lat2 - lat1) / 2) ** 2 + math.cos(lat1) * math.cos(lat2) * math.sin((lon2 - lon1) / 2) ** 2
    return 6_371_000 * 2 * math.asin(math.sqrt(h))


def bearing(a, b):
    lat1, lon1, lat2, lon2 = map(math.radians, (*a, *b))
    y = math.sin(lon2 - lon1) * math.cos(lat2)
    x = math.cos(lat1) * math.sin(lat2) - math.sin(lat1) * math.cos(lat2) * math.cos(lon2 - lon1)
    return (math.degrees(math.atan2(y, x)) + 360) % 360


def main(out):
    rng = random.Random(SEED)
    summary, sheet = {}, []
    for city in CITIES:
        food = [p for p in json.load(open(f"{out}/osm-{city}.json", encoding="utf-8")) if p["cat"] == "food"]
        sample = rng.sample(food, min(SAMPLE, len(food)))
        s = {"sampled": len(sample), "answered": 0, "any_30m": 0, "any_60m": 0, "facing_30m": 0,
             "sphere_30m": 0, "blurred_known": 0, "years": {}}
        shown = 0
        for p in sample:
            d = get_json({"lat": p["lat"], "lng": p["lon"], "radius": RADIUS, "zoomLevel": 18})
            time.sleep(1.5)
            if not d:
                continue
            s["answered"] += 1
            photos = (d.get("result") or {}).get("data") or []
            best, best_score = None, None
            for ph in photos:
                try:
                    pos = (float(ph["lat"]), float(ph["lng"]))
                except (KeyError, TypeError, ValueError):
                    continue
                dm = dist_m(pos, (p["lat"], p["lon"]))
                sphere = (ph.get("projection") or "").upper() == "SPHERE"
                try:
                    off = abs((bearing(pos, (p["lat"], p["lon"])) - float(ph.get("heading") or 0) + 180) % 360 - 180)
                except ValueError:
                    off = 180
                facing = sphere or off <= FACING_DEG
                score = dm + (0 if facing else 100)
                if best_score is None or score < best_score:
                    best, best_score = {**ph, "_m": round(dm), "_facing": facing, "_sphere": sphere, "_off": round(off)}, score
            if not best:
                continue
            if best["_m"] <= 60:
                s["any_60m"] += 1
            if best["_m"] <= 30:
                s["any_30m"] += 1
                s["facing_30m"] += best["_facing"]
                s["sphere_30m"] += best["_sphere"]
                s["blurred_known"] += (best.get("autoImgProcessingResult") == "BLURRED")
                year = (best.get("shotDate") or best.get("dateAdded") or "????")[:4]
                s["years"][year] = s["years"].get(year, 0) + 1
                if shown < SHEET:
                    thumb = (best.get("fileurlLTh") or best.get("fileurlTh") or
                             (best.get("fileurl") or "").replace("{{sizeprefix}}", "lth"))
                    img = get_bytes(thumb) if thumb else None
                    if img:
                        shown += 1
                        sheet.append({"city": city, "name": p["name"], "m": best["_m"], "facing": best["_facing"],
                                      "sphere": best["_sphere"], "off": best["_off"], "year": year,
                                      "img": base64.b64encode(img).decode()})
                    time.sleep(1)
        summary[city] = s
        print(city, json.dumps(s), flush=True)
    json.dump(summary, open(f"{out}/kartaview-summary.json", "w", encoding="utf-8"), indent=1)
    cards = "".join(
        f'<figure><img src="data:image/jpeg;base64,{c["img"]}"><figcaption><b>{html.escape(c["name"] or "")}</b><br>'
        f'{"吉隆坡" if c["city"] == "kuala-lumpur" else "桂林"} · {c["m"]} m · {"360° 全景" if c["sphere"] else ("朝向店" if c["facing"] else f"偏离 {c["off"]}°")} · {c["year"]}'
        f'</figcaption></figure>' for c in sheet)
    page = (f'<!DOCTYPE html><html lang="zh"><head><meta charset="utf-8"><title>WD-32 KartaView 样张</title><style>'
            f'body{{font-family:system-ui,"Microsoft YaHei",sans-serif;background:#f4efe6;margin:20px}}'
            f'.grid{{display:flex;flex-wrap:wrap;gap:12px}}figure{{margin:0;width:260px;background:#fff;border-radius:10px;overflow:hidden}}'
            f'img{{width:260px;height:170px;object-fit:cover;display:block}}figcaption{{font-size:11px;padding:6px 8px}}</style></head><body>'
            f'<h1 style="font-size:20px">KartaView：餐馆 30 米内最近的一张街景（每城最多 {SHEET} 张）</h1>'
            f'<p style="font-size:12px">照片 © Grab and KartaView Contributors，CC BY-SA 4.0。只用于内部评估。</p>'
            f'<div class="grid">{cards}</div></body></html>')
    open(f"{out}/kartaview-sheet.html", "w", encoding="utf-8").write(page)
    print("wrote", f"{out}/kartaview-sheet.html", len(sheet), "photos")


if __name__ == "__main__":
    ap = argparse.ArgumentParser(); ap.add_argument("--out", required=True)
    sys.stdout.reconfigure(encoding="utf-8")
    main(ap.parse_args().out.replace("\\", "/"))
