import { createPracticeSet } from "./lesson-data.js";
const list=document.getElementById("lesson-list");
const saved=()=>JSON.parse(localStorage.getItem("parrotyWebPractice")||"{}");
function render(){
 const done=saved();
 const cards=[
  {id:"starter",title:"Warm Greetings & Basics",desc:"Practise friendly greetings and simple introductions.",tag:"FOUNDATIONS",icon:"👋",minutes:4,xp:30},
  {id:"grammar",title:"Everyday Grammar",desc:"Build clear sentences with useful grammar patterns.",tag:"GRAMMAR",icon:"✍️",minutes:5,xp:35},
  {id:"mix",title:"Everyday English Mix",desc:"A fresh mix of vocabulary, grammar and real-life replies.",tag:"ENDLESS PRACTICE",icon:"🌱",minutes:5,xp:35}
 ];
 list.innerHTML=cards.map(c=>'<article class="lesson-card"><div class="lesson-icon">'+c.icon+'</div><div class="lesson-copy"><span class="lesson-tag">'+c.tag+'</span><h3>'+c.title+'</h3><p>'+c.desc+'</p><small>⏱ '+c.minutes+' min　⭐ '+c.xp+' XP　'+(done[c.id]?"✓ Practised":"Ready to start")+'</small></div><button class="primary-button lesson-start" data-id="'+c.id+'">Start →</button></article>').join("");
 document.getElementById("lesson-count").textContent=Object.keys(done).length+" lessons practised";
}
function launch(id){
 const set=createPracticeSet();
 if(id==="starter") { set.title="Warm Greetings & Basics";set.steps=set.steps.slice(0,5); }
 if(id==="grammar") { set.title="Everyday Grammar";set.steps=set.steps.filter(s=>s.type==="quiz").slice(0,4); }
 sessionStorage.setItem("parrotyActiveLesson",JSON.stringify({...set,sourceId:id}));
 location.href="./player.html";
}
list.addEventListener("click",e=>{const b=e.target.closest("[data-id]");if(b)launch(b.dataset.id)});
document.getElementById("new-set").addEventListener("click",()=>launch("mix"));
render();
