#!/usr/bin/env python3
"""Claim the next WD-NN task ID.

Usage:
    python3 scripts/task_id.py claim --title "Intent doc v1" --slug intent [--prefix claude] [--over-limit "<owner's words>"]
    python3 scripts/task_id.py park WD-31 --words "<owner's words>"
    python3 scripts/task_id.py resume WD-31 [--over-limit "<owner's words>"]

Run it from the main checkout while on branch `main`. It appends one row to
docs/plans/task-index.md, commits only that file on `main`, then creates the
branch `<prefix>/wd-<NN>-<slug>` in a new worktree at
.claude/worktrees/wd-<NN>-<slug>. The main checkout stays on `main`, so
sessions working in parallel never switch each other's files; the task's
session works inside its worktree.

At most MAX_OPEN tasks may be in progress: claim and resume refuse beyond it
unless the owner's words for going over are given with --over-limit. park sets
a task to `parked` (its branch stays; its decisions are already on main in the
decision log) so another can start. park and resume also commit only the index
on main. Rules: docs/agents/planning.md, Task lifecycle.
"""

import argparse
import datetime
import re
import subprocess
import sys
from pathlib import Path

INDEX_REL = "docs/plans/task-index.md"
WORKTREES_REL = ".claude/worktrees"
ROW_ID = re.compile(r"^\|\s*WD-(\d{2,})\s*\|")
SLUG = re.compile(r"^[a-z0-9]+(?:-[a-z0-9]+)*$")
PREFIX = re.compile(r"^[A-Za-z0-9._-]+$")
NEW_STATUS = "in progress"
PARKED = "parked"
MAX_OPEN = 3
ROW = re.compile(r"^(\|\s*(WD-\d{2,})\s*\|.*\|\s*)([^|]+?)(\s*\|\s*)$")


def git(*args, cwd=None):
    result = subprocess.run(
        ["git", *args], cwd=cwd, capture_output=True, text=True, encoding="utf-8"
    )
    if result.returncode != 0:
        fail(f"git {' '.join(args)} failed: {result.stderr.strip()}")
    return result.stdout.strip()


def fail(message):
    print(f"error: {message}", file=sys.stderr)
    sys.exit(1)


def main_root(index_rel=INDEX_REL):
    root = Path(git("rev-parse", "--show-toplevel"))
    branch = git("rev-parse", "--abbrev-ref", "HEAD", cwd=root)
    if branch != "main":
        fail(f"run this on branch main (current: {branch}) so every session sees it")
    if git("status", "--porcelain", "--", index_rel, cwd=root):
        fail(f"{index_rel} has uncommitted changes; commit or discard them first")
    return root


def statuses(text):
    """[(task, status)] for every row of the index; a bracketed note after the status is ignored."""
    rows = []
    for line in text.splitlines():
        match = ROW.match(line)
        if match:
            rows.append((match.group(2), match.group(3).split(" (")[0]))
    return rows


def check_limit(text, over_limit):
    open_tasks = [task for task, status in statuses(text) if status == NEW_STATUS]
    if len(open_tasks) >= MAX_OPEN and not over_limit:
        fail(f"{len(open_tasks)} tasks are in progress ({', '.join(open_tasks)}), limit {MAX_OPEN}: "
             "finish one, or park one with the owner's word (task_id.py park WD-NN --words ...), "
             "or pass --over-limit with the owner's words for going over")
    return open_tasks


def set_status(args, new_status, verb):
    root = main_root()
    index = root / INDEX_REL
    with open(index, encoding="utf-8", newline="") as f:
        text = f.read()
    if new_status == NEW_STATUS:
        check_limit(text, args.over_limit)
    newline = "\r\n" if "\r\n" in text else "\n"
    lines, hit = text.split(newline), False
    for i, line in enumerate(lines):
        match = ROW.match(line)
        if match and match.group(2) == args.task:
            old = match.group(3).split(" (")[0]
            wanted_old = NEW_STATUS if new_status == PARKED else PARKED
            if old != wanted_old:
                fail(f"{args.task} is {old!r}; only a task that is {wanted_old!r} can be {verb}")
            lines[i] = match.group(1) + new_status + match.group(4)
            hit = True
    if not hit:
        fail(f"{args.task} not found in {INDEX_REL}")
    with open(index, "w", encoding="utf-8", newline="") as f:
        f.write(newline.join(lines))
    words = args.words if new_status == PARKED else args.over_limit
    note = f' (owner: "{" ".join(words.split())}")' if words else ""
    git("commit", "--quiet", "-m", f"{args.task}: {verb.capitalize()} task{note}", "--", INDEX_REL, cwd=root)
    print(f"{verb}  {args.task}")


