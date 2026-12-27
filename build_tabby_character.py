from PIL import Image, ImageDraw
from pathlib import Path
import subprocess
root=Path(__file__).resolve().parent
sheet=Image.open(root/"tabby-character/source.webp").convert("RGBA")
out=root/"app/src/main/res/drawable-nodpi"
def extract(box):
    im=sheet.crop(box)
    mask=Image.new("L",im.size)
    mask.putdata([255 if min(r,g,b)>230 and max(r,g,b)-min(r,g,b)<14 else 0 for r,g,b,a in im.getdata()])
    ImageDraw.floodfill(mask,(0,0),128)
    alpha=mask.point(lambda p:0 if p==128 else 255)
    w,h=im.size
    pixels=bytearray(alpha.tobytes())
    seen=bytearray(w*h)
    largest=[]
    for i in range(w*h):
        if not pixels[i] or seen[i]: continue
        seen[i]=1
        queue=[i]
        for n in queue:
            x,y=n%w,n//w
            for yy in range(max(0,y-1),min(h,y+2)):
                for xx in range(max(0,x-1),min(w,x+2)):
                    j=yy*w+xx
                    if pixels[j] and not seen[j]:
                        seen[j]=1
                        queue.append(j)
        if len(queue)>len(largest): largest=queue
    clean=bytearray(w*h)
    for i in largest: clean[i]=255
    alpha=Image.frombytes("L",(w,h),bytes(clean))
    im.putalpha(alpha)
    return im.crop(alpha.getbbox())
boxes={
    "idle":(35,90,163,267),
    "win":(898,54,1049,265),
    "jump":(1035,51,1193,263),
    "lose":(215,322,365,481),
    "wave":(570,92,698,265),
}
for name,box in boxes.items():
    cut=extract(box)
    canvas=Image.new("RGBA",(240,260))
    canvas.alpha_composite(cut,((240-cut.width)//2,244-cut.height))
    canvas.save(out/f"tabby_{name}.png",optimize=True)
contact=Image.new("RGB",(1200,260),"#dce5ef")
for i,name in enumerate(boxes):
    im=Image.open(out/f"tabby_{name}.png")
    contact.paste(im,(i*240,0),im)
contact.save(root/"tabby-character/contact.png")


subprocess.run(["powershell","-NoProfile","-ExecutionPolicy","Bypass","-File",str(root/"split_tabby_wave.ps1"),"-ResourceDirectory",str(out)],check=True)
