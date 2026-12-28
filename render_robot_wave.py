from pathlib import Path
from PIL import Image
from math import cos,sin,pi
root=Path(__file__).resolve().parent
im=Image.open(root/"app/src/main/res/drawable-nodpi/robot_wave.png").convert("RGBA")
def smooth(x):
    x=max(0,min(1,x))
    return x*x*(3-2*x)
def weight(x,y):
    edge=93+14*smooth((y-100)/30)
    return (1-smooth((x-edge+10)/10))*(1-smooth((y-140)/18))
def inverse(x,y,angle):
    w=weight(x,y)
    dx,dy=x-105,y-128
    for _ in range(36):
        a=-angle*w
        sx=105+dx*cos(a)-dy*sin(a)
        sy=128+dx*sin(a)+dy*cos(a)
        w+=.18*(weight(sx,sy)-w)
    a=-angle*w
    return 105+dx*cos(a)-dy*sin(a),128+dx*sin(a)+dy*cos(a)

frames=[]
for i in range(60):
    t=i*.04
    angle=-(22*pi/180)*(1-cos(t*2*pi/1.2))*.5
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
frames[0].save(root/"robot-character/waving.webp",save_all=True,append_images=frames[1:],
               duration=40,loop=0,lossless=True,method=4)
check=Image.new("RGB",(1200,480),"#a7bfd4")
for j,i in enumerate([0,6,11]):
    crop=frames[i].crop((80,100,180,220)).resize((400,480))
    check.paste(crop,(j*400,0),crop)
check.save(root/"robot-character/wave-check.png")


