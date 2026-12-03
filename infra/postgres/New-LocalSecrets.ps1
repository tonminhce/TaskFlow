#requires -Version 7.0

$ErrorActionPreference = 'Stop'
$secretsDir = Join-Path $PSScriptRoot 'secrets'
[void] [System.IO.Directory]::CreateDirectory($secretsDir)

foreach ($role in 'admin', 'migrator', 'app') {
    $path = Join-Path $secretsDir "postgres_${role}_password"
    if (Test-Path -LiteralPath $path -PathType Leaf) {
        continue
    }

    $password = [Convert]::ToHexString([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
    $secretFileOptions = @{
        Path = $path
        ItemType = 'File'
        Value = $password
    }
    New-Item @secretFileOptions | Out-Null
}

Write-Host 'PostgreSQL credential files are available under infra/postgres/secrets.'
