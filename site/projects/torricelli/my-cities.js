// The reader's own cities on the globe of steiner3d.html: ?cities=Kharkiv,Mallorca,New+York&date=2026-12-30&lang=en.
// The rule of the link is written for people in steiner3d.html (#about) and for AI chats in site/llms.txt: change them together.
// Without "cities" in the address only the copy buttons of the prompts in #about are made. Loaded before the page's own script, whose names it uses when it draws.
// The places come from cities.txt (scripts/cities.js). Nothing is sent anywhere: the browser finds and draws them.
const LIMIT=20;
const mine=new URLSearchParams(location.search).has('cities')?{places:[],missing:[],more:false,badDate:'',sun:0,net:{cities:[],pts:[],edges:[]}}:null;

// ---- The list of places, and finding one by its name
/** A name without case, accents, spaces and hyphens: "Нью Йорк" is "нью-йорк". */
const norm=s=>s.toLowerCase().normalize('NFD').replace(/[^\p{L}\p{N}]/gu,'');
let LIST=[];
const readList=text=>{LIST=text.trim().split('\n').map(line=>{const[en,ru,cc,lat,lon,also]=line.split('|');
  return{en,ru,cc,lat:+lat,lon:+lon,names:[norm(en),norm(ru)],also:also?also.split(',').map(norm):[]}})};
/** The first, so the most populous, place of that name; its other names count when no place has it as its own. */
const find=(name,cc)=>{const n=norm(name),here=p=>!cc||p.cc===cc;return n?LIST.find(p=>here(p)&&p.names.includes(n))||LIST.find(p=>here(p)&&p.also.includes(n)):undefined};
/** The code of a country by its code or its name in English or Russian. */
const country=s=>{const n=norm(s),short={usa:'US',сша:'US',uk:'GB',england:'GB',англия:'GB'}[n];if(short)return short;
  return[...new Set(LIST.map(p=>p.cc))].find(cc=>cc&&(norm(cc)===n||['en','ru'].some(l=>norm(countryName(cc,l))===n)))};
const countries={};
function countryName(cc,l){try{countries[l]??=new Intl.DisplayNames([l],{type:'region'});return countries[l].of(cc)}catch(e){return cc}}
/** How many letters to change, add or drop to turn a into b. */
function edits(a,b){let row=Array.from({length:b.length+1},(_,j)=>j);
  for(let i=1;i<=a.length;i++){const next=[i];for(let j=1;j<=b.length;j++)next[j]=Math.min(row[j]+1,next[j-1]+1,row[j-1]+(a[i-1]!==b[j-1]));row=next}return row[b.length]}
/** Up to three places with a name like this one. */
function closest(name){const n=norm(name.replace(/[(@].*/,'')),found=[];if(n.length<2)return[];
  for(const p of LIST){let best=9;for(const x of[...p.names,...p.also])if(n.length>2&&x.startsWith(n))best=Math.min(best,.5);
      else if(Math.abs(x.length-n.length)<=2)best=Math.min(best,edits(n,x));
    if(best<=Math.max(1,n.length/3))found.push([best,p])}
  return found.sort((a,b)=>a[0]-b[0]).slice(0,3).map(x=>x[1])}
const known=p=>mine.places.some(q=>q.lat===p.lat&&q.lon===p.lon&&q.en===p.en);
/** Reads "Kharkiv, London (CA), Our house@50.10,36.40" into places; what cannot be found goes to mine.missing. */
function addPlaces(text){
  const added=[];let last=null;
  const add=p=>{if(known(p))return;if(mine.places.length>=LIMIT){mine.more=true;return}mine.places.push(p);added.push(p)};
  for(const m of text.matchAll(/([^,;@]*)@\s*(-?\d+(?:\.\d+)?)\s*[,;\s]\s*(-?\d+(?:\.\d+)?)|[^,;]+/g)){
    const word=m[0].trim();if(!word)continue;
    if(m[2]!==undefined&&Math.abs(m[2])<=90&&Math.abs(m[3])<=180){
      const lat=+m[2],lon=+m[3],name=m[1].trim().slice(0,40)||`${lat}, ${lon}`;add({en:name,ru:name,lat,lon,own:true});last=null;continue}
    const[,name,where]=word.match(/^(.*?)\s*\(([^)]*)\)$/)||[,word];
    const p=find(name,where&&(country(where)||'?'));
    if(p){add(p);last=where?null:{word,p};continue}
    // "Paris, France" and "Washington, D.C.": the comma did not start a new place
    if(last){const cc=country(word),q=cc?find(last.word,cc):find(last.word+word);
      if(q){if(q!==last.p){const i=mine.places.indexOf(last.p);if(i>=0&&!known(q))mine.places[i]=q}last=null;continue}}
    last=null;mine.missing.push(word.slice(0,60));
  }
  return added;
}

