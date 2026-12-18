#!/usr/bin/env python3
"""Check that agent guidance points at files that exist.

Usage:
    python3 scripts/verify_ai_document_authority.py

Checks:
1. Every relative Markdown link and every backticked repo path (one that
   contains '/' and ends with '/' or a file extension) in AGENTS.md, DESIGN.md,
   docs/agents/*.md and docs/design/*.md exists. Links resolve from the file's
   folder; backticked paths resolve from the repo root.
2. CLAUDE.md contains only the line `@AGENTS.md`.
3. Every docs/agents/*.md and docs/design/*.md file (folder READMEs aside) is
   reachable from AGENTS.md by following references through the files in 1;
   it need not be referenced from AGENTS.md directly.
4. AGENTS.md is at most AGENTS_MAX_BYTES bytes, so detailed rules move down
   to their owner docs (docs/agents/document-governance.md, Maintaining
   agent docs).
5. docs/progress/current-status.md stays a short snapshot (rules in
   docs/agents/planning.md, Current status): its sections appear in order,
   it has at most 30 non-blank lines, Next steps has at most 3 items,
   Recent progress records lists at most 5 records, and its relative links exist.
6. Truth checks against the decision log (docs/plans/decision-log.md, rules in
   docs/agents/planning.md, Owner decisions):
   a. every row parses and its status is open or applied;
   b. every item an open decision changes is marked "Changed by D-NN" where the
      newest canonical document defines it;
   c. no checked document names a ruled-out term unless the line names the
      decision or the file carries that decision's banner.
7. Every task the index lists as in progress appears under Waiting on you in
   current-status.md, and every status in the index is in progress, parked or done.

This is static discovery evidence, not a promise of host auto-loading.
Exit code 0 when all checks pass, 1 otherwise.
"""

import re
import sys
from pathlib import Path

import decision_log

ROOT = Path(__file__).resolve().parent.parent
AGENTS = ROOT / "AGENTS.md"
CLAUDE = ROOT / "CLAUDE.md"
DESIGN = ROOT / "DESIGN.md"
AGENT_DOCS = ROOT / "docs" / "agents"
DESIGN_DOCS = ROOT / "docs" / "design"
AGENTS_MAX_BYTES = 4500
STATUS = ROOT / "docs" / "progress" / "current-status.md"
STATUS_SECTIONS = ["Where we are", "Waiting on you", "Next steps", "Recent progress records"]
STATUS_MAX_LINES = 30
STATUS_MAX_ITEMS = {"Next steps": 3, "Recent progress records": 5}
ITEM = re.compile(r"^(?:[-*]|\d+\.)\s")
INDEX = ROOT / "docs" / "plans" / "task-index.md"
TASK_ROW = re.compile(r"^\|\s*(WD-\d{2,})\s*\|.*\|\s*([^|]+?)\s*\|\s*$")
TASK_STATUSES = {"in progress", "parked", "done"}

LINK = re.compile(r"\[[^\]]*\]\(([^)\s]+)\)")
BACKTICK = re.compile(r"`([^`]+)`")
PLACEHOLDER = re.compile(r"[<>*{}\s\\:…]")


def read(path):
    return path.read_text(encoding="utf-8-sig")


def references(path):
    """Yield (shown text, resolved path) for each file reference in path."""
    text = read(path)
    for target in LINK.findall(text):
        if re.match(r"^[a-z][a-z0-9+.-]*:", target) or target.startswith("#"):
            continue
        target = target.split("#", 1)[0]
        if target:
            yield target, (path.parent / target).resolve()
    for token in BACKTICK.findall(text):
        if "/" not in token or PLACEHOLDER.search(token):
            continue
        if not (token.endswith("/") or Path(token).suffix):
            continue
        yield token, (ROOT / token).resolve()


def status_failures():
    """Check that current-status.md stays a short snapshot, not a log."""
    rel = STATUS.relative_to(ROOT).as_posix()
    if not STATUS.is_file():
        return [f"missing file: {rel}"]
    lines = read(STATUS).splitlines()
    failures = []

    non_blank = sum(1 for line in lines if line.strip())
    if non_blank > STATUS_MAX_LINES:
        failures.append(f"{rel}: {non_blank} non-blank lines, limit {STATUS_MAX_LINES}")

    headings = [line[3:].strip() for line in lines if line.startswith("## ")]
    if headings != STATUS_SECTIONS:
        failures.append(f"{rel}: sections must be {' / '.join(STATUS_SECTIONS)}, found {' / '.join(headings)}")

    counts, section = {}, None
    for line in lines:
        if line.startswith("## "):
            section = line[3:].strip()
        elif section and ITEM.match(line):
            counts[section] = counts.get(section, 0) + 1
    for name, limit in STATUS_MAX_ITEMS.items():
        if counts.get(name, 0) > limit:
            failures.append(f"{rel}: {name} has {counts[name]} items, limit {limit}")

    for target in LINK.findall("\n".join(lines)):
        if re.match(r"^[a-z][a-z0-9+.-]*:", target) or target.startswith("#"):
            continue
        target = target.split("#", 1)[0]
        if target and not (STATUS.parent / target).resolve().exists():
            failures.append(f"{rel}: broken link {target}")
    return failures


