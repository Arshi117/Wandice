"""WD-32 throwaway check: how many places Overture Maps adds to OpenStreetMap
around two public city centres. Needs DuckDB (pip install duckdb) in a separate
environment; reads only the two bounding boxes from Overture's public S3 bucket.

Usage:
  python overture_check.py fetch   --out <dir> [--release 2026-11-18.0]
  python overture_check.py compare --out <dir>   # needs osm-<city>.json from photo_text_check.py osm
"""

import argparse, json, math, re, sys

CITIES = {"kuala-lumpur": (3.1478, 101.6953), "guilin": (25.2736, 110.2900)}
RANGE_M = 3000
MIN_CONFIDENCE = 0.7      # Overture warns of junk; the guide's strict example uses 0.95
MATCH_M = 60              # an Overture place this close to an OSM place with a similar name is a duplicate


def bbox(lat, lon, m):
    dlat = m / 111_320
    dlon = m / (111_320 * math.cos(math.radians(lat)))
    return lon - dlon, lon + dlon, lat - dlat, lat + dlat


def dist_m(a, b):
    lat1, lon1, lat2, lon2 = map(math.radians, (*a, *b))
    h = math.sin((lat2 - lat1) / 2) ** 2 + math.cos(lat1) * math.cos(lat2) * math.sin((lon2 - lon1) / 2) ** 2
    return 6_371_000 * 2 * math.asin(math.sqrt(h))


def fetch(out, release):
    import duckdb
    con = duckdb.connect()
    for ext in ("httpfs", "spatial"):
        con.execute(f"INSTALL {ext}; LOAD {ext};")
    con.execute("SET s3_region='us-west-2'")
    src = f"s3://overturemaps-us-west-2/release/{release}/theme=places/type=place/*"
    for city, (lat, lon) in CITIES.items():
        x0, x1, y0, y1 = bbox(lat, lon, RANGE_M)
        con.execute(f"""
            COPY (
              SELECT id, names."primary" AS name, map_extract(names.common, 'zh') AS name_zh,
                     names.common AS names_common, confidence, operating_status, basic_category,
                     taxonomy."primary" AS tax_primary, taxonomy.hierarchy AS tax_hierarchy,
                     list_transform(sources, lambda s: s.dataset) AS datasets,
                     list_transform(sources, lambda s: s.license) AS licenses,
                     ST_Y(geometry) AS lat, ST_X(geometry) AS lon
              FROM read_parquet('{src}', hive_partitioning=1)
              WHERE bbox.xmin BETWEEN {x0} AND {x1} AND bbox.ymin BETWEEN {y0} AND {y1}
            ) TO '{out}/overture-{city}.parquet' (FORMAT PARQUET)""")
        n = con.execute(f"SELECT count(*) FROM '{out}/overture-{city}.parquet'").fetchone()[0]
        print(city, n, "Overture places in the box", flush=True)


FOOD_WORDS = ("restaurant", "cafe", "coffee", "food", "bar", "pub", "bakery", "dessert", "ice_cream",
              "tea", "fast_food", "eat_and_drink", "food_and_drink", "hawker", "noodle", "dim_sum")
GO_WORDS = ("attraction", "museum", "gallery", "park", "garden", "landmark", "historic", "monument",
            "viewpoint", "zoo", "aquarium", "theme_park", "temple", "mosque", "church", "shrine",
            "arts_and_entertainment", "tourist")


def classify(row):
    text = " ".join([row["basic_category"] or "", row["tax_primary"] or ""] + list(row["tax_hierarchy"] or [])).lower()
    if any(w in text for w in FOOD_WORDS):
        return "food"
    if any(w in text for w in GO_WORDS):
        return "go"
    return None


def norm(s):
    return re.sub(r"[\W_]+", "", (s or "").lower())


def similar(a, b):
    a, b = norm(a), norm(b)
    return bool(a and b) and (a in b or b in a or a[:6] == b[:6])


def compare(out):
    import duckdb
    report = {}
    for city, centre in CITIES.items():
        q = duckdb.sql(f"SELECT * FROM '{out}/overture-{city}.parquet'")
        rows = [dict(zip(q.columns, t)) for t in q.fetchall()]
        osm = json.load(open(f"{out}/osm-{city}.json", encoding="utf-8"))
        res = {"overture_in_box": len(rows)}
        cats = {}
        for r in rows:
            k = r["basic_category"] or "(none)"
            cats[k] = cats.get(k, 0) + 1
        res["top_basic_categories"] = dict(sorted(cats.items(), key=lambda kv: -kv[1])[:15])
        lic = {}
        for r in rows:
            for l in (r["licenses"] if r["licenses"] is not None else []):
                lic[l] = lic.get(l, 0) + 1
        res["licences"] = lic
        for cat in ("food", "go"):
            mine = [r for r in rows if classify(r) == cat and dist_m(centre, (r["lat"], r["lon"])) <= RANGE_M]
            good = [r for r in mine if (r["confidence"] or 0) >= MIN_CONFIDENCE and r["operating_status"] in (None, "open")]
            o = [p for p in osm if p["cat"] == cat]
            new = [r for r in good if not any(
                dist_m((r["lat"], r["lon"]), (p["lat"], p["lon"])) <= MATCH_M and
                (similar(r["name"], p["name"]) or similar(r["name"], p["name_zh"])) for p in o)]
            res[cat] = {
                "osm_places": len(o),
                "overture_places": len(mine),
                "overture_confidence_ok": len(good),
                "new_not_in_osm": len(new),
                "with_chinese_name": sum(bool(r["name_zh"]) for r in good),
                "examples_new": [r["name"] for r in new[:12]],
            }
        report[city] = res
        print(city, json.dumps(res, ensure_ascii=False, indent=1, default=str), flush=True)
    json.dump(report, open(f"{out}/overture-summary.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1, default=str)


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("step", choices=["fetch", "compare"])
    ap.add_argument("--out", required=True)
    ap.add_argument("--release", default="2026-11-18.0")
    a = ap.parse_args()
    sys.stdout.reconfigure(encoding="utf-8")
    out = a.out.replace("\\", "/")
    fetch(out, a.release) if a.step == "fetch" else compare(out)
