#!/usr/bin/env python3
"""Render a weekly report Markdown file to PNG pages with a headless Chromium browser.

Usage: python3 scripts/weekly_report_png.py <report.md> [--browser <path>] [--pdf [--out <report.pdf>]]

Writes A4-shaped PNG pages next to the source (<stem>-p1.png, <stem>-p2.png, ...),
split into pages in the browser so no single image gets too long to read.
With --pdf it also writes a PDF with the same styles (kept for older reports).

Supports the Markdown the weekly report uses: headings, paragraphs, bold,
inline code, links, images, nested bullet and numbered lists, tables and
horizontal rules. Needs no Python packages; needs Microsoft Edge or Chrome.
"""

from __future__ import annotations

import argparse
import html
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

BROWSER_CANDIDATES = [
    r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
    r"C:\Program Files\Microsoft\Edge\Application\msedge.exe",
    r"C:\Program Files\Google\Chrome\Application\chrome.exe",
    r"C:\Program Files (x86)\Google\Chrome\Application\chrome.exe",
    "/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge",
    "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
]
BROWSER_NAMES = ["msedge", "microsoft-edge", "google-chrome", "chromium", "chrome"]

CSS = """
@page { size: A4; margin: 18mm 16mm; }
* { box-sizing: border-box; }
body { font-family: "Microsoft YaHei", "PingFang SC", "Noto Sans SC", sans-serif;
       color: #222; font-size: 11pt; line-height: 1.6; margin: 0; }
h1 { font-size: 20pt; margin: 0 0 4pt; color: #9a3412; }
h2 { font-size: 14pt; margin: 18pt 0 6pt; padding-bottom: 3pt;
     border-bottom: 2px solid #f2d9c4; color: #9a3412; }
h3 { font-size: 12pt; margin: 12pt 0 4pt; }
p { margin: 4pt 0; }
ul, ol { margin: 4pt 0; padding-left: 20pt; }
li { margin: 2pt 0; }
code { font-family: Consolas, "JetBrains Mono", monospace; font-size: 9.5pt;
       background: #f5f0ea; padding: 0 3pt; border-radius: 3pt; }
a { color: #9a3412; text-decoration: none; }
table { border-collapse: collapse; width: 100%; margin: 6pt 0; font-size: 10pt; }
th, td { border: 1px solid #e5d5c5; padding: 4pt 6pt; text-align: left; vertical-align: top; }
th { background: #fff1e6; }
img { max-width: 100%; max-height: 160mm; display: block; margin: 6pt auto; }
blockquote { margin: 6pt 0; padding: 4pt 10pt; border-left: 3px solid #f2b98c;
             background: #fff7f0; color: #5b4a3a; }
hr { border: 0; border-top: 1px dashed #e5d5c5; margin: 12pt 0; }
h2, h3 { break-after: avoid; }
li, tr { break-inside: avoid; }
"""

# PNG pages: A4 at 96 dpi is 794 x 1123 CSS px; the PDF margins 18mm x 16mm are 68 x 60 px.
PAGE_W, PAGE_H, PAD_Y, PAD_X = 794, 1123, 68, 60
PNG_CSS = f"""
html, body {{ margin: 0; background: #fff; }}
#src {{ width: {PAGE_W - 2 * PAD_X}px; }}
.page {{ width: {PAGE_W}px; height: {PAGE_H}px; padding: {PAD_Y}px {PAD_X}px;
         overflow: hidden; background: #fff; }}
"""

# Packs the rendered blocks into fixed-size pages, the way print does: a heading
# stays with the block after it, and a list too tall for one page is split by item.
# "#p=N" in the URL shows only page N; body[data-pages] holds the page count.
PAGINATE_JS = f"""
window.addEventListener("load", () => {{
  const src = document.getElementById("src");
  const avail = {PAGE_H - 2 * PAD_Y};
  const outer = el => {{
    const cs = getComputedStyle(el);
    return el.getBoundingClientRect().height + parseFloat(cs.marginTop) + parseFloat(cs.marginBottom);
  }};
  for (const list of [...src.children].filter(el => /^(UL|OL)$/.test(el.tagName))) {{
    if (outer(list) <= avail) continue;
    const start = parseInt(list.getAttribute("start") || "1", 10);
    [...list.children].forEach((li, i) => {{
      const part = document.createElement(list.tagName);
      if (list.tagName === "OL") part.setAttribute("start", start + i);
      part.appendChild(li);
      src.insertBefore(part, list);
    }});
    list.remove();
  }}
  // A block's share of the page is the distance to the next block's top, so
  // collapsed margins count once; the last block uses its own outer height.
  const blocks = [...src.children], pages = [];
  const heights = blocks.map((el, i) => i + 1 < blocks.length
    ? blocks[i + 1].getBoundingClientRect().top - el.getBoundingClientRect().top + parseFloat(getComputedStyle(el).marginTop)
      - parseFloat(getComputedStyle(blocks[i + 1]).marginTop)
    : outer(el));
  let cur = [], used = 0;
  blocks.forEach((el, i) => {{
    let need = heights[i];
    if (/^H[1-6]$/.test(el.tagName) && i + 1 < blocks.length) need += heights[i + 1];
    if (cur.length && used + need > avail) {{ pages.push(cur); cur = []; used = 0; }}
    cur.push(el); used += heights[i];
  }});
  if (cur.length) pages.push(cur);
  const want = parseInt((location.hash.match(/p=(\\d+)/) || [])[1] || "0", 10);
  pages.forEach((els, n) => {{
    const div = document.createElement("div");
    div.className = "page";
    els.forEach(el => div.appendChild(el));
    if (want && want !== n + 1) div.style.display = "none";
    document.body.appendChild(div);
  }});
  src.remove();
  document.body.dataset.pages = pages.length;
}});
"""


