param(
    [string]$BaseApk,
    [string]$ApkToolJar
)
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$downloads = Join-Path $env:USERPROFILE 'Downloads'
if (-not $BaseApk) {
    $candidates = @(
        (Join-Path $PSScriptRoot 'UltimateDreamBattle-1.4.3-test.apk'),
        (Join-Path $PSScriptRoot 'UltimateDreamBattle-1.4.3-test(1).apk'),
        (Join-Path $downloads 'UltimateDreamBattle-1.4.3-test.apk'),
        (Join-Path $downloads 'UltimateDreamBattle-1.4.3-test(1).apk')
    )
    $BaseApk = $candidates | Where-Object { Test-Path -LiteralPath $_ -PathType Leaf } | Select-Object -First 1
}
if (-not $BaseApk) { throw 'Put the original UltimateDreamBattle-1.4.3-test.apk next to Build-Final.ps1.' }
if (-not $ApkToolJar) {
    $candidates = @(
        (Join-Path $PSScriptRoot 'apktool.jar'),
        (Join-Path $downloads 'apktool.jar')
    )
    $ApkToolJar = $candidates | Where-Object { Test-Path -LiteralPath $_ -PathType Leaf } | Select-Object -First 1
}
if (-not $ApkToolJar) { throw 'Put your existing apktool.jar next to Build-Final.ps1.' }
function To-LinuxPath([string]$p) {
    $full = [System.IO.Path]::GetFullPath($p)
    $result = & wsl.exe -e wslpath -a -u $full
    if ($LASTEXITCODE -ne 0) { throw "WSL could not resolve $full" }
    return ("$result").Trim()
}
if (-not (Get-Command wsl.exe -ErrorAction SilentlyContinue)) { throw 'Your installed Ubuntu/WSL toolchain is required.' }
$out = Join-Path $PSScriptRoot 'UFC Undisputed 3.apk'
if (Test-Path -LiteralPath $out) {
    $out = Join-Path $PSScriptRoot ("UFC Undisputed 3-" + (Get-Date -Format 'yyyyMMdd-HHmmss') + '.apk')
}
Write-Host "Building Dream Battle V5.1.4 with your existing Ubuntu Android SDK from PowerShell." -ForegroundColor Cyan
$scriptLinux = To-LinuxPath (Join-Path $PSScriptRoot 'build.py')
$apkLinux = To-LinuxPath $BaseApk
$jarLinux = To-LinuxPath $ApkToolJar
$outLinux = To-LinuxPath $out
& wsl.exe -e python3 $scriptLinux $apkLinux --apktool-jar $jarLinux --out $outLinux
if ($LASTEXITCODE -ne 0 -or -not (Test-Path -LiteralPath $out -PathType Leaf)) { throw 'Build failed. The original APK and game files are untouched.' }
Write-Host "SUCCESS: $out" -ForegroundColor Green
