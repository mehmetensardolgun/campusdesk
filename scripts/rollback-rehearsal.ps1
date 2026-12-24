# Rollback rehearsal (CD-23): start version A, replace it with version B, go back to A, check that the data is kept.
# Run from the repository root:
#   powershell -ExecutionPolicy Bypass -File scripts\rollback-rehearsal.ps1
# Note: A and B are built from the same revision. This rehearses the procedure, not a change of the data format.

Set-Location (Join-Path $PSScriptRoot "..")
$old = "0.9.0"
$new = "0.9.1"
$report = New-Object System.Collections.Generic.List[string]

function Note([string]$text) {
    Write-Host $text
    $report.Add($text)
}

function Stop-IfFailed([string]$step) {
    if ($LASTEXITCODE -ne 0) {
        Note "FAILED: $step (exit code $LASTEXITCODE)"
        Save-Report
        exit 1
    }
}

function Save-Report {
    $folder = Join-Path (Get-Location).Path "docs\evidence\deployment"
    New-Item -ItemType Directory -Force $folder | Out-Null
    [IO.File]::WriteAllLines((Join-Path $folder "rollback.txt"), $report)
}

function Start-Version([string]$version) {
    $env:CAMPUSDESK_VERSION = $version
    docker compose up -d --no-build --wait
    Stop-IfFailed "start version $version"
    Note ("running: " + (docker compose ps --format "{{.Image}} {{.Status}}"))
    Note ("health:  " + (curl.exe -s http://localhost:8080/health))
    Stop-IfFailed "health check of version $version"
}

Note ("revision: " + (git rev-parse HEAD))
Note ("started:  " + (Get-Date -Format "yyyy-MM-dd HH:mm:ss"))

foreach ($version in $old, $new) {
    $env:CAMPUSDESK_VERSION = $version
    docker compose build
    Stop-IfFailed "build version $version"
}

Note "--- 1. previous version $old"
Start-Version $old
docker compose exec -T campusdesk sh -c "echo kept > /data/rollback-check.txt"
Stop-IfFailed "write a check file into the data volume"

Note "--- 2. update to $new"
Start-Version $new

Note "--- 3. rollback to $old"
Start-Version $old
Note ("data file after the rollback: " + (docker compose exec -T campusdesk cat /data/rollback-check.txt))
Stop-IfFailed "read the check file after the rollback"

docker compose exec -T campusdesk rm /data/rollback-check.txt
Note ("finished: " + (Get-Date -Format "yyyy-MM-dd HH:mm:ss"))
Note "RESULT: rollback rehearsal passed"
Save-Report
