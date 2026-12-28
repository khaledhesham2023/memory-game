from pathlib import Path
from PIL import Image
from math import cos,sin,pi
root=Path(__file__).resolve().parent
im=Image.open(root/"app/src/main/res/drawable-nodpi/rabbit_wave.png").convert("RGBA")
def smooth(t):
    t=max(0,min(1,t))
    return t*t*(3-2*t)
def weight(x,y):
    edge=155-20*smooth((y-136)/24)
    return smooth((x-edge+6)/12)*(1-smooth((y-164)/22))
def inverse(x,y,angle):
    dx,dy=x-141,y-156
    w=weight(x,y)
    for _ in range(36):
        a=-angle*w
        sx=141+dx*cos(a)-dy*sin(a)
        sy=156+dx*sin(a)+dy*cos(a)
        w+=.18*(weight(sx,sy)-w)
    a=-angle*w
    return 141+dx*cos(a)-dy*sin(a),156+dx*sin(a)+dy*cos(a)
frames=[]
for i in range(48):
    angle=(18*pi/180)*(1-cos(i*.04*2*pi/1.2))*.5
    grid={(x,y):inverse(x,y,angle) for x in range(0,241,3) for y in range(0,261,4)}
    mesh=[]
    for x in range(0,240,3):
        for y in range(0,260,4):
            mesh.append(((x,y,x+3,y+4),grid[x,y]+grid[x,y+4]+grid[x+3,y+4]+grid[x+3,y]))
    pose=im.transform(im.size,Image.Transform.MESH,mesh,Image.Resampling.BICUBIC)
    pad=Image.new("RGBA",(280,280))
    pad.alpha_composite(pose,(20,10))
    frames.append(pad)
frames[0].save(root/"rabbit-character/waving.webp",save_all=True,append_images=frames[1:],duration=40,loop=0,lossless=True,method=4)
check=Image.new("RGB",(840,280),"#a7bfd4")
for j,i in enumerate([0,7,15]):
    check.paste(frames[i],(j*280,0),frames[i])
check.save(root/"rabbit-character/wave-check.png")
