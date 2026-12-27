param([string]$ResourceDirectory = "app/src/main/res/drawable-nodpi")
Add-Type -AssemblyName System.Drawing
$dir=(Resolve-Path -LiteralPath $ResourceDirectory).Path
$source=[Drawing.Bitmap]::FromFile((Join-Path $dir "tabby_wave.png"))
$body=New-Object Drawing.Bitmap 240,260,([Drawing.Imaging.PixelFormat]::Format32bppArgb)
$paw=New-Object Drawing.Bitmap 240,260,([Drawing.Imaging.PixelFormat]::Format32bppArgb)
function New-Polygon([Drawing.Point[]]$points) {
    $path=New-Object Drawing.Drawing2D.GraphicsPath
    $path.AddPolygon($points)
    return $path
}
$arm=New-Polygon ([Drawing.Point[]]@(
    (New-Object Drawing.Point 140,120),(New-Object Drawing.Point 175,120),
    (New-Object Drawing.Point 175,151),(New-Object Drawing.Point 157,164),
    (New-Object Drawing.Point 141,162),(New-Object Drawing.Point 139,147)
))
$cut=New-Polygon ([Drawing.Point[]]@(
    (New-Object Drawing.Point 140,120),(New-Object Drawing.Point 175,120),
    (New-Object Drawing.Point 175,147),(New-Object Drawing.Point 157,151),
    (New-Object Drawing.Point 148,155),(New-Object Drawing.Point 140,148)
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
$body.Save((Join-Path $dir "tabby_wave_body.png"),[Drawing.Imaging.ImageFormat]::Png)
$paw.Save((Join-Path $dir "tabby_wave_paw.png"),[Drawing.Imaging.ImageFormat]::Png)
$cut.Dispose();$arm.Dispose();$body.Dispose();$paw.Dispose();$source.Dispose()
