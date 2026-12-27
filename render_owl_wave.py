from pathlib import Path
from PIL import Image
from math import cos, pi
root=Path(__file__).resolve().parent
im=Image.open(root/"app/src/main/res/drawable-nodpi/owl_wave.png").convert("RGBA")
def smooth(x):
    x=max(0,min(1,x))
    return x*x*(3-2*x)
def weight(x):
    return 1-smooth((x-76)/30)
frames=[]
for i in range(60):
    t=i*.04
    active=min(t%2.4,1.8)
    amp=-17*(1-cos(active*2*pi/.9))*smooth(active/.2)*smooth((1.8-active)/.25)
    mesh=[]
    for x in range(0,240,4):
        a=amp*weight(x);b=amp*weight(x+4)
        mesh.append(((x,0,x+4,260),(x,-a,x,260-a,x+4,260-b,x+4,-b)))
    wave=im.transform(im.size,Image.Transform.MESH,mesh,Image.Resampling.BICUBIC)
    padded=Image.new("RGBA",(320,300))
    padded.alpha_composite(wave,(40,20))
    frames.append(padded)
frames[0].save(root/"owl-character/waving.webp",save_all=True,append_images=frames[1:],
               duration=40,loop=0,lossless=True,method=4)
