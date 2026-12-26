param(
    [string]$OutputDir = "docs/evidence/nfr"
)

$ErrorActionPreference = "Continue"
$utf8NoBom = New-Object System.Text.UTF8Encoding $false
$root = (Get-Location).Path
$outPath = Join-Path $root $OutputDir
New-Item -ItemType Directory -Force -Path $outPath | Out-Null

Write-Host "Running NFR-01..04 verification suite..."
$nfrLog = & .\mvnw.cmd test "-Dtest=NfrVerificationIntegrationTest" 2>&1
$nfrLines = $nfrLog | ForEach-Object { $_.ToString() }
[System.IO.File]::WriteAllLines((Join-Path $outPath "nfr-01-to-04-run.txt"), $nfrLines, $utf8NoBom)
if ($LASTEXITCODE -ne 0) { throw "NfrVerificationIntegrationTest failed!" }

Write-Host "Running full build with JaCoCo >=80% check (mvnw clean verify)..."
$verifyLog = & .\mvnw.cmd clean verify 2>&1
$verifyLines = $verifyLog | ForEach-Object { $_.ToString() }
[System.IO.File]::WriteAllLines((Join-Path $outPath "jacoco-verify.txt"), $verifyLines, $utf8NoBom)
if ($LASTEXITCODE -ne 0) { throw "mvnw clean verify failed!" }

$csvPath = Join-Path $root "target\site\jacoco\jacoco.csv"
if (Test-Path $csvPath) {
    $rows = Import-Csv $csvPath
    $lineMissed = ($rows | Measure-Object -Property LINE_MISSED -Sum).Sum
    $lineCovered = ($rows | Measure-Object -Property LINE_COVERED -Sum).Sum
    $branchMissed = ($rows | Measure-Object -Property BRANCH_MISSED -Sum).Sum
    $branchCovered = ($rows | Measure-Object -Property BRANCH_COVERED -Sum).Sum
    $linePct = [math]::Round((100.0 * $lineCovered) / ($lineCovered + $lineMissed), 2)
    $branchPct = [math]::Round((100.0 * $branchCovered) / ($branchCovered + $branchMissed), 2)

    $nfrMetrics = $nfrLines | Where-Object { $_ -match "^\[NFR-0[1-4]\]" }
    $summary = @(
        "# NFR-01..04 & JaCoCo Verification Summary"
        "- Generated: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz')"
        "- Git Commit: $(git rev-parse --short HEAD)"
        "- JaCoCo Line Coverage: $linePct% ($lineCovered covered / $($lineCovered + $lineMissed) total) [Threshold >= 80%]"
        "- JaCoCo Branch Coverage: $branchPct% ($branchCovered covered / $($branchCovered + $branchMissed) total)"
        ""
        "## Measured NFR Metrics"
    ) + ($nfrMetrics | ForEach-Object { "- $_" })

    [System.IO.File]::WriteAllLines((Join-Path $outPath "nfr-summary.md"), $summary, $utf8NoBom)
    $summary | ForEach-Object { Write-Host $_ }
}