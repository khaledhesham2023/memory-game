Add-Type -AssemblyName PresentationCore
Add-Type -AssemblyName WindowsBase
$sourcePath = Join-Path $PSScriptRoot 'source.webp'
$destinationPath = Join-Path $PSScriptRoot 'source.png'
$bitmap = New-Object System.Windows.Media.Imaging.BitmapImage
$bitmap.BeginInit()
$bitmap.CacheOption = [System.Windows.Media.Imaging.BitmapCacheOption]::OnLoad
$bitmap.UriSource = New-Object System.Uri($sourcePath)
$bitmap.EndInit()
$encoder = New-Object System.Windows.Media.Imaging.PngBitmapEncoder
$encoder.Frames.Add([System.Windows.Media.Imaging.BitmapFrame]::Create($bitmap))
$stream = [System.IO.File]::Create($destinationPath)
try { $encoder.Save($stream) } finally { $stream.Dispose() }
