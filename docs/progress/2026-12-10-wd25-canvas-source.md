# WD-25 Save the design canvas source files in the repo

Date: 2026-12-10 · Status: done · Branch: `claude/wd-25-canvas-source`

Owner sign-off: "WD-25 完成" (2026-12-11).

## What was done

- The [Wandice v1 wireframes](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o) canvas existed only on claude.ai; the repo held links to it and the text rules. At the owner's choice ("存源文件"), its source files are now kept in [`docs/design/canvas/`](../design/canvas/): 37 artboards (`*.dc.html`) and the board layout (`canvas.json`), 426 KB, copied unchanged from canvas version `1796901867-d987`. No PNG renders.
- Registered in [asset-management.md](../agents/asset-management.md): a registry row and a "Design canvas copy" section (what is and is not copied, how to refresh, how to restore).
- [document-governance.md](../agents/document-governance.md) gains a row for `docs/design/canvas/`, which keeps the canvas's own file names; [docs/design/README.md](../design/README.md) mentions the folder.
- A new `.gitattributes` marks `docs/design/canvas/` as not text, so git on Windows (`core.autocrlf=true`) does not turn its line endings into CRLF and the files stay byte-identical to the canvas.
- [DESIGN.md](../../DESIGN.md): the design-files line points to the copy, and "how exports are registered" is no longer open.

## Problems met

- Problem: the earlier answer suggested turning every board into a PNG, which mixed up keeping the source with keeping a preview.
  - Status: solved
  - How it was solved: the owner asked why; the canvas files turned out to be plain HTML and JSON that can be stored as they are, so only the source was kept.
  - Ask the instructor: no

## Evidence / checks

- sha256 of all 38 copied files matched the canvas's own listing.
- Privacy scan of the copied files: the only external links are Google Fonts stylesheets; no keys, tokens, emails or coordinates. Place names on the boards are made-up samples (WD-21).
- `python3 scripts/verify_ai_document_authority.py`: "ok: 108 reference(s) checked in 11 file(s)". Its first run failed on four folder names in backticks (`project/`, `canvas/`), which it reads as links; they were reworded.
- Not checked: restoring the canvas from these files (not tried), and opening a board from disk (it needs the canvas runtime, which is not copied).

## Still open

- The canvas comments are not in the copy; exporting them as a text record is not done.
- The copy goes stale whenever the canvas changes; it is refreshed by hand (asset-management.md, Design canvas copy).

## Next step

- None for this task; the copy is refreshed by hand when the canvas changes.
