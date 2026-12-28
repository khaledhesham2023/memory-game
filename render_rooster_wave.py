from pathlib import Path
from PIL import Image, ImageDraw, ImageChops
from math import cos,pi
root=Path(__file__).resolve().parent
out=root/"app/src/main/res/drawable-nodpi"
im=Image.open(out/"rooster_wave.png").convert("RGBA")
# Separate the raised wing along its shoulder. The body covers the overlap.
cut=Image.new("L",im.size)
ImageDraw.Draw(cut).polygon([(130,112),(138,108),(143,96),(139,85),
    (135,75),(145,69),(149,51),(181,48),(187,139),(159,147),
    (142,145),(136,135),(132,123)],fill=255)
overlap=Image.new("L",im.size)
ImageDraw.Draw(overlap).polygon([(122,119),(130,112),(138,108),(143,96),
    (139,85),(135,75),(145,69),(149,51),(181,48),(187,139),
    (159,147),(142,145),(128,141)],fill=255)
alpha=im.getchannel("A")
body=im.copy(); body.putalpha(ImageChops.multiply(alpha,ImageChops.invert(cut)))
wing=im.copy(); wing.putalpha(ImageChops.multiply(alpha,overlap))
body.save(out/"rooster_wave_body.png",optimize=True)
wing.save(out/"rooster_wave_wing.png",optimize=True)
frames=[]
for i in range(48):
    angle=16*(1-cos(i*.04*2*pi/1.2))*.5
    # Pillow uses counterclockwise positive angles.
    rotated=wing.rotate(-angle,resample=Image.Resampling.BICUBIC,center=(134,120))
    pose=Image.alpha_composite(rotated,body)
    pad=Image.new("RGBA",(280,280)); pad.alpha_composite(pose,(20,10)); frames.append(pad)
frames[0].save(root/"rooster-character/waving.webp",save_all=True,append_images=frames[1:],duration=40,loop=0,lossless=True,method=4)
check=Image.new("RGB",(840,280),"#34516a")
for j,i in enumerate([0,7,15]):
    check.paste(frames[i],(j*280,0),frames[i])
check.save(root/"rooster-character/wave-check.png")





