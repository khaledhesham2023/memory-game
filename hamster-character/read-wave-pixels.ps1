Add-Type -AssemblyName PresentationCore
Add-Type -AssemblyName WindowsBase
$image = New-Object System.Windows.Media.Imaging.BitmapImage
$image.BeginInit()
$image.UriSource = New-Object System.Uri((Join-Path $PSScriptRoot 'wave-clean.png'))
$image.EndInit()
$converted = New-Object System.Windows.Media.Imaging.FormatConvertedBitmap($image, [System.Windows.Media.PixelFormats]::Bgra32, $null, 0)
$pixels = New-Object byte[] ($converted.PixelWidth * $converted.PixelHeight * 4)
$converted.CopyPixels($pixels, $converted.PixelWidth * 4, 0)
[System.IO.File]::WriteAllBytes((Join-Path $PSScriptRoot 'wave.bgra'), $pixels)
