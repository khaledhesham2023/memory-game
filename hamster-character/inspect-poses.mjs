import {readFile,writeFile} from 'node:fs/promises';
import {deflateSync} from 'node:zlib';
const dir=new URL('./',import.meta.url),raw=await readFile(new URL('source.bgra',dir));
const table=Uint32Array.from({length:256},(_,n)=>{for(let k=0;k<8;k++)n=n&1?0xedb88320^(n>>>1):n>>>1;return n>>>0});
function chunk(name,data){const out=Buffer.alloc(data.length+12);out.writeUInt32BE(data.length);out.write(name,4);data.copy(out,8);let c=0xffffffff;for(let i=4;i<8+data.length;i++)c=table[(c^out[i])&255]^(c>>>8);out.writeUInt32BE((c^0xffffffff)>>>0,8+data.length);return out}
for(const [name,x0,y0,w,h] of [['wave',665,55,133,195],['sit',192,310,142,177]]){
 const scale=4,W=w*scale,H=h*scale,scan=Buffer.alloc((W*4+1)*H);
 for(let y=0;y<H;y++)for(let x=0;x<W;x++){
  const sx=Math.floor(x/scale),sy=Math.floor(y/scale),i=((y0+sy)*1344+x0+sx)*4,o=y*(W*4+1)+1+x*4;
  const grid=x%40===0||y%40===0;
  scan[o]=grid?100:raw[i+2];scan[o+1]=grid?180:raw[i+1];scan[o+2]=grid?190:raw[i];scan[o+3]=255;
 }
 const ih=Buffer.alloc(13);ih.writeUInt32BE(W);ih.writeUInt32BE(H,4);ih[8]=8;ih[9]=6;
 await writeFile(new URL(name+'-grid.png',dir),Buffer.concat([Buffer.from([137,80,78,71,13,10,26,10]),chunk('IHDR',ih),chunk('IDAT',deflateSync(scan)),chunk('IEND',Buffer.alloc(0))]));
}
