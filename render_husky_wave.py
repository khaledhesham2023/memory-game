from pathlib import Path
from PIL import Image
from math import cos, pi
root=Path(__file__).resolve().parent
im=Image.open(root/"app/src/main/res/drawable-nodpi/husky_wave.png").convert("RGBA")
def smooth(x):
    x=max(0,min(1,x))
    return x*x*(3-2*x)
def amplitude(t):
    active=min(t%2.4,1.6)
    return -13*(1-cos(active*2*pi/.8))*smooth(active/.18)*smooth((1.6-active)/.22)
def weight(x,y):
    lower=max(0,min(1,(y-138)/25))
    left=82+6*lower
    right=85+13*lower
    return (1-smooth((y-138)/40))*(1-smooth((x-left)/(right-left)))
def inverse(x,y,amp):
    lo,hi=x,x+30
    for _ in range(16):
        mid=(lo+hi)/2
        if mid+amp*weight(mid,y)<x: lo=mid
        else: hi=mid
    return (lo+hi)/2
frames=[]
for frame in range(60):
    amp=amplitude(frame*.04)
    # Inverse map a regular destination grid to the intact sprite.
    xs={(x,y):inverse(x,y,amp) for y in range(0,261,4) for x in range(0,241,4)}
    mesh=[]
    for y in range(0,260,4):
        for x in range(0,240,4):
            quad=(xs[x,y],y, xs[x,y+4],y+4, xs[x+4,y+4],y+4, xs[x+4,y],y)
            mesh.append(((x,y,x+4,y+4),quad))
    warped=im.transform(im.size,Image.Transform.MESH,mesh,Image.Resampling.BICUBIC)
    padded=Image.new("RGBA",(320,292))
    padded.alpha_composite(warped,(40,16))
    frames.append(padded)
frames[0].save(root/"husky-character/waving.webp",save_all=True,append_images=frames[1:],
               duration=40,loop=0,lossless=True,method=4)