// ---- The link and the date
const pad=n=>String(n).padStart(2,'0'),today=()=>{const d=new Date();return`${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())}`};
const isDate=s=>/^\d{4}-\d\d-\d\d$/.test(s)&&!isNaN(new Date(s))&&new Date(s).toISOString().startsWith(s);
/** A link with the same cities; the letters stay readable, brackets do not: messengers cut a link at them. */
function linkTo(){
  const plain=s=>s.replace(/,/g,'').replace(/[^\p{L}\p{N}.-]/gu,c=>c===' '?'+':c==='('?'%28':c===')'?'%29':encodeURIComponent(c));
  const name=p=>p.own?`${plain(p[lang])}@${p.lat},${p.lon}`:plain(find(p[lang])===p?p[lang]:`${p[lang]} (${p.cc})`);
  return'?cities='+mine.places.map(name).join(',')+(mine.date?'&date='+mine.date:'')+(query.has('lang')?'&lang='+lang:'');
}
/** The latitude over which the Sun stands at noon (UTC) of that day, in radians. */
function sunLatitude(date){const n=(Date.parse(date+'T12:00Z')-Date.UTC(2000,0,1,12))/864e5,rad=Math.PI/180,g=(357.528+.9856003*n)*rad;
  return Math.asin(Math.sin(23.439*rad)*Math.sin((280.46+.9856474*n+1.915*Math.sin(g)+.02*Math.sin(2*g))*rad))}

// ---- The land as shapes: sharp at any size, where the pixels of paintHalves are made for a small globe
// Points far from any coast. The way along the edge of the disc that closes a shape can leave the land inside out;
// the one of these that is best seen tells whether it did.
const SURE=[[56,49,1],[10,22,1],[134,-24,1],[-100,45,1],[-55,-10,1],[100,62,1],[0,-83,1],[22,-2,1],[-123,-48,0],[-35,5,0],[80,-25,0],[-140,15,0],[-30,40,0],[0,87,0],[165,20,0],[-10,-40,0]];
/** The land of the near or the far half on a disc of radius r around (cx, cy), to be filled by the rule "evenodd". */
function landPath(ctx,m,near,cx,cy,r){
  const path=new Path2D(),side=near?1:-1;
  for(const ring of landRings()){
    const pts=ring.map(p=>{const q=apply(m,p);q[2]*=side;return q});if(!pts.some(q=>q[2]>0))continue;
    let pen=false,rim=null;
    const to=(x,y)=>{path[pen?'lineTo':'moveTo'](cx+x*r,cy-y*r);pen=true};
    // a point behind the edge moves out to the edge; there the pen goes along the edge, the shorter way
    const edge=(x,y)=>{const a=Math.atan2(-y,x);if(rim===null){to(Math.cos(a),-Math.sin(a))}else{let d=a-rim;d-=2*Math.PI*Math.round(d/2/Math.PI);path.arc(cx,cy,r,rim,rim+d,d<0)}rim=a};
    let was=pts[pts.length-1];
    for(const q of pts){
      if(was[2]>0!==q[2]>0){const k=was[2]/(was[2]-q[2]),x=was[0]+(q[0]-was[0])*k,y=was[1]+(q[1]-was[1])*k;edge(x,y);if(q[2]>0)rim=null}
      if(q[2]>0)to(q[0],q[1]);else edge(q[0],q[1]);
      was=q}
    path.closePath()}
  const[q,land]=SURE.map(([lon,lat,land])=>[apply(m,onSphere(lon,lat)),land]).reduce((a,b)=>b[0][2]*side>a[0][2]*side?b:a);
  ctx.save();ctx.resetTransform();const inside=ctx.isPointInPath(path,cx+q[0]*r,cy-q[1]*r,'evenodd');ctx.restore();
  if(inside!==!!land){path.moveTo(cx+r,cy);path.arc(cx,cy,r,0,7);path.closePath()}
  return path;
}
let rings=null;
const landRings=()=>rings??=STEINER.land.map(r=>Array.from({length:r.length/2},(_,i)=>onSphere(r[2*i]/10,r[2*i+1]/10)));
/** Sea and land of one half, in the colours of paintHalves. */
function paintShapes(ctx,m,near,cx,cy,r){
  const land=landPath(ctx,m,near,cx,cy,r),sea=new Path2D(land);sea.moveTo(cx+r,cy);sea.arc(cx,cy,r,0,2*Math.PI);
  ctx.fillStyle=rgba(colours.sea,near?.32:.2);ctx.fill(sea,'evenodd');
  ctx.fillStyle=rgba(colours.land,near?.5:.16);ctx.fill(land,'evenodd');
}
/** The night and the darker edge of the ball. The Sun stands still to the left of the reader while the Earth turns, so this
    picture changes only with the date and the tilt; it is smooth, and a small one is enough. */
