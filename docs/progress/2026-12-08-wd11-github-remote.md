# WD-11 · 发布到 GitHub 公开仓库

- 日期：2026-12-08
- 状态：完成

## 做了什么

- 所有者在本机终端用 `gh auth login` 登录了 GitHub 账号 Arshi117（验证码由所有者自己输入）。
- 所有者选了：公开仓库、仓库名 Wandice、推送 `main` 和全部分支。
- 推送前发现全部 59 个提交的作者邮箱是所有者的学校邮箱，公开后任何人都能看到。所有者同意改写历史：用 `git filter-branch` 把所有分支提交的作者和提交者改成 `Arshi117` 和 GitHub noreply 邮箱。提交内容没变，提交 ID 全部变了。
- 所有者同意把全局 git 设置（`~/.gitconfig`）也改成 noreply 邮箱，这台电脑上所有项目以后的提交都用它；名字同时改成 Arshi117，和改写后的历史一致。
- 用 `gh repo create` 建了公开仓库 [Arshi117/Wandice](https://github.com/Arshi117/Wandice)，`git push -u origin --all` 推送了 11 个分支，默认分支是 `main`。
- 更新了项目画像（有远端了）、当前状态和任务登记表。

## 遇到的问题

- 所有者以为 GitHub 设置里隐藏主邮箱就能藏住提交里的邮箱。其实提交里的邮箱是本机 git 设置写进去的，GitHub 改不了，只能改写历史。
- 所有者在 Claude Code 终端里以为不能输入：`gh auth login` 的问题是选择题，要用方向键和 Enter，不能打字。

## 证据 / 检查

- `gh auth status`：已登录 Arshi117。
- 改写后：每个分支的文件内容（tree）和提交数都和改写前一样；所有提交的作者和提交者都是 noreply 邮箱；提交说明里也没有学校邮箱。
- `gh repo view`：PUBLIC，默认分支 `main`；`git ls-remote --heads origin`：11 个分支。

## 还没解决的

- 改写前的历史只留在本地：`refs/backup/pre-email-rewrite/*` 和 filter-branch 自动留的 `refs/original/*`，里面还是旧邮箱。它们没有推送；确认不再需要后可以删掉，删除要所有者同意。
- 以后每个任务结束时要不要推送、推哪些分支，规则里还没写；目前推送仍要所有者每次同意。

## 下一步

照常做下一个任务。任务完成后，经所有者同意再推送。
