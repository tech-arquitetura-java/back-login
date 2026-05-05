param(
    [switch]$Build
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $root ".env"
$exampleFile = Join-Path $root ".env.example"

if (-not (Test-Path $envFile)) {
    Copy-Item $exampleFile $envFile
    Write-Host "Arquivo .env criado a partir de .env.example."
    Write-Host "Edite .env, altere DB_PASSWORD e execute novamente."
    exit 1
}

$envContent = Get-Content $envFile -Raw
if ($envContent -match "DB_PASSWORD=change-me") {
    Write-Host "Altere DB_PASSWORD no arquivo .env antes de iniciar a stack."
    exit 1
}

$args = @("compose", "--env-file", ".env", "up", "-d")
if ($Build) {
    $args += "--build"
}

Push-Location $root
try {
    docker @args
} finally {
    Pop-Location
}
