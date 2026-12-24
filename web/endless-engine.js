// Browser port of EndlessLessonEngine's six-step offline lesson structure.
// Seed banks and question wording are based on the Android EndlessLessonEngine.kt.
const words = [
{level:"BEGINNER",word:"Cheerful",phonetic:"/ˈtʃɪr.fəl/",partOfSpeech:"adjective",meaning:"Happy, bright, and full of positive energy.",example:"She gave a cheerful wave from the bus window.",tag:"Feelings"},
{level:"BEGINNER",word:"Borrow",phonetic:"/ˈbɒr.oʊ/",partOfSpeech:"verb",meaning:"To take something for a short time and return it later.",example:"May I borrow your blue pen for a minute?",tag:"Daily Life"},
{level:"BEGINNER",word:"Arrive",phonetic:"/əˈraɪv/",partOfSpeech:"verb",meaning:"To reach a place at the end of a trip.",example:"The morning train will arrive at seven sharp.",tag:"Travel"},
{level:"BEGINNER",word:"Helpful",phonetic:"/ˈhelp.fəl/",partOfSpeech:"adjective",meaning:"Ready to assist others and solve problems.",example:"The shopkeeper was very helpful when I lost my bag.",tag:"People"},
{level:"BEGINNER",word:"Patient",phonetic:"/ˈpeɪ.ʃənt/",partOfSpeech:"adjective",meaning:"Able to wait calmly without getting upset.",example:"Good teachers stay patient when students ask twice.",tag:"Mindset"},
{level:"BEGINNER",word:"Quiet",phonetic:"/ˈkwaɪ.ət/",partOfSpeech:"adjective",meaning:"Making very little noise; peaceful.",example:"Let's study in the quiet corner near the window.",tag:"Places"},
{level:"INTERMEDIATE",word:"Reliable",phonetic:"/rɪˈlaɪ.ə.bəl/",partOfSpeech:"adjective",meaning:"Consistently trustworthy and easy to depend on.",example:"He is a reliable friend who always keeps his promise.",tag:"Character"},
{level:"INTERMEDIATE",word:"Postpone",phonetic:"/poʊstˈpoʊn/",partOfSpeech:"verb",meaning:"To move an event or plan to a later time.",example:"We had to postpone the cricket match because of rain.",tag:"Plans"},
{level:"INTERMEDIATE",word:"Encourage",phonetic:"/ɪnˈkɜːr.ɪdʒ/",partOfSpeech:"verb",meaning:"To give someone confidence and hope.",example:"Her coach encouraged her to apply for the scholarship.",tag:"People"},
{level:"ADVANCED",word:"Concise",phonetic:"/kənˈsaɪs/",partOfSpeech:"adjective",meaning:"Giving full meaning clearly in very few words.",example:"Executives love concise updates that respect their time.",tag:"Writing"},
{level:"ADVANCED",word:"Insightful",phonetic:"/ˈɪnˌsaɪt.fəl/",partOfSpeech:"adjective",meaning:"Showing deep, thoughtful understanding.",example:"She shared an insightful critique of our onboarding flow.",tag:"Leadership"},
{level:"ADVANCED",word:"Consensus",phonetic:"/kənˈsen.səs/",partOfSpeech:"noun",meaning:"General agreement reached across a group.",example:"After ten minutes of debate, the team reached consensus.",tag:"Leadership"}
];
const fills=[
["BEGINNER","She ____ her teeth twice every day.","brushes",["brush","brusheding","brushing"],"Singular 'she' takes '-es' in simple present: 'brushes'."],
["BEGINNER","There ____ three books on my study desk.","are",["is","am","be"],"Plural 'three books' uses 'are'."],
["BEGINNER","I usually wake up ____ six in the morning.","at",["on","in","by"],"Use 'at' before exact clock times."],
["INTERMEDIATE","I have lived in this city ____ 2021.","since",["for","during","from"],"Use 'since' with a specific starting point like '2021'."],
["INTERMEDIATE","She looks forward to ____ her cousins this weekend.","meeting",["meet","met","meets"],"'Look forward to' is followed by the '-ing' gerund."],
["ADVANCED","Had I known about the delay, I ____ left earlier.","would have",["will have","am","should be"],"Inverted third conditional uses 'would have + past participle'."],
["ADVANCED","Her argument was persuasive ____ its occasional gaps.","despite",["although","even","unless"],"'Despite' takes a noun phrase ('its occasional gaps')."]
];
const detectives=[
["BEGINNER","Verb Match Check",["He","go","to","school","by","bus."],1,"goes","Use 'goes' with he/she/it in simple present."],
["BEGINNER","Past Tense Clue",["I","buyed","fresh","milk","yesterday."],1,"bought","'Buy' is irregular — past tense is 'bought'."],
["BEGINNER","Article Spotter",["She","is","eating","a","apple","now."],3,"an","Use 'an' before vowel sounds like 'apple'."],
["INTERMEDIATE","Preposition Fix",["I","am","good","in","speaking","English."],3,"at","Always say 'good at' a skill or activity."],
["INTERMEDIATE","Since vs For",["We","waited","here","since","two","hours."],3,"for","Use 'for' with a duration ('two hours')."],
["ADVANCED","Redundant Word",["They","returned","back","to","Delhi","last","night."],2,"(remove 'back')","'Return' already means 'go back'."],
["ADVANCED","Countable Trap",["Thank","you","for","the","useful","informations."],5,"information","'Information' is uncountable — never add '-s'."]
];
const orders=[
["BEGINNER",["Please","speak","a","little","slower"],"Please speak a little slower","Start polite requests with 'Please'."],
["BEGINNER",["My","friend","plays","cricket","well"],"My friend plays cricket well","Adverbs like 'well' come after the object."],
["INTERMEDIATE",["Could","you","explain","that","again?"],"Could you explain that again?","Polite questions invert 'Could' + subject."],
["ADVANCED",["Clarity","matters","more","than","speed"],"Clarity matters more than speed","Clean comparisons use 'more ... than'."]
];
const dialogues=[
["BEGINNER","Bus Stop","Stranger","Excuse me, does this bus go to the railway station?",["Yes, it stops right outside the main gate.","Station eat rice.","No bus tomorrow sleep."],0,"Friendly, direct answers help travelers feel welcome."],
["BEGINNER","Bookstore","Clerk","Are you looking for anything special today?",["Yes, I'm looking for a beginner English storybook.","Book red go.","I don't know chairs."],0,"'I'm looking for...' is useful in every store."],
["INTERMEDIATE","Team Standup","Manager","How is the report coming along?",["Almost done — I'll send the final draft by 4 PM.","Report sleeping.","Very mystery today."],0,"Give a status plus an exact time whenever possible."],
["ADVANCED","Client Review","Client","Why should we prioritize phase one right now?",["It delivers measurable value fastest while lowering rollout risk.","Because I guessed.","Let's avoid answering."],0,"Tie recommendations directly to value and lower risk."]
];
const themes=["Daily Fluency Sprint","Confidence Booster","Real-World Express","Smart Vocabulary Mix","Grammar Power-Up","Parroty Challenge","Quick Mastery Drill","Everyday Talk Studio","Fluency Rocket","Memory Spark Session"];
const shuffle=a=>[...a].sort(()=>Math.random()-.5);
export function generateEndlessLesson(level="BEGINNER",sessionNumber=1){
 const stamp=Date.now(), pick=arr=>{const matching=arr.filter(x=>(x.level||x[0])===level);return shuffle(matching.length>=2?matching:arr);};
 const w=pick(words),f=pick(fills),d=pick(detectives),o=pick(orders),g=pick(dialogues),steps=[];
 const word=w[0],target=w[1]||w[0];
 steps.push({type:"WordIntroStep",id:"ew1_"+stamp,word:word.word,phonetic:word.phonetic,partOfSpeech:word.partOfSpeech,meaning:word.meaning,exampleSentence:word.example,categoryTag:word.tag});
 const distract=shuffle(words.filter(x=>x.word!==target.word)).slice(0,3);
 const meanings=shuffle([target.meaning,...distr.map(x=>x.meaning)]);
 steps.push({type:"MultipleChoiceStep",id:"emc_"+stamp,question:'What does "'+target.word+'" mean?',options:meanings,correctIndex:meanings.indexOf(target.meaning),explanation:target.word+" "+target.phonetic+": "+target.example});
 const fill=f[0];
 const fillOptions=shuffle([fill[2],...fill[3]]);
 steps.push({type:"FillBlankStep",id:"efb_"+stamp,sentenceWithBlank:fill[1],acceptedAnswers:[fill[2]],wordChoices:fillOptions,explanation:fill[4]});
 const det=d[0];
 steps.push({type:"GrammarDetectiveStep",id:"edet_"+stamp,caseTitle:"Case #"+(100+(sessionNumber%899))+": "+det[1],sentenceTokens:det[2],errorTokenIndex:det[3],correction:det[4],ruleExplanation:det[5]});
 if(Math.random()<.5){const ord=o[0];steps.push({type:"WordOrderStep",id:"ewo_"+stamp,instruction:"Put the words in the most natural order:",scrambledTokens:shuffle(ord[1]),correctSentence:ord[2],explanation:ord[3]});}
 else {const listen=w[2]||w[0],opts=shuffle([listen.word,...shuffle(words.filter(x=>x.word!==listen.word)).slice(0,3).map(x=>x.word)]);steps.push({type:"ListeningStep",id:"elis_"+stamp,spokenSentence:listen.example,question:"Which key word did you hear in the sentence?",options:opts,correctIndex:opts.indexOf(listen.word),explanation:"You heard: "+listen.example});}
 const dlg=g[0];const dlgOpts=shuffle(dlg[4]);steps.push({type:"MissionDialogueStep",id:"edlg_"+stamp,locationLabel:dlg[1],speakerName:dlg[2],speakerLine:dlg[3],options:dlgOpts,correctIndex:dlgOpts.indexOf(dlg[4][dlg[5]]),coachingNote:dlg[6]});
 return {id:"endless_"+level.toLowerCase()+"_"+stamp,sourceId:"mix",unitTitle:"Endless Offline Studio · #"+sessionNumber,title:themes[sessionNumber%themes.length]+" #"+sessionNumber,description:"Fresh "+level.toLowerCase()+" practice generated offline.",category:"VOCABULARY",level,estimatedMinutes:4,xpReward:45,iconKey:"infinity",steps};
}
