// Browser-side offline lesson generator inspired by the original EndlessLessonEngine.
// Each generated practice set is fresh; no external AI or network request is required.
const vocab = [
 ["curious","/ˈkjʊəriəs/","adjective","wanting to learn or know more","The curious child asked three questions.","Curiosity helps us learn."],
 ["confident","/ˈkɒnfɪdənt/","adjective","sure about your own ability","She feels confident when she speaks slowly.","Confidence grows with practice."],
 ["prepare","/prɪˈpeər/","verb","to get ready for something","I prepare my notes before class.","Prepare = get ready."],
 ["improve","/ɪmˈpruːv/","verb","to become better","Daily reading can improve your vocabulary.","Small steps improve your skills."],
 ["polite","/pəˈlaɪt/","adjective","showing good manners and respect","It is polite to say thank you.","A polite reply sounds respectful."],
 ["neighbour","/ˈneɪbə/","noun","a person who lives near you","Our neighbour grows roses.","A neighbour lives nearby."],
 ["journey","/ˈdʒɜːni/","noun","the act of travelling from one place to another","Our journey to the hills was exciting.","A journey can be long or short."],
 ["habit","/ˈhæbɪt/","noun","something you do regularly","Reading is a useful habit.","A habit happens regularly."],
 ["notice","/ˈnəʊtɪs/","verb","to see or become aware of something","Did you notice the spelling mistake?","Notice means observe."],
 ["patient","/ˈpeɪʃənt/","adjective","able to wait calmly","A good teacher is patient.","Patience helps us keep learning."]
];
const grammar = [
 {q:"She ___ to school every day.",a:["go","goes","going","gone"],c:1,e:"Use 'goes' with he, she or it in the simple present."},
 {q:"They ___ playing in the park now.",a:["is","am","are","be"],c:2,e:"Use 'are' with the subject 'they'."},
 {q:"I ___ my homework yesterday.",a:["finish","finishes","finished","finishing"],c:2,e:"Use the past form 'finished' for an action completed yesterday."},
 {q:"There ___ two books on the table.",a:["is","are","was","be"],c:1,e:"Use 'are' with plural nouns such as 'two books'."},
 {q:"He has lived here ___ 2020.",a:["for","since","from","at"],c:1,e:"Use 'since' with a starting point in time."},
 {q:"If it rains, we ___ at home.",a:["stay","stayed","will stay","staying"],c:2,e:"This first conditional uses 'if + present' and 'will + verb'."},
 {q:"This is ___ interesting story.",a:["a","an","the","no article"],c:1,e:"Use 'an' before a vowel sound."},
 {q:"My bag is ___ than yours.",a:["heavy","heavier","heaviest","more heavy"],c:1,e:"Use the comparative form 'heavier' to compare two things."}
];
const dialogue = [
 {q:"A colleague says, “Could you help me with this report?” What is the most polite reply?",a:["No, do it yourself.","Of course. What do you need?","I don't care."],c:1,e:"A helpful and polite response offers support and asks what is needed."},
 {q:"You arrive late to a meeting. What should you say?",a:["Sorry I'm late. Thank you for waiting.","Why are you here?","It is not my problem."],c:0,e:"A brief apology and thanks show respect for other people's time."},
 {q:"Someone says, “Thank you for your help.” You reply:",a:["Never mind you.","You're welcome. Happy to help!","What do you want?"],c:1,e:"'You're welcome' is a natural and friendly response."}
];
const shuffle = arr => [...arr].sort(() => Math.random() - .5);
export function createPracticeSet(seed = Date.now()) {
 const pickedWords=shuffle(vocab).slice(0,3);
 const pickedGrammar=shuffle(grammar).slice(0,3);
 const pickedDialogue=shuffle(dialogue).slice(0,1);
 const steps=[];
 pickedWords.forEach((w,i)=>steps.push({type:"word",id:"w"+i,word:w[0],phonetic:w[1],part:w[2],meaning:w[3],example:w[4],hint:w[5]}));
 pickedGrammar.forEach((g,i)=>steps.push({type:"quiz",id:"g"+i,question:g.q,options:g.a,correct:g.c,explanation:g.e}));
 pickedDialogue.forEach((g,i)=>steps.push({type:"quiz",id:"d"+i,question:g.q,options:g.a,correct:g.c,explanation:g.e}));
 return {id:"web_practice_"+seed,title:"Everyday English Mix",description:"Build useful vocabulary, grammar confidence and real-life conversation skills.",minutes:5,xp:35,steps:shuffle(steps)};
}
