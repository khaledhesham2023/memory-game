from PIL import Image, ImageDraw, ImageFilter, ImageOps
from pathlib import Path
import subprocess, sys
root=Path(__file__).resolve().parent
sheet=Image.open(root/"goldfish-character/source.webp").convert("RGB")
out=root/"app/src/main/res/drawable-nodpi"
def extract(box):
    im=sheet.crop(box)
    edge=Image.new("L",im.size)
    edge.putdata([255 if min(r,g,b)<240 or max(r,g,b)-min(r,g,b)>12 else 0 for r,g,b in im.getdata()])
    edge=edge.filter(ImageFilter.MaxFilter(3)).filter(ImageFilter.MinFilter(3))
    edge=ImageOps.expand(edge,border=1,fill=0)
    ImageDraw.floodfill(edge,(0,0),128)
    edge=edge.crop((1,1,edge.width-1,edge.height-1))
    alpha=edge.point(lambda p:0 if p==128 else 255)
    w,h=im.size
    pixels=bytearray(alpha.tobytes()); seen=bytearray(w*h); largest=[]
    for i in range(w*h):
        if not pixels[i] or seen[i]: continue
        seen[i]=1; queue=[i]
        for n in queue:
            x,y=n%w,n//w
            for yy in range(max(0,y-1),min(h,y+2)):
                for xx in range(max(0,x-1),min(w,x+2)):
                    j=yy*w+xx
                    if pixels[j] and not seen[j]:
                        seen[j]=1; queue.append(j)
        if len(queue)>len(largest): largest=queue
    clean=bytearray(w*h)
    for i in largest: clean[i]=255
    alpha=Image.frombytes("L",(w,h),bytes(clean))
    im=im.convert("RGBA"); im.putalpha(alpha)
    return im.crop(alpha.getbbox())
boxes={"idle":(250,28,442,195),"win":(462,206,676,380),
       "jump":(913,198,1090,386),"lose":(28,404,222,546),
       "wave":(260,204,441,380)}
for name,box in boxes.items():
    cut=extract(box)
    canvas=Image.new("RGBA",(240,260))
    canvas.alpha_composite(cut,((240-cut.width)//2,(260-cut.height)//2))
    if name=="wave":
        # Remove the sheet's separate motion marks beyond the fin.
        canvas.paste((0,0,0,0),(194,90,240,165))
    canvas.save(out/f"goldfish_{name}.png",optimize=True)
contact=Image.new("RGB",(1200,260),"#a7bfd4")
for i,name in enumerate(boxes):
    im=Image.open(out/f"goldfish_{name}.png")
    contact.paste(im,(i*240,0),im)
contact.save(root/"goldfish-character/contact.png")
subprocess.run([sys.executable,str(root/"render_goldfish_wave.py")],check=True)
