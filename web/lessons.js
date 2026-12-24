import { generateEndlessLesson } from "./endless-engine.js";
import { CURATED_LESSONS } from "./curated-lessons.js";
const list=document.getElementById("lesson-list");
const levelPicker=document.getElementById("endless-level");
levelPicker.value=localStorage.getItem("parrotyPracticeLevel")||"BEGINNER";
levelPicker.addEventListener("change",()=>localStorage.setItem("parrotyPracticeLevel",levelPicker.value));
const saved=()=>JSON.parse(localStorage.getItem("parrotyWebPractice")||"{}");
let endlessSession=Number(localStorage.getItem("parrotyEndlessSession")||0);
const iconFor={VOCABULARY:"📚",GRAMMAR:"✍️",DETECTIVE:"🕵️",LISTENING:"🎧",READING:"📖",WRITING:"📝",MISSION:"🎯"};
function render(){
 const done=saved();
 const cards=CURATED_LESSONS.map(lesson=>({id:lesson.id,title:lesson.title,desc:lesson.description,tag:lesson.category.replaceAll("_"," "),icon:iconFor[lesson.category]||"🌱",minutes:lesson.estimatedMinutes,xp:lesson.xpReward,steps:lesson.steps.length}));
 cards.push({id:"mix",title:"Everyday English Mix",desc:"Generate a fresh offline mix of vocabulary, grammar and real-life replies.",tag:"ENDLESS PRACTICE",icon:"♾️",minutes:5,xp:35});
 list.innerHTML=cards.map(c=>'<article class="lesson-card"><div class="lesson-icon">'+c.icon+'</div><div class="lesson-copy"><span class="lesson-tag">'+c.tag+'</span><h3>'+c.title+'</h3><p>'+c.desc+'</p><small>⏱ '+c.minutes+' min　⭐ '+c.xp+' XP　'+(done[c.id]?"✓ Practised":"Ready to start")+'</small></div><button class="primary-button lesson-start" data-id="'+c.id+'">Start →</button></article>').join("");
 document.getElementById("lesson-count").textContent=Object.keys(done).length+" lessons practised";
}
function launch(id){
 const curated=CURATED_LESSONS.find(lesson=>lesson.id===id);
 endlessSession+=1; localStorage.setItem("parrotyEndlessSession",String(endlessSession));
 const set=curated?{...curated,sourceId:id,xp:curated.xpReward}: generateEndlessLesson(levelPicker.value,endlessSession);
 sessionStorage.setItem("parrotyActiveLesson",JSON.stringify(set));
 location.href="./player.html";
}
list.addEventListener("click",e=>{const b=e.target.closest("[data-id]");if(b)launch(b.dataset.id)});
document.getElementById("new-set").addEventListener("click",()=>launch("mix"));
render();
