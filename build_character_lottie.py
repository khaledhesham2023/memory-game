import json, math, re, os
from pathlib import Path
out=Path("lottie-character"); out.mkdir(exist_ok=True)
def color(s): return [int(s[i:i+2],16)/255 for i in (1,3,5)]+[1]
def path(d):
 t=re.findall(r'[MLCQZ]|-?\d+(?:\.\d+)?',d); v=[]; ins=[]; outs=[]; i=0; closed=False
 def pt():
  nonlocal i
  p=[float(t[i]),float(t[i+1])]; i+=2; return p
 def add(p):
  v.append(p); ins.append([0,0]); outs.append([0,0])
 while i<len(t):
  c=t[i]; i+=1
  if c=='M' or c=='L': add(pt())
  elif c=='C':
   a=pt(); b=pt(); p=pt(); outs[-1]=[a[j]-v[-1][j] for j in range(2)]; add(p); ins[-1]=[b[j]-p[j] for j in range(2)]
  elif c=='Q':
   a=pt(); p=pt(); prev=v[-1]; outs[-1]=[(a[j]-prev[j])*2/3 for j in range(2)]; add(p); ins[-1]=[(a[j]-p[j])*2/3 for j in range(2)]
  elif c=='Z': closed=True
 return {'v':v,'i':ins,'o':outs,'c':closed}
def shape(d,fill,stroke=None,w=1):
 a=[{'ty':'sh','ks':{'a':0,'k':path(sub)}} for sub in re.findall(r'M[^M]+',d)]+[{'ty':'fl','c':{'a':0,'k':color(fill)},'o':{'a':0,'k':100}}] if fill else [{'ty':'sh','ks':{'a':0,'k':path(sub)}} for sub in re.findall(r'M[^M]+',d)]
 if stroke: a.append({'ty':'st','c':{'a':0,'k':color(stroke)},'o':{'a':0,'k':100},'w':{'a':0,'k':w},'lc':2,'lj':2})
 return {'ty':'gr','it':a+[{'ty':'tr','p':{'a':0,'k':[0,0]},'a':{'a':0,'k':[0,0]},'s':{'a':0,'k':[100,100]},'r':{'a':0,'k':0},'o':{'a':0,'k':100},'sk':{'a':0,'k':0},'sa':{'a':0,'k':0}}]}
def circle(x,y,r,fill):
 k=.55228475*r
 return shape(f'M {x+r} {y} C {x+r} {y+k} {x+k} {y+r} {x} {y+r} C {x-k} {y+r} {x-r} {y+k} {x-r} {y} C {x-r} {y-k} {x-k} {y-r} {x} {y-r} C {x+k} {y-r} {x+r} {y-k} {x+r} {y} Z',fill)
