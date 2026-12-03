#requires -Version 7.0

param(
    [ValidateSet('Runtime', 'Migration')]
    [string]$Role = 'Runtime'
)

$port = if ($env:FLOWENGINE_DB_PORT) { $env:FLOWENGINE_DB_PORT } else { '15432' }
if ($port -notmatch '^[0-9]{1,5}$' -or [int]$port -lt 1 -or [int]$port -gt 65535) {
    throw 'FLOWENGINE_DB_PORT must be a TCP port in the range 1–65535.'
}

if ($Role -eq 'Migration') {
    $dbUser = 'flowengine_migrator'
    $secretFile = 'postgres_migrator_password'
    $applicationName = 'flowengine-local-migration'
    $socketTimeout = 120
} else {
    $dbUser = 'flowengine_app'
    $secretFile = 'postgres_app_password'
    $applicationName = 'flowengine-local-runtime'
    $socketTimeout = 30
}

$secretPath = Join-Path $PSScriptRoot "secrets/$secretFile"
if (-not (Test-Path -LiteralPath $secretPath -PathType Leaf)) {
    throw 'Create the local PostgreSQL secrets with New-LocalSecrets.ps1 first.'
}
$password = (Get-Content -LiteralPath $secretPath -Raw -ErrorAction Stop).Trim()
if ([string]::IsNullOrWhiteSpace($password)) {
    throw "Local credential file is empty: $secretFile"
}

$env:FLOWENGINE_DB_URL = "jdbc:postgresql://127.0.0.1:${port}/flowengine?sslmode=disable&connectTimeout=5&socketTimeout=$socketTimeout&tcpKeepAlive=true&ApplicationName=$applicationName"
$env:FLOWENGINE_DB_USER = $dbUser
$env:FLOWENGINE_DB_PASSWORD = $password
Write-Host "Configured $Role JDBC environment for 127.0.0.1:${port}."
