"""Throwaway OpenStreetMap data checks for architecture v1 (A-03, A-04, A-06, A-08).

Not app code. Uses only the Python standard library and free public servers:
Overpass (place data), Wikidata and Wikimedia Commons (photos), Nominatim and
Photon (place-name search). It sends no user data: only public city-centre
coordinates and fixed search words.

Usage:
  python3 osm_check.py places --out <dir>      # tag lists, photos, Chinese names
  python3 osm_check.py search --out <dir>      # Nominatim vs Photon

Raw answers are written as JSON to --out (keep them outside the repo).
"""

import argparse
import json
import math
import random
import sys
import time
import urllib.parse
import urllib.request

# Generic client name: no personal or project details go to outside servers.
USER_AGENT = "osm-data-check/0.1 (one-off research script)"
# Public Overpass servers, tried in order when one fails (A-05: switch servers).
OVERPASS_SERVERS = [
    "https://overpass-api.de/api/interpreter",
    "https://maps.mail.ru/osm/tools/overpass/api/interpreter",
]
WIKIDATA = "https://www.wikidata.org/w/api.php"
COMMONS = "https://commons.wikimedia.org/w/api.php"
NOMINATIM = "https://nominatim.openstreetmap.org/search"
PHOTON = "https://photon.komoot.io/api/"

# Public city centres used as sample data (A-04 names these two cities).
CITIES = {
    "kuala-lumpur": (3.1478, 101.6953),
    "berlin": (52.5200, 13.4050),
}
RANGE_M = 3000        # the user's range around the start point
CIRCLE_M = 500        # one small circle (A-04, decision 2)
CIRCLES_PER_CITY = 8
SEED = 30             # fixed, so a rerun samples the same circles

# Category tag lists (A-04, decision 1). Exact lists are what this script tests.
FOOD = {"amenity": {"restaurant", "cafe", "fast_food", "bar", "pub", "food_court", "ice_cream"}}
GO_ANY = {"tourism": {"attraction", "museum", "gallery", "viewpoint", "artwork", "zoo",
                      "theme_park", "aquarium"}}
GO_NAMED = {"leisure": {"park", "garden"}, "historic": None, "amenity": {"place_of_worship"}}
ZH_KEYS = ("name:zh", "name:zh-Hans", "name:zh-Hant", "name:zh-CN", "name:zh-TW")


def get_json(url, params=None, data=None, timeout=90):
    if params:
        url = url + "?" + urllib.parse.urlencode(params)
    body = urllib.parse.urlencode(data).encode() if data else None
    req = urllib.request.Request(url, data=body, headers={"User-Agent": USER_AGENT})
    start = time.monotonic()
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        payload = json.loads(resp.read().decode("utf-8"))
    return payload, time.monotonic() - start


def random_point(lat, lon, max_m, rng):
    """A uniform random point within max_m metres of (lat, lon)."""
    r = max_m * math.sqrt(rng.random())
    a = rng.random() * 2 * math.pi
    dlat = (r * math.cos(a)) / 111_320
    dlon = (r * math.sin(a)) / (111_320 * math.cos(math.radians(lat)))
    return lat + dlat, lon + dlon


def overpass_query(lat, lon, radius):
    around = f"(around:{radius},{lat:.6f},{lon:.6f})"
    parts = []
    for key, values in FOOD.items():
        parts.append(f'nwr{around}["{key}"~"^({"|".join(sorted(values))})$"];')
    for key, values in GO_ANY.items():
        parts.append(f'nwr{around}["{key}"~"^({"|".join(sorted(values))})$"];')
    for key, values in GO_NAMED.items():
        if values is None:
            parts.append(f'nwr{around}["{key}"]["name"];')
        else:
            parts.append(f'nwr{around}["{key}"~"^({"|".join(sorted(values))})$"]["name"];')
    return f"[out:json][timeout:60];({''.join(parts)});out center tags;"


def classify(tags):
    """Return (category, matched tag) or (None, None)."""
    for key, values in FOOD.items():
        if tags.get(key) in values:
            return "food", f"{key}={tags[key]}"
    for key, values in GO_ANY.items():
        if tags.get(key) in values:
            return "go", f"{key}={tags[key]}"
    if "name" in tags:
        for key, values in GO_NAMED.items():
            if key in tags and (values is None or tags[key] in values):
                label = f"{key}=*" if values is None else f"{key}={tags[key]}"
                return "go", label
    return None, None


