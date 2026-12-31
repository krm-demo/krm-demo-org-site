// The reader's own cities on the globe of steiner3d.html: ?cities=Kharkiv,Mallorca,New+York&date=2026-12-30&lang=en. The
// home page leads here from krm-demo.org/?cities=…, the short link that the rule gives.
// The rule of the link is written for people in steiner3d.html (#about) and for AI chats in site/llms.txt: change them together.
// Without "cities" in the address nothing here runs. Loaded before the page's own script, whose names it uses when it draws.
// The places come from cities.txt (scripts/cities.js). Nothing is sent anywhere: the browser finds and draws them.
// The names on the globe can be in a language that the page itself does not speak: &labels=ja. The names of each such
// language are a file of their own, read when it is chosen: line by line those of cities.txt.
const LIMIT=20;
/** A language of the names: what it calls itself, its file (whole, for scripts/fingerprint.js), the oceans in the order of
    OCEANS. Russian and English are in cities.txt and in TEXT of the page. */
const LABELS={
  ru:['Русский'],en:['English'],
  zh:['中文','cities-zh.txt',['太平洋','大西洋','印度洋','北冰洋','南冰洋']],
  hi:['हिन्दी','cities-hi.txt',['प्रशांत महासागर','अटलांटिक महासागर','हिंद महासागर','आर्कटिक महासागर','दक्षिणी महासागर']],
  es:['Español','cities-es.txt',['Océano Pacífico','Océano Atlántico','Océano Índico','Océano Ártico','Océano Antártico']],
  ar:['العربية','cities-ar.txt',['المحيط الهادئ','المحيط الأطلسي','المحيط الهندي','المحيط المتجمد الشمالي','المحيط الجنوبي']],
  fr:['Français','cities-fr.txt',['Océan Pacifique','Océan Atlantique','Océan Indien','Océan Arctique','Océan Austral']],
  bn:['বাংলা','cities-bn.txt',['প্রশান্ত মহাসাগর','আটলান্টিক মহাসাগর','ভারত মহাসাগর','উত্তর মহাসাগর','দক্ষিণ মহাসাগর']],
  pt:['Português','cities-pt.txt',['Oceano Pacífico','Oceano Atlântico','Oceano Índico','Oceano Ártico','Oceano Antártico']],
  id:['Indonesia','cities-id.txt',['Samudra Pasifik','Samudra Atlantik','Samudra Hindia','Samudra Arktik','Samudra Selatan']],
  de:['Deutsch','cities-de.txt',['Pazifischer Ozean','Atlantischer Ozean','Indischer Ozean','Arktischer Ozean','Südlicher Ozean']],
  ja:['日本語','cities-ja.txt',['太平洋','大西洋','インド洋','北極海','南極海']]};
/** The first part of the address with one of these names, or null. A chat may guess the name. */
const asked=(...names)=>{for(const[k,v]of new URLSearchParams(location.search))if(names.includes(k.toLowerCase()))return v;return null};
const askedCities=asked('cities','city','places','place','города','город');
const mine=askedCities===null?null:{places:[],missing:[],read:[],more:false,day:'',badDate:'',labels:'',badLabels:'',noNames:false,net:{cities:[],pts:[],edges:[]}};

// ---- The list of places, and finding one by its name
/** A name without case, accents, spaces and hyphens: "Нью Йорк" is "нью-йорк". */
const norm=s=>s.toLowerCase().normalize('NFD').replace(/[^\p{L}\p{N}]/gu,'');
let LIST=[];
const readList=text=>{LIST=text.trim().split('\n').map(line=>{const[en,ru,cc,lat,lon,also]=line.split('|');
  return{en,ru,cc,lat:+lat,lon:+lon,names:[norm(en),norm(ru)],also:also?also.split(',').map(norm):[]}})};
/** A name in the language of the names; the signs that go with a letter stay, in Hindi they are its vowels. */
const plainName=s=>s.toLowerCase().normalize('NFC').replace(/[^\p{L}\p{M}\p{N}]/gu,'');
/** The first, so the most populous, place of that name; its other names count when no place has it as its own, and then
    the names in the language of the names, in Japanese and Chinese also with the word "city": 東京都, 北京市. */
