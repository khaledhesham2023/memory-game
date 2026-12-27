from PIL import Image, ImageDraw, ImageFilter
from pathlib import Path
import subprocess
root=Path(__file__).resolve().parent
sheet=Image.open(root/"husky-character/source.webp").convert("RGB")
out=root/"app/src/main/res/drawable-nodpi"
def extract(box):
    im=sheet.crop(box)
    # Close small gaps in the outline, then fill the silhouette to retain white fur.
    edge=Image.new("L",im.size)
    edge.putdata([255 if min(r,g,b)<244 or max(r,g,b)-min(r,g,b)>7 else 0 for r,g,b in im.getdata()])
    edge=edge.filter(ImageFilter.MaxFilter(3)).filter(ImageFilter.MinFilter(3))
    ImageDraw.floodfill(edge,(0,0),128)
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
                        seen[j]=1;queue.append(j)
        if len(queue)>len(largest): largest=queue
    clean=bytearray(w*h)
    for i in largest: clean[i]=255
    alpha=Image.frombytes("L",(w,h),bytes(clean))
    im=im.convert("RGBA");im.putalpha(alpha)
    return im.crop(alpha.getbbox())
boxes={
    "idle":(29,76,127,260),
    "win":(929,48,1061,260),
    "jump":(1049,48,1191,253),
    "lose":(204,323,354,474),
    "wave":(559,77,696,259),
}
for name,box in boxes.items():
    cut=extract(box)
    canvas=Image.new("RGBA",(240,260))
    canvas.alpha_composite(cut,((240-cut.width)//2,244-cut.height))
    canvas.save(out/f"husky_{name}.png",optimize=True)
contact=Image.new("RGB",(1200,260),"#a7bfd4")
for i,name in enumerate(boxes):
    im=Image.open(out/f"husky_{name}.png")
    contact.paste(im,(i*240,0),im)
contact.save(root/"husky-character/contact.png")
subprocess.run([__import__("sys").executable,str(root/"render_husky_wave.py")],check=True)
