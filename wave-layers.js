// Layer the moving limb behind the stationary body without clipping it into tiles.
const CharacterWave = (() => {
 const profiles = {
  sprite: {
   pivot: [102,122],
   edge: [[54,73],[90,73],[90,82],[88.5,86],[88,92],[86.5,98],[89,103],[94,109],[98,114]],
   bodyEnd: [[98.5,120],[100,131],[98,134],[96,137],[79,133],[69,112],[54,104]],
   armEnd: [[106,115],[108,132],[98,134],[96,137],[79,133],[69,112],[54,104]],
   angle: .22
  },
  blue: {
   pivot: [138,130],
   // Follow the narrow seam where the thumb touches the hair.
   edge: [[153,86],[153,94],[151.8,97],[150.2,98],[149.5,99],
          [149.5,101],[149.5,103],[149.5,105],[149.5,108],[149.3,110],
          [148.5,112],[148.5,114],[147.5,116],[146.5,118],[139,123]],
   bodyEnd: [[139,130],[140,139],[145,142],[181,142],[181,86]],
   armEnd: [[132,123],[132,139],[145,142],[181,142],[181,86]],
   angle: -.22
  }
 };
 const cache = new WeakMap();
 function draw(ctx,img,profile,time,bob) {
  if(!img.complete || !img.naturalWidth) return;
  const p=profiles[profile];
  let layers=cache.get(img);
  if(!layers) {
   const make=()=>{const c=document.createElement('canvas');c.width=240;c.height=260;return c};
   const arm=make(),body=make();
   function clipPath(c,end) {
    c.beginPath();
    [...p.edge,...end].forEach(([x,y],i)=>i?c.lineTo(x,y):c.moveTo(x,y));
    c.closePath();
   }
   const a=arm.getContext('2d'),b=body.getContext('2d');
   a.save();clipPath(a,p.armEnd);a.clip();a.drawImage(img,0,0);a.restore();
   b.drawImage(img,0,0);
   b.save();b.globalCompositeOperation='destination-out';clipPath(b,p.bodyEnd);b.fill();b.restore();
   layers={arm,body};cache.set(img,layers);
  }
  ctx.save();ctx.translate(0,-bob*.7);
  ctx.save();ctx.translate(...p.pivot);
  ctx.rotate(Math.sin(time*2*Math.PI/1.25)*p.angle);
  ctx.drawImage(layers.arm,-p.pivot[0],-p.pivot[1]);ctx.restore();
  ctx.drawImage(layers.body,0,0);ctx.restore();
 }
 return {draw};
})();
