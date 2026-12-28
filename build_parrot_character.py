from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter, ImageOps
root=Path(__file__).resolve().parent
sheet=Image.open(root/"parrot-character/source.webp").convert("RGB")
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
boxes={"idle":(25,57,133,242),"win":(1048,43,1205,224),
       "jump":(884,54,1049,240),"lose":(175,305,347,480),
       "wave":(512,53,651,240)}
contact=Image.new("RGB",(1200,260),"#34516a")
for i,(name,box) in enumerate(boxes.items()):
    cut,(left,top)=extract(box)
    canvas=Image.new("RGBA",(240,260))
    x=(240-cut.width)//2; y=244-cut.height
    alpha=cut.getchannel("A")
    interior=alpha.filter(ImageFilter.MinFilter(3))
    pixels=cut.load(); inside=interior.load()
    for yy in range(cut.height):
        for xx in range(cut.width):
            r,g,b,a=pixels[xx,yy]
            if a and not inside[xx,yy]:
                coverage=max(0,min(1,(250-min(r,g,b))/45))
                pixels[xx,yy]=(r,g,b,round(a*coverage))
    canvas.alpha_composite(cut,(x,y))
    canvas.save(out/f"parrot_{name}.png",optimize=True)
    contact.paste(canvas,(i*240,0),canvas)
contact.save(root/"parrot-character/contact.png")
