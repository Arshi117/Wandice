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
8. Every decision document and progress record (the folders in
   FRONTMATTER_FOLDERS) starts with the frontmatter block in
   docs/agents/document-governance.md (Frontmatter): required keys, a type
   allowed in its folder, a status allowed for its type, an ISO date that
   matches a dated file name, a task in the task index, existing supersedes
   and superseded_by targets, and for a progress record a first heading
   that starts with its task ID. Files in FRONTMATTER_BASELINE are skipped.

Fenced code blocks are ignored when looking for references in 1.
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

DOCS = ROOT / "docs"
TASK_INDEX = INDEX
# Folder under docs/ -> types allowed there; subfolders included, the longest match wins.
FRONTMATTER_FOLDERS = {
    "intent": {"intent"},
    "product": {"product", "product-spec"},
    "architecture": {"architecture"},
    "architecture/prototype": {"experiment"},
    "design": {"product-spec"},
    "progress": {"progress"},
}
FRONTMATTER_STATUSES = {
    "intent": {"proposed", "confirmed", "compiled", "superseded"},
    "product": {"proposed", "approved", "superseded"},
    "product-spec": {"proposed", "approved", "superseded"},
    "architecture": {"proposed", "accepted", "superseded"},
    "experiment": {"supports", "refutes", "inconclusive", "not tested"},
    "progress": {"in progress", "parked", "done"},
}
FRONTMATTER_REQUIRED = ["type", "status", "date", "task", "scope", "topics"]
FRONTMATTER_SKIP_NAMES = {"README.md", "current-status.md"}
# Repo-relative paths of documents written before this check existed. Only ever remove entries.
FRONTMATTER_BASELINE = {
    "docs/architecture/2026-12-10-architecture-v1.md",
    "docs/design/surface-contracts.md",
    "docs/design/themes.md",
    "docs/intent/2026-12-07-intent-v1.md",
    "docs/intent/2026-12-08-intent-v2.md",
    "docs/product/2026-12-10-product-v1.md",
    "docs/progress/2026-12-06-wd00-market-research.md",
    "docs/progress/2026-12-06-wd01-project-init.md",
    "docs/progress/2026-12-07-wd02-interview-questions.md",
    "docs/progress/2026-12-07-wd03-intent.md",
    "docs/progress/2026-12-07-wd04-promo-images.md",
    "docs/progress/2026-12-08-wd05-weekly-report-workflow.md",
    "docs/progress/2026-12-08-wd06-doc-draft-review.md",
    "docs/progress/2026-12-08-wd07-intent-v2.md",
    "docs/progress/2026-12-08-wd08-q09-validation-cities.md",
    "docs/progress/2026-12-08-wd09-clarify-intent-skill.md",
    "docs/progress/2026-12-08-wd10-r10-reconfirm.md",
    "docs/progress/2026-12-08-wd11-github-remote.md",
    "docs/progress/2026-12-09-wd12-current-status-snapshot.md",
    "docs/progress/2026-12-09-wd13-remove-unused-placeholders.md",
    "docs/progress/2026-12-09-wd14-english-docs.md",
    "docs/progress/2026-12-09-wd15-intent-slim.md",
    "docs/progress/2026-12-09-wd16-agent-docs-layering.md",
    "docs/progress/2026-12-09-wd17-clear-stale-status.md",
    "docs/progress/2026-12-09-wd18-weekly-report-png.md",
    "docs/progress/2026-12-09-wd19-rename-weekly-report-script.md",
    "docs/progress/2026-12-10-wd20-product-doc.md",
    "docs/progress/2026-12-10-wd21-figma-wireframes.md",
    "docs/progress/2026-12-10-wd22-visual-design.md",
    "docs/progress/2026-12-10-wd23-clear-worktree-item.md",
    "docs/progress/2026-12-10-wd25-canvas-source.md",
    "docs/progress/2026-12-11-wd24-architecture.md",
    "docs/progress/2026-12-11-wd26-amap-test-app.md",
    "docs/progress/2026-12-11-wd27-privacy-docs.md",
    "docs/progress/2026-12-11-wd28-defer-privacy-placeholders.md",
    "docs/progress/2026-12-11-wd29-private-repo.md",
    "docs/progress/2026-12-11-wd30-osm-checks.md",
    "docs/progress/2026-12-11-wd31-replace-amap.md",
    "docs/progress/2026-12-11-wd32-multi-source-test.md",
    "docs/progress/2026-12-12-wd33-init-project-skill.md",
    "docs/progress/2026-12-15-wd34-untrack-prototypes.md",
    "docs/progress/2026-12-17-wd36-card-spike.md",
    "docs/progress/2026-12-17-wd37-eat-category.md",
    "docs/progress/2026-12-17-wd38-architecture-v2.md",
    "docs/progress/2026-12-18-wd35-market-research-v2.md",
    "docs/progress/2026-12-18-wd39-instructor-skills.md",
    "docs/progress/2026-12-18-wd40-decision-truth-checks.md",
    "docs/progress/2026-12-18-wd41-doc-drift-fix.md",
    "docs/progress/2026-12-19-wd42-no-map-design.md",
}
ISO_DATE = re.compile(r"^\d{4}-\d{2}-\d{2}$")

