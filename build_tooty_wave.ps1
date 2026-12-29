$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$root = $PSScriptRoot
$source = Join-Path $root 'app/src/main/res/drawable-nodpi/sprite_win_0.png'
$destination = Join-Path $root 'app/src/main/res/raw/tooty_wave.json'
$sprite = [System.Drawing.Bitmap]::FromFile($source)
Add-Type -ReferencedAssemblies @([System.Drawing.Bitmap].Assembly.Location, [System.Drawing.Color].Assembly.Location) -TypeDefinition @'
using System.Drawing;
public static class SpriteCleanup {
    public static void RemoveExteriorWhite(Bitmap image) {
        int w=image.Width, h=image.Height;
        var pixels=new Color[w*h]; var seen=new bool[w*h];
        var queue=new int[w*h]; int head=0, tail=0;
        for(int y=0;y<h;y++) for(int x=0;x<w;x++) {
            int i=y*w+x; pixels[i]=image.GetPixel(x,y);
            if(pixels[i].A==0) { seen[i]=true; queue[tail++]=i; }
        }
        while(head<tail) {
            int i=queue[head++], x=i%w, y=i/w;
            foreach(int j in new int[]{x>0?i-1:-1,x+1<w?i+1:-1,y>0?i-w:-1,y+1<h?i+w:-1}) {
                if(j<0 || seen[j]) continue;
                Color c=pixels[j];
                int min=System.Math.Min(c.R,System.Math.Min(c.G,c.B));
                int max=System.Math.Max(c.R,System.Math.Max(c.G,c.B));
                if(c.A==0 || (min>=230 && max-min<=15)) {
                    seen[j]=true; queue[tail++]=j;
                    if(c.A!=0) image.SetPixel(j%w,j/w,Color.Transparent);
                }
            }
        }
    }
}
'@
[SpriteCleanup]::RemoveExteriorWhite($sprite)
$width = 140
$height = 225

function New-LayerBitmap {
    [System.Drawing.Bitmap]::new($width, $height, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
}

# Separate the raised arm at the shoulder. The small overlap keeps the joint covered.
$armPoints = [System.Drawing.Point[]]@(
    [System.Drawing.Point]::new(50,70), [System.Drawing.Point]::new(89,70),
    [System.Drawing.Point]::new(88,92), [System.Drawing.Point]::new(85,100),
    [System.Drawing.Point]::new(95,116), [System.Drawing.Point]::new(101,116),
    [System.Drawing.Point]::new(103,132), [System.Drawing.Point]::new(88,135),
    [System.Drawing.Point]::new(70,117), [System.Drawing.Point]::new(50,105)
)
$cutPoints = [System.Drawing.Point[]]@(
    [System.Drawing.Point]::new(50,70), [System.Drawing.Point]::new(89,70),
    [System.Drawing.Point]::new(88,92), [System.Drawing.Point]::new(85,100),
    [System.Drawing.Point]::new(95,116), [System.Drawing.Point]::new(98,116),
    [System.Drawing.Point]::new(99,131), [System.Drawing.Point]::new(88,135),
    [System.Drawing.Point]::new(70,117), [System.Drawing.Point]::new(50,105)
)
$body = New-LayerBitmap
$g = [System.Drawing.Graphics]::FromImage($body)
$g.TranslateTransform(-45,-25)
$g.DrawImageUnscaled($sprite,0,0)
$g.CompositingMode = [System.Drawing.Drawing2D.CompositingMode]::SourceCopy
$brush = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::Transparent)
$g.FillPolygon($brush,$cutPoints)
$brush.Dispose(); $g.Dispose()

$arm = New-LayerBitmap
$g = [System.Drawing.Graphics]::FromImage($arm)
$g.TranslateTransform(-45,-25)
$path = [System.Drawing.Drawing2D.GraphicsPath]::new()
$path.AddPolygon($armPoints)
$g.SetClip($path)
$g.DrawImageUnscaled($sprite,0,0)
$path.Dispose(); $g.Dispose(); $sprite.Dispose()

function ConvertTo-EmbeddedPng([System.Drawing.Bitmap]$bitmap) {
    $stream = [System.IO.MemoryStream]::new()
    $bitmap.Save($stream,[System.Drawing.Imaging.ImageFormat]::Png)
    $encoded = [Convert]::ToBase64String($stream.ToArray())
    $stream.Dispose()
    'data:image/png;base64,' + $encoded
}
function New-StaticProperty($value) { @{ a = 0; k = $value } }
function New-ImageLayer($index,$name,$asset,$pivot,$position,$rotation) {
    @{
        ddd=0; ind=$index; ty=2; nm=$name; refId=$asset; sr=1; ao=0
        ks=@{ a=(New-StaticProperty $pivot); p=(New-StaticProperty $position)
              s=(New-StaticProperty @(100,100,100)); r=$rotation; o=(New-StaticProperty 100) }
        ip=0; op=60; st=0; bm=0
    }
}
$angles = @(0,-9,0,9,0)
$keys = @(for ($i=0; $i -lt $angles.Count; $i++) {
    $key = @{ t=($i*15); s=@($angles[$i]) }
    if ($i -lt 4) {
        $key.e=@($angles[$i+1]); $key.i=@{x=@(0.67);y=@(1)}; $key.o=@{x=@(0.33);y=@(0)}
    }
    $key
})
$animation = @{
    v='5.12.2'; fr=30; ip=0; op=60; w=$width; h=$height; nm='Tooty waving'; ddd=0
    assets=@(
        @{ id='arm'; w=$width; h=$height; u=''; p=(ConvertTo-EmbeddedPng $arm); e=1 },
        @{ id='body'; w=$width; h=$height; u=''; p=(ConvertTo-EmbeddedPng $body); e=1 }
    )
    layers=@(
        (New-ImageLayer 1 'Raised arm' 'arm' @(55,98,0) @(55,98,0) @{a=1;k=$keys}),
        (New-ImageLayer 2 'Tooty' 'body' @(0,0,0) @(0,0,0) (New-StaticProperty 0))
    )
}
$json = $animation | ConvertTo-Json -Depth 30 -Compress
[System.IO.File]::WriteAllText($destination,$json,[System.Text.UTF8Encoding]::new($false))
$arm.Dispose(); $body.Dispose()
Write-Output "Created $destination"
