from pathlib import Path
from PIL import Image
from math import cos, sin, pi
root=Path(__file__).resolve().parent
im=Image.open(root/"app/src/main/res/drawable-nodpi/duck_wave.png").convert("RGBA")
def smooth(x):
    x=max(0,min(1,x))
    return x*x*(3-2*x)
def weight(x,y):
    edge=129-7*smooth((y-112)/22)
    return smooth((x-edge)/12)*(1-smooth((y-150)/32))
def inverse(x,y,angle):
    w=weight(x,y)
    dx,dy=x-131,y-145
    for _ in range(40):
        a=-angle*w
        sx=131+dx*cos(a)-dy*sin(a)
        sy=145+dx*sin(a)+dy*cos(a)
        w+=.22*(weight(sx,sy)-w)
    a=-angle*w
    return 131+dx*cos(a)-dy*sin(a),145+dx*sin(a)+dy*cos(a)
frames=[]
for i in range(60):
    active=min((i*.04)%2.4,1.8)
    angle=(25*pi/180)*(1-cos(active*2*pi/.9))*.5*smooth(active/.2)*smooth((1.8-active)/.25)
    grid={(x,y):inverse(x,y,angle) for x in range(0,241,4) for y in range(0,261,4)}
    mesh=[]
    for x in range(0,240,4):
        for y in range(0,260,4):
            quad=grid[x,y]+grid[x,y+4]+grid[x+4,y+4]+grid[x+4,y]
            mesh.append(((x,y,x+4,y+4),quad))
    pose=im.transform(im.size,Image.Transform.MESH,mesh,Image.Resampling.BICUBIC)
    padded=Image.new("RGBA",(320,300))
    padded.alpha_composite(pose,(40,20))
    frames.append(padded)
frames[0].save(root/"duck-character/waving.webp",save_all=True,append_images=frames[1:],
               duration=40,loop=0,lossless=True,method=4)
check=Image.new("RGB",(960,300),"#a7bfd4")
for j,i in enumerate([0,6,11]): check.paste(frames[i],(j*320,0),frames[i])
check.save(root/"duck-character/wave-check.png")
