$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$references = @(Get-ChildItem -LiteralPath (Join-Path $PSHOME 'ref') -Filter '*.dll' | ForEach-Object FullName)
$references += [System.Drawing.Bitmap].Assembly.Location
Add-Type -TypeDefinition @'
using System;
using System.IO;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Imaging;

public static class WaveGifWriter {
    public static void Save(List<Bitmap> frames, string path) {
        var palette = new List<Color>();
        for (int r=0;r<6;r++) for (int g=0;g<6;g++) for (int b=0;b<6;b++)
            palette.Add(Color.FromArgb(r*51,g*51,b*51));
        for (int i=0;i<40;i++) {
            int v=(int)Math.Round(i*255.0/39);
            palette.Add(Color.FromArgb(v,v,v));
        }
        var lookup = new Dictionary<int,byte>();
        using (var w = new BinaryWriter(File.Create(path))) {
            w.Write(System.Text.Encoding.ASCII.GetBytes("GIF89a"));
            w.Write((ushort)frames[0].Width); w.Write((ushort)frames[0].Height);
            w.Write((byte)0xF7); w.Write((byte)0); w.Write((byte)0);
            foreach (var c in palette) { w.Write(c.R); w.Write(c.G); w.Write(c.B); }
            w.Write(new byte[]{0x21,0xFF,0x0B});
            w.Write(System.Text.Encoding.ASCII.GetBytes("NETSCAPE2.0"));
            w.Write(new byte[]{3,1,0,0,0});
            foreach (var frame in frames) {
                w.Write(new byte[]{0x21,0xF9,4,0}); w.Write((ushort)5);
                w.Write(new byte[]{0,0,0x2C});
                w.Write((ushort)0); w.Write((ushort)0);
                w.Write((ushort)frame.Width); w.Write((ushort)frame.Height);
                w.Write((byte)0); w.Write((byte)8);
                // Short literal runs keep the LZW code width at nine bits.
                var bytes = new List<byte>(); int bits=0, count=0;
                Action<int> emit = code => {
                    bits |= code << count; count += 9;
                    while (count >= 8) { bytes.Add((byte)(bits & 255)); bits >>= 8; count -= 8; }
                };
                int run=0; emit(256);
                for (int y=0;y<frame.Height;y++) for (int x=0;x<frame.Width;x++) {
                    Color c=frame.GetPixel(x,y); int key=c.ToArgb(); byte index;
                    if (!lookup.TryGetValue(key,out index)) {
                        int best=int.MaxValue, which=0;
                        for (int j=0;j<palette.Count;j++) {
                            var p=palette[j]; int dr=c.R-p.R,dg=c.G-p.G,db=c.B-p.B;
                            int distance=dr*dr+dg*dg+db*db;
                            if (distance<best) {best=distance;which=j;}
                        }
                        index=(byte)which; lookup[key]=index;
                    }
                    emit(index);
                    if (++run==200) { emit(256); run=0; }
                }
                emit(257); if (count>0) bytes.Add((byte)(bits & 255));
                for (int i=0;i<bytes.Count;i+=255) {
                    int n=Math.Min(255,bytes.Count-i); w.Write((byte)n); w.Write(bytes.GetRange(i,n).ToArray());
                }
                w.Write((byte)0);
            }
            w.Write((byte)0x3B);
        }
    }
}
'@ -ReferencedAssemblies $references

$root = Split-Path -Parent $PSScriptRoot
$source = [System.Drawing.Bitmap]::new((Join-Path $root 'app/src/main/res/drawable-nodpi/blue_wave.png'))
$arm = [System.Drawing.Bitmap]::new(240,260)
$body = [System.Drawing.Bitmap]::new(240,260)
$edge = @(@(153,86),@(153,94),@(151.8,97),@(150.2,98),@(149.5,99),
          @(149.5,101),@(149.5,103),@(149.5,105),@(149.5,108),@(149.3,110),
          @(148.5,112),@(148.5,114),@(147.5,116),@(146.5,118),@(139,123))
function New-WavePath($end) {
    $p = [System.Drawing.Drawing2D.GraphicsPath]::new()
    $p.AddPolygon([System.Drawing.PointF[]]@(($edge+$end) | ForEach-Object {
        [System.Drawing.PointF]::new($_[0],$_[1])
    }))
    return $p
}
$bodyPath = New-WavePath (@(@(139,130),@(140,139),@(145,142),@(181,142),@(181,86)))
$armPath = New-WavePath (@(@(132,123),@(132,139),@(145,142),@(181,142),@(181,86)))
$g = [System.Drawing.Graphics]::FromImage($body)
$g.DrawImage($source,0,0)
$g.CompositingMode = [System.Drawing.Drawing2D.CompositingMode]::SourceCopy
$g.FillPath([System.Drawing.Brushes]::Transparent,$bodyPath); $g.Dispose()
$g = [System.Drawing.Graphics]::FromImage($arm)
$g.SetClip($armPath); $g.DrawImage($source,0,0); $g.Dispose()
$frames = [System.Collections.Generic.List[System.Drawing.Bitmap]]::new()
try {
    for ($i=0;$i -lt 25;$i++) {
        $t = $i * 1.25 / 25
        $frame = [System.Drawing.Bitmap]::new(240,260)
        $g = [System.Drawing.Graphics]::FromImage($frame)
        $g.Clear([System.Drawing.ColorTranslator]::FromHtml('#e8edf4'))
        $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
        $g.TranslateTransform(0,(-[single]([Math]::Sin($t*2*[Math]::PI/3.2)*0.7)))
        $state = $g.Save()
        $g.TranslateTransform(138,130)
        $g.RotateTransform(([single](-[Math]::Sin($t*2*[Math]::PI/1.25)*0.22*180/[Math]::PI)))
        $g.TranslateTransform(-138,-130)
        $g.DrawImage($arm,0,0); $g.Restore($state)
        $g.DrawImage($body,0,0); $g.Dispose()
        $frames.Add($frame)
    }
    [WaveGifWriter]::Save($frames,(Join-Path $PSScriptRoot 'waving.gif'))
} finally {
    foreach ($frame in $frames) { $frame.Dispose() }
    $source.Dispose(); $arm.Dispose(); $body.Dispose(); $armPath.Dispose(); $bodyPath.Dispose()
}
