// The code under the interactive pages (site/projects/code-tabs.js, code-pictures.js), run as a reader would run it:
//
//   node scripts/check-code-tabs.js WORK_DIR
//
// WORK_DIR is an empty folder where "npm install th-tool" was done; th-tool, python (with "pip install th-tool") and jbang are on
// the PATH. Every picture is made four times, by bash, JBang, Python and Node.js, and all four must be the same. Names that try
// to end their string, as a link made by somebody else could have them, must come out as names. The files stay in WORK_DIR.
const fs=require('fs'),path=require('path'),{execFile}=require('child_process');
const tabs=require('../site/projects/code-tabs.js'),make=require('../site/projects/code-pictures.js');
const work=path.resolve(process.argv[2]||'.');

const oslo={name:'Осло',lat:59.91,lon:10.75},own=name=>({name,lat:10,lon:20});
const EVIL=`'"\`; touch PWNED; $(touch PWNED) \\ \${1+1} __\${1+1}__ """ %PATH% !x </b>`;
const chain={span:28,rise:0,length:37},cases={
  'globe-day':make.globe([oslo,{name:'Нью-Йорк',lat:40.71,lon:-74.01}],'2027-06-21'),
  'globe-plain':make.globe([oslo,{name:'Honolulu',lat:21.31,lon:-157.86}],''),
  'globe-empty':make.globe([],'2027-06-21'),
  'globe-names':make.globe([own("Xi'an"),{...own('L’Aquila 7'),lat:-10},{...own('X'),lat:40},{...own('new Москва 🌍'),lat:-40}],''),
  'globe-evil':make.globe([own(EVIL)],''),
  tunnels:make.tunnels([oslo,{name:'Tokyo',lat:35.68,lon:139.69},{name:'Sydney',lat:-33.87,lon:151.21},{name:'Rio',lat:-22.91,lon:-43.17}]),
  cube:make.cube(),
  gorge:make.hanging({scene:'gorge',...chain,links:9,curve:true}),
  'gorge-smooth':make.hanging({scene:'gorge',...chain,links:0}),
  'gorge-taut':make.hanging({scene:'gorge',span:28.004,rise:9.996,length:Math.hypot(28.004,9.996)*1.0005,links:41}),
  river:make.hanging({scene:'river',span:68,rise:4,length:73}),
  ropeway:make.hanging({scene:'ropeway',span:700,rise:160,length:750,curve:true}),
  'bridge-low':make.hanging({scene:'bridge',span:1360,towers:100,curve:true}),
  bridge:make.hanging({scene:'bridge',span:560,towers:520}),
  fan:make.hanging({scene:'stays',span:1120}),
  harp:make.hanging({scene:'stays',span:1120,harp:true}),
  triangle:make.triangle([3,4,5]),
  'triangle-120':make.triangle([1.9319,.5176,1.5]),
  'triangle-tiny':make.triangle([3e-8,4e-8,5e-8]),
  'bell-square':make.bells()[0],
  'bell-disc':make.bells()[1]};

const run=(command,args,cwd)=>new Promise(done=>execFile(command,args,{cwd,maxBuffer:1e8,timeout:120000},(error,out,err)=>done({error:error&&(err||String(error)),out})));
async function one(name,item,tab){
  const dir=path.join(work,'made',name,tab.id);fs.mkdirSync(dir,{recursive:true});
  const code=tabs.codeOf(tab.id,item);let result;
  if(tab.id==='bash')result=await run('bash',['-c',code],dir);
  else{const file=tab.file(item),[command,...args]=tab.run(file).split(' ');fs.writeFileSync(path.join(dir,file),code);result=await run(command,args,dir)}
  if(result.error)return{error:result.error.slice(-1500)};
  const pwned=fs.readdirSync(dir).includes('PWNED');if(pwned)return{error:'a command from a name was run'};
  return{text:item.text?result.out.trim():fs.readFileSync(path.join(dir,item.file+'.svg'),'utf8').trim()};
}
(async()=>{
  let failed=0;const jobs=Object.entries(cases);
  const worker=async()=>{for(let job;job=jobs.shift();){
    const[name,item]=job,found=await Promise.all(tabs.TABS.map(t=>one(name,item,t))),bad=[];
    found.forEach((f,i)=>{const id=tabs.TABS[i].id;if(f.error)bad.push(`${id}: ${f.error}`);else if(f.text!==found[0].text)bad.push(`${id}: not the same as bash`);
      else if(!item.text&&!f.text.startsWith('<svg'))bad.push(`${id}: no SVG`)});
    if(bad.length){failed++;console.log(`::error::${name}: `+bad.join('\n'))}else console.log(`${name}: ${item.text?found[0].text:Math.round(found[0].text.length/1024)+' KB'}, the same from ${tabs.TABS.map(t=>t.name).join(', ')}`)}};
  await Promise.all([worker(),worker(),worker()]);
  // a picture draws its letters as shapes, so the names are read back as text
  for(const name of[EVIL,"Xi'an",'L’Aquila 7',"d'07",'new Москва 🌍','東京']){const{out,error}=await run('bash',['-c',`th-tool eval "'${tabs.plain(name)}'"`],work);
    if(error||out!==name+'\n'){failed++;console.log(`::error::the name ${name} came out as ${out}${error||''}`)}}
  if(failed)process.exitCode=1;
})();
