$root = Split-Path -Parent $PSScriptRoot
$composeDir = Join-Path $root 'docker'

docker compose --project-directory $composeDir up -d
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

docker compose --project-directory $composeDir ps
