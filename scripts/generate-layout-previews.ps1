param([string]$Captures = 'build/local-captures/PHYSICAL_POLISH')
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$root = Split-Path $PSScriptRoot -Parent
$target = Join-Path $root 'app/src/main/assets/private-layout-previews'
New-Item -ItemType Directory -Path $target -Force | Out-Null
foreach ($letter in [char[]]'ABCDEFGHIJKLMN') {
    $source = Join-Path $root (Join-Path $Captures "${letter}_HOME_FIXTURE_API27.png")
    if (-not (Test-Path -LiteralPath $source)) { throw "Missing local capture: $source" }
    $image = [System.Drawing.Image]::FromFile($source)
    $thumb = New-Object System.Drawing.Bitmap 320, 188
    $graphics = [System.Drawing.Graphics]::FromImage($thumb)
    try {
        $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
        $graphics.DrawImage($image, 0, 0, 320, 188)
        $thumb.Save((Join-Path $target "${letter}.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    } finally { $graphics.Dispose(); $thumb.Dispose(); $image.Dispose() }
}