def inline(text: str) -> str:
    """Convert inline Markdown to HTML; code spans are protected first."""
    codes: list[str] = []

    def keep_code(m: re.Match) -> str:
        codes.append(f"<code>{html.escape(m.group(1))}</code>")
        return f"\x00{len(codes) - 1}\x00"

    text = re.sub(r"`([^`]+)`", keep_code, text)
    text = html.escape(text, quote=False)
    text = re.sub(r"!\[([^\]]*)\]\(([^)\s]+)\)", r'<img alt="\1" src="\2">', text)
    text = re.sub(r"\[([^\]]+)\]\(([^)\s]+)\)", r'<a href="\2">\1</a>', text)
    text = re.sub(r"\*\*(.+?)\*\*", r"<strong>\1</strong>", text)
    text = re.sub(r"(?<!\*)\*(?!\s)(.+?)(?<!\s)\*(?!\*)", r"<em>\1</em>", text)
    return re.sub(r"\x00(\d+)\x00", lambda m: codes[int(m.group(1))], text)


LIST_RE = re.compile(r"^(\s*)([-*+]|\d+[.)])\s+(.*)$")


def render_list(lines: list[str]) -> str:
    """Render consecutive list lines, nesting by indentation."""
    out: list[str] = []
    stack: list[tuple[int, str]] = []  # (indent, tag) of open lists
    for line in lines:
        m = LIST_RE.match(line)
        if not m:  # continuation line of the previous item
            out.append(" " + inline(line.strip()))
            continue
        indent = len(m.group(1).expandtabs(4))
        tag = "ol" if m.group(2)[0].isdigit() else "ul"
        if not stack or indent > stack[-1][0]:
            out.append(f"<{tag}>")
            stack.append((indent, tag))
        else:
            while len(stack) > 1 and indent < stack[-1][0]:
                out.append(f"</li></{stack.pop()[1]}>")
            if stack[-1][1] != tag:  # bullet list followed by a numbered one, or the reverse
                out.append(f"</li></{stack[-1][1]}><{tag}>")
                stack[-1] = (stack[-1][0], tag)
            else:
                out.append("</li>")
        out.append(f"<li>{inline(m.group(3))}")
    while stack:
        out.append(f"</li></{stack.pop()[1]}>")
    return "".join(out)


def render_table(lines: list[str]) -> str:
    rows = [[c.strip() for c in l.strip().strip("|").split("|")] for l in lines]
    head, body = rows[0], rows[2:] if len(rows) > 1 else []
    out = ["<table>", "<tr>" + "".join(f"<th>{inline(c)}</th>" for c in head) + "</tr>"]
    for r in body:
        out.append("<tr>" + "".join(f"<td>{inline(c)}</td>" for c in r) + "</tr>")
    out.append("</table>")
    return "\n".join(out)


def markdown_to_html(md: str) -> str:
    lines = md.replace("\r\n", "\n").split("\n")
    out: list[str] = []
    i = 0
    while i < len(lines):
        line = lines[i]
        stripped = line.strip()
        if not stripped:
            i += 1
            continue
        h = re.match(r"^(#{1,6})\s+(.*)$", stripped)
        if h:
            n = len(h.group(1))
            out.append(f"<h{n}>{inline(h.group(2))}</h{n}>")
            i += 1
        elif stripped.startswith(">"):
            block = []
            while i < len(lines) and lines[i].strip().startswith(">"):
                block.append(lines[i].strip()[1:].strip())
                i += 1
            out.append(f"<blockquote>{'<br>'.join(inline(b) for b in block)}</blockquote>")
        elif re.match(r"^(-{3,}|\*{3,}|_{3,})$", stripped):
            out.append("<hr>")
            i += 1
        elif stripped.startswith("|") and i + 1 < len(lines) and re.match(r"^\|?\s*:?-{3,}", lines[i + 1].strip()):
            block = []
            while i < len(lines) and lines[i].strip().startswith("|"):
                block.append(lines[i])
                i += 1
            out.append(render_table(block))
        elif LIST_RE.match(line):
            block = []
            while i < len(lines) and lines[i].strip() and (LIST_RE.match(lines[i]) or lines[i].startswith((" ", "\t"))):
                block.append(lines[i])
                i += 1
            out.append(render_list(block))
        else:
            block = []
            while i < len(lines) and lines[i].strip() and not LIST_RE.match(lines[i]) \
                    and not re.match(r"^(#{1,6})\s", lines[i].strip()) and not lines[i].strip().startswith(("|", ">")):
                block.append(lines[i].strip())
                i += 1
            out.append(f"<p>{'<br>'.join(inline(b) for b in block)}</p>")
    return "\n".join(out)


