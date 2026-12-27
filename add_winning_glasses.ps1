param([string]$ImagePath = "app/src/main/res/drawable-nodpi/sprite_win_4.png")
Add-Type -AssemblyName System.Drawing
$path = (Resolve-Path -LiteralPath $ImagePath).Path
$source = [Drawing.Bitmap]::FromFile($path)
$bitmap = New-Object Drawing.Bitmap $source.Width, $source.Height, ([Drawing.Imaging.PixelFormat]::Format32bppArgb)
$graphics = [Drawing.Graphics]::FromImage($bitmap)
$graphics.SmoothingMode = [Drawing.Drawing2D.SmoothingMode]::AntiAlias
$graphics.PixelOffsetMode = [Drawing.Drawing2D.PixelOffsetMode]::HighQuality
$graphics.DrawImageUnscaled($source, 0, 0)
$source.Dispose()
function New-LensOutline([single]$left, [single]$top, [single]$right, [single]$bottom) {
    $outline = New-Object Drawing.Drawing2D.GraphicsPath
    $outline.AddBezier($left+2, $top+3, $left+5, $top-1, $right-4, $top-1, $right-1, $top+3)
    $outline.AddBezier($right-1, $top+3, $right+2, $top+9, $right-1, $bottom-2, $right-6, $bottom)
    $outline.AddBezier($right-6, $bottom, $left+6, $bottom+2, $left-1, $bottom-3, $left, $top+8)
    $outline.AddBezier($left, $top+8, $left, $top+6, $left, $top+4, $left+2, $top+3)
    $outline.CloseFigure()
    return $outline
}
$leftLens = New-LensOutline 96 66 118 84
$rightLens = New-LensOutline 124 66 145 84
$bridge = New-Object Drawing.Drawing2D.GraphicsPath
$bridge.AddBezier(118, 73, 120, 70, 122, 70, 125, 73)
$bridge.StartFigure()
$bridge.AddLine(95, 72, 90, 74)
$bridge.StartFigure()
$bridge.AddLine(146, 72, 151, 74)
foreach ($style in @(@("60344F", 2.5), @("B65D85", 1.15))) {
    $ink = [Drawing.ColorTranslator]::FromHtml(("#" + $style[0]))
    $pen = New-Object Drawing.Pen $ink, ([single]$style[1])
    $pen.StartCap = [Drawing.Drawing2D.LineCap]::Round
    $pen.EndCap = [Drawing.Drawing2D.LineCap]::Round
    $pen.LineJoin = [Drawing.Drawing2D.LineJoin]::Round
    foreach ($outline in @($bridge, $leftLens, $rightLens)) { $graphics.DrawPath($pen, $outline) }
    $pen.Dispose()
}
$graphics.Dispose()
$bitmap.Save($path, [Drawing.Imaging.ImageFormat]::Png)
$bitmap.Dispose()
$bridge.Dispose(); $leftLens.Dispose(); $rightLens.Dispose()