def decision_failures():
    """The decision log is honoured: changed items are marked, ruled-out terms are flagged."""
    log = ROOT / decision_log.LOG_REL
    if not log.is_file():
        return [f"missing file: {decision_log.LOG_REL}"]
    text = read(log)
    decisions, ruled = decision_log.parse_log(text)
    failures = []
    rows = [l for l in text.splitlines() if re.match(r"^\|\s*D-\d", l)]
    if len(rows) != len(decisions):
        failures.append(f"{decision_log.LOG_REL}: {len(rows) - len(decisions)} decision row(s) do not parse (7 cells: ID, date, words, decision, changes, task, status)")
    known = {d["id"] for d in decisions}
    for d in decisions:
        if d["status"] not in ("open", "applied"):
            failures.append(f"{decision_log.LOG_REL}: {d['id']} status must be open or applied, not {d['status']!r}")
        if d["status"] != "open":
            continue
        for item in d["supersedes"]:
            found = decision_log.newest_definition(item)
            if not found:
                failures.append(f"{d['id']}: {item} is not defined in any canonical document")
            elif not decision_log.is_marked(*found, d["id"]):
                rel = found[0].relative_to(ROOT).as_posix()
                failures.append(f"{rel}:{found[1] + 1}: {item} is changed by open decision {d['id']} but carries no \"Changed by {d['id']}\"")
    for term, did in ruled:
        if did not in known:
            failures.append(f"{decision_log.LOG_REL}: ruled-out term {term!r} names unknown decision {did}")
        for path in decision_log.term_files():
            for line in decision_log.unflagged_mentions(path, term, did):
                rel = path.relative_to(ROOT).as_posix()
                failures.append(f"{rel}:{line}: names ruled-out {term!r} without {did} (rewrite it, or name {did} on the line)")
    return failures


def task_failures():
    """Every open task is visible in the snapshot; statuses are known."""
    if not INDEX.is_file() or not STATUS.is_file():
        return []
    failures, open_tasks = [], []
    for line in read(INDEX).splitlines():
        match = TASK_ROW.match(line)
        if not match:
            continue
        task, status = match.groups()
        status = status.split(" (")[0]  # a note in brackets may follow the status
        if status not in TASK_STATUSES:
            failures.append(f"docs/plans/task-index.md: {task} status {status!r} is not one of {', '.join(sorted(TASK_STATUSES))}")
        if status == "in progress":
            open_tasks.append(task)
    waiting, section = [], None
    for line in read(STATUS).splitlines():
        if line.startswith("## "):
            section = line[3:].strip()
        elif section == "Waiting on you":
            waiting.append(line)
    shown = "\n".join(waiting)
    for task in open_tasks:
        if not re.search(rf"\b{task}\b", shown):
            failures.append(f"docs/progress/current-status.md: {task} is in progress but not under Waiting on you")
    return failures


def main():
    failures = []
    checked = 0
    routed = sorted(AGENT_DOCS.glob("*.md")) + sorted(DESIGN_DOCS.glob("*.md"))
    sources = [AGENTS, DESIGN] + routed
    edges = {}

    for source in sources:
        if not source.is_file():
            failures.append(f"missing file: {source.relative_to(ROOT).as_posix()}")
            continue
        edges[source.resolve()] = set()
        for shown, resolved in references(source):
            checked += 1
            edges[source.resolve()].add(resolved)
            if not resolved.exists():
                rel = source.relative_to(ROOT).as_posix()
                failures.append(f"{rel}: broken reference {shown}")

    reachable, queue = set(), [AGENTS.resolve()]
    while queue:
        node = queue.pop()
        if node in reachable:
            continue
        reachable.add(node)
        queue.extend(edges.get(node, ()))

    if not CLAUDE.is_file() or read(CLAUDE).strip() != "@AGENTS.md":
        failures.append("CLAUDE.md must contain only the line @AGENTS.md")

    for doc in routed:
        if doc.name != "README.md" and doc.resolve() not in reachable:
            failures.append(f"not reachable from AGENTS.md: {doc.relative_to(ROOT).as_posix()}")

    if AGENTS.is_file():
        size = len(AGENTS.read_bytes())
        if size > AGENTS_MAX_BYTES:
            failures.append(f"AGENTS.md is {size} bytes, limit {AGENTS_MAX_BYTES}: move detailed rules to their owner docs")

    failures.extend(status_failures())
    failures.extend(decision_failures())
    failures.extend(task_failures())

    # Messages may contain Chinese section names; a cp1252 console cannot print them.
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")

    for failure in failures:
        print(f"FAIL {failure}")
    if failures:
        print(f"{len(failures)} problem(s); {checked} reference(s) checked")
        sys.exit(1)
    print(f"ok: {checked} reference(s) checked in {len(sources)} file(s)")


if __name__ == "__main__":
    main()
