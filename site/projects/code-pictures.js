// What the interactive pages show, told to th-tool (core-utils): the items of code-tabs.js, from the choices of the reader.
// Each function takes the state of its page and gives one picture. The checks run the code of all of them:
// scripts/check-code-tabs.js. After a change of core-utils or of a drawing look at both pictures side by side.
const codePictures=(()=>{
const round=(x,n=2)=>+x.toFixed(n),wrap=lon=>lon-360*Math.round(lon/360);
const HAND={ru:'SVG вращается сам, рукой его не повернуть.',en:'The SVG turns by itself, not by hand.'};
const note=(ru,en)=>({ru:ru.replace('HAND',HAND.ru),en:en.replace('HAND',HAND.en)});

/** The reader's cities [{name, lat, lon}] on a day (YYYY-MM-DD) or without one: steiner3d.html?cities=… The names on the page
    may be in letters that core-utils has no outlines for (other): Chinese, Arabic. */
function globe(places,day,other){
  const rad=Math.PI/180,sum=[0,0,0];
  for(const p of places){const c=Math.cos(p.lat*rad);sum[0]+=c*Math.cos(p.lon*rad);sum[1]+=c*Math.sin(p.lon*rad);sum[2]+=Math.sin(p.lat*rad)}
  const flat=Math.hypot(sum[0],sum[1]),seen=Math.hypot(flat,sum[2])>.05,lon=Math.atan2(sum[1],sum[0])/rad;
  const calls=places.map(p=>['place',p.name,p.lat,p.lon]);
  // the cities in front in the first frame, as face() of my-cities.js does: from the orbit the middle of the disc has sunrise
  if(day){const hour=((Math.round(6-(lon-6)/15)%24)+24)%24;calls.push(['fromOrbit',day+(seen?`T${String(hour).padStart(2,'0')}:00`:'')])}
  else if(seen)calls.push(['center',Math.round(Math.max(-37,Math.min(37,Math.atan2(sum[2],flat)/rad))),Math.round(wrap(lon+11))]);
  calls.push(['transparent',.5],['tropics'],['rollingTube'],['spin']);
  const say=(ru,en)=>note(ru+(other?' Рисует th-tool пока только латиницу и кириллицу, поэтому города здесь названы на языке страницы.':''),en+(other?' So far th-tool draws Latin and Cyrillic letters only, so the cities here have their names in the language of the page.':''));
  return{file:'globe',java:'CuGlobe',from:'globe',calls,name:{ru:'Глобус',en:'Globe'},
    note:day?say('HAND Буквы и цвета у th-tool свои, названий океанов и значка Солнца нет, зато в углу написаны дата и время.','HAND The letters and colours are those of th-tool, without the names of the oceans and the sign of the Sun, but with the date and time in the corner.')
      :say('HAND Буквы и цвета у th-tool свои, названий океанов нет.','HAND The letters and colours are those of th-tool, without the names of the oceans.')};
}
/** The shortest network of tunnels between cities: steiner3d.html. */
function tunnels(places){return{file:'tunnels',java:'CuGlobe',from:'globe',name:{ru:'Глобус с тоннелями',en:'Globe with tunnels'},
  calls:[...places.map(p=>['place',p.name,p.lat,p.lon]),['network'],['shadows'],['center',25,-20],['transparent',.75],['tropics'],['rollingTube'],['zeroMeridian'],['spin']],
  note:note('Сеть th-tool находит сам, впишите свои города, от 2 до 10. HAND Названий океанов, ядра Земли и лампы на нём нет.','th-tool finds the network itself: put in your own cities, 2 to 10. HAND It has no names of oceans, no core of the Earth and no lamp.')}}
/** The shortest network of the corners of a cube: steiner3d.html. CuSpace takes the one that has the number 10 there. */
const cube=()=>({file:'cube',java:'CuSpace',from:'space',name:{ru:'Куб',en:'Cube'},calls:[['cube'],['network'],['spin']],
  note:note('Сеть th-tool находит сам. Из 12 одинаково коротких он рисует ту, у которой на странице номер 10. HAND','th-tool finds the network itself. Of the 12 equally short ones it draws the one with the number 10 on the page. HAND')});

/** A chain or a bridge: hanging-chain/demo.html. The lengths are in metres. */
function hanging({scene,span,rise,length,links,curve,towers,harp}){
  const size={ru:' Картинка всегда 640 × 360, поэтому масштаб у неё свой.',en:' The picture is always 640 × 360, so it has its own scale.'},item={file:'chain',java:'CuChain',name:{ru:'',en:''}};
  const say=(ru,en)=>({ru:ru+size.ru,en:en+size.en});
  if(scene==='bridge')return{...item,file:'bridge',from:'suspension',calls:[['span',round(span)],['sag',round(towers)],...(curve?[['parabola']]:[]),['svg']],
    note:say('Стрелок с силами на ней нет.'+(curve?' В th-tool .parabola() добавляет вторую кривую: у моста это цепная линия.':''),'It has no arrows of the forces.'+(curve?' In th-tool .parabola() adds the other curve: for a bridge it is the catenary.':''))};
  if(scene==='stays')return{...item,file:'bridge',from:'cableStayed',calls:[['span',round(span)],['stays',harp?'harp':'fan',12],['svg']],
    note:say('Высоту башен th-tool выбирает сам, около четверти пролёта. Стрелок с силами нет.','th-tool chooses the height of the towers itself, about a quarter of the span. It has no arrows of the forces.')};
  const look=scene==='gorge'?'chain':'rope',place={gorge:'gorge',river:'river',ropeway:'valley'}[scene];
  // rounded up: a chain shorter than the straight line would be refused
  const d=round(span),v=round(rise),L=Math.max(Math.ceil(length*1000)/1000,Math.ceil(Math.hypot(d,v)*1.0003*1000)/1000);
  return{...item,from:'chain',calls:[['span',d],['rise',v],['length',L],['look',look],['scene',place],...(place==='valley'?[['cabins',3]]:[]),...(links?[['links',links]]:[]),...(curve?[['parabola']]:[]),['svg']],
    note:say('Стрелок с силами на ней нет, а с .marks() появятся отметки a, s и h.','It has no arrows of the forces; .marks() adds the marks a, s and h.')};
}
/** The length of the shortest network of a triangle with the sides BC, CA, AB: torricelli/demo.html. There is no builder of
    the drawing itself in core-utils. */
function triangle([a,b,c]){const x=(b*b+c*c-a*a)/(2*c),y=Math.sqrt(Math.max(0,b*b-x*x)),n=Math.max(4,6-Math.floor(Math.log10(c)));
  return{file:'torricelli',text:true,java:'CuSteiner',from:'steiner',with:[[[0,0],[round(c,n),0],[round(x,n),round(y,n)]]],calls:[],name:{ru:'',en:''},
    note:note('Это длина сети через точку T и длина двух коротких сторон, как на странице; в скобках координаты вершин A, B и C. Сам чертёж th-tool пока не рисует: для него есть кнопка «Сохранить картинку».','This is the length of the network through T and of the two short sides, as on the page; in the brackets are the coordinates of the vertices A, B and C. th-tool cannot make the drawing itself yet: use the button “Save the picture”.')}}
/** The two Gaussian bells: gauss-integral/demo.html. */
const bells=()=>{const bell={java:'CuSurface',from:'surface',with:['e^(-(x^2+y^2)/2)'],note:note('HAND Звуков в th-tool нет.','HAND th-tool has no sounds.')};
  return[{...bell,file:'bell',calls:[['square',-3,3],['spin']],name:{ru:'На квадрате',en:'On a square'}},
    {...bell,file:'bell',calls:[['disc',3.385],['spin']],name:{ru:'На круге',en:'On a disc'}}]};
return{globe,tunnels,cube,hanging,triangle,bells};
})();
if(typeof module==='object')module.exports=codePictures;