def photo_source(tags):
    if tags.get("wikimedia_commons", "").startswith("File:"):
        return "commons"
    if "wikidata" in tags:
        return "wikidata"
    if "image" in tags:
        return "image-url"   # any website: licence unknown, not usable (A-03)
    return None


def resolve_wikidata_images(qids):
    """Map Wikidata ID -> Commons file name (property P18), batched by 50."""
    out = {}
    qids = sorted(set(qids))
    for i in range(0, len(qids), 50):
        batch = qids[i:i + 50]
        data, _ = get_json(WIKIDATA, {"action": "wbgetentities", "ids": "|".join(batch),
                                      "props": "claims", "format": "json"})
        for qid, ent in data.get("entities", {}).items():
            claims = ent.get("claims", {}).get("P18", [])
            if claims:
                name = claims[0]["mainsnak"].get("datavalue", {}).get("value")
                if name:
                    out[qid] = "File:" + name
        time.sleep(1)
    return out


def resolve_commons(files):
    """Map Commons file -> {thumb, author, licence}, batched by 50."""
    out = {}
    files = sorted(set(files))
    for i in range(0, len(files), 50):
        batch = files[i:i + 50]
        data, _ = get_json(COMMONS, {"action": "query", "titles": "|".join(batch),
                                     "prop": "imageinfo", "iiprop": "url|extmetadata",
                                     "iiurlwidth": 800, "format": "json"})
        norm = {n["to"]: n["from"] for n in data.get("query", {}).get("normalized", [])}
        for page in data.get("query", {}).get("pages", {}).values():
            info = (page.get("imageinfo") or [None])[0]
            title = norm.get(page.get("title"), page.get("title"))
            if not info:
                out[title] = None
                continue
            meta = info.get("extmetadata", {})
            out[title] = {
                "thumb": info.get("thumburl"),
                "author": bool(meta.get("Artist", {}).get("value")),
                "licence": meta.get("LicenseShortName", {}).get("value"),
            }
        time.sleep(1)
    return out


def pct(n, d):
    return f"{n}/{d} ({100 * n / d:.0f}%)" if d else "0/0"


def run_places(out_dir):
    rng = random.Random(SEED)
    report = {}
    for city, (clat, clon) in CITIES.items():
        circles = []
        places = {}
        for _ in range(CIRCLES_PER_CITY):
            lat, lon = random_point(clat, clon, RANGE_M - CIRCLE_M, rng)
            data, secs, errors, server = None, None, [], None
            for attempt in range(2):
                for url in OVERPASS_SERVERS:
                    try:
                        data, secs = get_json(url, data={"data": overpass_query(lat, lon, CIRCLE_M)})
                        server = url.split("/")[2]
                        break
                    except Exception as exc:  # report, do not hide
                        errors.append(f"{url.split('/')[2]}: {exc!r}")
                        time.sleep(5)
                if data is not None:
                    break
            if data is None:
                circles.append({"errors": errors})
                continue
            counts = {"food": 0, "go": 0}
            for el in data.get("elements", []):
                tags = el.get("tags", {})
                cat, tag = classify(tags)
                if not cat:
                    continue
                counts[cat] += 1
                places[f"{el['type']}/{el['id']}"] = {"cat": cat, "tag": tag, "tags": tags}
            circles.append({"seconds": round(secs, 2), "server": server,
                            "failed_tries": len(errors), **counts})
            time.sleep(2)

        # Photos: resolve Wikidata P18 and Commons metadata for every candidate.
        qids = [p["tags"]["wikidata"] for p in places.values()
                if photo_source(p["tags"]) == "wikidata"]
        qid_files = resolve_wikidata_images(qids) if qids else {}
        files = []
        for p in places.values():
            src = photo_source(p["tags"])
            if src == "commons":
                p["file"] = p["tags"]["wikimedia_commons"]
            elif src == "wikidata":
                p["file"] = qid_files.get(p["tags"]["wikidata"])
            if p.get("file"):
                files.append(p["file"])
        commons = resolve_commons(files) if files else {}
        for p in places.values():
            info = commons.get(p.get("file")) if p.get("file") else None
            p["photo"] = info

        summary = {}
        for cat in ("food", "go"):
            items = [p for p in places.values() if p["cat"] == cat]
            tag_counts = {}
            for p in items:
                tag_counts[p["tag"]] = tag_counts.get(p["tag"], 0) + 1
            summary[cat] = {
                "places": len(items),
                "named": pct(sum("name" in p["tags"] for p in items), len(items)),
                "chinese_name": pct(sum(any(k in p["tags"] for k in ZH_KEYS) for p in items), len(items)),
                "opening_hours": pct(sum("opening_hours" in p["tags"] for p in items), len(items)),
                "photo_candidate": pct(sum(photo_source(p["tags"]) in ("commons", "wikidata") for p in items), len(items)),
                "photo_usable": pct(sum(bool(p["photo"] and p["photo"]["thumb"]) for p in items), len(items)),
                "photo_with_author_and_licence": pct(sum(bool(p["photo"] and p["photo"]["author"] and p["photo"]["licence"]) for p in items), len(items)),
                "image_url_only": sum(photo_source(p["tags"]) == "image-url" for p in items),
                "by_tag": dict(sorted(tag_counts.items(), key=lambda kv: -kv[1])),
            }
        secs = [c["seconds"] for c in circles if "seconds" in c]
        report[city] = {
            "circles": circles,
            "overpass_seconds": {"min": min(secs), "max": max(secs),
                                 "mean": round(sum(secs) / len(secs), 2)} if secs else None,
            "summary": summary,
        }
        with open(f"{out_dir}/places-{city}.json", "w", encoding="utf-8") as f:
            json.dump(places, f, ensure_ascii=False, indent=1)
    with open(f"{out_dir}/places-summary.json", "w", encoding="utf-8") as f:
        json.dump(report, f, ensure_ascii=False, indent=1)
    print(json.dumps(report, ensure_ascii=False, indent=1))