def claim(args):
    if not SLUG.match(args.slug):
        fail("slug must be lowercase words joined by hyphens, e.g. intent-doc")
    if not PREFIX.match(args.prefix):
        fail("prefix may contain only letters, digits, '.', '_' and '-'")
    title = " ".join(args.title.split()).replace("|", "/")
    if not title:
        fail("title must not be empty")

    root = Path(git("rev-parse", "--show-toplevel"))
    branch = git("rev-parse", "--abbrev-ref", "HEAD", cwd=root)
    if branch != "main":
        fail(f"run claim on branch main (current: {branch}) so the claim is visible to every session")
    if git("status", "--porcelain", "--", INDEX_REL, cwd=root):
        fail(f"{INDEX_REL} has uncommitted changes; commit or discard them first")

    index = root / INDEX_REL
    if not index.is_file():
        fail(f"{INDEX_REL} not found")
    with open(index, encoding="utf-8", newline="") as f:
        text = f.read()
    check_limit(text, args.over_limit)

    numbers = []
    for line in text.splitlines():
        match = ROW_ID.match(line)
        if match:
            numbers.append(int(match.group(1)))
    if not numbers:
        fail(f"no WD-NN rows found in {INDEX_REL}")
    number = max(numbers) + 1
    task_id = f"WD-{number:02d}"
    new_branch = f"{args.prefix}/wd-{number:02d}-{args.slug}"

    if git("branch", "--list", new_branch, cwd=root):
        fail(f"branch {new_branch} already exists")
    worktree = root / WORKTREES_REL / f"wd-{number:02d}-{args.slug}"
    if worktree.exists():
        fail(f"{worktree.relative_to(root).as_posix()} already exists")

    newline = "\r\n" if "\r\n" in text else "\n"
    if not text.endswith(newline):
        text += newline
    today = datetime.date.today().isoformat()
    text += f"| {task_id} | {title} | `{new_branch}` | {today} | {NEW_STATUS} |{newline}"
    with open(index, "w", encoding="utf-8", newline="") as f:
        f.write(text)

    over = f' over the limit (owner: "{" ".join(args.over_limit.split())}")' if args.over_limit else ""
    git("commit", "--quiet", "-m", f"{task_id}: Claim task ID ({args.slug}){over}", "--", INDEX_REL, cwd=root)
    git("worktree", "add", "--quiet", "-b", new_branch, str(worktree), "main", cwd=root)
    print(f"claimed  {task_id}")
    print(f"branch   {new_branch}")
    print(f"worktree {worktree}")


def main():
    parser = argparse.ArgumentParser(description="Claim WD-NN task IDs.")
    sub = parser.add_subparsers(dest="command", required=True)
    claim_parser = sub.add_parser("claim", help="claim the next task ID and create its branch")
    claim_parser.add_argument("--title", required=True, help="short task title")
    claim_parser.add_argument("--slug", required=True, help="lowercase-hyphenated short name")
    claim_parser.add_argument("--prefix", default="claude", help="branch prefix (default: claude)")
    claim_parser.add_argument("--over-limit", help="the owner's words for opening a task beyond the limit")
    park_parser = sub.add_parser("park", help="pause a task in progress so another can start")
    park_parser.add_argument("task", help="WD-NN")
    park_parser.add_argument("--words", required=True, help="the owner's words for parking it")
    resume_parser = sub.add_parser("resume", help="set a parked task back to in progress")
    resume_parser.add_argument("task", help="WD-NN")
    resume_parser.add_argument("--over-limit", help="the owner's words for resuming beyond the limit")
    args = parser.parse_args()
    if args.command == "claim":
        claim(args)
    elif args.command == "park":
        set_status(args, PARKED, "parked")
    elif args.command == "resume":
        set_status(args, NEW_STATUS, "resumed")


if __name__ == "__main__":
    main()
