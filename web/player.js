const lesson=JSON.parse(sessionStorage.getItem("parrotyActiveLesson")||"null");
const stage=document.getElementById("lesson-stage"),check=document.getElementById("check-answer"),next=document.getElementById("next-step"),feedback=document.getElementById("feedback");
if(!lesson){stage.innerHTML='<h2>No lesson selected</h2><p>Please return to the learning path.</p><a href="./lessons.html">Open lessons</a>';check.classList.add("hidden");}
let index=0,selected=null,correct=0,answered=false;
function render(){
 const step=lesson.steps[index];selected=null;answered=false;feedback.textContent="";check.classList.remove("hidden");next.classList.add("hidden");
 document.getElementById("step-label").textContent=lesson.title.toUpperCase();
 document.getElementById("step-count").textContent=(index+1)+" / "+lesson.steps.length;
 document.getElementById("progress-fill").style.width=((index)/lesson.steps.length*100)+"%";
 if(step.type==="word"){
  stage.innerHTML='<div class="word-card"><span class="lesson-tag">NEW WORD • '+step.part.toUpperCase()+'</span><h1>'+step.word+'</h1><div class="phonetic">'+step.phonetic+'</div><p class="word-meaning">'+step.meaning+'</p><div class="example-box"><small>EXAMPLE</small><p>'+step.example+'</p></div><p class="word-hint">'+step.hint+'</p></div>';
  check.textContent="I learned this →";
 }else{
  stage.innerHTML='<div class="quiz-card"><span class="lesson-tag">QUICK CHALLENGE</span><h2>'+step.question+'</h2><div class="answer-options">'+step.options.map((o,i)=>'<button class="answer-option" data-answer="'+i+'"><span>'+(i+1)+'</span>'+o+'</button>').join("")+'</div></div>';
  check.textContent="Check answer →";
 }
 stage.querySelectorAll("[data-answer]").forEach(b=>b.addEventListener("click",()=>{if(answered)return;selected=Number(b.dataset.answer);stage.querySelectorAll(".answer-option").forEach(x=>x.classList.toggle("selected",x===b));}));
}
check.addEventListener("click",()=>{
 if(answered)return;const s=lesson.steps[index];
 if(s.type==="quiz"&&selected===null){feedback.textContent="Choose an answer first.";return;}
 answered=true;
 if(s.type==="word"){correct++;feedback.textContent="Lovely! Keep going. 🌱";}
 else if(selected===s.correct){correct++;feedback.textContent="That's correct! "+s.explanation;}
 else feedback.textContent="Good try. "+s.explanation;
 stage.querySelectorAll(".answer-option").forEach((b,i)=>{b.disabled=true;if(i===s.correct)b.classList.add("correct");else if(i===selected)b.classList.add("incorrect");});
 check.classList.add("hidden");next.classList.remove("hidden");next.textContent=index===lesson.steps.length-1?"Finish lesson ✓":"Continue →";
});
next.addEventListener("click",()=>{
 if(index<lesson.steps.length-1){index++;render();return;}
 const store=JSON.parse(localStorage.getItem("parrotyWebPractice")||"{}");store[lesson.sourceId||"mix"]={completedAt:new Date().toISOString(),score:correct,total:lesson.steps.length};localStorage.setItem("parrotyWebPractice",JSON.stringify(store));
 stage.innerHTML='<div class="completion-card"><div class="completion-icon">🎉</div><span class="eyebrow">LESSON COMPLETE</span><h1>Look at you go!</h1><p>You finished '+lesson.title+'. Every bit of practice makes a difference.</p><div class="completion-score">⭐ '+lesson.xp+' XP　•　'+correct+'/'+lesson.steps.length+' steps completed</div><a class="primary-button" href="./lessons.html">Back to learning path →</a></div>';
 document.getElementById("progress-fill").style.width="100%";document.getElementById("step-count").textContent="Done";next.classList.add("hidden");
});
if(lesson)render();
