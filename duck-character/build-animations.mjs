import { readFile, writeFile } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';

const directory = new URL('./', import.meta.url);
const source = 'data:image/webp;base64,' + (await readFile(new URL('source.webp', directory))).toString('base64');
const cleaned = {};
for (const name of ['joy','fist']) {
  cleaned[name] = 'data:image/png;base64,' + (await readFile(new URL(name+'-clean.png', directory))).toString('base64');
}
const poses = {
  front: [32, 48, 105, 210],
  joy: [910, 44, 150, 210],
  fist: [1065, 51, 128, 205],
  sad: [32, 323, 172, 169],
  sit: [207, 318, 143, 176],
  wave: [530, 49, 129, 209]
};

function pose(name, x, y, scale = 1) {
  const [sx, sy, w, h] = poses[name];
  if (cleaned[name]) return `<image x="${x}" y="${y}" width="${w*scale}" height="${h*scale}" href="${cleaned[name]}"/>`;
  return `<g transform="translate(${x} ${y}) scale(${scale})"><svg width="${w}" height="${h}" viewBox="${sx} ${sy} ${w} ${h}" overflow="hidden"><use href="#sheet"/></svg></g>`;
}

const styles = `
  .breath { transform-origin: 160px 270px; animation: breath 3.2s ease-in-out infinite; }
  @keyframes breath { 0%,100% {transform:scale(1,1)} 50% {transform:scale(1.025,.982)} }
  .jump { transform-origin:160px 270px; animation: jump 2.6s linear infinite; }
  @keyframes jump {
    0%,100% {transform:translateY(0) scale(1,1)}
    10%,60% {transform:translateY(0) scale(1.10,.84)}
    15%,65% {transform:translateY(-10px) scale(.97,1.04)}
    25%,75% {transform:translateY(-40px) scale(1,1)}
    35%,85% {transform:translateY(-10px) scale(.97,1.04)}
    42%,92% {transform:translateY(0) scale(1.08,.87)}
  }
  .ready, .air, .land { transform-origin:160px 270px; animation-duration:2.6s; animation-iteration-count:infinite; animation-timing-function:linear; }
  .ready { animation-name:ready; }
  .air { animation-name:air; }
  .land { animation-name:land; }
  @keyframes ready {
    0%,100% {opacity:1;transform:scale(1,1)}
    10% {opacity:1;transform:scale(1.1,.84)}
    14%,99% {opacity:0}
  }
  @keyframes air {
    0%,10%,42%,60%,85%,100% {opacity:0;transform:translateY(0)}
    14%,60.1%,65% {opacity:1;transform:translateY(-8px)}
    26%,73% {opacity:1;transform:translateY(-40px)}
    39%,82% {opacity:1;transform:translateY(-8px)}
    41%,84% {opacity:0;transform:translateY(0)}
  }
  @keyframes land {
    0%,40%,86%,100% {opacity:0;transform:scale(1,1)}
    42%,84% {opacity:1;transform:scale(1.08,.87)}
    48%,78% {opacity:1;transform:scale(1,1)}
    50%,76% {opacity:0}
  }
  .tear { animation:tear 1.2s linear infinite; }
  @keyframes tear { 0% {transform:translateY(0);opacity:0} 15% {opacity:.9} 75% {opacity:.9} 100% {transform:translateY(22px);opacity:0} }
  .wing { transform-origin:189px 150px; animation:wing .85s ease-in-out infinite; }
  @keyframes wing { 0%,100% {transform:rotate(0deg)} 50% {transform:rotate(12deg)} }
`;

const wave = poses.wave;
const wx = 160-wave[2]/2, wy = 270-wave[3];
const wavePose = pose('wave', wx, wy);
const split = `<defs>
  <clipPath id="body"><path d="M0 0 H178 L194 134 L200 170 H0 Z M0 170 H300 V300 H0Z"/></clipPath>
  <clipPath id="wing"><path d="M178 0 H300 V170 H200 L194 134Z"/></clipPath>
</defs>`;

const motions = {
  idle: `<g class="breath">${pose('front', 107.5, 60)}</g>`,
  winning: `<g class="ready">${pose('front', 107.5, 60)}</g>
    <g class="air">${pose('joy', 85, 60)}</g>
    <g class="land">${pose('fist', 96, 65)}</g>`,
  losing: `<g>${pose('sit', 88.5, 94)}
    <g fill="#65bde5" stroke="#3584af" stroke-width=".6">
      <path class="tear" d="M161 126 Q155 134 161 137 Q167 134 161 126Z"/>
      <path class="tear" style="animation-delay:-.6s" d="M175 129 Q169 137 175 140 Q181 137 175 129Z"/>
    </g></g>`,
  waving: `${split}<g clip-path="url(#body)">${wavePose}</g>
    <g class="wing" clip-path="url(#wing)">${wavePose}</g>`
};

for (const [name, content] of Object.entries(motions)) {
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" width="320" height="300" viewBox="0 0 320 300">
  <title>Duck · ${name}</title><style>${styles}</style>
  <defs><image id="sheet" width="1344" height="756" href="${source}"/></defs>
  <rect width="320" height="300" fill="#fafafa"/>${content}</svg>`;
  await writeFile(new URL(name+'.svg', directory), svg);
}
