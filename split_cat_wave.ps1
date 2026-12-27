param([string]$ResourceDirectory = "app/src/main/res/drawable-nodpi")
Add-Type -AssemblyName System.Drawing
$dir = (Resolve-Path -LiteralPath $ResourceDirectory).Path
$source = [Drawing.Bitmap]::FromFile((Join-Path $dir "cat_wave.png"))
$base = New-Object Drawing.Bitmap 240,260,([Drawing.Imaging.PixelFormat]::Format32bppArgb)
$arm = New-Object Drawing.Bitmap 240,260,([Drawing.Imaging.PixelFormat]::Format32bppArgb)
$points = @(
    (New-Object Drawing.Point 50,115), (New-Object Drawing.Point 82,115),
    (New-Object Drawing.Point 85,137), (New-Object Drawing.Point 87,148),
    (New-Object Drawing.Point 78,154), (New-Object Drawing.Point 65,151),
    (New-Object Drawing.Point 55,140)
)
$polygon = New-Object Drawing.Drawing2D.GraphicsPath
$polygon.AddPolygon([Drawing.Point[]]$points)
$g = [Drawing.Graphics]::FromImage($base)
$g.DrawImageUnscaled($source,0,0)
$g.CompositingMode = [Drawing.Drawing2D.CompositingMode]::SourceCopy
$cut = New-Object Drawing.Drawing2D.GraphicsPath
$cut.AddPolygon([Drawing.Point[]]@(
    (New-Object Drawing.Point 50,115), (New-Object Drawing.Point 82,115),
    (New-Object Drawing.Point 85,137), (New-Object Drawing.Point 83,143),
    (New-Object Drawing.Point 74,148), (New-Object Drawing.Point 63,145),
    (New-Object Drawing.Point 50,140)
))
$g.FillPath([Drawing.Brushes]::Transparent,$cut)
$cut.Dispose()
$g.Dispose()
$g = [Drawing.Graphics]::FromImage($arm)
$g.SetClip($polygon)
$g.DrawImageUnscaled($source,0,0)
$g.Dispose()
$base.Save((Join-Path $dir "cat_wave_body.png"),[Drawing.Imaging.ImageFormat]::Png)
$arm.Save((Join-Path $dir "cat_wave_paw.png"),[Drawing.Imaging.ImageFormat]::Png)
$polygon.Dispose(); $base.Dispose(); $arm.Dispose(); $source.Dispose()
