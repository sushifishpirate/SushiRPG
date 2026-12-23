# Sushi RPG - Narration Audio Generator Wrapper (PowerShell)
# Runs the neural narration generator script with Python 3.12.

param(
    [string]$Voice = "en-US-AvaNeural",
    [string]$Rate = "-6%"
)

$python = "$env:LOCALAPPDATA\Programs\Python\Python312\python.exe"
if (-not (Test-Path $python)) {
    $python = (Get-Command "python" -ErrorAction SilentlyContinue).Source
}

if (-not $python) {
    throw "Python was not found. Please install Python 3.12 or ensure it is on PATH."
}

& $python "tools/generate_narration.py" --voice $Voice --rate $Rate
