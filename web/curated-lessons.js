// Faithful browser data port of the first eight Beginner lessons in
// app/src/main/java/com/example/data/curriculum/OfflineLessons.kt (main branch).
// Keep source wording, answers and explanations aligned with the Android curriculum.
const W=(id,word,phonetic,partOfSpeech,meaning,exampleSentence,categoryTag)=>({type:"WordIntroStep",id,word,phonetic,partOfSpeech,meaning,exampleSentence,categoryTag});
const M=(id,question,options,correctIndex,explanation)=>({type:"MultipleChoiceStep",id,question,options,correctIndex,explanation});
const F=(id,sentenceWithBlank,acceptedAnswers,wordChoices,explanation)=>({type:"FillBlankStep",id,sentenceWithBlank,acceptedAnswers,wordChoices,explanation});
const O=(id,instruction,scrambledTokens,correctSentence,explanation)=>({type:"WordOrderStep",id,instruction,scrambledTokens,correctSentence,explanation});
const D=(id,caseTitle,sentenceTokens,errorTokenIndex,correction,ruleExplanation)=>({type:"GrammarDetectiveStep",id,caseTitle,sentenceTokens,errorTokenIndex,correction,ruleExplanation});
const L=(id,spokenSentence,question,options,correctIndex,explanation)=>({type:"ListeningStep",id,spokenSentence,question,options,correctIndex,explanation});
const R=(id,passageTitle,passage,question,options,correctIndex,explanation)=>({type:"ReadingStep",id,passageTitle,passage,question,options,correctIndex,explanation});
const T=(id,scenario,modelAnswer,requiredKeywords,minWords,explanation)=>({type:"WritingStep",id,scenario,modelAnswer,requiredKeywords,minWords,explanation});
const G=(id,locationLabel,speakerName,speakerLine,options,correctIndex,coachingNote)=>({type:"MissionDialogueStep",id,locationLabel,speakerName,speakerLine,options,correctIndex,coachingNote});
export const CURATED_LESSONS=[
{id:"beg_vocab_greetings",unitTitle:"Unit 1 · Foundations",title:"Warm Greetings & Basics",description:"Greet people naturally and introduce yourself politely.",category:"VOCABULARY",level:"BEGINNER",estimatedMinutes:4,xpReward:30,iconKey:"book",steps:[
W("bg1","Welcome","/ˈwelkəm/","exclamation","A friendly greeting when someone arrives.","Welcome to our English club!","Greetings"),
W("bg2","Neighbor","/ˈneɪbər/","noun","A person who lives near your home.","My neighbor waves hello every morning.","People"),
M("bg3","Which greeting sounds most polite when meeting a teacher at 9:00 AM?",["Good morning!","Good night!","See you later!","What's gone?"],0,"Use 'Good morning!' before noon when greeting someone politely."),
O("bg4","Build a polite self-introduction:",["meet","Nice","you.","to"],"Nice to meet you.","'Nice to meet you.' is the standard warm phrase for first introductions."),
F("bg5","Thank you very much! — You're ____. ",["welcome"],["welcome","sorry","morning","name"],"Respond to 'Thank you' with 'You're welcome.'")
]},
{id:"beg_vocab_home",unitTitle:"Unit 1 · Foundations",title:"Around the Home",description:"Essential everyday words for rooms and familiar objects.",category:"VOCABULARY",level:"BEGINNER",estimatedMinutes:4,xpReward:30,iconKey:"home",steps:[
W("bh1","Kitchen","/ˈkɪtʃən/","noun","The room where people prepare and cook food.","We brew fresh tea in the kitchen.","Home"),
W("bh2","Window","/ˈwɪndoʊ/","noun","An opening with glass that lets light and air inside.","Please open the window for some fresh air.","Home"),
M("bh3","Where do you usually keep books neatly arranged?",["On a bookshelf","Inside a sink","Under a stove","On a pillowcase"],0,"A bookshelf is designed for storing books neatly."),
F("bh4","I always lock the front ____ before sleeping.",["door"],["door","spoon","cloud","garden"],"You lock a door for safety.")
]},
{id:"beg_grammar_present",unitTitle:"Unit 1 · Foundations",title:"Present Simple Habits",description:"Talk about daily routines using correct subject-verb agreement.",category:"GRAMMAR",level:"BEGINNER",estimatedMinutes:5,xpReward:35,iconKey:"checklist",steps:[
M("bgp1","She ____ English for fifteen minutes every evening.",["study","studies","studying","studied"],1,"With he, she, or it in present simple, change consonant + y to '-ies' (studies)."),
F("bgp2","My friends ____ soccer on Saturday afternoons.",["play"],["play","plays","playing","is play"],"Plural subjects ('My friends') take the base verb 'play'."),
O("bgp3","Form a correct present simple question:",["coffee?","you","like","Do"],"Do you like coffee?","Use 'Do + you + base verb' to ask yes/no habit questions."),
M("bgp4","Choose the correct negative sentence:",["He doesn't wake up late.","He don't wakes up late.","He not wake up late.","He doesn't wakes up late."],0,"After 'doesn't', always use the base verb without '-s'.")
]},
{id:"beg_detective_1",unitTitle:"Unit 2 · Daily Talk",title:"Case 1: Everyday Slips",description:"Act as Grammar Detective and catch missing 's' and verb slips.",category:"DETECTIVE",level:"BEGINNER",estimatedMinutes:4,xpReward:40,iconKey:"search",steps:[
D("bd1","The Bus Stop Clue",["He","go","to","school","by","bus."],1,"goes","Third-person singular 'He' takes 'goes' in the present simple."),
D("bd2","The Fruit Basket Clue",["She","has","three","apple","in","her","bag."],3,"apples","Use the plural noun 'apples' after a number greater than one."),
D("bd3","The Afternoon Note",["We","is","ready","for","our","lesson."],1,"are","Pair the plural pronoun 'We' with 'are', not 'is'.")
]},
{id:"beg_listening_daily",unitTitle:"Unit 2 · Daily Talk",title:"Everyday Ear Training",description:"Hear clear spoken English using device voice playback.",category:"LISTENING",level:"BEGINNER",estimatedMinutes:4,xpReward:35,iconKey:"headphones",steps:[
L("bl1","The library opens at nine o'clock every Tuesday morning.","What time does the library open on Tuesdays?",["8:00 AM","9:00 AM","10:00 AM","2:00 PM"],1,"The sentence clearly states 'nine o'clock every Tuesday morning.'"),
L("bl2","Please bring an umbrella because it might rain this afternoon.","Why should you carry an umbrella?",["It is snowing","It might rain","It is very windy","A friend needs it"],1,"'It might rain this afternoon' tells us there is a chance of rain."),
L("bl3","Sam bought two notebooks and a blue pen at the corner shop.","How many notebooks did Sam buy?",["One","Two","Three","Four"],1,"Sam bought 'two notebooks and a blue pen.'")
]},
{id:"beg_reading_park",unitTitle:"Unit 2 · Daily Talk",title:"Morning at Cedar Park",description:"Read a friendly short story and check key details.",category:"READING",level:"BEGINNER",estimatedMinutes:5,xpReward:35,iconKey:"menu_book",steps:[
R("br1","Morning at Cedar Park","Every Sunday, Elena walks to Cedar Park with her small dog, Milo. She sits on a wooden bench near the pond and reads a paperback novel for thirty minutes. After reading, Elena buys a warm blueberry muffin from the bakery cart across the path.","How long does Elena read at the park?",["Ten minutes","Twenty minutes","Thirty minutes","One hour"],2,"The passage says she reads a paperback novel for thirty minutes."),
R("br2","Morning at Cedar Park","Every Sunday, Elena walks to Cedar Park with her small dog, Milo. She sits on a wooden bench near the pond and reads a paperback novel for thirty minutes. After reading, Elena buys a warm blueberry muffin from the bakery cart across the path.","Where does she buy the muffin?",["At a supermarket","From the bakery cart","Inside a library","At home"],1,"She buys it 'from the bakery cart across the path.'")
]},
{id:"beg_writing_intro",unitTitle:"Unit 2 · Daily Talk",title:"Write About Your Day",description:"Draft real short English sentences with instant feedback.",category:"WRITING",level:"BEGINNER",estimatedMinutes:5,xpReward:40,iconKey:"edit",steps:[
T("bw1","Introduce yourself in one or two sentences. Mention your name and that you are learning English.","Hi, my name is Priya and I am learning English every day.",["english"],5,"Include a clear greeting, your name, and a complete verb like 'am learning'."),
T("bw2","Write one sentence about something you enjoy doing in the morning.","In the morning, I drink tea and listen to calm music.",["morning"],5,"Time expressions like 'In the morning' make simple sentences vivid and natural.")
]}
,
{id:"beg_mission_cafe",unitTitle:"Unit 2 · Real-Life Mission",title:"Mission: Order at a Café",description:"Practice ordering food and drinks politely at a busy counter.",category:"MISSION",level:"BEGINNER",estimatedMinutes:5,xpReward:45,iconKey:"target",steps:[
G("bmc1","Sunnybean Café","Barista","Good afternoon! What can I get started for you today?",["I'd like a medium iced latte, please.","Give me coffee right now.","Coffee is brown and hot.","Yesterday I drank juice."],0,"'I'd like..., please' is warm, natural, and polite in any café."),
G("bmc2","Sunnybean Café","Barista","Sure thing! Would you like that for here or to go?",["Yes, I go to work.","To go, please.","Here is my phone number.","No, thank you yesterday."],1,"Say 'For here' to stay inside, or 'To go, please' for takeaway."),
G("bmc3","Sunnybean Café","Barista","Your total is four dollars and fifty cents. Card or cash?",["I'll pay by card, thank you.","Four dollars is a tall tree.","Please eat the receipt.","I don't know my beverage."],0,"'I'll pay by card' or 'In cash, please' keeps checkout smooth.")
]}
,
{id:"beg_time_routines",unitTitle:"Unit 3 · Everyday World",title:"Time, Days & Routines",description:"Talk naturally about clock times, weekdays, and morning schedules.",category:"VOCABULARY",level:"BEGINNER",estimatedMinutes:4,xpReward:35,iconKey:"schedule",steps:[
W("btr_1","Schedule","/ˈskedʒuːl/","noun","A plan showing when tasks or events will happen.","My morning schedule starts with tea at seven.","Daily Life"),
L("btr_2","The bus arrives at half past eight every Monday.","What time does the bus arrive?",["8:00","8:15","8:30","9:30"],2,"'Half past eight' means thirty minutes after eight (8:30)."),
F("btr_3","We always visit our grandparents ___ Sunday.",["on"],["in","on","at","by"],"Use 'on' before specific days of the week (on Monday, on Sunday)."),
O("btr_4","Put the daily routine sentence in order:",["at","I","six","up","wake","o'clock."],"I wake up at six o'clock.","Use 'at' for exact clock times: wake up + at + time.")
]},
{id:"beg_mission_clinic",unitTitle:"Unit 3 · Everyday World",title:"Mission: Visiting a Clinic",description:"Explain simple symptoms and book an appointment calmly.",category:"MISSION",level:"BEGINNER",estimatedMinutes:4,xpReward:40,iconKey:"medical_services",steps:[
W("bmc_1","Appointment","/əˈpɔɪntmənt/","noun","A fixed time arranged to meet someone, such as a doctor.","I have a doctor's appointment at three o'clock.","Health"),
G("bmc_2","Neighborhood Clinic","Receptionist","Good afternoon! How can I help you today?",["I would like to see a doctor. I have a sore throat.","Give medicine table now.","I am eating a chair."],0,"'I would like to...' is polite and clear at any clinic desk."),
M("bmc_3","Which sentence clearly says when a headache started?",["My head hurts since tomorrow.","I have had a headache since morning.","Headache is very blue today.","I am headache yesterday."],1,"Use 'have had ... since [starting point]' for a symptom that is still happening."),
T("bmc_4","Write one polite line asking the receptionist for a morning appointment.","Could I book a morning appointment with Dr. Mehta, please?",["appointment","morning"],5,"Pairing 'Could I book...' with 'please' sounds courteous and confident.")
]}
];