param([string]$ResourceDirectory = "app/src/main/res/drawable-nodpi")
Add-Type -AssemblyName System.Drawing
$dir=(Resolve-Path -LiteralPath $ResourceDirectory).Path
$source=[Drawing.Bitmap]::FromFile((Join-Path $dir "whitecat_wave.png"))
$body=New-Object Drawing.Bitmap 240,260,([Drawing.Imaging.PixelFormat]::Format32bppArgb)
$paw=New-Object Drawing.Bitmap 240,260,([Drawing.Imaging.PixelFormat]::Format32bppArgb)
function New-Polygon([Drawing.Point[]]$points) {
    $path=New-Object Drawing.Drawing2D.GraphicsPath
    $path.AddPolygon($points)
    return $path
}
$arm=New-Polygon ([Drawing.Point[]]@(
    (New-Object Drawing.Point 45,125),(New-Object Drawing.Point 82,125),
    (New-Object Drawing.Point 84,146),(New-Object Drawing.Point 90,161),
    (New-Object Drawing.Point 98,175),(New-Object Drawing.Point 98,184),
    (New-Object Drawing.Point 82,188),(New-Object Drawing.Point 67,174),
    (New-Object Drawing.Point 52,153)
))
$cut=New-Polygon ([Drawing.Point[]]@(
    (New-Object Drawing.Point 45,125),(New-Object Drawing.Point 82,125),
    (New-Object Drawing.Point 84,146),(New-Object Drawing.Point 90,161),
    (New-Object Drawing.Point 94,172),(New-Object Drawing.Point 83,178),
    (New-Object Drawing.Point 70,166),(New-Object Drawing.Point 45,153)
))
$g=[Drawing.Graphics]::FromImage($body)
$g.DrawImageUnscaled($source,0,0)
$g.CompositingMode=[Drawing.Drawing2D.CompositingMode]::SourceCopy
$g.FillPath([Drawing.Brushes]::Transparent,$cut)
$g.Dispose()
$g=[Drawing.Graphics]::FromImage($paw)
$g.SetClip($arm)
$g.DrawImageUnscaled($source,0,0)
$g.Dispose()
$body.Save((Join-Path $dir "whitecat_wave_body.png"),[Drawing.Imaging.ImageFormat]::Png)
$paw.Save((Join-Path $dir "whitecat_wave_paw.png"),[Drawing.Imaging.ImageFormat]::Png)
$cut.Dispose();$arm.Dispose();$body.Dispose();$paw.Dispose();$source.Dispose()
