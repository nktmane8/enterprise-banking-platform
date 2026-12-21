[CmdletBinding()]
param(
    [string]$Owner = "nktmane8",
    [string]$Repository = "enterprise-banking-platform",
    [string]$OutputDirectory = ".\artifacts\branch-cleanup",
    [switch]$Execute,
    [switch]$ConfirmDelete,
    [switch]$ConfigureMainProtection
)
Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"
$Repo = "$Owner/$Repository"

function Assert-Command([string]$Name) {
    if (-not (Get-Command $Name -ErrorAction SilentlyContinue)) { throw "Required command '$Name' was not found." }
}
function Invoke-GhJsonLines([string]$ApiPath, [string]$JqExpression) {
    $lines = & gh api --paginate --jq $JqExpression $ApiPath
    if ($LASTEXITCODE -ne 0) { throw "GitHub API request failed: $ApiPath" }
    $items = @()
    foreach ($line in $lines) {
        if (-not [string]::IsNullOrWhiteSpace($line)) { $items += ($line | ConvertFrom-Json) }
    }
    return ,$items
}
Assert-Command "gh"
gh auth status | Out-Null
if ($LASTEXITCODE -ne 0) { throw "GitHub CLI is not authenticated." }
$repoInfo = gh api "repos/$Repo" | ConvertFrom-Json
if ($LASTEXITCODE -ne 0) { throw "Cannot read repository metadata." }
if ($repoInfo.default_branch -ne "main") { throw "Expected default branch main." }

$branches = Invoke-GhJsonLines "repos/$Repo/branches?per_page=100" '.[] | @json'
$closedPrs = Invoke-GhJsonLines "repos/$Repo/pulls?state=closed&per_page=100" '.[] | @json'
$runs = Invoke-GhJsonLines "repos/$Repo/actions/runs?per_page=100" '.workflow_runs[] | @json'
$protectedBranches = @("main","governance/recommendation-order-and-task-claims-rebased-2026-12-21","governance/post-merge-branch-cleanup")
$manifest = @()

foreach ($pr in $closedPrs) {
    if (-not $pr.merged_at -or -not $pr.merge_commit_sha -or -not $pr.head.ref) { continue }
    $branchName = [string]$pr.head.ref
    if ($protectedBranches -contains $branchName) { continue }
    $branch = $branches | Where-Object { $_.name -eq $branchName } | Select-Object -First 1
    if (-not $branch -or $branch.commit.sha -ne $pr.head.sha) { continue }
    $successfulHeadCi = $runs | Where-Object {
        $_.head_sha -eq $pr.head.sha -and $_.conclusion -eq "success" -and $_.status -eq "completed"
    } | Select-Object -First 1
    if (-not $successfulHeadCi) { continue }
    $comparison = gh api "repos/$Repo/compare/$($pr.merge_commit_sha)...main" | ConvertFrom-Json
    if ($LASTEXITCODE -ne 0 -or $comparison.status -notin @("ahead","identical")) { continue }
    $manifest += [pscustomobject]@{
        Branch=$branchName; CurrentSha=$branch.commit.sha; PullRequest=$pr.number
        MergeCommit=$pr.merge_commit_sha; SuccessfulCiRun=$successfulHeadCi.id
        Reason="Merged PR; merge commit contained in main; exact PR head CI successful"
    }
}
New-Item -ItemType Directory -Force -Path $OutputDirectory | Out-Null
$manifestPath = Join-Path $OutputDirectory "deletion-manifest.csv"
$manifest | Sort-Object Branch | Export-Csv -NoTypeInformation -Encoding utf8 -Path $manifestPath
Write-Host "Repository: $Repo"
Write-Host "Branches inspected: $($branches.Count); closed PRs: $($closedPrs.Count); workflow runs: $($runs.Count)"
Write-Host "Deletion candidates: $($manifest.Count)"
Write-Host "Manifest: $manifestPath"
$manifest | Format-Table -AutoSize

if ($ConfigureMainProtection) {
    $protection = @{
        required_status_checks=@{
            strict=$true
            contexts=@("Unit-test gate (Java 17)","Unit-test gate (Java 21)","Full banking verification (Java 17)","Full banking verification (Java 21)")
        }
        enforce_admins=$true
        required_pull_request_reviews=@{
            required_approving_review_count=0
            dismiss_stale_reviews=$true
            require_code_owner_reviews=$false
        }
        restrictions=$null
        required_conversation_resolution=$true
        required_linear_history=$true
        allow_force_pushes=$false
        allow_deletions=$false
        block_creations=$false
    } | ConvertTo-Json -Depth 10 -Compress
    $protection | gh api --method PUT "repos/$Repo/branches/main/protection" -H "Accept: application/vnd.github+json" -H "X-GitHub-Api-Version: 2022-11-28" --input -
    if ($LASTEXITCODE -ne 0) { throw "Failed to configure main branch protection." }
    Write-Host "Main branch protection API request succeeded. Verify in GitHub Settings."
}
if (-not $Execute) { Write-Host "DRY RUN: no branches were deleted."; return }
if (-not $ConfirmDelete) { throw "Deletion requires both -Execute and -ConfirmDelete." }

foreach ($item in $manifest) {
    $encodedBranch = [uri]::EscapeDataString($item.Branch)
    $current = gh api "repos/$Repo/branches/$encodedBranch" | ConvertFrom-Json
    if ($LASTEXITCODE -ne 0) { Write-Warning "Could not re-read $($item.Branch); skipping."; continue }
    if ($current.commit.sha -ne $item.CurrentSha) { Write-Warning "Branch changed; skipping $($item.Branch)."; continue }
    gh api --method DELETE "repos/$Repo/git/refs/heads/$encodedBranch"
    if ($LASTEXITCODE -ne 0) { Write-Warning "Deletion failed: $($item.Branch)"; continue }
    gh api "repos/$Repo/branches/$encodedBranch" 2>$null | Out-Null
    if ($LASTEXITCODE -eq 0) { Write-Warning "Branch still exists: $($item.Branch)" }
    else { Write-Host "Verified deleted: $($item.Branch)" }
}
