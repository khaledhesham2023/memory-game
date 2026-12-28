from PIL import Image, ImageDraw
from pathlib import Path
import subprocess

root = Path(__file__).resolve().parent
out = root / "character-sprites"
android = root / "app/src/main/res/drawable-nodpi"
android.mkdir(parents=True, exist_ok=True)
sheet = Image.open(out / "source.webp").convert("RGBA")

def extract(box):
    im = sheet.crop(box)
    # Remove only the light background connected to the crop border.
    mask = Image.new("L", im.size)
    mask.putdata([255 if min(r,g,b) > 230 and max(r,g,b)-min(r,g,b) < 14 else 0 for r,g,b,a in im.getdata()])
    ImageDraw.floodfill(mask, (0,0), 128)
    alpha = mask.point(lambda p: 0 if p == 128 else 255)
    im.putalpha(alpha)
    return im.crop(alpha.getbbox())

boxes = {
    "idle": [(38,40,132,268),(149,40,246,268)],
    "win": [(500,40,634,268),(640,40,768,268),(777,40,885,268),(893,40,1044,268),(1046,40,1186,268),(1190,40,1315,268)],
    "lose": [(38,286,157,500),(160,330,306,500),(315,287,429,500),(433,326,554,500)]
}
durations = {"idle": [900, 350], "win": [220,220,180,220,260,400], "lose": [300,450,350,650]}
for mood, rects in boxes.items():
    frames = []
    for i, box in enumerate(rects):
        cut = extract(box)
        canvas = Image.new("RGBA", (240,260))
        # Preserve source proportions and align feet on a common baseline.
        x = (240-cut.width)//2
        y = 244-cut.height
        if mood == "win" and i == 3:
            y -= 10
        canvas.alpha_composite(cut, (x,y))
        if mood == "win" and i == 0:
            # The raised arm encloses a patch of the sheet background.
            # Remove it without touching the face or the shirt.
            for py in range(90, 116):
                for px in range(82, 101):
                    r, g, b, a = canvas.getpixel((px, py))
                    if min(r, g, b) > 225 and max(r, g, b) - min(r, g, b) < 25:
                        canvas.putpixel((px, py), (0, 0, 0, 0))
        canvas.save(android / f"sprite_{mood}_{i}.png", optimize=True)
        if mood == "win" and i == 4:
            subprocess.run(["powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File",
                            str(root / "add_winning_glasses.ps1"), "-ImagePath",
                            str(android / "sprite_win_4.png")], check=True)
            with Image.open(android / "sprite_win_4.png") as edited:
                canvas = edited.convert("RGBA")
        frames.append(canvas)
    frames[0].save(out / f"{mood}.webp", save_all=True, append_images=frames[1:], duration=durations[mood], loop=0 if mood == "idle" else 1, lossless=True)

