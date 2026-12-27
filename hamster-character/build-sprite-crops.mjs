import {readFile,writeFile} from 'node:fs/promises';
import {deflateSync} from 'node:zlib';
const dir=new URL('./',import.meta.url);
const raw=await readFile(new URL('source.bgra',dir)), sourceWidth=1344;
const table=Uint32Array.from({length:256},(_,n)=>{for(let k=0;k<8;k++)n=n&1?0xedb88320^(n>>>1):n>>>1;return n>>>0});
function chunk(name,data){
 const tag=Buffer.from(name),out=Buffer.alloc(data.length+12);
 out.writeUInt32BE(data.length);tag.copy(out,4);data.copy(out,8);
 let crc=0xffffffff;for(let i=4;i<8+data.length;i++)crc=table[(crc^out[i])&255]^(crc>>>8);
 out.writeUInt32BE((crc^0xffffffff)>>>0,8+data.length);return out;
}
async function crop(name,x0,y0,w,h){
 const count=w*h, seen=new Uint8Array(count),queue=new Int32Array(count);
 const ink=i=>{const k=((y0+Math.floor(i/w))*sourceWidth+x0+i%w)*4;return Math.min(raw[k],raw[k+1],raw[k+2])<=220};
 let largest=[];
 for(let i=0;i<count;i++){
  if(seen[i]||!ink(i))continue;
  let a=0,b=1;queue[0]=i;seen[i]=1;
  while(a<b){
   const p=queue[a++],x=p%w,y=Math.floor(p/w);
   for(let dy=-1;dy<=1;dy++)for(let dx=-1;dx<=1;dx++){
    const nx=x+dx,ny=y+dy;if(nx<0||nx>=w||ny<0||ny>=h)continue;
    const n=ny*w+nx;if(!seen[n]&&ink(n)){seen[n]=1;queue[b++]=n}
   }
  }
  if(b>largest.length)largest=Array.from(queue.subarray(0,b));
 }
 const mask=new Uint8Array(count);
 for(const p of largest){
  const x=p%w,y=Math.floor(p/w);
  for(let dy=-1;dy<=1;dy++)for(let dx=-1;dx<=1;dx++){
   const a=x+dx,b=y+dy;if(a>=0&&a<w&&b>=0&&b<h)mask[b*w+a]=1;
  }
 }
 let a=0,b=0;
 function outside(i){if(i>=0&&i<count&&!mask[i]){mask[i]=2;queue[b++]=i}}
 for(let x=0;x<w;x++){outside(x);outside((h-1)*w+x)}
 for(let y=0;y<h;y++){outside(y*w);outside(y*w+w-1)}
 while(a<b){const p=queue[a++],x=p%w;if(x>0)outside(p-1);if(x<w-1)outside(p+1);outside(p-w);outside(p+w)}
 const scan=Buffer.alloc((w*4+1)*h);
 for(let y=0;y<h;y++)for(let x=0;x<w;x++){
  const i=y*w+x,k=((y0+y)*sourceWidth+x0+x)*4,o=y*(w*4+1)+1+x*4;
  if(mask[i]!==2){scan[o]=raw[k+2];scan[o+1]=raw[k+1];scan[o+2]=raw[k];scan[o+3]=255}
 }
 const ih=Buffer.alloc(13);ih.writeUInt32BE(w);ih.writeUInt32BE(h,4);ih[8]=8;ih[9]=6;
 const png=Buffer.concat([Buffer.from([137,80,78,71,13,10,26,10]),chunk('IHDR',ih),chunk('IDAT',deflateSync(scan)),chunk('IEND',Buffer.alloc(0))]);
 await writeFile(new URL(name+'-clean.png',dir),png);
}
await crop('idle',25,55,133,195);
await crop('wave',665,55,133,195);
await crop('jump',915,40,149,205);
await crop('win',1050,55,140,190);
await crop('sit',192,310,142,177);
