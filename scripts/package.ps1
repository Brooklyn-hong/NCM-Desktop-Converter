$ErrorActionPreference = 'Stop'
& "$PSScriptRoot\build.ps1"
$root = Split-Path $PSScriptRoot -Parent
$work = Join-Path $root ('.build\package-' + [guid]::NewGuid().ToString('N'))
$dist = Join-Path $root 'dist'
New-Item -ItemType Directory -Force $work, $dist | Out-Null
foreach ($target in @('windows-x64','windows-aarch64','mac-x64','mac-aarch64','linux-x64','linux-aarch64')) {
    $os, $arch = $target.Split('-')
    $uri = "https://api.adoptium.net/v3/assets/latest/21/hotspot?architecture=$arch&image_type=jre&os=$os&vendor=eclipse"
    $package = (Invoke-RestMethod $uri)[0].binary.package
    $download = Join-Path $work $package.name
    Invoke-WebRequest $package.link -OutFile $download
    if ((Get-FileHash $download -Algorithm SHA256).Hash -ne $package.checksum) { throw "Download checksum mismatch: $target" }
    $name = "NCM-$target"
    $dir = Join-Path $work $name
    New-Item -ItemType Directory -Force $dir | Out-Null
    Copy-Item "$root\.build\DesktopApp.jar","$root\.build\NCM2MP3-3.2.0.jar","$root\packaging\README.txt" -Destination $dir
    if ($os -eq 'windows') {
        $extract = Join-Path $work "extract-$target"
        Expand-Archive $download -DestinationPath $extract
        $runtime = Get-ChildItem $extract -Directory | Select-Object -First 1
        Copy-Item $runtime.FullName -Destination "$dir\runtime" -Recurse
        Copy-Item "$root\packaging\start.bat" $dir
        & tar -a -c -f "$dist\$name.zip" -C $work $name
    } else {
        Copy-Item $download "$dir\runtime.tar.gz"
        Copy-Item "$root\packaging\start.sh" $dir
        & tar -czf "$dist\$name.tar.gz" -C $work $name
    }
    if ($LASTEXITCODE -ne 0) { throw "Archive failed: $target" }
    Write-Output "Packaged $target"
}
