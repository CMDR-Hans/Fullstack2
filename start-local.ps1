$ErrorActionPreference = 'Stop'

$portsInUse = @()
foreach ($port in @(8080, 5173)) {
    $listener = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue |
        Select-Object -First 1
    if ($listener) {
        $portsInUse += "$port (PID $($listener.OwningProcess))"
    }
}
if ($portsInUse.Count -gt 0) {
    throw "Cierra los procesos que ocupan estos puertos antes de iniciar: $($portsInUse -join ', ')."
}

$backendDirectory = Join-Path $PSScriptRoot 'SonidoVivoReactBack'
$frontendDirectory = Join-Path $PSScriptRoot 'SonidoVivoReactFront'
$backendScript = Join-Path $backendDirectory 'run-local.ps1'
$frontendScript = Join-Path $frontendDirectory 'run-local.ps1'

if (-not (Test-Path -LiteralPath $backendScript)) {
    throw "No se encontró el script del backend: $backendScript"
}
if (-not (Test-Path -LiteralPath $frontendScript)) {
    throw "No se encontró el script del frontend: $frontendScript"
}

$backendArguments = '-NoExit -NoProfile -ExecutionPolicy Bypass -File "' + $backendScript + '"'
$frontendArguments = '-NoExit -NoProfile -ExecutionPolicy Bypass -File "' + $frontendScript + '"'
$backendProcess = Start-Process -FilePath 'powershell.exe' -ArgumentList $backendArguments -WorkingDirectory $backendDirectory -PassThru
$frontendProcess = Start-Process -FilePath 'powershell.exe' -ArgumentList $frontendArguments -WorkingDirectory $frontendDirectory -PassThru

Write-Host 'Backend y frontend iniciados en terminales separadas.'
Write-Host "Terminal backend PID: $($backendProcess.Id)"
Write-Host "Terminal frontend PID: $($frontendProcess.Id)"
Write-Host 'Backend: http://localhost:8080/api/v1'
Write-Host 'Frontend: http://localhost:5173'
