# Engineering Git and Contributor Workflow Guide

This guide explains the Git operations used in this repository. Run commands from the repository root and inspect their output before proceeding.

## Recommended feature workflow

```bash
git status
git fetch origin --prune
git switch main
git pull --ff-only origin main
git switch -c feature/<task-id>-short-description
# edit files and run focused tests
git diff
git add <specific-paths>
git diff --cached
git commit -m "feat(scope): describe the change"
git push -u origin feature/<task-id>-short-description
```

Open a pull request to `main`. Before merge, verify the task claim, file scope, full diff, review feedback, exact PR-head CI, documentation and acceptance evidence. After merge, fetch main and confirm the merge commit and post-merge CI before releasing the claim.

### Mandatory post-merge branch cleanup

Once the merge commit is confirmed on `main` and required post-merge CI is green:

1. Confirm the PR is merged and the expected merge commit is reachable from `origin/main`.
2. Confirm the source branch is not `main` or another protected/default branch.
3. Check that no other open PR uses the source branch and no active task/session claim or documented handoff depends on it.
4. Delete the remote source branch using GitHub's **Delete branch** action or `git push origin --delete <branch-name>`.
5. Run `git fetch origin --prune` to remove stale remote-tracking references locally.
6. Record the branch deletion in the PR completion report or `docs/progress.md` when relevant.

Do not delete a branch if the merge or CI state is uncertain, if another PR/task depends on it, or if it contains unmerged work that must be retained. In those cases, keep it and record the reason. PR records and commit history remain; deleting a source branch does not delete the PR.

## Command glossary

| Command | Meaning | Safe-use note |
|---|---|---|
| `git status` | Shows modified, staged and untracked files and current branch. | Run before and after changes. |
| `git fetch origin --prune` | Downloads remote refs and removes stale remote-tracking refs. | Does not modify working files or merge changes. |
| `git switch main` | Switches to the local main branch. | Commit or safely stash work first. |
| `git pull --ff-only origin main` | Fetches and advances local main only when a fast-forward is possible. | Stops rather than creating an unexpected merge commit. |
| `git switch -c feature/name` | Creates and switches to a new branch. | Start from the verified current main. |
| `git diff` | Shows unstaged changes. | Review for unrelated edits and secrets. |
| `git add path` | Stages selected changes for the next commit. | Prefer explicit paths over `git add .`. |
| `git diff --cached` | Shows exactly what is staged. | Review before committing. |
| `git commit` | Creates a local snapshot in repository history. | Use a meaningful message and small logical scope. |
| `git push -u origin branch` | Publishes the branch and sets its upstream. | Does not merge it into main. |
| `git log --oneline --graph --decorate` | Displays compact commit history and branch structure. | Useful when diagnosing divergence. |
| `git merge branch` | Integrates another branch into the current branch. | In this project, use reviewed pull requests for integration. |
| `git rebase main` | Replays branch commits on top of updated main. | Rewrites commit IDs; do not rebase shared branches without coordination. |
| `git cherry-pick SHA` | Applies one selected commit onto the current branch. | Review dependencies and resulting diff. |
| `git revert SHA` | Creates a new commit that undoes an earlier commit. | Preferred for undoing shared/main history. |
| `git reset` | Moves HEAD and may change the index/working tree. | Potentially destructive; avoid on shared branches and never use casually on main. |
| `git restore path` | Discards selected working-tree changes. | Destructive to uncommitted edits; inspect first. |
| `git stash` | Temporarily shelves local changes. | Not a substitute for a task branch or durable backup. |

## Commit, merge and pull request terms

- **Working tree:** files currently checked out and edited.
- **Staging area / index:** the exact set of changes selected for the next commit.
- **Commit:** an immutable snapshot with a parent relationship and unique SHA.
- **Branch:** a movable name pointing to a commit; it allows isolated work.
- **Remote / origin:** the named remote repository, usually GitHub.
- **Fetch:** downloads remote history and refs without integrating them.
- **Pull:** fetch plus integration (merge or rebase, depending on configuration/options).
- **Fast-forward:** advances a branch pointer when its history is directly behind the target, without creating a merge commit.
- **Merge commit:** joins two histories and preserves the branch topology.
- **Squash merge:** combines the PR's changes into one new commit on the base branch. It keeps main's history concise but does not preserve the PR's individual commits as mainline commits.
- **Rebase:** replays commits onto a new base, creating new commit IDs.
- **Cherry-pick:** copies the change introduced by a commit onto another branch.
- **Revert:** safely records an inverse change without erasing published history.
- **Pull request (PR):** a review and CI gate for proposing branch changes into a target branch.
- **CI:** automated build, test, lint or security checks.
- **CD:** continuous delivery/deployment automation; a green CI build does not mean the app has been deployed.
- **Conflict:** Git cannot automatically reconcile overlapping edits; a person must resolve and test the result.

## Choosing a merge method

- Prefer **squash merge** for a focused feature or documentation PR whose intermediate commits are implementation steps or fixups.
- Prefer a **merge commit** when the individual branch history and merge topology are important to preserve.
- Use **rebase** to keep a private feature branch current when safe and useful; do not rewrite a branch other contributors depend on.
- Do not force-push shared branches. If a published change must be undone, prefer a reviewed revert.

## Recovery and safety

1. Stop and run `git status` before attempting recovery.
2. Preserve uncommitted work (commit it on the task branch or stash it deliberately).
3. Inspect `git log --oneline --graph --decorate -20` and `git diff`.
4. For already-published changes, use a revert PR rather than rewriting shared history.
5. Never paste secrets, credentials, real customer data or real financial data into commits, tests, logs or examples.
6. Do not run destructive commands such as `git reset --hard`, `git clean -fd` or force-push unless the exact impact is understood, explicitly authorized and the work is safely recoverable.

## Session and file ownership

Before editing, read `docs/RECOMMENDATION_ORDER.md` and claim the task with a unique session ID, branch and explicit file list. Refresh the register before starting and before committing. If another session owns a file, work on an independent scope or wait for a documented handoff. The shared register is cooperative coordination, not an automatic lock; concurrent updates must be reconciled against the latest committed version.
