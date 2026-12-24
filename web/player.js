import { syncLessonCompletion } from "./progress-sync.js";
const lesson=JSON.parse(sessionStorage.getItem("parrotyActiveLesson")||"null");
const stage=document.getElementById("lesson-stage"),check=document.getElementById("check-answer"),next=document.getElementById("next-step"),feedback=document.getElementById("feedback");
if(!lesson){stage.innerHTML='<h2>No lesson selected</h2><p>Please return to the learning path.</p><a href="./lessons.html">Open lessons</a>';check.classList.add("hidden");}
let index=0,correct=0,answered=false,answer=null,order=[],selectedToken=null;
const esc=v=>String(v??"").replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
const norm=v=>String(v??"").trim().toLowerCase().replace(/[.!?]+$/,"");
function kind(s){return ({WordIntroStep:"word",MultipleChoiceStep:"choice",FillBlankStep:"fill",WordOrderStep:"order",GrammarDetectiveStep:"detective",ListeningStep:"listening",ReadingStep:"reading",WritingStep:"writing",MissionDialogueStep:"mission"})[s.type]||s.type;}
function optionButtons(options){return '<div class="answer-options">'+options.map((o,i)=>'<button class="answer-option" data-answer="'+i+'"><span>'+(i+1)+'</span>'+esc(o)+'</button>').join("")+'</div>';}
function render(){
 const s=lesson.steps[index],k=kind(s);answer=null;answered=false;feedback.textContent="";check.classList.remove("hidden");next.classList.add("hidden");
 document.getElementById("step-label").textContent=lesson.title.toUpperCase();document.getElementById("step-count").textContent=(index+1)+" / "+lesson.steps.length;document.getElementById("progress-fill").style.width=(index/lesson.steps.length*100)+"%";
 let html="";
 if(k==="word") html='<div class="word-card"><span class="lesson-tag">NEW WORD • '+esc(s.partOfSpeech||s.part||"VOCABULARY").toUpperCase()+'</span><h1>'+esc(s.word)+'</h1><div class="phonetic">'+esc(s.phonetic)+'</div><p class="word-meaning">'+esc(s.meaning)+'</p><div class="example-box"><small>EXAMPLE</small><p>'+esc(s.exampleSentence||s.example)+'</p></div><p class="word-hint">'+esc(s.categoryTag||s.hint||"")+'</p></div>';
 else if(k==="choice"||k==="quiz"||k==="mission") html='<div class="quiz-card"><span class="lesson-tag">'+(k==="mission"?"REAL-LIFE MISSION":"QUICK CHALLENGE")+'</span>'+(k==="mission"?'<p class="scenario-line"><b>'+esc(s.locationLabel)+'</b> · '+esc(s.speakerName)+'</p><p>'+esc(s.speakerLine)+'</p>':'')+'<h2>'+esc(s.question||"Choose the best response")+'</h2>'+optionButtons(s.options||[])+'</div>';
 else if(k==="listening") html='<div class="quiz-card"><span class="lesson-tag">LISTENING</span><h2>'+esc(s.question)+'</h2><button class="secondary-button" id="play-audio">🔊 Play sentence</button>'+optionButtons(s.options||[])+'</div>';
 else if(k==="reading") html='<div class="quiz-card"><span class="lesson-tag">READING · '+esc(s.passageTitle)+'</span><p class="reading-passage">'+esc(s.passage)+'</p><h2>'+esc(s.question)+'</h2>'+optionButtons(s.options||[])+'</div>';
 else if(k==="fill") html='<div class="quiz-card"><span class="lesson-tag">FILL IN THE BLANK</span><h2>'+esc(s.sentenceWithBlank)+'</h2>'+optionButtons(s.wordChoices||s.acceptedAnswers||[])+'</div>';
 else if(k==="order"){order=[];html='<div class="quiz-card"><span class="lesson-tag">WORD ORDER</span><h2>'+esc(s.instruction)+'</h2><div class="token-bank">'+(s.scrambledTokens||[]).map((t,i)=>'<button class="token-button" data-token="'+i+'">'+esc(t)+'</button>').join("")+'</div><p class="built-sentence" id="built-sentence">Tap words in the correct order</p><button class="secondary-button" id="reset-order">Reset words</button></div>';}
 else if(k==="detective") html='<div class="quiz-card"><span class="lesson-tag">GRAMMAR DETECTIVE</span><h2>'+esc(s.caseTitle)+'</h2><p>Tap the word that contains the mistake.</p><div class="token-bank">'+(s.sentenceTokens||[]).map((t,i)=>'<button class="token-button" data-detect="'+i+'">'+esc(t)+'</button>').join("")+'</div></div>';
 else if(k==="writing") html='<div class="quiz-card"><span class="lesson-tag">WRITING PRACTICE</span><h2>'+esc(s.scenario)+'</h2><textarea id="writing-answer" rows="4" placeholder="Write your answer in English..."></textarea><p class="word-hint">Minimum '+Number(s.minWords||4)+' words</p></div>';
 stage.innerHTML=html;
 check.textContent=k==="word"?"I learned this →":"Check answer →";
 stage.querySelectorAll("[data-answer]").forEach(b=>b.addEventListener("click",()=>{if(answered)return;answer=Number(b.dataset.answer);stage.querySelectorAll("[data-answer]").forEach(x=>x.classList.toggle("selected",x===b));}));
 stage.querySelectorAll("[data-token]").forEach(b=>b.addEventListener("click",()=>{if(answered)return;const i=Number(b.dataset.token);if(order.includes(i))return;order.push(i);b.classList.add("used");document.getElementById("built-sentence").textContent=order.map(n=>s.scrambledTokens[n]).join(" ");}));
 stage.querySelector("#reset-order")?.addEventListener("click",()=>{order=[];stage.querySelectorAll("[data-token]").forEach(b=>b.classList.remove("used"));document.getElementById("built-sentence").textContent="Tap words in the correct order";});
 stage.querySelectorAll("[data-detect]").forEach(b=>b.addEventListener("click",()=>{if(answered)return;answer=Number(b.dataset.detect);stage.querySelectorAll("[data-detect]").forEach(x=>x.classList.toggle("selected",x===b));}));
 stage.querySelector("#play-audio")?.addEventListener("click",()=>{if("speechSynthesis" in window){speechSynthesis.cancel();speechSynthesis.speak(new SpeechSynthesisUtterance(s.spokenSentence));}});
}
check.addEventListener("click",()=>{
 if(answered||!lesson)return;const s=lesson.steps[index],k=kind(s);let ok=false,explain=s.explanation||s.coachingNote||s.ruleExplanation||"Keep practising!";
 if(k==="word")ok=true;
 else if(["choice","quiz","mission","listening","reading"].includes(k)){if(answer===null){feedback.textContent="Choose an answer first.";return;}const key=Number.isInteger(s.correctIndex)?s.correctIndex:(Number.isInteger(s.correct)?s.correct:-1);ok=answer===key;}
 else if(k==="fill"){if(answer===null){feedback.textContent="Choose a word first.";return;}const choices=s.wordChoices||s.acceptedAnswers||[];ok=(s.acceptedAnswers||[]).some(a=>norm(a)===norm(choices[answer]));}
 else if(k==="order"){const built=order.map(i=>s.scrambledTokens[i]).join(" ");if(order.length!==s.scrambledTokens.length){feedback.textContent="Use every word before checking.";return;}ok=norm(built)===norm(s.correctSentence);}
 else if(k==="detective"){if(answer===null){feedback.textContent="Tap the incorrect word first.";return;}ok=answer===s.errorTokenIndex;}
 else if(k==="writing"){const value=document.getElementById("writing-answer").value.trim(),words=value.split(/\s+/).filter(Boolean),required=s.requiredKeywords||[];if(!value){feedback.textContent="Write a sentence first.";return;}ok=words.length>=Number(s.minWords||4)&&required.every(w=>value.toLowerCase().includes(w.toLowerCase()));explain=(ok?"Good writing effort. ":"Try to meet the word count and include: "+required.join(", ")+". ")+(s.explanation||"")+" Model: "+(s.modelAnswer||"");}
 answered=true;if(ok)correct++;
 let correction="";
 if(!ok&&["choice","quiz","mission","listening","reading"].includes(k)){const key=Number.isInteger(s.correctIndex)?s.correctIndex:(Number.isInteger(s.correct)?s.correct:-1);if(key>=0&&s.options?.[key])correction=" Correct answer: "+s.options[key]+".";}
 if(!ok&&k==="detective")correction=" Correction: "+(s.correction||"Review the grammar rule.")+".";
 if(k==="writing")correction=" Model answer: "+(s.modelAnswer||"Use the explanation to revise your sentence.");
 feedback.textContent=(ok?"Correct! 🌟 ":"Good try. ")+explain+correction;
 stage.querySelectorAll("[data-answer],[data-token],[data-detect],#writing-answer").forEach(b=>b.disabled=true);
 if(k==="choice"||k==="quiz"||k==="mission"||k==="listening"||k==="reading"){const key=Number.isInteger(s.correctIndex)?s.correctIndex:(Number.isInteger(s.correct)?s.correct:-1);stage.querySelectorAll("[data-answer]").forEach((b,i)=>{if(i===key)b.classList.add("correct");else if(i===answer)b.classList.add("incorrect");});}
 check.classList.add("hidden");next.classList.remove("hidden");next.textContent=index===lesson.steps.length-1?"Finish lesson ✓":"Continue →";
});
next.addEventListener("click",async()=>{
 if(index<lesson.steps.length-1){index++;render();return;}
 next.disabled=true;next.textContent="Saving progress…";
 const accuracy=Math.round((correct/Math.max(1,lesson.steps.length))*100);
 let cloudResult=null,cloudError="";
 try{cloudResult=await syncLessonCompletion(lesson,accuracy);}
 catch(error){cloudError=error.message||"Cloud sync could not be completed.";}
 let store={};try{store=JSON.parse(localStorage.getItem("parrotyWebPractice")||"{}");}catch(_){store={};}
 store[lesson.sourceId||lesson.id||"mix"]={completedAt:new Date().toISOString(),score:correct,total:lesson.steps.length,accuracy,xp:cloudResult?.xpEarned||0,cloudSynced:Boolean(cloudResult?.cloudSynced)};
 localStorage.setItem("parrotyWebPractice",JSON.stringify(store));
 const rewardText=cloudResult?("⭐ "+cloudResult.xpEarned+" XP　•　💎 "+cloudResult.gemsEarned+" gems"):"Cloud rewards not saved";
 const syncNote=cloudResult?"Progress synced to your Parroty account.":("This lesson is saved on this device only. "+cloudError);
 stage.innerHTML='<div class="completion-card"><div class="completion-icon">🎉</div><span class="eyebrow">LESSON COMPLETE</span><h1>Look at you go!</h1><p>You finished '+esc(lesson.title)+'. Every bit of practice makes a difference.</p><div class="completion-score">'+rewardText+'　•　'+correct+'/'+lesson.steps.length+' correct</div><p class="word-hint">'+esc(syncNote)+'</p><a class="primary-button" href="./lessons.html">Back to learning path →</a></div>';
 document.getElementById("progress-fill").style.width="100%";document.getElementById("step-count").textContent="Done";next.classList.add("hidden");next.disabled=false;
});
if(lesson)render();
