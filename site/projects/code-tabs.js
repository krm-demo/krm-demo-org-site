// "The same picture from code" under an interactive page: tabs with bash, JBang, Python and Node.js, each with the code that
// makes what the reader sees now with th-tool (core-utils). A page calls showCode(lang, items) after every change.
//
// An item is one picture: {name: {ru, en}, file: 'globe', java: 'CuGlobe', from: 'globe', calls: [['place', 'Oslo', 59.9, 10.7]],
// note: {ru, en}}: cu.globe().place('Oslo', 59.9, 10.7) in th-tool, CuGlobe.globe().place("Oslo", 59.9, 10.7) in Java. An
// argument is a string, a number or a list of points. With text: true the result is printed, not saved as FILE.svg.
//
// A name may come from a link that somebody else made, and the code is there to be copied into a terminal. So in a string
// only letters, digits and the signs of PLAIN stay as they are; anything else (quotes, $, `, \, _, %) is written by its number,
// which th-tool and Java read back. So no name can end its string, in any shell or language. The page gets the code as text.
// The checks: scripts/check-code-tabs.js. The look: code-tabs.css.
const codeTabs=(()=>{
const PLAIN=/[^\p{L}\p{M}\p{N} .,:()+^\/-]/gu;
/** The inside of a string for th-tool and Java alike: \047 for ', \u2019 for ’. Without control characters. */
const plain=s=>s.replace(/\p{Cc}/gu,'').replace(PLAIN,c=>[...Array(c.length).keys()].map(i=>{const n=c.charCodeAt(i);
  return n<256?'\\'+n.toString(8).padStart(3,'0'):'\\u'+n.toString(16).padStart(4,'0')}).join(''));
const number=x=>{if(!Number.isFinite(x))throw new Error('not a number: '+x);const s=String(x);return/e/.test(s)?x.toFixed(20).replace(/\.?0+$/,''):s};
/** An argument for th-tool (quote ', lists {…}) or for Java (quote ", List.of(…)). */
const argument=(x,java)=>Array.isArray(x)?(java?'List.of(':'{')+x.map(y=>argument(y,java)).join(', ')+(java?')':'}')
  :typeof x==='string'?(java?`"${plain(x)}"`:`'${plain(x)}'`):number(x);
/** The expression, one call a line. */
const chain=(item,java)=>(java?item.java:'cu')+`.${item.from}(${(item.with||[]).map(x=>argument(x,java)).join(', ')})`
  +item.calls.map(([name,...args])=>`\n  .${name}(${args.map(x=>argument(x,java)).join(', ')})`).join('');

const INSTALL='https://github.com/krm-demo/core-utils/blob/main/th-tool/README.md#install';
/** For each tab: its name, how to install, how to run, the file, and the code: what stands before the expression, the expression, what follows. */
const TABS=[
 {id:'bash',name:'bash',install:()=>'brew install krm-demo/native/th-tool',more:INSTALL,
  code:i=>[i.text?'th-tool eval "':`th-tool eval --output ${i.file}.svg "`,chain(i),'"']},
 {id:'jbang',name:'JBang',install:()=>'curl -Ls https://sh.jbang.dev | bash -s - app setup',more:'https://www.jbang.dev/download/',
  file:i=>i.file[0].toUpperCase()+i.file.slice(1)+'.java',run:f=>'jbang '+f,
  code:i=>{const name=i.file[0].toUpperCase()+i.file.slice(1),deep=chain(i,true).replace(/\n/g,'\n    ');
    return[`///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 21+
//DEPS io.github.krm-demo:core-utils:RELEASE

import org.krmdemo.core.${i.text?'math':'plot'}.${i.java};
import ${i.text?'java.util.List':'java.nio.file.*'};

class ${name} {
  public static void main(String... args) throws Exception {
    ${i.text?'System.out.println(':`Files.writeString(Path.of("${i.file}.svg"), `}`,deep,`);
  }
}`]}},
 {id:'python',name:'Python',install:()=>'pip install th-tool',more:'https://pypi.org/project/th-tool/',file:i=>i.file+'.py',run:f=>'python '+f,
  code:i=>['import th_tool as th\n\n'+(i.text?'print(th.eval("""':`th.run("eval", "--output", "${i.file}.svg", """`),chain(i).replace(/\\/g,'\\\\'),i.text?'""").text)':'""")']},
 {id:'node',name:'Node.js',install:()=>'npm install th-tool',more:'https://www.npmjs.com/package/th-tool',file:i=>i.file+'.mjs',run:f=>'node '+f,
  code:i=>[i.text?'import { evaluateSync } from "th-tool";\n\nconsole.log(evaluateSync(`':`import { runSync } from "th-tool";\n\nrunSync(["eval", "--output", "${i.file}.svg", \``,chain(i).replace(/\\/g,'\\\\'),i.text?'`).text);':'`]);']}];

const WORDS={
 ru:{title:'Такая же картинка из кода',titleText:'Те же числа из кода',lead:'Вызов везде один и тот же, он выделен цветом: одно выражение для <a>th-tool</a>. Меняется только обёртка, а в Java ещё и кавычки. Код повторяет то, что вы выбрали на странице.',
  tabs:'Язык',which:'Картинка',once:'Установить один раз',other:'другие способы',copy:'Скопировать',copied:'Скопировано',
  type:'Выполнить в терминале:',
  save:(f,r)=>['Сохраните как ',f,' и запустите: ',r],out:(i)=>i.text?'Ответ печатается в терминал.':['Получится файл ',i.file+'.svg','.'],
  shell:['Для macOS и Linux. Если есть JBang, ставить ничего не нужно: вместо ','th-tool',' напишите ','jbang th-tool@krm-demo/core-utils','.']},
 en:{title:'The same picture from code',titleText:'The same numbers from code',lead:'The call is the same everywhere, it is in colour: one expression for <a>th-tool</a>. Only the wrapping differs, and in Java the quotes. The code follows what you have chosen on the page.',
  tabs:'Language',which:'Picture',once:'Install once',other:'other ways',copy:'Copy',copied:'Copied',
  type:'Run in a terminal:',
  save:(f,r)=>['Save it as ',f,' and run: ',r],out:(i)=>i.text?'The answer is printed in the terminal.':['It writes the file ',i.file+'.svg','.'],
  shell:['For macOS and Linux. With JBang there is nothing to install: instead of ','th-tool',' write ','jbang th-tool@krm-demo/core-utils','.']}};

/** The whole text of a tab for an item. */
const codeOf=(id,item)=>TABS.find(t=>t.id===id).code(item).join('')+'\n';
return{TABS,WORDS,codeOf,plain};
})();
if(typeof module==='object')module.exports=codeTabs;

/** Shows the code of these pictures under the page, or changes it. Nothing inside an article's frame. */
const showCode=(()=>{
  if(typeof document==='undefined')return()=>{};
  const inside=window!==window.parent||new URLSearchParams(location.search).has('embed'),{TABS,WORDS}=codeTabs;
  let tab='bash',which=0,lang='en',items=[],host=null,drawn='',shown='';
  try{const kept=localStorage.getItem('code-tab');if(TABS.some(t=>t.id===kept))tab=kept}catch(e){}
  const el=(name,attrs={},...inner)=>{const e=document.createElement(name);for(const[k,v]of Object.entries(attrs))e.setAttribute(k,v);e.append(...inner);return e};
  /** Words and, at the odd places, code. */
  const mixed=parts=>[].concat(parts).map((x,i)=>i%2?el('code',{},x):x);
  /** Code with a button that copies it. */
  function block(parts,label){
    const pre=el('pre',{tabindex:0,'aria-label':label},...parts),b=el('button',{type:'button'},WORDS[lang].copy);
    b.addEventListener('click',async()=>{try{await navigator.clipboard.writeText(pre.textContent);b.textContent=WORDS[lang].copied}catch(e){getSelection().selectAllChildren(pre)}});
    return el('div',{class:'code-block'},pre,b)}
  /** A row of buttons, one chosen: tabs, moved through with the arrow keys. */
  function row(role,label,names,chosen,choose){
    const list=el('div',{role:'tablist',class:'code-'+role,'aria-label':label},...names.map((name,i)=>{
      const b=el('button',{type:'button',role:'tab',id:`code-${role}-${i}`,'aria-controls':'code-panel','aria-selected':i===chosen,tabindex:i===chosen?0:-1},name);b.addEventListener('click',()=>choose(i));return b}));
    list.addEventListener('keydown',e=>{const to={ArrowRight:chosen+1,ArrowLeft:chosen-1,Home:0,End:names.length-1}[e.key];if(to===undefined)return;
      e.preventDefault();const next=(to+names.length)%names.length;choose(next);document.getElementById(`code-${role}-${next}`).focus()});
    return list}
  function draw(){
    const key=JSON.stringify([lang,tab,which,items]);if(key===drawn)return;drawn=key;
    host??=document.getElementById('code');if(!host)return;
    if(which>=items.length)which=0;
    const w=WORDS[lang],item=items[which],t=TABS.find(x=>x.id===tab),[before,call,after]=t.code(item);
    const lead=el('p');lead.innerHTML=w.lead;const link=lead.querySelector('a');link.href='https://github.com/krm-demo/core-utils/blob/main/docs/th-tool-everywhere.md';
    const text=[block([before,el('b',{},call),after],t.name)];
    text.unshift(el('p',{},...mixed(t.file?w.save(t.file(item),t.run(t.file(item))):w.type)));
    const again=el('div',{},
      el('h2',{},item.text?w.titleText:w.title),lead,
      ...(items.length>1?[row('which',w.which,items.map(i=>i.name[lang]),which,i=>{which=i;draw()})]:[]),
      row('tabs',w.tabs,TABS.map(x=>x.name),TABS.indexOf(t),i=>{tab=TABS[i].id;try{localStorage.setItem('code-tab',tab)}catch(e){}draw()}),
      el('div',{role:'tabpanel',id:'code-panel','aria-labelledby':'code-tabs-'+TABS.indexOf(t)},
        el('p',{},w.once+' (',el('a',{href:t.more},w.other),'):'),block([t.install()],w.once),
        ...(tab==='bash'?[el('p',{class:'code-note'},...mixed(w.shell))]:[]),
        ...text,
        el('p',{},...mixed(w.out(item))),el('p',{class:'code-note'},item.note[lang])));
    // the reader's scroll inside a long line and the focus stay where they are while the picture changes
    const at=host.contains(document.activeElement)&&document.activeElement.id;
    host.replaceChildren(...again.childNodes);if(at)document.getElementById(at)?.focus({preventScroll:true});
  }
  let waits=0;
  return(l,list)=>{if(inside)return;lang=l;items=list;const now=JSON.stringify([l,list]);if(now===shown)return;shown=now;clearTimeout(waits);waits=setTimeout(draw,drawn?150:0)};
})();
