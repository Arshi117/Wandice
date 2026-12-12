"""WD-32 throwaway check: how many OSM places get a photo from Wikimedia Commons
by coordinates (geosearch), and how many get a Wikivoyage listing (introduction).

Not app code. Standard library only; free public APIs; generic client name; only
public city-centre coordinates and public place coordinates are sent.

Usage:
  python3 photo_text_check.py osm  --out <dir>   # fetch OSM places for both cities
  python3 photo_text_check.py photos --out <dir> # Commons geosearch per sampled place
  python3 photo_text_check.py voyage --out <dir> # Wikivoyage listings near the centres
"""

import argparse, json, math, random, re, sys, time, urllib.parse, urllib.request

UA = {"User-Agent": "osm-data-check/0.1 (one-off research script)"}
OVERPASS = ["https://overpass-api.de/api/interpreter",
            "https://maps.mail.ru/osm/tools/overpass/api/interpreter"]
COMMONS = "https://commons.wikimedia.org/w/api.php"
CITIES = {"kuala-lumpur": (3.1478, 101.6953), "guilin": (25.2736, 110.2900)}
RANGE_M = 3000
FOOD = "restaurant|cafe|fast_food|bar|pub|food_court|ice_cream"
GO = "attraction|museum|gallery|viewpoint|artwork|zoo|theme_park|aquarium"
SAMPLE = 50          # places per city and category
RADII = (30, 100)    # metres for "photo near the place"
SEED = 32


def get(url, params=None, data=None, timeout=150):
    if params:
        url += "?" + urllib.parse.urlencode(params)
    body = urllib.parse.urlencode(data).encode() if data else None
    with urllib.request.urlopen(urllib.request.Request(url, data=body, headers=UA), timeout=timeout) as r:
        return json.loads(r.read().decode("utf-8"))


def dist_m(a, b):
    lat1, lon1, lat2, lon2 = map(math.radians, (*a, *b))
    h = math.sin((lat2 - lat1) / 2) ** 2 + math.cos(lat1) * math.cos(lat2) * math.sin((lon2 - lon1) / 2) ** 2
    return 6_371_000 * 2 * math.asin(math.sqrt(h))


def run_osm(out):
    for city, (lat, lon) in CITIES.items():
        a = f"(around:{RANGE_M},{lat},{lon})"
        q = ("[out:json][timeout:150];("
             f'nwr{a}["amenity"~"^({FOOD})$"]["name"];'
             f'nwr{a}["tourism"~"^({GO})$"]["name"];'
             f'nwr{a}["leisure"~"^(park|garden)$"]["name"];'
             f'nwr{a}["historic"]["name"];'
             ");out center tags;")
        data = None
        for url in OVERPASS * 2:
            try:
                data = get(url, data={"data": q}); break
            except Exception as e:
                print("overpass fail", url.split("/")[2], repr(e)); time.sleep(5)
        if data is None:
            sys.exit(f"no OSM data for {city}")
        places = []
        for e in data["elements"]:
            t = e.get("tags", {})
            c = e.get("center", e)
            cat = "food" if re.fullmatch(FOOD, t.get("amenity", "")) else "go"
            places.append({"id": f"{e['type']}/{e['id']}", "cat": cat, "name": t.get("name"),
                           "name_zh": t.get("name:zh"), "lat": c["lat"], "lon": c["lon"],
                           "historic": t.get("historic"), "memorial": t.get("memorial"),
                           "wikidata": t.get("wikidata"), "commons": t.get("wikimedia_commons"),
                           "hours": t.get("opening_hours"),
                           "kind": t.get("amenity") or t.get("tourism") or t.get("leisure") or t.get("historic"),
                           "cuisine": t.get("cuisine")})
        json.dump(places, open(f"{out}/osm-{city}.json", "w", encoding="utf-8"), ensure_ascii=False)
        print(city, len(places), "places;", sum(p["cat"] == "food" for p in places), "food")
        time.sleep(3)


def name_hit(name, title):
    """Crude check that a file title mentions the place: a word of 4+ letters, or 2+ CJK characters."""
    if not name:
        return False
    title = title.lower()
    words = [w for w in re.split(r"[\s,()'’\-/&]+", name.lower()) if len(w) >= 4]
    words += re.findall(r"[一-鿿]{2,}", name)
    generic = {"restaurant", "cafe", "kopitiam", "station", "masjid", "kuala", "lumpur", "jalan"}
    return any(w in title for w in words if w not in generic)


