# Protecting the main branch

This repository is a learning platform. These controls prevent accidental direct changes; they do not make the project production-ready.

## Recommended rules

Configure Settings > Branches > Add branch protection rule (or a repository ruleset) for main:

- Require a pull request before merging.
- Require the four CI checks: Unit-test gate (Java 17), Unit-test gate (Java 21), Full banking verification (Java 17), Full banking verification (Java 21).
- Require branches to be up to date before merging.
- Require conversation resolution and linear history.
- Block force pushes and branch deletion.
- Enforce rules for administrators.
- Avoid bypass actors unless a documented recovery need exists.

The script uses zero required approvals because an individual cannot approve their own pull request. If an independent maintainer is added, change the rule to require one approval.

## PowerShell automation

The script has three independent modes:

1. Default dry run: writes a CSV manifest for merged-PR branches whose merge commit is contained in main and whose exact PR head has successful CI.
2. -ConfigureMainProtection: requests GitHub branch protection using the authenticated gh CLI. Requires repository administration permission.
3. -Execute -ConfirmDelete: revalidates each branch SHA, deletes only manifest entries, and checks whether each branch remains.

Run from IntelliJ IDEA Terminal with PowerShell:

```powershell
gh auth status
.\scripts\cleanup-github-branches.ps1
.\scripts\cleanup-github-branches.ps1 -ConfigureMainProtection
```

Review artifacts/branch-cleanup/deletion-manifest.csv before deletion. Only after independent review:

```powershell
.\scripts\cleanup-github-branches.ps1 -Execute -ConfirmDelete
```

## Limitations and safeguards

- The script currently reads at most 100 branches, 100 closed PRs and 100 workflow runs. If the repository exceeds any of these result sets, the manifest is not a complete inventory; do not treat it as exhaustive.
- It only automates merged-PR branch candidates. Closed-unmerged and no-PR branches need manual content, dependency and task-claim review.
- Exact-head CI is a minimum gate, not a replacement for dependency review.
- GitHub may reject a required check context that it has not observed. Verify the exact contexts in repository Settings after applying protection.
- Never commit a PAT, GitHub token or credential file.
