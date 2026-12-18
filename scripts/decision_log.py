#!/usr/bin/env python3
"""Record an owner decision on `main` the day it is made.

Usage:
    python3 scripts/decision_log.py add --task WD-31 --words "不能用高德" \
        --decision "Amap is not used anywhere in v1." \
        [--supersedes A-03,A-08] [--rule-out "Amap,高德"] [--date 2026-12-11] [--here]

Run it from the main checkout while on branch `main`. It appends one row to
docs/plans/decision-log.md, then, so that no document keeps saying the old
thing unflagged:
- marks each item named in --supersedes in the newest canonical document that
  defines it (intent, product, architecture) with "⚠ Changed by D-NN";
- names each --rule-out term in the log, and adds a "⚠ Changed by D-NN" banner
  to every checked document that mentions the term without naming D-NN;
and commits only those files on `main`. The task itself goes on in its branch.
--here skips the branch check and the commit (for backfilling inside a task).

The truth checks in scripts/verify_ai_document_authority.py use the parsing
helpers below. Rules: docs/agents/planning.md, Owner decisions.
"""

import argparse
import datetime
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LOG_REL = "docs/plans/decision-log.md"
OLD_LOG_REL = "docs/research/2026-12-05-market-research.md"  # D-01…D-05
CANON_DIRS = ["docs/intent", "docs/product", "docs/architecture"]
STATUS_REL = "docs/progress/current-status.md"
# Documents that must not name a ruled-out term unflagged. Progress records,
# research and plans are records of their date and are not checked.
TERM_GLOBS = CANON_DIRS + ["docs/design", "docs/legal"]
TERM_FILES = ["DESIGN.md", "docs/agents/project-profile.md", STATUS_REL]
D_ID = re.compile(r"\bD-(\d{2,})\b")
ITEM_ID = re.compile(r"^[A-Z]{1,2}-\d{2,}$")
SECTION = re.compile(r"^## (.+?)\s*$")


def fail(message):
    print(f"error: {message}", file=sys.stderr)
    sys.exit(1)


def git(*args):
    result = subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8")
    if result.returncode != 0:
        fail(f"git {' '.join(args)} failed: {result.stderr.strip()}")
    return result.stdout.strip()


def read(rel):
    with open(ROOT / rel, encoding="utf-8-sig", newline="") as f:
        return f.read()


def write(rel, text):
    with open(ROOT / rel, "w", encoding="utf-8", newline="") as f:
        f.write(text)


def cells(line):
    return [c.strip() for c in line.strip().strip("|").split("|")]


def parse_log(text):
    """Return (decisions, ruled_out). decisions: dicts; ruled_out: (term, D-ID) pairs."""
    decisions, ruled, section = [], [], None
    for line in text.splitlines():
        match = SECTION.match(line)
        if match:
            section = match.group(1)
            continue
        if not line.startswith("| ") or line.startswith("|--") or line.startswith("| ID ") or line.startswith("| Term "):
            continue
        row = cells(line)
        if section == "Decisions" and len(row) == 7 and D_ID.fullmatch(row[0]):
            supersedes = [s.strip() for s in row[4].split(",") if ITEM_ID.match(s.strip())]
            decisions.append({"id": row[0], "date": row[1], "words": row[2], "decision": row[3],
                              "supersedes": supersedes, "task": row[5], "status": row[6]})
        elif section == "Ruled out" and len(row) == 2 and D_ID.fullmatch(row[1]):
            ruled.append((row[0], row[1]))
    return decisions, ruled


def canonical_files():
    files = []
    for folder in CANON_DIRS:
        files += sorted(p for p in (ROOT / folder).glob("*.md") if p.name != "README.md")
    return files


def term_files():
    files = []
    for folder in TERM_GLOBS:
        files += sorted(p for p in (ROOT / folder).glob("*.md") if p.name != "README.md")
    files += [ROOT / f for f in TERM_FILES if (ROOT / f).is_file()]
    return files


def defining_line(item):
    return re.compile(rf"^(#{{2,4}}\s+{re.escape(item)}\b|\|\s*{re.escape(item)}\s*\|)")


def newest_definition(item):
    """(path, line index) of the item's definition in the newest canonical doc of its folder."""
    pattern = defining_line(item)
    found = []
    for path in canonical_files():
        lines = path.read_text(encoding="utf-8-sig").splitlines()
        index = next((i for i, line in enumerate(lines) if pattern.match(line)), None)
        if index is not None:
            found.append((path, index))
    # Files are named YYYY-MM-DD-…, so the newest version sorts last.
    return max(found, key=lambda f: f[0].name) if found else None


def marker(did):
    return re.compile(rf"Changed by {re.escape(did)}\b")


def is_marked(path, index, did):
    lines = path.read_text(encoding="utf-8-sig").splitlines()
    window = [lines[index]]
    for line in lines[index + 1:]:
        if not line.startswith("> ⚠"):
            break
        window.append(line)  # markers from several decisions stack under a heading
    return any(marker(did).search(line) for line in window)


def term_pattern(term):
    if re.fullmatch(r"[A-Za-z]+", term):
        return re.compile(rf"(?<![A-Za-z]){re.escape(term)}(?![A-Za-z])", re.IGNORECASE)
    return re.compile(re.escape(term))


BANNER = "Lines here that name"


def has_banner(lines, did):
    """A file-level banner, not an item's own marker, covers every mention in the file."""
    return any(line.startswith("> ⚠") and did in line and BANNER in line for line in lines)


