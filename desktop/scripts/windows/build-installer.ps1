param(
    [string]$Version = "1.9.1",
    [string]$Executable = "target/release/newtty.exe",
    [string]$Output = "dist",
    [ValidateSet("x86", "x64compatible", "arm64")]
    [string]$Architecture = "x64compatible",
    [string]$SetupName = ""
)

$ErrorActionPreference = "Stop"
if ([string]::IsNullOrWhiteSpace($SetupName)) {
    $SetupName = switch ($Architecture) {
        "x86" { "Newtty Tunes-Setup-x86" }
        "arm64" { "Newtty Tunes-Setup-arm64" }
        default { "Newtty Tunes-Setup" }
    }
}
$root = Resolve-Path (Join-Path $PSScriptRoot "../..")
$source = Resolve-Path (Join-Path $root $Executable)
$outputPath = Join-Path $root $Output
New-Item -ItemType Directory -Force $outputPath | Out-Null

$iscc = @(
    (Join-Path ${env:ProgramFiles(x86)} "Inno Setup 6/ISCC.exe")
    (Join-Path $env:LOCALAPPDATA "Programs/Inno Setup 6/ISCC.exe")
) | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $iscc) {
    throw "Inno Setup 6 is not installed"
}

$env:NEWTTY_VERSION = $Version.TrimStart("v")
$env:NEWTTY_EXE = $source.Path
$env:NEWTTY_DIST = (Resolve-Path $outputPath).Path
$env:NEWTTY_ARCH = $Architecture
$env:NEWTTY_SETUP = $SetupName

& $iscc (Join-Path $PSScriptRoot "newtty.iss")
if ($LASTEXITCODE -ne 0) {
    throw "Inno Setup failed with exit code $LASTEXITCODE"
}
