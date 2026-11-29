$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
& .\mvnw.cmd spring-boot:run
exit $LASTEXITCODE
