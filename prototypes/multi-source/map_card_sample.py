"""WD-32 throwaway sample: cards whose background is a small map of the place
(OpenFreeMap tiles drawn with MapLibre GL JS), to show what direction B looks like.
Not the card design. Reads osm-<city>.json from --out and writes <dir>/map-cards.html.

Usage: python3 map_card_sample.py --out <dir>
"""
import argparse, html, json, random, sys

STYLES = {"liberty": "https://tiles.openfreemap.org/styles/liberty",
          "positron": "https://tiles.openfreemap.org/styles/positron",
          "bright": "https://tiles.openfreemap.org/styles/bright"}
WORDS = {"restaurant": "餐厅", "cafe": "咖啡馆", "fast_food": "快餐", "bar": "酒吧", "pub": "酒馆",
         "food_court": "美食广场", "ice_cream": "冰淇淋店"}


def main(out):
    rng = random.Random(1212)
    cards = []
    for city, n in (("kuala-lumpur", 6), ("guilin", 6)):
        food = [p for p in json.load(open(f"{out}/osm-{city}.json", encoding="utf-8")) if p["cat"] == "food"]
        cards += rng.sample(food, n)
    styles = ["liberty", "positron", "bright"]
    items = []
    for i, p in enumerate(cards):
        style = styles[i % 3]
        word = WORDS.get(p.get("kind") or "", "餐饮")
        zh = f'<div class="zh">{html.escape(p["name_zh"])}</div>' if p.get("name_zh") and p["name_zh"] != p["name"] else ""
        items.append(f'<div class="card"><div class="map" id="m{i}" data-lat="{p["lat"]}" data-lon="{p["lon"]}" '
                     f'data-style="{STYLES[style]}"></div><div class="tag">样式：{style}</div>'
                     f'<div class="info"><div class="name">{html.escape(p["name"])}</div>{zh}'
                     f'<div class="meta">一家{word}</div>'
                     f'<div class="credit">© OpenFreeMap © OpenMapTiles © OpenStreetMap</div></div></div>')
    page = f"""<!DOCTYPE html><html lang="zh"><head><meta charset="utf-8"><title>WD-32 地图背景卡片样例</title>
<link rel="stylesheet" href="https://unpkg.com/maplibre-gl@5/dist/maplibre-gl.css">
<script src="https://unpkg.com/maplibre-gl@5/dist/maplibre-gl.js"></script>
<style>body{{font-family:system-ui,'Microsoft YaHei',sans-serif;background:#f4efe6;margin:20px}}
h1{{font-size:20px}}.note{{font-size:13px;background:#fff;padding:8px 12px;border-radius:10px;max-width:900px}}
.grid{{display:flex;flex-wrap:wrap;gap:14px;margin-top:14px}}
.card{{width:200px;height:356px;border-radius:16px;position:relative;overflow:hidden;box-shadow:0 2px 8px #0003;background:#ddd}}
.map{{position:absolute;inset:0}}.tag{{position:absolute;top:8px;left:8px;background:#000a;color:#fff;font-size:10px;padding:2px 6px;border-radius:8px}}
.info{{position:absolute;bottom:0;left:0;right:0;padding:36px 10px 22px;background:linear-gradient(transparent,#000c);color:#fff;pointer-events:none}}
.name{{font-weight:700;font-size:15px}}.zh{{font-size:12px}}.meta{{font-size:11px;opacity:.85}}
.pin{{width:22px;height:22px;border-radius:50% 50% 50% 0;background:#e4572e;transform:rotate(-45deg);border:3px solid #fff;box-shadow:0 1px 4px #0006}}
.credit{{font-size:8px;opacity:.7;margin-top:6px}}
.maplibregl-ctrl-bottom-right{{display:none}} /* credit shown in the card's own credit line instead */</style></head><body>
<h1>方向 B：地图片段做卡片背景（样例）</h1>
<div class="note">每张卡片的背景是这家店周围约 300 米的地图，橙色图钉是店的位置。地图来自 OpenFreeMap（OpenStreetMap 数据），三种现成样式轮流展示。只是样例，不是卡片设计；最终配色可以按我们的两套主题自己改。</div>
<div class="grid">{''.join(items)}</div>
<script>
document.querySelectorAll('.map').forEach(el => {{
  const c = [parseFloat(el.dataset.lon), parseFloat(el.dataset.lat)];
  const m = new maplibregl.Map({{container: el, style: el.dataset.style, center: c, zoom: 16.3,
    interactive: false, attributionControl: {{compact: true}}}});
  const pin = document.createElement('div'); pin.className = 'pin';
  new maplibregl.Marker({{element: pin, anchor: 'bottom'}}).setLngLat(c).addTo(m);
}});
</script></body></html>"""
    open(f"{out}/map-cards.html", "w", encoding="utf-8").write(page)
    print("wrote", f"{out}/map-cards.html")


if __name__ == "__main__":
    ap = argparse.ArgumentParser(); ap.add_argument("--out", required=True)
    sys.stdout.reconfigure(encoding="utf-8")
    main(ap.parse_args().out.replace("\\", "/"))
