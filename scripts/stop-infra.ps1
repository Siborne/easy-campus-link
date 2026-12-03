$root = Split-Path -Parent $PSScriptRoot
$composeDir = Join-Path $root 'docker'

docker compose --project-directory $composeDir stop