let shade=null;
function paintNight(ctx,pitch,cx,cy,r){
  const key=[pitch.toFixed(4),mine.sun,colours.dark].join(),N=192;
  if(shade?.key!==key){
    shade??=document.createElement('canvas');shade.key=key;shade.width=shade.height=N;
    const x=shade.getContext('2d'),im=x.createImageData(N,N),D=im.data,C=Math.cos(pitch),S=Math.sin(pitch),a=-35*Math.PI/180;
    const h=Math.cos(mine.sun)*Math.cos(a),up=Math.sin(mine.sun),sun=[Math.cos(mine.sun)*Math.sin(a),up*C-h*S,up*S+h*C],deep=colours.dark?.6:.44;
    for(let j=0,o=0;j<N;j++)for(let i=0;i<N;i++,o+=4){
      // one pixel past the edge as well: the clip below cuts it sharp
      let u=(i+.5)*2/N-1,v=1-(j+.5)*2/N;const q=Math.hypot(u,v),over=Math.max(1,q);if(q>1.05)continue;u/=over;v/=over;
      const z=Math.sqrt(Math.max(0,1-u*u-v*v)),k=Math.max(0,Math.min(1,(.08-(u*sun[0]+v*sun[1]+z*sun[2]))/.3));
      D[o]=8;D[o+1]=20;D[o+2]=52;D[o+3]=255*Math.min(.8,deep*k*k*(3-2*k)+.2*(1-z)**2)}
    x.putImageData(im,0,0)}
  ctx.save();ctx.beginPath();ctx.arc(cx,cy,r,0,7);ctx.clip();ctx.imageSmoothingQuality='high';ctx.drawImage(shade,cx-r,cy-r,2*r,2*r);ctx.restore();
}

