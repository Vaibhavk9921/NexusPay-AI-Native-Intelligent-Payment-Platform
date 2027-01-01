$root = Split-Path -Parent $PSScriptRoot
$services = @(
    @{ Name = 'auth';    Port = 9000; Task = ':nexuspay-auth-service:bootRun' },
    @{ Name = 'gateway'; Port = 8080; Task = ':nexuspay-gateway:bootRun' },
    @{ Name = 'account'; Port = 8081; Task = ':nexuspay-account-service:bootRun' }
)
foreach ($s in $services) {
    $listening = Get-NetTCPConnection -LocalPort $s.Port -State Listen -ErrorAction SilentlyContinue
    if ($listening) { Write-Host "$($s.Name) already running on port $($s.Port) - skipped"; continue }
    Write-Host "Starting $($s.Name) on port $($s.Port)..."
    Start-Process powershell -ArgumentList '-NoExit','-Command',"cd '$root'; .\gradlew.bat $($s.Task)"
}