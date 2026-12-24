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
,
{id:"int_phrasal_verbs",unitTitle:"Unit 3 · Natural Fluency",title:"Everyday Phrasal Verbs",description:"Master figure out, catch up, look after, and give up in real talk.",category:"VOCABULARY",level:"INTERMEDIATE",estimatedMinutes:5,xpReward:45,iconKey:"bolt",steps:[
W("ipv_1","Figure out","/ˈfɪɡjər aʊt/","phrasal verb","To understand or find the solution to a problem.","Don't worry, we will figure out the fastest route together.","Phrasal Verbs"),
M("ipv_2","Choose the best meaning of 'catch up with a friend':",["To argue about old plans","To talk and share recent news after some time apart","To forget someone's phone number","To lend them a raincoat"],1,"'Catch up' is the most natural way to say talking about what's new in life."),
F("ipv_3","Could you ___ after my plants while I travel next week?",["look"],["look","make","give","run"],"'Look after' means to take care of someone or something."),
O("ipv_4","Build the encouraging sentence:",["feels","when","give","Never","it","up","hard."],"Never give up when it feels hard.","'Give up' means to stop trying.")
]},
{id:"int_mission_phone",unitTitle:"Unit 3 · Natural Fluency",title:"Mission: Phone Calls & Bookings",description:"Handle noisy connections, confirm spellings, and reschedule smoothly.",category:"MISSION",level:"INTERMEDIATE",estimatedMinutes:5,xpReward:50,iconKey:"call",steps:[
G("imp_1","Phone Call · Delivery Support","Agent","Your parcel is set for 2 PM, though traffic is heavy—sorry, did you catch that?",["Your voice broke up slightly. Could you repeat the delivery time, please?","No, shout at the telephone immediately.","Thank you, the soup tastes wonderful."],0,"'Your voice broke up slightly' is crisp, natural phone English."),
L("imp_2","Would it be possible to reschedule our Friday meeting to Tuesday at ten?","What is the caller asking to do?",["Cancel the project permanently","Move Friday's meeting to Tuesday at 10","Invite ten new customers","Meet on Friday night instead"],1,"'Reschedule X to Y' politely proposes moving an existing appointment."),
F("imp_3","Hold ___ for just a second while I grab a pen.",["on"],["on","off","in","over"],"'Hold on' is a friendly way to ask someone to wait briefly on a call."),
T("imp_4","Write a short message asking to reschedule your 4 PM call to tomorrow morning.","Hi, could we please reschedule our 4 PM call to tomorrow morning?",["reschedule","tomorrow"],6,"Keep scheduling texts polite, specific, and easy to confirm.")
]},
{id:"int_detective_tenses",unitTitle:"Unit 3 · Natural Fluency",title:"Detective: Past vs Present Perfect",description:"Track down classic tense slip-ups with 'yesterday', 'since', and 'already'.",category:"DETECTIVE",level:"INTERMEDIATE",estimatedMinutes:5,xpReward:50,iconKey:"search",steps:[
D("idt_1","Case #101: Finished Past Time",["I","have","visited","Amritsar","last","winter."],1,"(remove 'have' -> visited)","Use simple past ('visited')—not present perfect—with finished time words like 'last winter' or 'yesterday'."),
D("idt_2","Case #102: Since vs For",["She","has","worked","here","since","three","years."],4,"for","Use 'for' with a duration (three years) and 'since' with a starting point (2023)."),
M("idt_3","Pick the grammatically accurate sentence:",["Did you ever ate Japanese ramen?","Have you ever tried masala chai with ginger?","I have seen that film two days ago.","He live in Chandigarh since 2020."],1,"Life experience questions without a specific date use 'Have you ever + past participle'."),
F("idt_4","Thanks for reminding me — I have ___ emailed the notes.",["already"],["already","yesterday","since","tomorrow"],"Use 'already' with the present perfect to say something has happened.")
]}
,
{id:"adv_work_idioms",unitTitle:"Unit 3 · Executive Expression",title:"Workplace Idioms in Context",description:"Use 'on the same page', 'ballpark figure', and 'iron out' tastefully.",category:"VOCABULARY",level:"ADVANCED",estimatedMinutes:5,xpReward:60,iconKey:"work",steps:[
W("awi_1","Iron out","/ˈaɪərn aʊt/","idiom","To resolve small remaining problems or details smoothly.","Let's meet briefly to iron out the launch checklist.","Business Idioms"),
M("awi_2","If your manager asks for a 'ballpark figure', what do they want?",["An exact invoice down to the last cent","A rough, reasonable estimate","A seating chart for a stadium","A competitor's legal contract"],1,"A 'ballpark figure' is an approximate number used during early planning."),
F("awi_3","Let's send a quick recap so everyone stays on the same ___.",["page"],["page","desk","road","ladder"],"'On the same page' means sharing the same understanding of goals and next steps."),
R("awi_4","Product Huddle Note","After yesterday's usability test, the team agreed to go back to the drawing board on the checkout screen, while keeping the rest of the release on track.","What will happen to the checkout screen?",["It will ship unchanged tonight","It will be redesigned from a fresh start","It will be printed on posters","The entire release is canceled"],1,"'Go back to the drawing board' means starting a design over with fresh insight.")
]},
{id:"adv_conditionals",unitTitle:"Unit 3 · Executive Expression",title:"Hypothetical Conditionals",description:"Contrast second and third conditionals for strategy and hindsight.",category:"GRAMMAR",level:"ADVANCED",estimatedMinutes:6,xpReward:65,iconKey:"account_tree",steps:[
M("ac_1","Complete the third conditional (past regret/hindsight): 'If we had tested earlier, we ___ the outage.'",["will prevent","would prevent","would have prevented","prevented"],2,"Third conditional follows: If + past perfect, would have + past participle."),
F("ac_2","If I ___ in your position, I would negotiate a phased timeline.",["were"],["were","am","will be","had been"],"Formal and fluent English uses subjunctive 'were' in 'If I were you / in your position'."),
O("ac_3","Arrange this crisp strategic hypothesis:",["grow.","invested","more,","we","retention","If","would"],"If we invested more, retention would grow.","Second conditional pairs simple past in the 'if' clause with 'would + base verb'."),
T("ac_4","Write one sentence using 'If I had more free time, I would...' about a skill you want to build.","If I had more free time, I would practice public speaking every weekend.",["if","would"],8,"Great hypothetical statements connect a clear condition to a concrete outcome.")
]},
{id:"adv_listening_debate",unitTitle:"Unit 3 · Executive Expression",title:"Listening: Weighing Trade-Offs",description:"Catch nuance, contrast markers, and balanced viewpoints in spoken English.",category:"LISTENING",level:"ADVANCED",estimatedMinutes:5,xpReward:60,iconKey:"headphones",steps:[
L("ald_1","While remote work trims commute stress, hybrid schedules often spark quicker collaboration on new projects.","What is the speaker's main view?",["Remote work has zero benefits","Both remote and hybrid models offer distinct strengths","Commuting reduces collaboration","New projects should never be discussed"],1,"'While...' signals a balanced concession comparing two valid advantages."),
L("ald_2","We opted for solar batteries not because they were the cheapest upfront, but because maintenance costs drop sharply over five years.","Why were solar batteries chosen?",["They had the lowest initial purchase price","They require lower long-term maintenance costs","They last only five days","No other batteries existed"],1,"Listen for 'not because X, but because Y' to pinpoint the real justification."),
M("ald_3","Which transition best introduces an unexpected contrast?",["Nevertheless","Similarly","For instance","Therefore"],0,"'Nevertheless' introduces a surprising contrast while keeping a formal, articulate tone.")
]}
,
{id:"adv_detective_polish",unitTitle:"Unit 4 · Mastery Lab",title:"Detective: Prepositions & Flow",description:"Spot high-level errors that even fluent speakers occasionally miss.",category:"DETECTIVE",level:"ADVANCED",estimatedMinutes:5,xpReward:65,iconKey:"search",steps:[
D("adp_1","Case #301: Unnecessary Preposition",["Let's","discuss","about","the","quarterly","budget."],2,"(remove 'about')","'Discuss' already means 'talk about', so use 'discuss the budget' directly."),
D("adp_2","Case #302: Uncountable Noun",["She","shared","several","helpful","advices","before","my","talk."],4,"pieces of advice","'Advice' (like 'feedback' and 'information') is uncountable—never add '-s'."),
D("adp_3","Case #303: Parallel Structure",["Our","goal","is","clarity,","speed,","and","being","accurate."],6,"accuracy","Keep items in a list matching in form: three crisp nouns ('clarity, speed, and accuracy')."),
M("adp_4","Which sentence is completely natural and error-free?",["Please revert back to me with your informations.","Please reply with your updated details by Friday.","I look forward to meet you tomorrow.","Despite of the delay, the launch succeeded."],1,"Avoid redundant 'revert back' and uncountable 'informations'; 'reply with your details' is crisp globally.")
]},
{id:"adv_mission_growth",unitTitle:"Unit 4 · Mastery Lab",title:"Mission: Career Growth Review",description:"Highlight measurable achievements and ask for constructive feedback.",category:"MISSION",level:"ADVANCED",estimatedMinutes:6,xpReward:70,iconKey:"trending_up",steps:[
G("amg_1","Annual Performance Check-In","Director","What achievement are you most proud of this quarter?",["I streamlined our onboarding checklist, which cut setup time by 40% for new hires.","I showed up to the office on most days and typed emails.","Everything was fine, nothing really worth mentioning."],0,"Strong career updates combine an action verb ('streamlined') with a concrete outcome ('40%')."),
G("amg_2","Annual Performance Check-In","Director","Where would you like to stretch your skills over the next six months?",["I'd love to lead one cross-team project and strengthen my executive presentations.","I prefer never learning any new tools.","Give me a surprise next December."],0,"Specific, forward-looking goals make it easy for mentors to sponsor your growth."),
T("amg_3","Write one confident sentence thanking a mentor and asking for one area you can improve.","Thank you for the feedback — what is one skill I should focus on to improve next quarter?",["feedback","improve"],8,"Asking for 'one skill' invites specific, actionable advice instead of vague praise.")
]}
,
{id:"adv_negotiation",unitTitle:"Unit 5 · Executive & Academic",title:"Diplomatic Negotiation Phrases",description:"Disagree gracefully, propose compromises, and build consensus.",category:"MISSION",level:"ADVANCED",estimatedMinutes:6,xpReward:70,iconKey:"handshake",steps:[
W("aneg_1","Meet halfway","/miːt ˌhæfˈweɪ/","idiom","To compromise so both sides adjust slightly and reach agreement.","If you can confirm delivery by Friday, we can meet halfway on pricing.","Strategy"),
G("aneg_2","Vendor Call","Partner","Our full rollout takes twelve weeks, not six.",["I appreciate the timeline constraint. Could we launch a lean pilot in six weeks instead?","That's totally impossible and unfair.","Okay, let's cancel everything."],0,"Acknowledging constraints before proposing an alternative keeps discussions constructive."),
F("aneg_3","We are open to your proposal, ____ that QA testing stays unhurried.",["provided"],["provided","despite","unless","whereas"],"'Provided that' introduces a clear condition formally and concisely.")
]},
{id:"adv_storytelling_verbs",unitTitle:"Unit 5 · Executive & Academic",title:"Vivid Verbs for Storytelling",description:"Swap tired verbs like 'said' and 'went' for precise, memorable choices.",category:"VOCABULARY",level:"ADVANCED",estimatedMinutes:5,xpReward:65,iconKey:"sparkles",steps:[
W("asv_1","Sparked","/spɑːrkt/","verb","Caused a sudden lively reaction, idea, or discussion.","Her honest question sparked a breakthrough across the design team.","Writing"),
M("asv_2","Which verb best replaces 'very clearly explained'?",["Articulated","Whispered","Avoided","Guessed"],0,"'Articulated' conveys precision, fluency, and clarity in a single word."),
F("asv_3","The team ____ through the early setback and shipped ahead of target.",["persevered"],["persevered","vanished","stumbled","postponed"],"'Persevered' means continuing steadily despite difficulty.")
]},
{id:"adv_critical_reading",unitTitle:"Unit 5 · Executive & Academic",title:"Reading Between the Lines",description:"Detect subtle tone, assumptions, and implied meaning in articles.",category:"READING",level:"ADVANCED",estimatedMinutes:6,xpReward:70,iconKey:"book",steps:[
R("acr_1","Urban Mobility Editorial","While expanding expressways occasionally eases congestion for a single season, cities that invest simultaneously in rapid transit and shaded walkways consistently report cleaner air and steadier foot traffic for local shops.","What is the author's main takeaway?",["Wider highways alone permanently solve traffic.","Balanced transit and walkable streets create lasting city benefits.","Local shops dislike pedestrians.","Walking is slower than driving everywhere."],1,"Notice the contrast between 'occasionally eases... for a single season' and 'consistently report'."),
D("acr_2","Case #312: Academic Precision",["The","data","strongly","suggests","that","more","research","are","needed."],7,"is","'Research' is uncountable, so it pairs with singular 'is needed'.")
]},
{id:"adv_mission_leadership",unitTitle:"Unit 5 · Executive & Academic",title:"Mission: Leading a Team Retro",description:"Celebrate wins, surface blockers safely, and align on next steps.",category:"MISSION",level:"ADVANCED",estimatedMinutes:6,xpReward:75,iconKey:"trophy",steps:[
G("aml_1","Sprint Retrospective","Engineer","Honestly, unclear handoffs slowed us down twice this week.",["Thank you for flagging that early. What one checklist tweak would prevent it next sprint?","Stop complaining and work faster.","Ignore it until next year."],0,"Strong leaders reward candor and immediately pivot to one practical solution."),
T("aml_2","Write a concise 1–2 sentence team note thanking everyone for a tough launch and inviting feedback.","Huge thanks to everyone for pulling together on this launch — please share one thing we should keep or improve for next time.",["launch","feedback"],8,"Pairing appreciation with an open feedback invitation builds psychological safety.")
]}
];