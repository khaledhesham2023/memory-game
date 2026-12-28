from pathlib import Path
from PIL import Image
from math import sin,cos,pi
root=Path(__file__).resolve().parent
im=Image.open(root/"app/src/main/res/drawable-nodpi/goldfish_wave.png").convert("RGBA")
def smooth(t):
    t=max(0,min(1,t))
    return t*t*(3-2*t)
# The right pectoral fin moves around its base while the body stays fixed.
def weight(x,y):
    return smooth((x-153)/18)*(1-smooth((y-155)/25))
def inverse(x,y,angle):
    w=weight(x,y);dx,dy=x-154,y-139
    for _ in range(32):
        a=-angle*w
        sx=154+dx*cos(a)-dy*sin(a)
        sy=139+dx*sin(a)+dy*cos(a)
        w+=.2*(weight(sx,sy)-w)
    a=-angle*w
    return 154+dx*cos(a)-dy*sin(a),139+dx*sin(a)+dy*cos(a)
frames=[]
for i in range(60):
    angle=0 # replaced below
    angle=(14*pi/180)*sin(i*.04*2*pi/1.2)
    grid={(x,y):inverse(x,y,angle) for x in range(0,241,4) for y in range(0,261,4)}
    mesh=[]
    for x in range(0,240,4):
        for y in range(0,260,4):
            mesh.append(((x,y,x+4,y+4),grid[x,y]+grid[x,y+4]+grid[x+4,y+4]+grid[x+4,y]))
    pose=im.transform(im.size,Image.Transform.MESH,mesh,Image.Resampling.BICUBIC)
    padded=Image.new("RGBA",(320,300))
    padded.alpha_composite(pose,(40,20))
    frames.append(padded)
frames[0].save(root/"goldfish-character/waving.webp",save_all=True,append_images=frames[1:],
               duration=40,loop=0,lossless=True,method=4)
