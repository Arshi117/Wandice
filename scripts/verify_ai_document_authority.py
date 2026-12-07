#!/usr/bin/env python3
"""Check that agent guidance points at files that exist.

Usage:
    python3 scripts/verify_ai_document_authority.py

Checks:
1. Every relative Markdown link and every backticked repo path (one that
   contains '/' and ends with '/' or a file extension) in AGENTS.md and
   docs/agents/*.md exists. Links resolve from the file's folder; backticked
   paths resolve from the repo root.
2. CLAUDE.md contains only the line `@AGENTS.md`.
3. Every docs/agents/*.md file is referenced from AGENTS.md.

This is static discovery evidence, not a promise of host auto-loading.
Exit code 0 when all checks pass, 1 otherwise.
"""

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
AGENTS = ROOT / "AGENTS.md"
CLAUDE = ROOT / "CLAUDE.md"
AGENT_DOCS = ROOT / "docs" / "agents"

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


def main():
    failures = []
    checked = 0
    sources = [AGENTS] + sorted(AGENT_DOCS.glob("*.md"))
    referenced_from_agents = set()

    for source in sources:
        if not source.is_file():
            failures.append(f"missing file: {source.relative_to(ROOT).as_posix()}")
            continue
        for shown, resolved in references(source):
            checked += 1
            if source == AGENTS:
                referenced_from_agents.add(resolved)
            if not resolved.exists():
                rel = source.relative_to(ROOT).as_posix()
                failures.append(f"{rel}: broken reference {shown}")

    if not CLAUDE.is_file() or read(CLAUDE).strip() != "@AGENTS.md":
        failures.append("CLAUDE.md must contain only the line @AGENTS.md")

    for doc in sorted(AGENT_DOCS.glob("*.md")):
        if doc.resolve() not in referenced_from_agents:
            failures.append(f"not referenced from AGENTS.md: {doc.relative_to(ROOT).as_posix()}")

    for failure in failures:
        print(f"FAIL {failure}")
    if failures:
        print(f"{len(failures)} problem(s); {checked} reference(s) checked")
        sys.exit(1)
    print(f"ok: {checked} reference(s) checked in {len(sources)} file(s)")


if __name__ == "__main__":
    main()
