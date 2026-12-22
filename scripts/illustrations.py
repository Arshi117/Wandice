#!/usr/bin/env python3
"""Turns the twelve illustrations on the design canvas into Android drawables, shape by shape.

Run after an illustration changes: python3 scripts/illustrations.py
Android drawables have no text and no dashes. The word on Breakfast-2 is written by the app
(Illustrations.kt); a dashed curve becomes the short strokes it is made of.
"""
import math
import re
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SOURCE = ROOT / "docs" / "design" / "canvas"
TARGET = ROOT / "app" / "src" / "main" / "res" / "drawable"
SETS = ("Breakfast", "Lunch", "Dinner", "Play")
SVG = re.compile(r'<svg width="334" height="440".*?</svg>', re.S)
KNOWN = {"d", "cx", "cy", "r", "fill", "stroke", "stroke-width", "stroke-linecap", "stroke-linejoin", "stroke-dasharray"}


def circle(cx, cy, r):
    return f"M{cx - r:g} {cy:g} A{r:g} {r:g} 0 1 1 {cx + r:g} {cy:g} A{r:g} {r:g} 0 1 1 {cx - r:g} {cy:g} Z"


def dashes(path, on, off):
    """The strokes of a dashed curve made of one move and cubic segments, the only kind the canvas has."""
    numbers = [float(n) for n in re.findall(r"-?[\d.]+", path)]
    assert re.fullmatch("MC+", re.sub(r"[-\d.\s]", "", path)) and len(numbers) % 6 == 2, f"cannot dash {path}"
    points, start = [], numbers[:2]
    for i in range(2, len(numbers), 6):
        x1, y1, x2, y2, x3, y3 = numbers[i:i + 6]
        for step in range(201):
            t = step / 200
            u = 1 - t
            points.append((
                u**3 * start[0] + 3 * u * u * t * x1 + 3 * u * t * t * x2 + t**3 * x3,
                u**3 * start[1] + 3 * u * u * t * y1 + 3 * u * t * t * y2 + t**3 * y3,
            ))
        start = [x3, y3]
    strokes, travelled, drawing = [], 0.0, False
    for before, point in zip(points, points[1:]):
        inside = travelled % (on + off) < on
        if inside:
            strokes.append(f"{'L' if drawing else 'M'}{point[0]:.1f} {point[1]:.1f}")
        drawing = inside
        travelled += math.dist(before, point)
    return " ".join(strokes)


def drawable(svg, name):
    lines = [
        f"<!-- Made by scripts/illustrations.py from docs/design/canvas/{name}; do not edit. -->",
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
        # 334 x 440 made smaller, for lint's limit of 200; the app gives each drawing its real size.
        '    android:width="151.82dp"',
        '    android:height="200dp"',
        '    android:viewportWidth="334"',
        '    android:viewportHeight="440">',
    ]
    for shape in ET.fromstring(svg):
        if shape.tag == "text":
            continue
        assert shape.tag in ("path", "circle") and set(shape.keys()) <= KNOWN, f"{name}: {shape.tag} {shape.keys()}"
        path = shape.get("d") or circle(*(float(shape.get(k)) for k in ("cx", "cy", "r")))
        if shape.get("stroke-dasharray"):
            path = dashes(path, *(float(n) for n in shape.get("stroke-dasharray").split()))
        values = {"pathData": path}
        if shape.get("fill") != "none":
            values["fillColor"] = shape.get("fill")
        if shape.get("stroke", "none") != "none":
            values["strokeColor"] = shape.get("stroke")
            values["strokeWidth"] = shape.get("stroke-width")
            values["strokeLineCap"] = shape.get("stroke-linecap")
            values["strokeLineJoin"] = shape.get("stroke-linejoin")
        body = "\n".join(f'        android:{k}="{v}"' for k, v in values.items() if v)
        lines.append(f"    <path\n{body} />")
    return "\n".join(lines) + "\n</vector>\n"


for group in SETS:
    for number in (1, 2, 3):
        source = f"Illus-{group}-{number}.dc.html"
        svg = SVG.search((SOURCE / source).read_text(encoding="utf-8")).group(0)
        target = TARGET / f"illus_{group.lower()}_{number}.xml"
        target.write_text(drawable(svg, source), encoding="utf-8", newline="\n")
print("12 illustrations written")
