from pathlib import Path
from PIL import Image, ImageDraw, ImageChops
from math import cos,pi
root=Path(__file__).resolve().parent
out=root/"app/src/main/res/drawable-nodpi"
im=Image.open(out/"parrot_wave.png").convert("RGBA")
# Separate the raised wing along its shoulder. The body covers the overlap.
cut=Image.new("L",im.size)
ImageDraw.Draw(cut).polygon([(136,140),(138,136),(140,130),(144,119),
    (150,111),(157,104),(161,91),(181,87),(192,145),(174,170),
    (146,181),(140,181),(140,170),(138,159),(136,147)],fill=255)
overlap=Image.new("L",im.size)
ImageDraw.Draw(overlap).polygon([(130,143),(136,140),(138,136),(140,130),(144,119),
    (150,111),(157,104),(161,91),(181,87),(192,145),(174,170),
    (146,181),(130,178),(128,159)],fill=255)
alpha=im.getchannel("A")
body=im.copy(); body.putalpha(ImageChops.multiply(alpha,ImageChops.invert(cut)))
# A rounded shoulder cover bridges the joint as the wing rotates.
# Its edge stays within the feather root throughout the motion.
scale=4
cover=Image.new("L",(im.width*scale,im.height*scale))
def bezier(p0,p1,p2,p3):
    return [((1-t)**3*p0[0]+3*(1-t)**2*t*p1[0]+3*(1-t)*t*t*p2[0]+t**3*p3[0],
             (1-t)**3*p0[1]+3*(1-t)**2*t*p1[1]+3*(1-t)*t*t*p2[1]+t**3*p3[1])
            for t in [i/24 for i in range(25)]]
top=bezier((134,139),(140,139),(145,136),(151,137))
bottom=bezier((151,140),(149,150),(146,164),(139,173))
outline=top+bottom+[(133,166),(131,151)]
ImageDraw.Draw(cover).polygon([(round(x*scale),round(y*scale)) for x,y in outline],fill=255)
cover=cover.resize(im.size,Image.Resampling.LANCZOS)
patch=Image.new("RGBA",im.size)
src=im.load(); dst=patch.load(); mask=cover.load()
for y in range(137,175):
    for x in range(130,153):
        if mask[x,y]:
            t=max(0,min(1,(y-140)/33))
            r,g,b=(round(a+(b-a)*t) for a,b in zip((145,190,76),(87,145,74)))
            dst[x,y]=(r,g,b,mask[x,y])
patch.save(out/"parrot_wave_joint.png",optimize=True)
wing=im.copy(); wing.putalpha(ImageChops.multiply(alpha,overlap))
body.save(out/"parrot_wave_body.png",optimize=True)
wing.save(out/"parrot_wave_wing.png",optimize=True)
frames=[]
for i in range(48):
    angle=22*(1-cos(i*.04*2*pi/1.2))*.5
    # Pillow uses counterclockwise positive angles.
    rotated=wing.rotate(-angle,resample=Image.Resampling.BICUBIC,center=(137,151))
    pose=Image.alpha_composite(Image.alpha_composite(patch,rotated),body)
    pad=Image.new("RGBA",(280,280)); pad.alpha_composite(pose,(20,10)); frames.append(pad)
frames[0].save(root/"parrot-character/waving.webp",save_all=True,append_images=frames[1:],duration=40,loop=0,lossless=True,method=4)
check=Image.new("RGB",(840,280),"#34516a")
for j,i in enumerate([0,7,15]):
    check.paste(frames[i],(j*280,0),frames[i])
check.save(root/"parrot-character/wave-check.png")





