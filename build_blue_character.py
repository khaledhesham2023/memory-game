from PIL import Image, ImageDraw
from pathlib import Path
root=Path(__file__).resolve().parent
sheet=Image.open(root/"blue-character/source.webp").convert("RGBA")
out=root/"app/src/main/res/drawable-nodpi"
def extract(box):
    im=sheet.crop(box)
    mask=Image.new("L",im.size)
    mask.putdata([255 if min(r,g,b)>230 and max(r,g,b)-min(r,g,b)<14 else 0 for r,g,b,a in im.getdata()])
    ImageDraw.floodfill(mask,(0,0),128)
    alpha=mask.point(lambda p:0 if p==128 else 255)
    im.putalpha(alpha)
    return im.crop(alpha.getbbox())
boxes={
    "idle":(34,34,134,265),
    "win":(947,33,1068,265),
    "jump":(816,33,948,265),
    "lose":(157,330,278,500),
    "wave":(454,33,578,265),
}
for name,box in boxes.items():
    cut=extract(box)
    canvas=Image.new("RGBA",(240,260))
    canvas.alpha_composite(cut,((240-cut.width)//2,244-cut.height))
    canvas.save(out/f"blue_{name}.png",optimize=True)
contact=Image.new("RGB",(1200,260),"#dce5ef")
for i,name in enumerate(boxes):
    im=Image.open(out/f"blue_{name}.png")
    contact.paste(im,(i*240,0),im)
contact.save(root/"blue-character/contact.png")