// ---- The controls under the globe
const by=id=>document.getElementById(id);
/** Turns the globe so that these places are in front, a little before the middle: it goes on turning by itself. */
function face(places){
  const v=places.map(p=>onSphere(p.lon,p.lat)).reduce((a,b)=>a.map((x,i)=>x+b[i]),[0,0,0]),flat=Math.hypot(v[0],v[1]);if(Math.hypot(flat,v[2])<.05)return;
  const lon=Math.atan2(v[1],v[0])+.2;earth.yaw=Math.atan2(-Math.cos(lon),-Math.sin(lon));earth.pitch=Math.max(-.65,Math.min(.65,Math.atan2(v[2],flat)));
}
const button=(text,title,click)=>{const b=document.createElement('button');b.type='button';b.textContent=text;b.title=title;b.setAttribute('aria-label',title);b.addEventListener('click',click);return b};
/** The controls, the drawing and, after a change by the reader, the address. Names go in as text, never as HTML. */
function showMine(changed){
  mine.net={cities:mine.places,pts:mine.places.map(p=>onSphere(p.lon,p.lat)),edges:[]};
  mine.sun=sunLatitude(mine.date||today());
  by('places').replaceChildren(...mine.places.map(p=>{const li=document.createElement('li');
    li.append(p[lang],button('×',`${t.remove} ${p[lang]}`,()=>{mine.places=mine.places.filter(q=>q!==p);mine.more=false;showMine(true)}));return li}));
  const notes=mine.missing.map(word=>{const p=document.createElement('p'),near=closest(word);p.append(`${t.missing} «${word}». `);
    if(near.length)p.append(t.maybe+' ',...near.map(c=>button(c.cc?`${c[lang]} (${countryName(c.cc,lang)})`:c[lang],t.add,()=>{mine.missing=mine.missing.filter(w=>w!==word);if(!known(c)&&mine.places.length<LIMIT)mine.places.push(c);face([c]);showMine(true)})));
    else p.append(t.byPoint);return p});
  for(const text of[mine.more&&t.more,mine.badDate&&`${t.badDate} «${mine.badDate}».`,mine.noList&&t.noList])if(text){const p=document.createElement('p');p.textContent=text;notes.push(p)}
  by('notes').replaceChildren(...notes);
  by('day').value=mine.date||today();by('today').disabled=!mine.date;by('copy').textContent=t.copy;
  if(changed)history.replaceState(null,'',linkTo());
  earth.paint();
}
/** Copies the text; false where the browser does not allow it. */
const copyText=async(text,b,done)=>{try{await navigator.clipboard.writeText(text);b.textContent=done;return true}catch(e){return false}};
/** The buttons of the prompts for AI chats in #about; where copying is not allowed, the text gets selected. */
function copyPrompts(){document.querySelectorAll('.prompt').forEach(p=>{p.querySelector('button')?.remove();const text=p.textContent.trim();
  p.append(button(t.copyPrompt,t.copyPrompt,async e=>{if(!await copyText(text,e.target,t.copied))getSelection().selectAllChildren(p)}))})}
/** The picture as it is now, on the background of the page, without the empty sides of a wide window. */
function savePicture(){
  const cv=earth.cv,w=Math.min(cv.width,Math.round(cv.height*1.4)),out=document.createElement('canvas');out.width=w;out.height=cv.height;
  const x=out.getContext('2d');x.fillStyle=rgba(colours.bg,1);x.fillRect(0,0,w,cv.height);x.drawImage(cv,(w-cv.width)/2,0);
  out.toBlob(b=>{const a=document.createElement('a');a.href=URL.createObjectURL(b);a.download='globe.png';a.click();setTimeout(()=>URL.revokeObjectURL(a.href),1e4)},'image/png');
}
async function startMine(){
  const asked=query.get('date');if(asked)isDate(asked)?mine.date=asked:mine.badDate=asked.slice(0,40);
  const fit=()=>root.style.setProperty('--head',document.querySelector('.krm-head').offsetHeight+'px');fit();addEventListener('resize',fit);
  by('add').addEventListener('submit',e=>{e.preventDefault();const field=by('city');mine.missing=[];const added=addPlaces(field.value);if(added.length)face(added);if(added.length||!mine.missing.length)field.value='';showMine(true)});
  by('city').addEventListener('input',e=>{const n=norm(e.target.value);by('names').replaceChildren(...(n.length<2?[]:LIST.filter(p=>p.names.some(x=>x.startsWith(n))).slice(0,8)).map(p=>new Option(find(p[lang])===p?p[lang]:`${p[lang]} (${p.cc})`)))});
  by('day').addEventListener('change',e=>{mine.badDate='';mine.date=isDate(e.target.value)&&e.target.value!==today()?e.target.value:'';showMine(true)});
  by('today').addEventListener('click',()=>{mine.date='';showMine(true)});
  by('copy').addEventListener('click',async()=>{const link=location.origin+location.pathname+linkTo(),b=by('copy');
    if(!await copyText(link,b,t.copied)){const f=by('link');f.hidden=false;f.value=link;f.select()}});
  by('save').addEventListener('click',savePicture);
  showMine();
  try{const r=await fetch('cities.txt');if(!r.ok)throw r.status;readList(await r.text())}catch(e){mine.noList=true}
  addPlaces(query.get('cities'));if(mine.places.length)face(mine.places);showMine();
}