def run_photos(out):
    rng = random.Random(SEED)
    report = {}
    for city in CITIES:
        places = json.load(open(f"{out}/osm-{city}.json", encoding="utf-8"))
        res = {}
        for cat in ("food", "go"):
            pool = [p for p in places if p["cat"] == cat]
            sample = rng.sample(pool, min(SAMPLE, len(pool)))
            counts = {f"any_{r}m": 0 for r in RADII}
            counts.update({f"named_{r}m": 0 for r in RADII})
            counts["answered"] = 0
            examples = []
            for p in sample:
                d = None
                for wait in (10, 30, 60):  # Commons answers 429 when asked too fast
                    try:
                        d = get(COMMONS, {"action": "query", "list": "geosearch", "gsnamespace": 6,
                                          "gscoord": f"{p['lat']}|{p['lon']}", "gsradius": max(RADII),
                                          "gslimit": 50, "format": "json", "maxlag": 5})
                        break
                    except Exception as e:
                        print("commons retry", repr(e), flush=True); time.sleep(wait)
                if d is None:
                    continue
                counts["answered"] += 1
                hits = d.get("query", {}).get("geosearch", [])
                for r in RADII:
                    near = [h for h in hits if h["dist"] <= r]
                    counts[f"any_{r}m"] += bool(near)
                    named = [h for h in near if name_hit(p["name"], h["title"]) or name_hit(p["name_zh"], h["title"])]
                    counts[f"named_{r}m"] += bool(named)
                if hits and len(examples) < 6:
                    examples.append({"place": p["name"], "nearest": hits[0]["title"][:70], "m": round(hits[0]["dist"])})
                time.sleep(3)
            res[cat] = {"sampled": len(sample), **counts, "examples": examples}
        report[city] = res
        print(city, json.dumps(res, ensure_ascii=False, indent=1), flush=True)
    json.dump(report, open(f"{out}/photos-summary.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)


# Wikivoyage pages that hold listings for the two city centres.
VOYAGE_PAGES = {
    "kuala-lumpur": [("en", "Kuala Lumpur/Golden Triangle"), ("en", "Kuala Lumpur/City Centre"),
                     ("en", "Kuala Lumpur/Chinatown"), ("zh", "吉隆坡")],
    "guilin": [("en", "Guilin"), ("zh", "桂林")],
}
LISTING = re.compile(r"\{\{\s*(see|do|eat|drink|buy|sleep|listing)\s*\|(.*?)\}\}", re.S | re.I)


def run_voyage(out):
    report = {}
    for city, pages in VOYAGE_PAGES.items():
        places = json.load(open(f"{out}/osm-{city}.json", encoding="utf-8"))
        centre = CITIES[city]
        rows = []
        for lang, title in pages:
            try:
                d = get(f"https://{lang}.wikivoyage.org/w/api.php",
                        {"action": "parse", "page": title, "prop": "wikitext", "format": "json", "redirects": 1})
                text = d.get("parse", {}).get("wikitext", {}).get("*", "")
            except Exception as e:
                print("wikivoyage fail", lang, title, repr(e)); text = ""
            for kind, body in LISTING.findall(text):
                f = dict((k.strip().lower(), v.strip()) for k, _, v in
                         (part.partition("=") for part in body.split("|")) if _)
                try:
                    pos = (float(f.get("lat", "")), float(f.get("long", "")))
                except ValueError:
                    pos = None
                rows.append({"lang": lang, "kind": kind.lower(), "name": f.get("name", ""),
                             "has_text": len(f.get("content", "")) > 20, "pos": pos})
            time.sleep(30)  # Wikivoyage: about one page every 30 s
        in_range = [r for r in rows if r["pos"] and dist_m(r["pos"], centre) <= RANGE_M]
        matched = 0
        for r in in_range:
            if any(dist_m(r["pos"], (p["lat"], p["lon"])) <= 100 and
                   (name_hit(p["name"], r["name"]) or name_hit(r["name"], p["name"] or "")) for p in places):
                matched += 1
        report[city] = {
            "listings": len(rows),
            "with_coordinates": sum(1 for r in rows if r["pos"]),
            "in_3km_range": len(in_range),
            "in_range_with_text": sum(r["has_text"] for r in in_range),
            "in_range_by_kind": {k: sum(r["kind"] == k for r in in_range) for k in sorted({r["kind"] for r in in_range})},
            "in_range_matched_to_osm_place": matched,
            "osm_places_in_range": len(places),
        }
        print(city, json.dumps(report[city], ensure_ascii=False), flush=True)
    json.dump(report, open(f"{out}/voyage-summary.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("check", choices=["osm", "photos", "voyage"])
    ap.add_argument("--out", required=True)
    a = ap.parse_args()
    sys.stdout.reconfigure(encoding="utf-8")
    {"osm": run_osm, "photos": run_photos, "voyage": run_voyage}[a.check](a.out)
