from pathlib import Path
from html import escape
src=Path("memory-quest-splash.svg").read_text(encoding="utf-8-sig")
mascot=src.split("<!-- mascot -->")[1].split("<!-- loading -->")[0]
defs=src.split("<defs>")[1].split("</defs>")[0]
def rect(x,y,w,h,r,c,stroke="none",sw=1):
 return f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{r}" fill="{c}" stroke="{stroke}" stroke-width="{sw}"/>'
def txt(x,y,s,size=16,c="#294b49",weight=700,anchor="middle"):
 return f'<text x="{x}" y="{y}" text-anchor="{anchor}" font-family="Trebuchet MS,Arial,sans-serif" font-size="{size}" font-weight="{weight}" fill="{c}">{escape(s)}</text>'
def star(x,y,s=1):
 return f'<path transform="translate({x} {y}) scale({s})" d="M0 -17 5 -6 17 -4 8 5 10 17 0 11 -10 17 -8 5 -17 -4 -5 -6Z" fill="#ffd368" stroke="#ad7631" stroke-width="2.5" stroke-linejoin="round"/>'
def card(x,y,face=False,angle=0):
 art=star(28,37,.75) if face else '<path d="M28 18l13 19-13 19-13-19z" fill="#b8a3f1" stroke="#ede3ff" stroke-width="2"/>'
 return f'<g transform="translate({x} {y}) rotate({angle} 28 38)">'+rect(2,4,56,76,10,"#75948b")+rect(0,0,56,76,10,"#fff7df","#446a66",2)+rect(5,5,46,66,7,"#ffedb1" if face else "#7565b5")+art+'</g>'
def base():
 return rect(0,0,390,844,24,"url(#onSky)")+'<path d="M0 272q70-54 145-15t245-13v600H0z" fill="#bce4b1"/><path d="M0 339q78-48 178-14t212-17v536H0z" fill="#a3d49e"/><path d="M0 670q98-30 190-12t200-7v193H0z" fill="#d6ead1"/><g fill="#ffffff" opacity=".7"><path d="M0 157q5-13 18-11 9-19 24-11 10 2 14 13 17-3 23 9z"/><path d="M309 133q8-12 20-8 12-18 24-7 8 1 13 9 14-1 21 6z"/></g>'
def hero(pose):
 m=mascot
 if pose=="think":
  a=m.index("<!-- arms -->"); b=m.index("<!-- shirt -->")
  m=m[:a]+'''<g fill="url(#skin)" stroke="#b76b4c" stroke-width="2.5" stroke-linejoin="round"><path d="M143 425q-20 13-37 40-12 21 2 34l33 22q12 8 17 0 3-5-6-11l-18-17q-5-5 2-14l24-26z"/><path d="M228 429q22 8 27 23l-13 27q-7 11-17 1l-24-35-15-13q-9-5-5-10 4-5 15 2l9 5-2-13q-1-7 4-7 5 0 8 17l24 27z"/></g>'''+m[b:]
 if pose=="celebrate":
  m=m.replace('M143 425q-20 13-37 40-12 21 2 34l33 22q12 8 17 0 3-5-6-11l-18-17q-5-5 2-14l24-26z','M143 425q-19-3-37-22l-18-27q-5-10-12-7-6 3 0 17l16 37q10 23 49 45l17-22z')
 return '<g transform="translate(72 4) scale(.62)">'+m+'</g>'
screens=[
 ("Welcome","Hi! I’ll be your memory game guide!","wave","Let’s Learn"),
 ("Flip Cards","Tap a card to reveal its picture.","wave","Next"),
 ("Match Pairs","Find two matching pictures to clear a pair!","think","Next"),
 ("Beat the Timer","Match all pairs before time runs out.","think","Next"),
 ("Ready to Play","You’ve got this! Let’s start your adventure!","celebrate","Start Playing"),
 ("Main Menu","Your memory adventure awaits!","wave","Start Game")]
parts=[]
for i,(title,msg,pose,button) in enumerate(screens):
 p=[base(),txt(195,36,"HOW TO PLAY" if i<5 else "MEMORY QUEST",12,"#426b67"),txt(195,73,title,30,"#254b49")]
 if i<5:
  p += [hero(pose),rect(24,409,342,88,20,"#fff9e9","#5a8275",2),'<path d="m177 410 18-15 17 15" fill="#fff9e9" stroke="#5a8275" stroke-width="2"/>']
  if i==2: lines=["Find two matching pictures","to clear a pair!"]
  else: lines=[msg]
  for j,line in enumerate(lines): p.append(txt(195,451+(j-(len(lines)-1)/2)*21,line,17))
  p.append(rect(38,515,314,151,20,"#eef7e7","#80ab89",1.5))
  if i==0:
   p += [star(195,568,1.35),txt(195,625,"Learn in 4 quick steps",16)]
  elif i==1:
   p += [card(105,537,False,-8),txt(195,582,"→",27),card(229,537,True,8),txt(195,641,"Tap to flip",14)]
  elif i==2:
   p += [card(126,532,True,-6),card(210,532,True,6),txt(195,639,"Matching pair!",15)]
  elif i==3:
   p += [rect(60,534,119,43,13,"#d8e8ff","#6c8aaf",1.5),txt(120,562,"0:45",21),rect(207,534,121,43,13,"#fff0c9","#b68a48",1.5),txt(268,562,"Turns  6",16),star(150,611,.75),star(195,611,.9),star(240,611,.75),txt(195,652,"Finish quickly for stars",13)]
  else: p += [star(150,570,.9),star(195,562,1.3),star(240,570,.9),txt(195,630,"Adventure unlocked!",16)]
  for k in range(5):
   p.append(rect(143+k*22,690,14 if k==i else 9,9,5,"#6651a0" if k==i else "#9ebaa1"))
  p += [rect(92,721,274,56,17,"#51418d"),rect(92,717,274,56,17,"#7561b5"),txt(229,751,button,19,"#ffffff")]
  if i>0: p += [rect(24,717,56,56,17,"#fff8e7","#729184",2),txt(52,751,"‹",27)]
  else: p[-3:]=p[-3:] 
  if i==0: p[-3:]=[rect(24,721,342,56,17,"#51418d"),rect(24,717,342,56,17,"#7561b5"),txt(195,751,button,19,"#ffffff")]
  p += [txt(195,809,"Skip Tutorial" if i<4 else "How to Play",14,"#3c6258")]
 else:
  p += [hero("wave"),txt(195,441,msg,17),rect(36,490,318,58,18,"#7561b5"),txt(195,526,button,19,"#fff"),rect(36,562,318,56,18,"#fff9e9","#698a7a",2),txt(195,596,"Leaderboard",18),rect(36,632,318,56,18,"#fff9e9","#698a7a",2),txt(195,666,"How to Play",18),txt(342,37,"♪",20)]
 parts.append(f'<g id="screen-{i+1}" transform="translate({i*420} 0)">'+''.join(p)+'</g>')
out='<svg xmlns="http://www.w3.org/2000/svg" width="2490" height="844" viewBox="0 0 2490 844"><defs>'+defs+'<linearGradient id="onSky" x2="0" y2="1"><stop stop-color="#88d5e4"/><stop offset="1" stop-color="#e6f2c4"/></linearGradient></defs>'+''.join(parts)+'</svg>'
Path("penpot-onboarding-screens.svg").write_text(out,encoding="utf-8")
print("Created six screens",len(out))
