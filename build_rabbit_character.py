from PIL import Image, ImageDraw, ImageFilter, ImageOps
from pathlib import Path
root=Path(__file__).resolve().parent
sheet=Image.open(root/"rabbit-character/source.webp").convert("RGB")
out=root/"app/src/main/res/drawable-nodpi"
def extract(box):
    im=sheet.crop(box)
    mask=Image.new("L",im.size)
    mask.putdata([255 if min(r,g,b)<240 or max(r,g,b)-min(r,g,b)>12 else 0 for r,g,b in im.getdata()])
    mask=mask.filter(ImageFilter.MaxFilter(3)).filter(ImageFilter.MinFilter(3))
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
boxes={"idle":(29,39,146,285),"win":(1060,30,1193,282),
       "jump":(922,29,1063,282),"lose":(354,380,552,490),
       "wave":(657,38,801,282)}
contact=Image.new("RGB",(1200,260),"#a7bfd4")
for i,(name,box) in enumerate(boxes.items()):
    cut,(left,top)=extract(box)
    canvas=Image.new("RGBA",(240,260))
    x=(240-cut.width)//2; y=244-cut.height
    if name == "wave":
        # Flood only the background pocket between the cheek and raised paw.
        # The dark outlines keep the white fur separate from the background.
        src=sheet.load(); rgba=cut.load()
        todo=[(766,145)]; visited=set(todo)
        for px,py in todo:
            r,g,b=src[px,py]
            if min(r,g,b) < 220:
                continue
            cx,cy=px-left,py-top
            if 0 <= cx < cut.width and 0 <= cy < cut.height:
                r,g,b,a=rgba[cx,cy]; rgba[cx,cy]=(r,g,b,0)
            for nx,ny in ((px-1,py),(px+1,py),(px,py-1),(px,py+1)):
                if 748 <= nx < 774 and 133 <= ny < 172 and (nx,ny) not in visited:
                    visited.add((nx,ny)); todo.append((nx,ny))
    if name == "wave":
        # Decontaminate only bright pixels on the outer matte. Keep the
        # dark outline and the white fur inside the silhouette intact.
        alpha=cut.getchannel("A")
        interior=alpha.filter(ImageFilter.MinFilter(3))
        pixels=cut.load(); inside=interior.load()
        for yy in range(cut.height):
            for xx in range(cut.width):
                r,g,b,a=pixels[xx,yy]
                if a and not inside[xx,yy]:
                    coverage=max(0,min(1,(250-min(r,g,b))/15))
                    pixels[xx,yy]=(r,g,b,round(a*coverage))
    canvas.alpha_composite(cut,(x,y))
    canvas.save(out/f"rabbit_{name}.png",optimize=True)
    contact.paste(canvas,(i*240,0),canvas)
contact.save(root/"rabbit-character/contact.png")
