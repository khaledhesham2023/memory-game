import {readFile,writeFile} from 'node:fs/promises';
import {deflateSync} from 'node:zlib';
const dir=new URL('./',import.meta.url),raw=await readFile(new URL('wave.bgra',dir));
const w=133,h=195,padX=16,padY=12,W=w+2*padX,H=h+2*padY,N=32;
const table=Uint32Array.from({length:256},(_,n)=>{for(let k=0;k<8;k++)n=n&1?0xedb88320^(n>>>1):n>>>1;return n>>>0});
function chunk(name,data){
 const out=Buffer.alloc(data.length+12);out.writeUInt32BE(data.length);out.write(name,4);data.copy(out,8);
 let c=0xffffffff;for(let i=4;i<8+data.length;i++)c=table[(c^out[i])&255]^(c>>>8);
 out.writeUInt32BE((c^0xffffffff)>>>0,8+data.length);return out;
}
function ints(...values){const b=Buffer.alloc(values.length*4);values.forEach((v,i)=>b.writeUInt32BE(v,i*4));return b}
function smooth(x){x=Math.max(0,Math.min(1,x));return x*x*(3-2*x)}
function weight(x,y){return smooth((x-89)/18)*smooth((112-y)/28)}
function render(phase){
 const angle=Math.sin(phase*2*Math.PI)*.24,scan=Buffer.alloc((W*4+1)*H);
 for(let y=0;y<H;y++)for(let x=0;x<W;x++){
  const tx=x-padX,ty=y-padY;let sx=tx,sy=ty;
  // Invert the smooth shoulder deformation for each output pixel.
  for(let iter=0;iter<6;iter++){
   const a=-angle*weight(sx,sy),dx=tx-96,dy=ty-98;
   sx=96+dx*Math.cos(a)-dy*Math.sin(a);sy=98+dx*Math.sin(a)+dy*Math.cos(a);
  }
  if(sx<0||sy<0||sx>=w-1||sy>=h-1)continue;
  const ix=Math.floor(sx),iy=Math.floor(sy),fx=sx-ix,fy=sy-iy;
  let r=0,g=0,b=0,alpha=0;
  for(let yy=0;yy<2;yy++)for(let xx=0;xx<2;xx++){
   const k=((iy+yy)*w+ix+xx)*4,t=(xx?fx:1-fx)*(yy?fy:1-fy),a=raw[k+3]/255;
   b+=raw[k]*a*t;g+=raw[k+1]*a*t;r+=raw[k+2]*a*t;alpha+=a*t;
  }
  const o=y*(W*4+1)+1+x*4;
  if(alpha>0){scan[o]=Math.round(r/alpha);scan[o+1]=Math.round(g/alpha);scan[o+2]=Math.round(b/alpha);scan[o+3]=Math.round(alpha*255)}
 }
 return deflateSync(scan);
}
const signature=Buffer.from([137,80,78,71,13,10,26,10]),ih=Buffer.alloc(13);
ih.writeUInt32BE(W);ih.writeUInt32BE(H,4);ih[8]=8;ih[9]=6;
const parts=[signature,chunk('IHDR',ih),chunk('acTL',ints(N,0))];let seq=0;
for(let i=0;i<N;i++){
 const fc=Buffer.alloc(26);fc.writeUInt32BE(seq++);fc.writeUInt32BE(W,4);fc.writeUInt32BE(H,8);
 fc.writeUInt16BE(1,20);fc.writeUInt16BE(36,22);parts.push(chunk('fcTL',fc));
 const data=render(i/N);
 parts.push(i===0?chunk('IDAT',data):chunk('fdAT',Buffer.concat([ints(seq++),data])));
}
parts.push(chunk('IEND',Buffer.alloc(0)));
await writeFile(new URL('waving.png',dir),Buffer.concat(parts));
await writeFile(new URL('wave-frame-check.png',dir),Buffer.concat([
 signature,chunk('IHDR',ih),chunk('IDAT',render(.25)),chunk('IEND',Buffer.alloc(0))
]));
