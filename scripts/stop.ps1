$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $root ".env"

$args = @("compose")
if (Test-Path $envFile) {
    $args += @("--env-file", ".env")
}
$args += @("down")

Push-Location $root
try {
    docker @args
} finally {
    Pop-Location
}