LINK = re.compile(r"\[[^\]]*\]\(([^)\s]+)\)")
BACKTICK = re.compile(r"`([^`]+)`")
PLACEHOLDER = re.compile(r"[<>*{}\s\\:…]")
FENCE = re.compile(r"^```.*?^```[^\n]*$", re.S | re.M)


def read(path):
    return path.read_text(encoding="utf-8-sig")


def references(path):
    """Yield (shown text, resolved path) for each file reference in path."""
    text = FENCE.sub("", read(path))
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


def unquote(value):
    value = value.strip()
    if len(value) >= 2 and value[0] == value[-1] and value[0] in "'\"":
        return value[1:-1]
    return value


def parse_frontmatter(text):
    """Return (fields, body) of a leading --- block; raise ValueError if absent or unreadable."""
    lines = text.splitlines()
    if not lines or lines[0].strip() != "---":
        raise ValueError("missing frontmatter: the file must start with a --- block")
    fields, key = {}, None
    for i, line in enumerate(lines[1:], start=1):
        if line.strip() == "---":
            return fields, lines[i + 1:]
        if not line.strip():
            continue
        item = re.match(r"^\s*-\s+(.*)$", line)
        if item and key and isinstance(fields.get(key), list):
            fields[key].append(unquote(item.group(1)))
            continue
        pair = re.match(r"^([A-Za-z_][\w-]*):\s*(.*)$", line)
        if not pair:
            raise ValueError(f"unreadable frontmatter line {i + 1}: {line.strip()}")
        key, value = pair.group(1), pair.group(2).strip()
        if value.startswith("[") and value.endswith("]"):
            fields[key] = [unquote(v) for v in value[1:-1].split(",") if v.strip()]
        elif value == "":
            fields[key] = []
        else:
            fields[key] = unquote(value)
    raise ValueError("frontmatter is not closed by a --- line")


def task_ids():
    """Task IDs in the first column of the task index table."""
    ids = set()
    if TASK_INDEX.is_file():
        for line in read(TASK_INDEX).splitlines():
            if line.startswith("|"):
                first = line.strip("|").split("|")[0].strip()
                if first and first != "ID" and not set(first) <= set("-: "):
                    ids.add(first)
    return ids


def frontmatter_failures():
    """Check the frontmatter of decision documents and progress records."""
    failures, known_tasks = [], task_ids()
    folders = sorted(FRONTMATTER_FOLDERS, key=len, reverse=True)
    for path in sorted(DOCS.rglob("*.md")) if DOCS.is_dir() else []:
        rel = path.relative_to(ROOT).as_posix()
        under = path.relative_to(DOCS).as_posix()
        folder = next((f for f in folders if under.startswith(f + "/")), None)
        if folder is None or path.name in FRONTMATTER_SKIP_NAMES or rel in FRONTMATTER_BASELINE:
            continue
        try:
            fields, body = parse_frontmatter(read(path))
        except ValueError as error:
            failures.append(f"{rel}: {error}")
            continue
        problems = [f"missing key {k}" for k in FRONTMATTER_REQUIRED if not fields.get(k)]
        kind, status, date, task = (fields.get(k) for k in ("type", "status", "date", "task"))
        if kind and kind not in FRONTMATTER_FOLDERS[folder]:
            problems.append(f"type {kind} not allowed in docs/{folder}/ (use {', '.join(sorted(FRONTMATTER_FOLDERS[folder]))})")
        allowed = FRONTMATTER_STATUSES.get(kind, set())
        if status and kind in FRONTMATTER_STATUSES and status not in allowed:
            problems.append(f"status {status} not allowed for {kind} (use {', '.join(sorted(allowed))})")
        if date and not (isinstance(date, str) and ISO_DATE.match(date)):
            problems.append(f"date {date} is not YYYY-MM-DD")
        named = re.match(r"^(\d{4}-\d{2}-\d{2})-", path.name)
        if named and isinstance(date, str) and ISO_DATE.match(date) and named.group(1) != date:
            problems.append(f"date {date} differs from the file name's {named.group(1)}")
        if task and TASK_INDEX.is_file() and task not in known_tasks:
            problems.append(f"task {task} is not in {TASK_INDEX.relative_to(ROOT).as_posix()}")
        if fields.get("topics") and not isinstance(fields["topics"], list):
            problems.append("topics must be a list, e.g. [setup]")
        if status == "superseded" and not fields.get("superseded_by"):
            problems.append("status superseded needs superseded_by")
        for link in ("supersedes", "superseded_by"):
            target = fields.get(link)
            if isinstance(target, str) and target and not (path.parent / target).resolve().exists():
                problems.append(f"{link} {target} does not exist")
        if kind == "progress" and task:
            heading = next((line for line in body if line.startswith("# ")), "")
            if not heading.startswith(f"# {task}"):
                problems.append(f"first heading must start with '# {task}'")
        failures.extend(f"{rel}: {p}" for p in problems)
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
    failures.extend(frontmatter_failures())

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
