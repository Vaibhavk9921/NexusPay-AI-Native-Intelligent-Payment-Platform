$root = Split-Path -Parent $PSScriptRoot
Start-Process powershell -ArgumentList '-NoExit','-Command',"cd '$root'; .\gradlew.bat :nexuspay-auth-service:bootRun"
Start-Process powershell -ArgumentList '-NoExit','-Command',"cd '$root'; .\gradlew.bat :nexuspay-gateway:bootRun"