const find=(name,cc)=>{const n=norm(name),own=plainName(name),plain=own.replace(/^(..+)[市都]$/u,'$1'),here=p=>!cc||p.cc===cc;
  return n?LIST.find(p=>here(p)&&p.names.includes(n))||LIST.find(p=>here(p)&&p.also.includes(n))||LIST.find(p=>p.local&&here(p)&&(p.key===own||p.key===plain)):undefined};
// ---- The language of the names
/** The name of a place as it stands on the globe. */
const labelOf=p=>mine.labels?p[mine.labels]||p.local||p.en:p[lang];
const oceanNames=()=>!mine||!mine.labels?t.oceans:TEXT[mine.labels]?.oceans||LABELS[mine.labels][2];
/** Letters that lean, as the names of the oceans do, and that core-utils can draw: not those of these languages. */
const otherLetters=()=>!!mine&&['zh','hi','ar','bn','ja'].includes(mine.labels);
/** The language of the names from what a person or a chat may write: "ja", "ja-JP", "Japanese", "японский", "日本語". */
function readLabels(text){
  const s=norm(text),code=text.trim().toLowerCase().split(/[-_]/)[0];if(LABELS[code])return code;
  return Object.keys(LABELS).find(c=>norm(LABELS[c][0])===s||['en','ru'].some(l=>{try{return norm(new Intl.DisplayNames([l],{type:'language'}).of(c))===s}catch(e){return false}}))}
/** Reads the names of the chosen language into the list of places. The latest choice wins. */
async function loadNames(){
  const code=mine.labels,file=code&&LABELS[code][1];mine.noNames=false;for(const p of LIST){p.local='';p.key=''}
  if(!file)return;
  try{const r=await fetch(file);if(!r.ok)throw r.status;const names=(await r.text()).split('\n');
    if(mine.labels===code)LIST.forEach((p,i)=>{p.local=names[i];p.key=names[i]?plainName(names[i]):''})}
  catch(e){if(mine.labels===code)mine.noNames=true}
}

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
/** The place whose name differs by one letter, as a Russian case does: "Мальорку". Only for a longer name, and when all such places share one name. */
function almost(name){const n=norm(name),near=n.length<6?[]:LIST.filter(p=>[...p.names,...p.also].some(x=>Math.abs(x.length-n.length)<=1&&edits(n,x)===1));
  return near.length&&near.every(p=>p.en===near[0].en)?near[0]:undefined}
/** Names without commas, "Kharkiv Mallorca New York": the longest name first; undefined when a word is left over. */
function unglue(words){if(!words.length)return[];
  for(let n=Math.min(words.length,5);n;n--){const p=find(words.slice(0,n).join(' ')),rest=p&&unglue(words.slice(n));if(rest)return[p,...rest]}}
