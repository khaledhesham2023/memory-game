from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter, ImageOps
root=Path(__file__).resolve().parent
sheet=Image.open(root/"rooster-character/source.webp").convert("RGB")
out=root/"app/src/main/res/drawable-nodpi"
def extract(box):
    im=sheet.crop(box)
    mask=Image.new("L",im.size)
    mask.putdata([255 if min(r,g,b)<210 or max(r,g,b)-min(r,g,b)>30 else 0 for r,g,b in im.get_flattened_data()])
    mask=ImageOps.expand(mask,border=1,fill=0)
    ImageDraw.floodfill(mask,(0,0),128)
    mask=mask.crop((1,1,mask.width-1,mask.height-1)).point(lambda p: 0 if p==128 else 255)
    w,h=im.size
    pix=mask.tobytes(); seen=bytearray(w*h); largest=[]
    for i in range(w*h):
        if not pix[i] or seen[i]: continue
        seen[i]=1; q=[i]
        for n in q:
            x,y=n%w,n//w
            for yy in range(max(0,y-1),min(h,y+2)):
                for xx in range(max(0,x-1),min(w,x+2)):
                    j=yy*w+xx
                    if pix[j] and not seen[j]: seen[j]=1; q.append(j)
        if len(q)>len(largest): largest=q
    clean=bytearray(w*h)
    for i in largest: clean[i]=255
    alpha=Image.frombytes("L",(w,h),bytes(clean))
    bbox=alpha.getbbox()
    im=im.convert("RGBA"); im.putalpha(alpha)
    return im.crop(bbox),(box[0]+bbox[0],box[1]+bbox[1])
boxes={"idle":(25,40,130,267),"win":(892,45,1048,266),
       "jump":(1040,31,1183,254),"lose":(174,327,353,505),
       "wave":(664,40,789,266)}
contact=Image.new("RGB",(1200,260),"#34516a")
for i,(name,box) in enumerate(boxes.items()):
    cut,(left,top)=extract(box)
    canvas=Image.new("RGBA",(240,260))
    x=(240-cut.width)//2; y=244-cut.height
    canvas.alpha_composite(cut,(x,y))
    canvas.save(out/f"rooster_{name}.png",optimize=True)
    contact.paste(canvas,(i*240,0),canvas)
contact.save(root/"rooster-character/contact.png")
