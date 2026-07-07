$ErrorActionPreference = 'Stop'
$ProjectRoot = Split-Path -Parent $PSScriptRoot

Push-Location $ProjectRoot
try {
    docker compose down --volumes --remove-orphans
    docker compose up --build --detach
    docker compose ps
} finally {
    Pop-Location
}
