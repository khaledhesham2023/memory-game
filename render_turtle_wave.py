from pathlib import Path
from PIL import Image
from math import cos,pi
root=Path(__file__).resolve().parent
im=Image.open(root/"app/src/main/res/drawable-nodpi/turtle_wave.png").convert("RGBA")
def smooth(x):
    x=max(0,min(1,x))
    return x*x*(3-2*x)
def weight(x,y):
    lower=max(0,min(1,(y-132)/25))
    left=76+8*lower
    right=84+20*lower
    return (1-smooth((x-left)/(right-left)))*(1-smooth((y-148)/35))
def inverse(x,y,amp):
    lo,hi=y,y+26
    for _ in range(14):
        mid=(lo+hi)/2
        if mid+amp*weight(x,mid)<y: lo=mid
        else: hi=mid
    return (lo+hi)/2
frames=[]
for i in range(60):
    active=min((i*.04)%2.4,1.8)
    amp=-9*(1-cos(active*2*pi/.9))*smooth(active/.2)*smooth((1.8-active)/.25)
    ys={(x,y):inverse(x,y,amp) for x in range(0,241,4) for y in range(0,261,4)}
    mesh=[]
    for x in range(0,240,4):
        for y in range(0,260,4):
            quad=(x,ys[x,y], x,ys[x,y+4], x+4,ys[x+4,y+4], x+4,ys[x+4,y])
            mesh.append(((x,y,x+4,y+4),quad))
    wave=im.transform(im.size,Image.Transform.MESH,mesh,Image.Resampling.BICUBIC)
    padded=Image.new("RGBA",(320,300))
    padded.alpha_composite(wave,(40,20))
    frames.append(padded)
frames[0].save(root/"turtle-character/waving.webp",save_all=True,append_images=frames[1:],
               duration=40,loop=0,lossless=True,method=4)
