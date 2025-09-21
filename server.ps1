# Script to manage the Spring Boot server
param(
    [string]$Action = "start"
)

$port = 8080
$projectDir = "c:\Users\slaye\IdeaProjects\todo-backend"

function Stop-PortProcess {
    param([int]$Port)
    $processes = Get-NetTCPConnection -LocalPort $Port -ErrorAction SilentlyContinue | Where-Object { $_.State -eq "Listen" }
    foreach ($process in $processes) {
        try {
            Stop-Process -Id $process.OwningProcess -Force -ErrorAction SilentlyContinue
            Write-Host "Killed process $($process.OwningProcess) using port $Port"
        }
        catch {
            Write-Host "Could not kill process $($process.OwningProcess)"
        }
    }
}

function Start-Server {
    Stop-PortProcess -Port $port
    Write-Host "Starting Spring Boot server..."
    Set-Location $projectDir
    Start-Process -FilePath "cmd.exe" -ArgumentList "/c .\gradlew.bat bootRun" -NoNewWindow
    Start-Sleep -Seconds 10
    Write-Host "Server should be starting..."
}

function Stop-Server {
    Stop-PortProcess -Port $port
    Write-Host "Server stopped"
}

switch ($Action) {
    "start" { Start-Server }
    "stop" { Stop-Server }
    "restart" {
        Stop-Server
        Start-Sleep -Seconds 2
        Start-Server
    }
    default { Write-Host "Usage: .\server.ps1 [start|stop|restart]" }
}