const known=p=>mine.places.some(q=>q.lat===p.lat&&q.lon===p.lon&&q.en===p.en);
/** Reads "Kharkiv, London (CA), Our house@50.10,36.40" into places; what cannot be found goes to mine.missing. */
function addPlaces(text){
  const added=[];let last=null;
  const add=p=>{if(known(p))return;if(mine.places.length>=LIMIT){mine.more=true;return}mine.places.push(p);added.push(p)};
  for(const m of text.replace(/[，、،؛；]/g,',').matchAll(/([^,;@]*)@\s*(-?\d+(?:\.\d+)?)\s*[,;\s]\s*(-?\d+(?:\.\d+)?)|[^,;]+/g)){
    const word=m[0].trim();if(!word)continue;
    if(m[2]!==undefined&&Math.abs(m[2])<=90&&Math.abs(m[3])<=180){
      const lat=+m[2],lon=+m[3],name=m[1].trim().slice(0,40)||`${lat}, ${lon}`;add({en:name,ru:name,lat,lon,own:true});last=null;continue}
    const[,name,where]=word.match(/^(.*?)\s*\(([^)]*)\)$/)||[,word];
    const p=find(name,where&&(country(where)||'?'));
    if(p){add(p);last=where?null:{word,p};continue}
    // "Paris, France" and "Washington, D.C.": the comma did not start a new place
    if(last){const cc=country(word),q=cc?find(last.word,cc):find(last.word+word);
      if(q){if(q!==last.p){const i=mine.places.indexOf(last.p);if(i>=0&&!known(q))mine.places[i]=q}last=null;continue}}
    last=null;
    const words=where?null:unglue(word.split(/\s+/)),close=where?undefined:almost(word);
    if(words)words.forEach(add);else if(close){add(close);mine.read.push([word.slice(0,60),close])}else mine.missing.push(word.slice(0,60));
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
  return'?cities='+mine.places.map(name).join(',')+(mine.day?'&date='+mine.day:'')+(mine.labels?'&labels='+mine.labels:'')+(query.has('lang')?'&lang='+lang:'');
}
const MONTHS=['янв','фев','мар','апр','ма[йя]','июн','июл','авг','сен','окт','ноя','дек'];
/** A day as YYYY-MM-DD, or "today", from what a person or a chat may write; undefined when it is no day. */
function readDay(text){
  const s=text.trim().toLowerCase();if(/^(today|now|сегодня|сейчас)$/.test(s))return'today';
  let d=s.match(/^(\d{4})[-./](\d\d?)[-./](\d\d?)/);if(d)d=[d[1],d[2],d[3]];
  if(!d){d=s.match(/^(\d\d?)\.(\d\d?)\.(\d{4})$/);if(d)d=[d[3],d[2],d[1]]}
  if(!d){const w=s.match(/^(\d\d?)\s+([а-я]+)\s+(\d{4})/),m=w?MONTHS.findIndex(x=>new RegExp('^'+x).test(w[2])):-1;if(m>=0)d=[w[3],m+1,w[1]]}
  if(!d&&/[a-z]{3}/.test(s)&&/\d{4}/.test(s)){const t=new Date(s);if(!isNaN(t))d=[t.getFullYear(),t.getMonth()+1,t.getDate()]}
  const iso=d&&[d[0],pad(d[1]),pad(d[2])].join('-');return iso&&isDate(iso)?iso:undefined}

// ---- The view on a day: from the Earth's orbit
// The eye is ahead of the Earth as it moves and looks back at it; the plane of the orbit is level, its north up. The Sun
// shines from the right, and in the middle of the disc it is sunrise. In June the north pole leans to the right, towards
// the Sun, in December to the left, in March away from the eye, in September towards it. Turning the globe by hand up or
// down tilts the eye about the line to the Sun, and so the light stays level.
const TILT=23.439*Math.PI/180;
/** How far the Sun has gone round the sky since the March equinox at noon (UTC) of that day: its ecliptic longitude, in radians. */
function sunLongitude(date){const n=(Date.parse(date+'T12:00Z')-Date.UTC(2000,0,1,12))/864e5,rad=Math.PI/180,g=(357.528+.9856003*n)*rad;
  return(280.46+.9856474*n+1.915*Math.sin(g)+.02*Math.sin(2*g))*rad}
/** The rows of the matrix (to the right, up, towards the eye) for a day, the turn of the Earth and the tilt of the eye. */
function orbitView(date,yaw,tilt){
  const L=sunLongitude(date),lean=Math.atan2(Math.sin(TILT)*Math.sin(L),Math.cos(TILT)),nod=Math.asin(-Math.sin(TILT)*Math.cos(L));
  const c=Math.cos(yaw),s=Math.sin(yaw),C=Math.cos(nod),S=Math.sin(nod),a=[c,-s,0],b=[S*s,S*c,C],e=[C*-s,C*-c,S];
  const mix2=(p,q,k)=>p.map((x,i)=>x*Math.cos(k)+q[i]*Math.sin(k));
  const right=mix2(a,b,lean),up=mix2(b,a,-lean);return[right,mix2(up,e,-tilt),mix2(e,up,tilt)]}
