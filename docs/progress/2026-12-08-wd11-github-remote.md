# WD-11 · Publish to a public GitHub repo

- Date: 2026-12-08
- Status: done

## What was done

- The owner logged in to the GitHub account Arshi117 with `gh auth login` in a local terminal (the owner entered the verification code themselves).
- The owner chose: public repo, repo name Wandice, push `main` and all branches.
- Before pushing, found that all 59 commits had the owner's school email as author, which anyone could see once public. The owner agreed to rewrite history: `git filter-branch` changed the author and committer of every commit on every branch to `Arshi117` with the GitHub noreply email. Commit content is unchanged; every commit ID changed.
- The owner agreed to change the global git config (`~/.gitconfig`) to the noreply email too, so all future commits from any project on this computer use it; the name was changed to Arshi117 as well, matching the rewritten history.
- Created the public repo [Arshi117/Wandice](https://github.com/Arshi117/Wandice) with `gh repo create` and pushed 11 branches with `git push -u origin --all`; the default branch is `main`.
- Updated the project profile (now has a remote), current status and the task register.

## Problems met

- The owner thought hiding the primary email in GitHub settings would hide the email in commits. In fact the commit email is written by the local git config; GitHub can't change it, and only rewriting history can.
- The owner thought they couldn't type in the Claude Code terminal: `gh auth login` asks multiple-choice questions, answered with the arrow keys and Enter, not by typing.

## Evidence / checks

- `gh auth status`: logged in as Arshi117.
- After the rewrite: every branch's file content (tree) and commit count match the pre-rewrite state; every commit's author and committer use the noreply email; no commit message contains the school email.
- `gh repo view`: PUBLIC, default branch `main`; `git ls-remote --heads origin`: 11 branches.

## Still open

- The pre-rewrite history exists only locally: `refs/backup/pre-email-rewrite/*` and filter-branch's automatic `refs/original/*`, which still hold the old email. They weren't pushed; they can be deleted once no longer needed, which needs the owner's approval.
- The rules don't yet say whether to push at the end of every task or which branches; for now every push still needs the owner's approval.

## Next step

Carry on with the next task as usual. When a task is done, push only with the owner's approval.