def find_browser(explicit: str | None) -> str:
    if explicit:
        if Path(explicit).is_file():
            return explicit
        sys.exit(f"browser not found: {explicit}")
    for c in BROWSER_CANDIDATES:
        if Path(c).is_file():
            return c
    for name in BROWSER_NAMES:
        found = shutil.which(name)
        if found:
            return found
    sys.exit("no Edge or Chrome found; pass --browser <path>")


def render_png_pages(browser: str, src: Path, title: str, body: str, out: Path) -> list[Path]:
    """Write <out stem>-pN.png, one A4-shaped page each, and return their paths."""
    page = (
        '<!DOCTYPE html>\n<html lang="zh-CN"><head><meta charset="utf-8">'
        f"<title>{html.escape(title)}</title><style>{CSS}{PNG_CSS}</style>"
        f"<script>{PAGINATE_JS}</script></head>"
        f'<body>\n<div id="src">\n{body}\n</div>\n</body></html>\n'
    )
    html_path = src.with_name(f".{src.stem}.png.html")
    html_path.write_text(page, encoding="utf-8")
    written: list[Path] = []
    try:
        with tempfile.TemporaryDirectory(prefix="weekly-report-png-") as tmp:
            base = [browser, "--headless", "--disable-gpu", "--no-first-run", "--hide-scrollbars",
                    "--virtual-time-budget=5000", f"--user-data-dir={tmp}"]
            dom = subprocess.run(base + ["--dump-dom", html_path.as_uri()], capture_output=True,
                                 text=True, encoding="utf-8", errors="replace", timeout=120).stdout
            m = re.search(r'data-pages="(\d+)"', dom)
            if not m:
                sys.exit("PNG pages: the page did not report a page count")
            for n in range(1, int(m.group(1)) + 1):
                png = out.with_name(f"{out.stem}-p{n}.png")
                if png.exists():
                    png.unlink()
                subprocess.run(base + ["--force-device-scale-factor=2", f"--window-size={PAGE_W},{PAGE_H}",
                                       f"--screenshot={png}", f"{html_path.as_uri()}#p={n}"],
                               check=False, timeout=120, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
                if not png.is_file() or png.stat().st_size == 0:
                    sys.exit(f"PNG was not written: {png}")
                written.append(png)
    finally:
        html_path.unlink(missing_ok=True)
    stale = out.with_name(f"{out.stem}-p{len(written) + 1}.png")
    if stale.exists():
        print(f"note: {stale.name} is left from an earlier, longer render; it is not part of this one")
    return written


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("source", type=Path)
    ap.add_argument("--out", type=Path, help="PDF path (with --pdf); PNG pages are named after it")
    ap.add_argument("--browser")
    ap.add_argument("--pdf", action="store_true", help="also write a PDF next to the PNG pages")
    args = ap.parse_args()
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")  # paths may hold Chinese on a cp1252 console

    src = args.source.resolve()
    if not src.is_file():
        sys.exit(f"source not found: {src}")
    out = (args.out or src.with_suffix(".pdf")).resolve()
    title_match = re.search(r"^#\s+(.+)$", src.read_text(encoding="utf-8"), re.M)
    title = title_match.group(1).strip() if title_match else src.stem

    body = markdown_to_html(src.read_text(encoding="utf-8"))
    browser = find_browser(args.browser)
    for png in render_png_pages(browser, src, title, body, out):
        print(f"wrote {png} ({png.stat().st_size} bytes)")
    if args.pdf:
        render_pdf(browser, src, title, body, out)
    return 0


def render_pdf(browser: str, src: Path, title: str, body: str, out: Path) -> None:
    page = (
        '<!DOCTYPE html>\n<html lang="zh-CN"><head><meta charset="utf-8">'
        f"<title>{html.escape(title)}</title><style>{CSS}</style></head>"
        f"<body>\n{body}\n</body></html>\n"
    )

    with tempfile.TemporaryDirectory(prefix="weekly-report-") as tmp:
        # The page sits next to the source so relative image paths resolve.
        html_path = src.with_name(f".{src.stem}.render.html")
        html_path.write_text(page, encoding="utf-8")
        try:
            cmd = [
                browser, "--headless", "--disable-gpu", "--no-first-run",
                "--no-pdf-header-footer", f"--user-data-dir={tmp}",
                f"--print-to-pdf={out}", html_path.as_uri(),
            ]
            if out.exists():
                out.unlink()
            subprocess.run(cmd, check=False, timeout=120,
                           stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        finally:
            html_path.unlink(missing_ok=True)

    if not out.is_file() or out.stat().st_size == 0:
        sys.exit(f"PDF was not written: {out}")
    print(f"wrote {out} ({out.stat().st_size} bytes)")


if __name__ == "__main__":
    sys.exit(main())