/** The day that is shown, or "" without one. */
const shownDay=()=>mine.day==='today'?today():mine.day;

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
/** The darker edge of the ball and, on a day, the night on its left half. The picture is smooth, a small one is enough. */
let shade=null;
function paintNight(ctx,cx,cy,r){
  const day=shownDay(),key=[!!day,colours.dark].join(),N=192;
  if(shade?.key!==key){
    shade??=document.createElement('canvas');shade.key=key;shade.width=shade.height=N;
    const x=shade.getContext('2d'),im=x.createImageData(N,N),D=im.data,deep=day?colours.dark?.6:.44:0;
    for(let j=0,o=0;j<N;j++)for(let i=0;i<N;i++,o+=4){
      // one pixel past the edge as well: the clip below cuts it sharp
      let u=(i+.5)*2/N-1,v=1-(j+.5)*2/N;const q=Math.hypot(u,v),over=Math.max(1,q);if(q>1.05)continue;u/=over;v/=over;
      const z=Math.sqrt(Math.max(0,1-u*u-v*v)),k=Math.max(0,Math.min(1,(.06-u)/.26));
      D[o]=8;D[o+1]=20;D[o+2]=52;D[o+3]=255*Math.min(.8,deep*k*k*(3-2*k)+.2*(1-z)**2)}
    x.putImageData(im,0,0)}
  ctx.save();ctx.beginPath();ctx.arc(cx,cy,r,0,7);ctx.clip();ctx.imageSmoothingQuality='high';ctx.drawImage(shade,cx-r,cy-r,2*r,2*r);ctx.restore();
}
/** A small sun at the right edge: where the light comes from. */
function paintSun(ctx,cx,cy,r){
  const x=cx+r*1.075,q=Math.max(3.5,r*.022);ctx.fillStyle=ctx.strokeStyle='#f5a300';ctx.lineWidth=Math.max(1.2,q*.3);ctx.lineCap='round';
  ctx.beginPath();ctx.arc(x,cy,q,0,7);ctx.fill();ctx.beginPath();for(let i=0;i<8;i++){const a=i*Math.PI/4,c=Math.cos(a),s=Math.sin(a);ctx.moveTo(x+c*q*1.5,cy+s*q*1.5);ctx.lineTo(x+c*q*2.1,cy+s*q*2.1)}ctx.stroke();
}

// ---- The controls under the globe
const by=id=>document.getElementById(id);
/** Turns the globe so that these places are in front, a little before the middle: it goes on turning by itself. On a day they are
    just past the middle, in the morning light, and the tilt is that of the day. */
