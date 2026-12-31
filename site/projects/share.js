// What the interactive pages share: copying a text, the copy buttons of the prompts for AI chats, saving a picture.
// The look is in share.css. Loaded before the page's own scripts.
/** Copies the text and says so on the button; false where the browser does not allow it. */
const copyText=async(text,b,done)=>{try{await navigator.clipboard.writeText(text);b.textContent=done;return true}catch(e){return false}};
/** A button in every .prompt that copies its text; where copying is not allowed, the text gets selected. Again after a change of language. */
function copyPrompts(copy,copied){document.querySelectorAll('.prompt').forEach(p=>{p.querySelector('button')?.remove();
  const text=p.textContent.trim(),b=document.createElement('button');b.type='button';b.textContent=copy;p.append(b);
  b.addEventListener('click',async()=>{if(!await copyText(text,b,copied))getSelection().selectAllChildren(p)})})}
/** Gives the reader a file. */
function saveFile(blob,name){const a=document.createElement('a');a.href=URL.createObjectURL(blob);a.download=name;a.click();setTimeout(()=>URL.revokeObjectURL(a.href),1e4)}
