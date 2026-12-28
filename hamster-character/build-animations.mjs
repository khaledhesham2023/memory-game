import {readFile,writeFile} from 'node:fs/promises';
const dir=new URL('./',import.meta.url);
const names=['idle','jump','win','sit','wave'], art={};
for(const name of names)art[name]='data:image/png;base64,'+(await readFile(new URL(name+'-clean.png',dir))).toString('base64');
const waveAnimation='data:image/png;base64,'+(await readFile(new URL('waving.png',dir))).toString('base64');
function image(name,x,y){return `<image x="${x}" y="${y}" href="${art[name]}"/>`}
const css=`
.breath{transform-origin:160px 270px;animation:breathe 3.2s ease-in-out infinite}
@keyframes breathe{0%,100%{transform:scale(1,1)}50%{transform:scale(1.025,.98)}}
.bounce{transform-origin:160px 270px;animation:bounce 2.6s ease-in-out infinite}
@keyframes bounce{
0%,50%,100%{transform:translateY(0) scale(1,1)}
10%,60%{transform:translateY(0) scale(1.10,.84)}
16%,66%{transform:translateY(-12px) scale(.98,1.03)}
26%,76%{transform:translateY(-43px) scale(1,1)}
36%,86%{transform:translateY(-12px) scale(1,1)}
42%,92%{transform:translateY(0) scale(1.08,.87)}
}
.rest,.jump,.finish{animation-duration:2.6s;animation-iteration-count:infinite;animation-timing-function:steps(1,end)}
.rest{animation-name:rest}.jump{animation-name:jump}.finish{animation-name:finish}
@keyframes rest{0%,49%,99%,100%{opacity:1}14%,40%,64%,90%{opacity:0}}
@keyframes jump{0%,40%,49%,90%,99%,100%{opacity:0}14%,64%{opacity:1}}
@keyframes finish{0%,14%,49%,64%,99%,100%{opacity:0}40%,90%{opacity:1}}
.tear{animation:tear 1.3s linear infinite}
@keyframes tear{0%{transform:translateY(0);opacity:0}15%,70%{opacity:.9}100%{transform:translateY(24px);opacity:0}}
.paw{transform-origin:96px 98px;animation:paw .9s ease-in-out infinite}
@keyframes paw{0%,100%{transform:rotate(-9deg)}50%{transform:rotate(12deg)}}
`;
const motions={
 idle:`<g class="breath">${image('idle',93.5,75)}</g>`,
 winning:`<g class="bounce">
 <g class="rest">${image('idle',93.5,75)}</g>
 <g class="jump">${image('jump',85.5,65)}</g>
 <g class="finish">${image('win',90,80)}</g></g>`,
 losing:`${image('sit',89,93)}
 <g fill="#68bce8" stroke="#3584af" stroke-width=".7">
 <path class="tear" d="M158 150 Q152 158 158 161 Q164 158 158 150Z"/>
 <path class="tear" style="animation-delay:-.65s" d="M191 153 Q185 161 191 164 Q197 161 191 153Z"/>
 </g>`,
 waving:`<image x="77.5" y="63" width="165" height="219" href="${waveAnimation}"/>`
};
for(const [name,body] of Object.entries(motions)){
 const svg=`<svg xmlns="http://www.w3.org/2000/svg" width="320" height="300" viewBox="0 0 320 300"><title>Hamster · ${name}</title><style>${css}</style>${body}</svg>`;
 await writeFile(new URL(name+'.svg',dir),svg);
}
const cards=Object.keys(motions).map(n=>{const file=n==='waving'?'waving.png':n+'.svg';return `<section><h2>${n[0].toUpperCase()+n.slice(1)}</h2><img src="${file}" alt="${n} hamster animation"><a href="${file}" download>Save animation</a></section>`}).join('');
await writeFile(new URL('motion-preview.html',dir),`<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Hamster animations</title>
<style>body{font:16px system-ui;background:#edf1f5;color:#243447;padding:24px}main{display:grid;grid-template-columns:repeat(auto-fit,minmax(230px,1fr));gap:16px;max-width:1200px;margin:auto}h1{text-align:center}section{background:white;text-align:center;border-radius:18px;padding:14px}img{width:100%;max-width:320px;display:block;margin:auto;background:repeating-conic-gradient(#e7edf2 0% 25%,#f8fafc 0% 50%) 50% / 22px 22px;border-radius:12px}a{display:inline-block;padding:9px 16px;background:#496b4b;color:white;border-radius:9px;text-decoration:none;margin:12px}</style>
<h1>Hamster animations</h1><main>${cards}</main></html>`);
