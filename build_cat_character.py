from PIL import Image, ImageDraw
from pathlib import Path
import subprocess
root=Path(__file__).resolve().parent
sheet=Image.open(root/"cat-character/source.webp").convert("RGBA")
out=root/"app/src/main/res/drawable-nodpi"
def extract(box):
    im=sheet.crop(box)
    mask=Image.new("L",im.size)
    mask.putdata([255 if min(r,g,b)>230 and max(r,g,b)-min(r,g,b)<14 else 0 for r,g,b,a in im.getdata()])
    ImageDraw.floodfill(mask,(0,0),128)
    alpha=mask.point(lambda p:0 if p==128 else 255)
    # Discard disconnected fragments from neighboring poses.
    connected=alpha.copy()
    ImageDraw.floodfill(connected,(im.width//2,im.height//2),128)
    if connected.getpixel((im.width//2,im.height//2))==128 and alpha.getpixel((im.width//2,im.height//2))==255:
        alpha=connected.point(lambda p:255 if p==128 else 0)
    im.putalpha(alpha)
    return im.crop(alpha.getbbox())
boxes={
    "idle":(20,70,129,257),
    "win":(914,38,1048,258),
    "jump":(1049,42,1192,258),
    "lose":(207,308,346,476),
    "wave":(548,70,680,257),
}
for name,box in boxes.items():
    cut=extract(box)
    canvas=Image.new("RGBA",(240,260))
    canvas.alpha_composite(cut,((240-cut.width)//2,244-cut.height))
    canvas.save(out/f"cat_{name}.png",optimize=True)
contact=Image.new("RGB",(1200,260),"#dce5ef")
for i,name in enumerate(boxes):
    im=Image.open(out/f"cat_{name}.png")
    contact.paste(im,(i*240,0),im)
contact.save(root/"cat-character/contact.png")

subprocess.run(["powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", str(root/"split_cat_wave.ps1"), "-ResourceDirectory", str(out)], check=True)