# Place-name searches for the map page (A-08). (query, city, what a user means)
SEARCHES = [
    ("Petronas Twin Towers", "kuala-lumpur"),
    ("双子塔", "kuala-lumpur"),
    ("Batu Caves", "kuala-lumpur"),
    ("茨厂街", "kuala-lumpur"),
    ("Bukit Bint", "kuala-lumpur"),        # unfinished word, as typed
    ("Central Market", "kuala-lumpur"),
    ("Brandenburger Tor", "berlin"),
    ("勃兰登堡门", "berlin"),
    ("Alexanderpl", "berlin"),             # unfinished word, as typed
    ("Museumsinsel", "berlin"),
]


def run_search(out_dir):
    rows = []
    for query, city in SEARCHES:
        lat, lon = CITIES[city]
        row = {"query": query, "city": city}
        try:
            data, secs = get_json(NOMINATIM, {
                "q": query, "format": "jsonv2", "limit": 3, "accept-language": "zh,en",
                "viewbox": f"{lon - 0.3},{lat + 0.3},{lon + 0.3},{lat - 0.3}"})
            row["nominatim"] = {"seconds": round(secs, 2),
                                "top": [d.get("display_name", "")[:80] for d in data]}
        except Exception as exc:
            row["nominatim"] = {"error": repr(exc)}
        time.sleep(1.5)   # Nominatim: at most 1 request a second
        try:
            data, secs = get_json(PHOTON, {"q": query, "limit": 3, "lat": lat, "lon": lon})
            tops = []
            for feat in data.get("features", []):
                pr = feat.get("properties", {})
                tops.append(", ".join(str(pr[k]) for k in ("name", "city", "country") if pr.get(k))[:80])
            row["photon"] = {"seconds": round(secs, 2), "top": tops}
        except Exception as exc:
            row["photon"] = {"error": repr(exc)}
        time.sleep(1.5)
        rows.append(row)
    with open(f"{out_dir}/search.json", "w", encoding="utf-8") as f:
        json.dump(rows, f, ensure_ascii=False, indent=1)
    print(json.dumps(rows, ensure_ascii=False, indent=1))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("check", choices=["places", "search"])
    ap.add_argument("--out", required=True)
    args = ap.parse_args()
    sys.stdout.reconfigure(encoding="utf-8")
    (run_places if args.check == "places" else run_search)(args.out)


if __name__ == "__main__":
    main()
