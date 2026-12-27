$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$build = Join-Path $root '.build'
New-Item -ItemType Directory -Force "$build\classes" | Out-Null
& javac --release 8 -encoding UTF-8 -proc:none -cp "$root\lib\NCM2MP3-3.2.0.jar" -d "$build\classes" "$root\src\DesktopApp.java"
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
& jar cf "$build\DesktopApp.jar" -C "$build\classes" .
if ($LASTEXITCODE -ne 0) { throw 'jar failed' }
Copy-Item "$root\lib\NCM2MP3-3.2.0.jar" "$build\NCM2MP3-3.2.0.jar" -Force
Write-Output "Built: $build"