skin='#F6B486'; hair='#252932'; pink='#D96B94'; dark='#87405F'; shirt='#A6A7A7'; shoe='#646971'; white='#FFFFFF'
parts=[]
def part(name,pivot,sh,parent=None): parts.append((name,pivot,sh,parent))
part('body',(200,302),[
shape('M 151 235 Q 200 217 247 235 L 267 275 L 248 292 L 250 329 Q 204 350 148 325 L 155 285 L 134 273 Z',shirt),
shape('M 180 235 Q 200 254 219 235',None,'#858787',2),
shape('M 182 263 L 194 263 L 194 268 L 191 268 L 191 288 Q 200 297 209 288 L 209 268 L 206 268 L 206 263 L 218 263 L 218 270 L 215 270 L 215 291 L 208 299 L 192 299 L 185 291 L 185 270 L 182 270 Z',white,pink,2)
])
part('leftLeg',(174,325),[shape('M 158 345 L 186 345 L 187 449 L 167 450 Z',skin),shape('M 165 440 Q 176 431 187 442 L 190 463 Q 184 474 152 473 Q 145 464 160 450 Z',shoe),shape('M 150 462 Q 166 467 190 458 L 190 466 Q 170 480 150 472 Z',white),shape('M 163 448 L 178 452 M 160 454 L 175 458',None,white,2),shape('M 151 322 L 200 329 L 193 371 Q 173 377 150 369 Z',pink)],'body')
part('rightLeg',(223,326),[shape('M 212 346 L 238 342 L 260 442 L 239 449 Z',skin),shape('M 239 439 Q 249 429 261 436 L 282 441 Q 291 449 281 455 L 243 465 Z',shoe),shape('M 242 458 Q 269 452 285 444 L 285 452 Q 269 463 244 468 Z',white),shape('M 254 438 L 263 446 M 261 437 L 270 444',None,white,2),shape('M 198 328 L 247 320 L 256 364 Q 238 373 208 371 Z',pink)],'body')
part('leftArm',(145,252),[shape('M 141 259 Q 123 274 117 291 Q 119 307 150 326 Q 158 334 167 329 Q 171 323 159 315 L 140 295 L 156 272 Z',skin),shape('M 151 237 Q 136 240 124 261 L 145 281 L 163 261 Z',shirt)],'body')
part('rightArm',(251,251),[shape('M 251 265 Q 257 290 268 289 Q 282 287 297 248 L 306 235 Q 313 227 315 218 Q 313 215 308 222 L 313 208 Q 312 204 309 208 L 302 219 L 305 205 Q 303 201 300 207 L 295 220 L 295 209 Q 292 206 290 212 L 289 227 Q 282 218 279 222 Q 278 225 285 239 L 270 263 L 265 254 Z',skin),shape('M 240 236 Q 257 237 272 260 L 255 279 L 240 261 Z',shirt)],'body')
part('head',(200,230),[
shape('M 133 174 Q 128 118 165 95 Q 190 76 219 91 Q 254 87 271 125 Q 280 148 276 167 L 284 185 L 274 179 Q 276 213 249 223 L 243 216 Q 202 239 160 220 L 155 225 Q 132 214 132 188 L 123 195 Z',hair),
shape('M 185 207 L 215 207 L 219 237 Q 202 249 182 236 Z',skin),
circle(148,181,13,skin),circle(254,174,12,skin),
shape('M 148 150 Q 154 117 193 107 Q 226 99 245 130 Q 258 151 252 181 Q 246 213 208 222 Q 169 222 153 197 Q 145 183 148 150 Z',skin),
shape('M 141 155 Q 144 104 179 91 Q 207 82 223 98 Q 202 103 187 132 L 193 111 Q 174 141 141 155 Z',hair),
shape('M 162 151 Q 171 140 183 143 M 217 137 Q 230 133 240 140',None,hair,4),
circle(176,167,13,white),circle(226,160,13,white),circle(179,168,8,hair),circle(228,161,8,hair),circle(182,164,2.5,white),circle(231,157,2.5,white),
shape('M 157 158 Q 170 147 187 153 Q 197 158 195 171 Q 193 185 178 188 Q 163 188 159 174 Z M 204 153 Q 217 140 237 145 Q 247 148 245 164 Q 242 178 226 181 Q 210 183 206 170 Z',None,dark,3),
shape('M 195 160 Q 200 156 205 159 M 157 160 L 150 164',None,dark,3),
shape('M 200 170 Q 209 175 201 179',None,'#D78662',2),
shape('M 184 190 Q 203 198 224 187 Q 217 209 200 208 Q 189 206 184 190 Z','#762F38'),
shape('M 186 191 Q 204 197 221 189 L 217 195 Q 202 202 189 196 Z',white),
shape('M 196 205 Q 206 198 216 204 Q 204 211 196 205 Z','#E76B78')
],'body')
# Split multi-contour paths into separate Lottie paths.
for _,_,ss,_ in parts:
 for g in ss:
  sh=g['it'][0]; p=sh['ks']['k']
  # multiple M handled separately below via replacement before export


poses={
 'standing':{'body':[0,1,0,-1,0],'head':[0,-3,0,3,0],'leftArm':[0,2,0,-2,0],'rightArm':[0,-8,0,8,0],'leftLeg':[0,0,0,0,0],'rightLeg':[0,0,0,0,0]},
 'winning':{'body':[0,-3,0,3,0],'head':[0,-8,0,8,0],'leftArm':[125,140,125,140,125],'rightArm':[-38,-55,-38,-55,-38],'leftLeg':[0,-4,0,-4,0],'rightLeg':[-5,-12,-5,-12,-5]},
 'losing':{'body':[6,9,6,8,6],'head':[12,17,12,15,12],'leftArm':[-20,-15,-20,-15,-20],'rightArm':[100,105,100,105,100],'leftLeg':[0,0,0,0,0],'rightLeg':[0,0,0,0,0]}
}
def static(k): return {'a':0,'k':k}
def animated(vals):
 return {'a':1,'k':[dict(t=i*15,s=[v],**({'e':[vals[i+1]],'i':{'x':[.67],'y':[1]},'o':{'x':[.33],'y':[0]}} if i<4 else {})) for i,v in enumerate(vals)]}