def unflagged_mentions(path, term, did):
    """Lines that name the term without naming its decision, unless a banner names it."""
    lines = path.read_text(encoding="utf-8-sig").splitlines()
    if has_banner(lines, did):
        return []
    pattern = term_pattern(term)
    return [i + 1 for i, line in enumerate(lines) if pattern.search(line) and did not in line]


def next_id():
    numbers = [int(n) for n in D_ID.findall(read(LOG_REL))]
    numbers += [int(n) for n in D_ID.findall(read(OLD_LOG_REL))]
    return f"D-{max(numbers) + 1:02d}"


def clean(text):
    return " ".join(text.split()).replace("|", "/")


def add(args):
    if not re.fullmatch(r"WD-\d{2,}", args.task):
        fail("--task must look like WD-31")
    supersedes = [s.strip() for s in args.supersedes.split(",") if s.strip()] if args.supersedes else []
    terms = [t.strip() for t in args.rule_out.split(",") if t.strip()] if args.rule_out else []
    for item in supersedes:
        if not ITEM_ID.match(item):
            fail(f"--supersedes takes item IDs such as A-03 or P-07, not {item!r}")
    date = args.date or datetime.date.today().isoformat()

    if not args.here:
        branch = git("rev-parse", "--abbrev-ref", "HEAD")
        if branch != "main":
            fail(f"run add on branch main (current: {branch}) so every session sees the decision today")
        # It commits whole files: refuse to sweep someone else's uncommitted edits into the commit.
        candidates = [LOG_REL] + [p.relative_to(ROOT).as_posix() for p in canonical_files() + term_files()]
        dirty = git("status", "--porcelain", "--", *candidates)
        if dirty:
            fail(f"these files have uncommitted changes; commit or discard them first:\n{dirty}")

    did = next_id()
    targets = {}
    for item in supersedes:
        found = newest_definition(item)
        if not found:
            fail(f"{item} is not defined in {', '.join(CANON_DIRS)}")
        targets[item] = found

    touched = {LOG_REL}
    decision = clean(args.decision)
    for item in targets:
        path, index = newest_definition(item)  # again: an earlier insert may have moved it
        rel = path.relative_to(ROOT).as_posix()
        text = read(rel)
        newline = "\r\n" if "\r\n" in text else "\n"
        lines = text.split(newline)
        line = lines[index]
        if line.startswith("|"):
            lines[index] = line.rstrip().rstrip("|").rstrip() + f" ⚠ Changed by {did}; revision: {args.task}. |"
        else:
            lines.insert(index + 1, f"> ⚠ Changed by {did} ({date}): {decision} Revision: {args.task}.")
        write(rel, newline.join(lines))
        touched.add(rel)

    status_hits = []
    for term in terms:
        for path in term_files():
            rel = path.relative_to(ROOT).as_posix()
            if not unflagged_mentions(path, term, did):
                continue
            if rel == STATUS_REL:
                status_hits.append(term)
                continue
            text = read(rel)
            newline = "\r\n" if "\r\n" in text else "\n"
            lines = text.split(newline)
            if has_banner(lines, did):
                continue
            at = next((i for i, l in enumerate(lines) if l.startswith("# ")), -1) + 1
            named = ", ".join(terms)
            lines[at:at] = ["", f"> ⚠ Changed by {did} ({date}): {decision} {BANNER} {named} are out of date; revision: {args.task}."]
            write(rel, newline.join(lines))
            touched.add(rel)

    log = read(LOG_REL)
    newline = "\r\n" if "\r\n" in log else "\n"
    lines = log.split(newline)
    row = f"| {did} | {date} | \"{clean(args.words)}\" | {decision} | {', '.join(supersedes) or '—'} | {args.task} | open |"
    end = next(i for i, l in enumerate(lines) if l.startswith("## Ruled out"))
    last = max(i for i in range(end) if lines[i].startswith("|"))
    lines.insert(last + 1, row)
    for term in terms:
        lines.insert(len(lines) - (1 if lines[-1] == "" else 0), f"| {clean(term)} | {did} |")
    write(LOG_REL, newline.join(lines))

    print(f"recorded {did}")
    for rel in sorted(touched):
        print(f"  {rel}")
    if status_hits:
        print(f"  rewrite {STATUS_REL}: it names {', '.join(sorted(set(status_hits)))} without {did}")
    if not args.here:
        git("commit", "--quiet", "-m", f"{args.task}: Record owner decision {did}", "--", *sorted(touched))
        print("committed on main")


def main():
    parser = argparse.ArgumentParser(description="Record owner decisions on main.")
    sub = parser.add_subparsers(dest="command", required=True)
    p = sub.add_parser("add", help="record one owner decision")
    p.add_argument("--task", required=True, help="the task the decision came up in, e.g. WD-31")
    p.add_argument("--words", required=True, help="the owner's exact words")
    p.add_argument("--decision", required=True, help="the decision in one or two sentences")
    p.add_argument("--supersedes", help="comma-separated item IDs it changes, e.g. A-03,P-07")
    p.add_argument("--rule-out", help="comma-separated terms no checked document may name unflagged")
    p.add_argument("--date", help="YYYY-MM-DD; default today")
    p.add_argument("--here", action="store_true", help="no branch check, no commit (backfill inside a task)")
    args = parser.parse_args()
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    if args.command == "add":
        add(args)


if __name__ == "__main__":
    main()
