# Loads .env from project root and starts ai-reply-service
$projectRoot = Split-Path -Parent $PSScriptRoot

$envFile = Join-Path $projectRoot ".env"
if (Test-Path $envFile) {
    Get-Content $envFile | ForEach-Object {
        if ($_ -match '^\s*([^#=]+)=(.*)$') {
            $name = $matches[1].Trim()
            $value = $matches[2].Trim()
            Set-Item -Path "env:$name" -Value $value
        }
    }
    Write-Host "Loaded env from .env (AI_PROVIDER=$env:AI_PROVIDER)"
} else {
    Write-Host "No .env file found. Set GEMINI_API_KEY manually."
}

$env:JAVA_HOME = "C:\Program Files\Java\jdk-17.0.3"
Set-Location $projectRoot
mvn spring-boot:run -pl ai-reply-service