function face(places){
  const v=places.map(p=>onSphere(p.lon,p.lat)).reduce((a,b)=>a.map((x,i)=>x+b[i]),[0,0,0]),flat=Math.hypot(v[0],v[1]);if(Math.hypot(flat,v[2])<.05)return;
  const lon=Math.atan2(v[1],v[0])+(mine.day?-.1:.2);earth.yaw=Math.atan2(-Math.cos(lon),-Math.sin(lon));earth.pitch=mine.day?0:Math.max(-.65,Math.min(.65,Math.atan2(v[2],flat)));
}
const button=(text,title,click)=>{const b=document.createElement('button');b.type='button';b.textContent=text;b.title=title;b.setAttribute('aria-label',title);b.addEventListener('click',click);return b};
/** The controls, the drawing and, after a change by the reader, the address. Names go in as text, never as HTML. */
function showMine(changed){
  mine.net={cities:mine.places,pts:mine.places.map(p=>onSphere(p.lon,p.lat)),edges:[]};
  const day=shownDay();earth.view=day?(yaw,tilt)=>orbitView(day,yaw,tilt):null;
  by('view').textContent=day?t.view(new Date(day+'T12:00Z').toLocaleDateString(lang,{day:'numeric',month:'long',year:'numeric',timeZone:'UTC'})):'';
  by('places').replaceChildren(...mine.places.map(p=>{const li=document.createElement('li');
    li.append(p[lang],button('×',`${t.remove} ${p[lang]}`,()=>{mine.places=mine.places.filter(q=>q!==p);mine.more=false;showMine(true)}));return li}));
  const notes=mine.missing.map(word=>{const p=document.createElement('p'),near=closest(word);p.append(`${t.missing} «${word}». `);
    if(near.length)p.append(t.maybe+' ',...near.map(c=>button(c.cc?`${c[lang]} (${countryName(c.cc,lang)})`:c[lang],t.add,()=>{mine.missing=mine.missing.filter(w=>w!==word);if(!known(c)&&mine.places.length<LIMIT)mine.places.push(c);face([c]);showMine(true)})));
    else p.append(t.byPoint);return p});
  for(const text of[...mine.read.map(([word,p])=>t.read(word,p[lang])),mine.more&&t.more,mine.badDate&&`${t.badDate} «${mine.badDate}».`,mine.badLabels&&`${t.badLabels} «${mine.badLabels}».`,mine.noList&&t.noList,mine.noNames&&t.noNames])if(text){const p=document.createElement('p');p.textContent=text;notes.push(p)}
  by('notes').replaceChildren(...notes);
  by('day').value=day;by('today').disabled=mine.day==='today';by('undated').disabled=!day;by('labels').replaceChildren(...[['',[t.labelsAsPage]],...Object.entries(LABELS)].map(([code,[name]])=>{const o=new Option(name,code,false,code===mine.labels);if(code)o.lang=code;return o}));by('copy').textContent=t.copy;
  if(changed)history.replaceState(null,'',linkTo());
  earth.label();earth.paint();if(LIST.length||mine.noList)code();
}
/** The picture as it is now, on the background of the page, without the empty sides of a wide window. */
function savePicture(){
  const cv=earth.cv,w=Math.min(cv.width,Math.round(cv.height*1.4)),out=document.createElement('canvas');out.width=w;out.height=cv.height;
  const x=out.getContext('2d');x.fillStyle=rgba(colours.bg,1);x.fillRect(0,0,w,cv.height);x.drawImage(cv,(w-cv.width)/2,0);
  out.toBlob(b=>saveFile(b,'globe.png'),'image/png');
}
async function startMine(){
  document.querySelectorAll('figcaption').forEach(e=>e.remove());   // they tell of the tunnels
  const day=asked('date','day','дата','день');if(day){mine.day=readDay(day)||'';if(!mine.day)mine.badDate=day.slice(0,40)}
  const labels=asked('labels','label','подписи');if(labels){mine.labels=readLabels(labels)||'';if(!mine.labels)mine.badLabels=labels.slice(0,40)}
  const fit=()=>root.style.setProperty('--head',document.querySelector('.krm-head').offsetHeight+'px');fit();addEventListener('resize',fit);
  by('add').addEventListener('submit',e=>{e.preventDefault();const field=by('city');mine.missing=[];mine.read=[];const added=addPlaces(field.value);if(added.length)face(added);if(added.length||!mine.missing.length)field.value='';showMine(true)});
  by('city').addEventListener('input',e=>{const n=norm(e.target.value);by('names').replaceChildren(...(n.length<2?[]:LIST.filter(p=>p.names.some(x=>x.startsWith(n))).slice(0,8)).map(p=>new Option(find(p[lang])===p?p[lang]:`${p[lang]} (${p.cc})`)))});
  const setDay=day=>{const other=!day!==!mine.day;mine.badDate='';mine.day=day;if(other)face(mine.places);showMine(true)};
  by('day').addEventListener('change',e=>setDay(isDate(e.target.value)?e.target.value:''));
  by('today').addEventListener('click',()=>setDay('today'));by('undated').addEventListener('click',()=>setDay(''));
  by('labels').addEventListener('change',async e=>{mine.labels=e.target.value;mine.badLabels='';await loadNames();showMine(true)});
  by('copy').addEventListener('click',async()=>{const link=location.origin+location.pathname+linkTo(),b=by('copy');
    if(!await copyText(link,b,t.copied)){const f=by('link');f.hidden=false;f.value=link;f.select()}});
  by('save').addEventListener('click',savePicture);
  showMine();
  try{const r=await fetch('cities.txt');if(!r.ok)throw r.status;readList(await r.text())}catch(e){mine.noList=true}
  await loadNames();
  addPlaces(askedCities);if(mine.places.length)face(mine.places);showMine();
}