def trans(pivot,rots,body=False,pose=''):
 pos=static(list(pivot))
 if body:
  dy=[0,-9,0,-6,0] if pose=='winning' else [0,1,0,1,0] if pose=='losing' else [0,-1,0,-1,0]
  vals=[[pivot[0],pivot[1]+y,0] for y in dy]
  pos={'a':1,'k':[dict(t=i*15,s=v,**({'e':vals[i+1],'i':{'x':.67,'y':1},'o':{'x':.33,'y':0}} if i<4 else {})) for i,v in enumerate(vals)]}
 return {'p':pos,'a':static(list(pivot)),'s':static([100,100]),'r':animated(rots),'o':static(100)}
def svgpath(p):
 v=p['v']; ins=p['i']; outs=p['o']
 f=lambda a: f'{a[0]:.3f},{a[1]:.3f}'
 d='M'+f(v[0])
 for j in range(1,len(v)+(1 if p['c'] else 0)):
  a=(j-1)%len(v); b=j%len(v)
  c1=[v[a][k]+outs[a][k] for k in range(2)]; c2=[v[b][k]+ins[b][k] for k in range(2)]
  d+=' C'+f(c1)+' '+f(c2)+' '+f(v[b])
 return d+(' Z' if p['c'] else '')
def rgb(c): return '#'+''.join(f'{round(x*255):02x}' for x in c[:3])
def svgsh(sh):
 ps=[x['ks']['k'] for x in sh['it'] if x['ty']=='sh']
 fl=next((x for x in sh['it'] if x['ty']=='fl'),None); st=next((x for x in sh['it'] if x['ty']=='st'),None)
 attrs='fill="'+(rgb(fl['c']['k']) if fl else 'none')+'"'
 if st: attrs+=' stroke="'+rgb(st['c']['k'])+'" stroke-width="'+str(st['w']['k'])+'" stroke-linecap="round" stroke-linejoin="round"'
 return '<path d="'+' '.join(svgpath(p) for p in ps)+'" '+attrs+'/>'
for pose,rots in poses.items():
 # Replace the smile with a small downturned mouth for the losing reaction.
 head_shapes=next(sh for name,_,sh,_ in parts if name=='head')
 original_head=head_shapes[:]
 if pose=='losing':
  head_shapes[-3:]=[shape('M 188 200 Q 202 186 218 198',None,'#762F38',3)]
 ids={name:i+1 for i,(name,*_) in enumerate(parts)}
 layers=[]
 for name,piv,sh,parent in reversed(parts):
  layer={'ddd':0,'ind':ids[name],'ty':4,'nm':name,'sr':1,'ks':trans(piv,rots[name],name=='body',pose),'ao':0,'shapes':sh,'ip':0,'op':60,'st':0,'bm':0}
  if parent: layer['parent']=ids[parent]
  layers.append(layer)
 doc={'v':'5.12.2','fr':30,'ip':0,'op':60,'w':400,'h':500,'nm':pose,'ddd':0,'assets':[],'layers':layers,'markers':[]}
 (out/(pose+'.json')).write_text(json.dumps(doc,separators=(',',':')),encoding='utf-8')
 def rotgroup(name,piv,content):
  vals=';'.join(f'{r} {piv[0]} {piv[1]}' for r in rots[name])
  return f'<g><animateTransform attributeName="transform" type="rotate" values="{vals}" dur="2s" repeatCount="indefinite" calcMode="spline" keyTimes="0;.25;.5;.75;1" keySplines=".33 0 .67 1;.33 0 .67 1;.33 0 .67 1;.33 0 .67 1"/>{content}</g>'
 body=parts[0]
 inner=''.join(''.join(svgsh(s) for s in sh) if name=='body' else rotgroup(name,piv,''.join(svgsh(s) for s in sh)) for name,piv,sh,parent in parts)
 dy=[0,-9,0,-6,0] if pose=='winning' else [0,1,0,1,0] if pose=='losing' else [0,-1,0,-1,0]
 inner=rotgroup('body',body[1],inner)
 move='<animateTransform attributeName="transform" type="translate" values="'+';'.join('0 '+str(y) for y in dy)+'" dur="2s" repeatCount="indefinite"/>'
 svg=f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="90 65 230 425"><g>{move}{inner}</g></svg>'
 (out/(pose+'.svg')).write_text(svg,encoding='utf-8')
 head_shapes[:]=original_head
html='<!doctype html><meta charset="utf-8"><title>Character poses</title><style>body{background:#edf0f5;font:18px system-ui;color:#252932;display:flex;justify-content:center;gap:20px;padding:25px}section{background:white;border-radius:18px;padding:16px;text-align:center}img{width:230px;height:425px}h2{margin:0 0 10px}</style>'
for pose in poses: html+=f'<section><h2>{pose.title()}</h2><img src="{pose}.svg" alt="{pose} animation"></section>'
(out/'preview.html').write_text(html,encoding='utf-8')
