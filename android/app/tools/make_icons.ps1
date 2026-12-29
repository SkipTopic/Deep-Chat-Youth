# Generates the small PNG icons used by the DeepSeek Youth app.
# ASCII-only script (no BOM issues). Output: res/drawable-{mdpi,hdpi,xhdpi}/ic_*.png
Add-Type -AssemblyName System.Drawing

$root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$res = Join-Path $root "res"
$S = 4.0
$COLOR = [System.Drawing.Color]::FromArgb(255, 34, 38, 46)
$COLOR_SOFT = [System.Drawing.Color]::FromArgb(255, 90, 96, 112)

function New-Master {
    $bmp = New-Object System.Drawing.Bitmap 96, 96, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g.Clear([System.Drawing.Color]::Transparent)
    return @($bmp, $g)
}

function New-Pen([double]$width, $color) {
    $pen = New-Object System.Drawing.Pen $color, ([single]($width * $S))
    $pen.StartCap = [System.Drawing.Drawing2D.LineCap]::Round
    $pen.EndCap = [System.Drawing.Drawing2D.LineCap]::Round
    $pen.LineJoin = [System.Drawing.Drawing2D.LineJoin]::Round
    return $pen
}

function Draw-Segment($g, [double]$width, $color, [double]$x1, [double]$y1, [double]$x2, [double]$y2) {
    $pen = New-Pen $width $color
    $g.DrawLine($pen, [single]($x1 * $S), [single]($y1 * $S), [single]($x2 * $S), [single]($y2 * $S))
    $pen.Dispose()
}

function Draw-Circle($g, [double]$cx, [double]$cy, [double]$r, [double]$width, $color) {
    $pen = New-Pen $width $color
    $g.DrawEllipse($pen, [single](($cx - $r) * $S), [single](($cy - $r) * $S), [single](2 * $r * $S), [single](2 * $r * $S))
    $pen.Dispose()
}

function Save-Sizes($bmp, [string]$name) {
    foreach ($pair in @(@("drawable-mdpi", 24), @("drawable-hdpi", 36), @("drawable-xhdpi", 48))) {
        $dir = Join-Path $res $pair[0]
        if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Path $dir -Force | Out-Null }
        $size = [int]$pair[1]
        $out = New-Object System.Drawing.Bitmap $size, $size, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
        $g = [System.Drawing.Graphics]::FromImage($out)
        $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
        $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
        $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
        $g.DrawImage($bmp, 0, 0, $size, $size)
        $g.Dispose()
        $out.Save((Join-Path $dir ($name + ".png")), [System.Drawing.Imaging.ImageFormat]::Png)
        $out.Dispose()
    }
}

# 1. new chat: circle outline + plus
$c = New-Master; $bmp = $c[0]; $g = $c[1]
Draw-Circle $g 12 12 9 1.8 $COLOR
Draw-Segment $g 1.8 $COLOR 12 7.5 12 16.5
Draw-Segment $g 1.8 $COLOR 7.5 12 16.5 12
$g.Dispose(); Save-Sizes $bmp "ic_new_chat"; $bmp.Dispose()

# 2. menu: three horizontal lines
$c = New-Master; $bmp = $c[0]; $g = $c[1]
Draw-Segment $g 1.9 $COLOR 5 7 19 7
Draw-Segment $g 1.9 $COLOR 5 12 19 12
Draw-Segment $g 1.9 $COLOR 5 17 19 17
$g.Dispose(); Save-Sizes $bmp "ic_menu"; $bmp.Dispose()

# 3. back: chevron pointing left
$c = New-Master; $bmp = $c[0]; $g = $c[1]
Draw-Segment $g 2.0 $COLOR 14.5 6 7.5 12
Draw-Segment $g 2.0 $COLOR 7.5 12 14.5 18
$g.Dispose(); Save-Sizes $bmp "ic_back"; $bmp.Dispose()

# 4. settings: gear (ring + 8 teeth)
$c = New-Master; $bmp = $c[0]; $g = $c[1]
Draw-Circle $g 12 12 4.4 1.7 $COLOR
Draw-Circle $g 12 12 1.6 1.5 $COLOR
for ($i = 0; $i -lt 8; $i++) {
    $a = $i * [Math]::PI / 4.0
    $x1 = 12 + 4.4 * [Math]::Cos($a); $y1 = 12 + 4.4 * [Math]::Sin($a)
    $x2 = 12 + 6.9 * [Math]::Cos($a); $y2 = 12 + 6.9 * [Math]::Sin($a)
    Draw-Segment $g 1.9 $COLOR $x1 $y1 $x2 $y2
}
$g.Dispose(); Save-Sizes $bmp "ic_settings"; $bmp.Dispose()

# 5. attach: plus (softer color)
$c = New-Master; $bmp = $c[0]; $g = $c[1]
Draw-Segment $g 2.0 $COLOR_SOFT 12 5 12 19
Draw-Segment $g 2.0 $COLOR_SOFT 5 12 19 12
$g.Dispose(); Save-Sizes $bmp "ic_add"; $bmp.Dispose()

# 6. mic: capsule outline + arc stand
$c = New-Master; $bmp = $c[0]; $g = $c[1]
$path = New-Object System.Drawing.Drawing2D.GraphicsPath
$x = 9.2 * $S; $y = 3.6 * $S; $w = 5.6 * $S; $h = 9.8 * $S; $rad = 2.8 * $S
$path.AddArc([single]$x, [single]$y, [single]($rad * 2), [single]($rad * 2), 180, 90)
$path.AddArc([single]($x + $w - $rad * 2), [single]$y, [single]($rad * 2), [single]($rad * 2), 270, 90)
$path.AddArc([single]($x + $w - $rad * 2), [single]($y + $h - $rad * 2), [single]($rad * 2), [single]($rad * 2), 0, 90)
$path.AddArc([single]$x, [single]($y + $h - $rad * 2), [single]($rad * 2), [single]($rad * 2), 90, 90)
$path.CloseFigure()
$pen = New-Pen 1.8 $COLOR
$g.DrawPath($pen, $path)
$pen.Dispose(); $path.Dispose()
$pen = New-Pen 1.8 $COLOR
$g.DrawArc($pen, [single](7.2 * $S), [single](7.0 * $S), [single](9.6 * $S), [single](10.6 * $S), 10, 160)
$pen.Dispose()
Draw-Segment $g 1.8 $COLOR 12 17.6 12 20.0
Draw-Segment $g 1.8 $COLOR 8.8 20.0 15.2 20.0
$g.Dispose(); Save-Sizes $bmp "ic_mic"; $bmp.Dispose()

Write-Host "icons generated"
