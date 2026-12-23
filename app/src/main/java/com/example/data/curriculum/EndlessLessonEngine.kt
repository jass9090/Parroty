package com.example.data.curriculum

import com.example.data.model.CurriculumLesson
import com.example.data.model.EnglishLevel
import com.example.data.model.LessonCategory
import com.example.data.model.LessonStep
import kotlin.random.Random

/**
 * Adds 12 brand-new curated offline lessons (4 per level -> 42 total unlocked offline lessons)
 * plus a procedural Endless Offline Lesson Generator that produces fresh, varied multi-step
 * English lessons forever with zero daily limit and zero internet requirement.
 */
object EndlessLessonEngine {

    val extraCuratedLessons: List<CurriculumLesson> = listOf(
        // ---------------- BEGINNER (+4 -> 14 total) ----------------
        CurriculumLesson(
            id = "beg_family_home",
            unitTitle = "Unit 4 • Everyday World",
            title = "Family & Home Life",
            description = "Describe your family members, rooms, and cozy home routines.",
            category = LessonCategory.VOCABULARY,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 4,
            xpReward = 40,
            iconKey = "home",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "bfh_1",
                    word = "Neighbor",
                    phonetic = "/ˈneɪ.bər/",
                    partOfSpeech = "noun",
                    meaning = "A person who lives next door or very close to your home.",
                    exampleSentence = "Our neighbor shares fresh mangoes every summer.",
                    categoryTag = "Home"
                ),
                LessonStep.WordIntroStep(
                    id = "bfh_2",
                    word = "Kitchen",
                    phonetic = "/ˈkɪtʃ.ən/",
                    partOfSpeech = "noun",
                    meaning = "The room where people cook and prepare meals.",
                    exampleSentence = "Breakfast smells amazing in the kitchen today.",
                    categoryTag = "Home"
                ),
                LessonStep.MultipleChoiceStep(
                    id = "bfh_3",
                    question = "Which sentence correctly talks about your sister?",
                    options = listOf(
                        "My sister live in Amritsar.",
                        "My sister lives in Amritsar.",
                        "My sister living in Amritsar.",
                        "My sister are live in Amritsar."
                    ),
                    correctIndex = 1,
                    explanation = "Use '-s' with singular he/she/it subjects: 'My sister lives'."
                ),
                LessonStep.FillBlankStep(
                    id = "bfh_4",
                    sentenceWithBlank = "We eat dinner together ____ the dining table.",
                    acceptedAnswers = listOf("at"),
                    wordChoices = listOf("at", "in", "between", "under"),
                    explanation = "Use 'at' for sitting around a table: 'at the dining table'."
                ),
                LessonStep.WordOrderStep(
                    id = "bfh_5",
                    instruction = "Build a warm sentence about your home:",
                    scrambledTokens = listOf("I", "love", "my", "bright", "home"),
                    correctSentence = "I love my bright home",
                    explanation = "Adjectives like 'bright' come right before the noun 'home'."
                )
            )
        ),
        CurriculumLesson(
            id = "beg_colors_numbers",
            unitTitle = "Unit 4 • Everyday World",
            title = "Shopping Prices & Quantities",
            description = "Ask prices clearly, count items, and use 'how much' vs 'how many'.",
            category = LessonCategory.GRAMMAR,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 4,
            xpReward = 45,
            iconKey = "tag",
            steps = listOf(
                LessonStep.MultipleChoiceStep(
                    id = "bcn_1",
                    question = "Which question asks for the price of a jacket?",
                    options = listOf(
                        "How many is this jacket?",
                        "How much is this jacket?",
                        "What count is this jacket?",
                        "How long is this jacket?"
                    ),
                    correctIndex = 1,
                    explanation = "Use 'How much' for prices and uncountable things."
                ),
                LessonStep.FillBlankStep(
                    id = "bcn_2",
                    sentenceWithBlank = "How ____ apples do you want to buy?",
                    acceptedAnswers = listOf("many"),
                    wordChoices = listOf("many", "much", "tall", "price"),
                    explanation = "Apples can be counted (1, 2, 3), so use 'How many'."
                ),
                LessonStep.GrammarDetectiveStep(
                    id = "bcn_3",
                    caseTitle = "Case #111: Price Question",
                    sentenceTokens = listOf("How", "many", "money", "do", "you", "need?"),
                    errorTokenIndex = 1,
                    correction = "much",
                    ruleExplanation = "'Money' is uncountable in English — always say 'How much money'."
                ),
                LessonStep.ListeningStep(
                    id = "bcn_4",
                    spokenSentence = "Those blue shoes cost nine hundred rupees today.",
                    question = "What color are the shoes on sale?",
                    options = listOf("Blue", "Green", "Black", "White"),
                    correctIndex = 0,
                    explanation = "The sentence specifically mentioned 'those blue shoes'."
                )
            )
        ),
        CurriculumLesson(
            id = "beg_weather_plans",
            unitTitle = "Unit 4 • Everyday World",
            title = "Weather & Weekend Plans",
            description = "Talk naturally about sunny skies, rain, and what you will do next.",
            category = LessonCategory.READING,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 4,
            xpReward = 45,
            iconKey = "sun",
            steps = listOf(
                LessonStep.ReadingStep(
                    id = "bwp_1",
                    passageTitle = "Sunday Forecast",
                    passage = "Saturday will be breezy and sunny, perfect for a bicycle ride in the park. On Sunday afternoon, light rain is expected, so bring a small umbrella if you visit the market.",
                    question = "What should you carry on Sunday afternoon?",
                    options = listOf("A surfboard", "A small umbrella", "Snow boots", "A tent"),
                    correctIndex = 1,
                    explanation = "Light rain is expected on Sunday afternoon, so the passage suggests an umbrella."
                ),
                LessonStep.FillBlankStep(
                    id = "bwp_2",
                    sentenceWithBlank = "It is very ____ today, so let's fly a kite!",
                    acceptedAnswers = listOf("windy"),
                    wordChoices = listOf("windy", "sleepy", "empty", "heavy"),
                    explanation = "You need strong breeze — 'windy' weather — to fly a kite."
                ),
                LessonStep.WordOrderStep(
                    id = "bwp_3",
                    instruction = "Arrange this weekend plan:",
                    scrambledTokens = listOf("We", "are", "visiting", "grandma", "tomorrow"),
                    correctSentence = "We are visiting grandma tomorrow",
                    explanation = "Present continuous ('are visiting') works nicely for near-future plans."
                )
            )
        ),
        CurriculumLesson(
            id = "beg_mission_market",
            unitTitle = "Unit 4 • Everyday World",
            title = "Mission: Fresh Market Bargaining",
            description = "Ask politely for fresh fruit, weight, and a fair total.",
            category = LessonCategory.MISSION,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 4,
            xpReward = 50,
            iconKey = "shopping",
            steps = listOf(
                LessonStep.MissionDialogueStep(
                    id = "bmm_1",
                    locationLabel = "Corner Fruit Stall",
                    speakerName = "Vendor",
                    speakerLine = "Hello! What would you like today?",
                    options = listOf(
                        "One kilo of fresh tomatoes, please. Are these ripe?",
                        "Give tomato fast now.",
                        "I sleep near tomatoes."
                    ),
                    correctIndex = 0,
                    coachingNote = "Adding 'please' and asking a friendly question sounds warm and fluent."
                ),
                LessonStep.MissionDialogueStep(
                    id = "bmm_2",
                    locationLabel = "Corner Fruit Stall",
                    speakerName = "Vendor",
                    speakerLine = "Yes, just picked this morning! That will be 80 rupees.",
                    options = listOf(
                        "Here you go, thank you! Keep the change.",
                        "Bad number, go away.",
                        "Where is airplane?"
                    ),
                    correctIndex = 0,
                    coachingNote = "'Here you go' is the most natural phrase when handing over cash or paying."
                ),
                LessonStep.WritingStep(
                    id = "bmm_3",
                    scenario = "Write one polite sentence asking for two bottles of cold water at a shop.",
                    modelAnswer = "Could I please have two bottles of cold water?",
                    requiredKeywords = listOf("water"),
                    minWords = 5,
                    explanation = "'Could I please have...' works politely in almost any shop worldwide."
                )
            )
        ),

        // ---------------- INTERMEDIATE (+4 -> 14 total) ----------------
        CurriculumLesson(
            id = "int_travel_airport",
            unitTitle = "Unit 4 • Real-World Fluency",
            title = "Airport Check-In & Gates",
            description = "Handle boarding passes, baggage limits, and gate changes calmly.",
            category = LessonCategory.MISSION,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 55,
            iconKey = "flight",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "ita_1",
                    word = "Boarding pass",
                    phonetic = "/ˈbɔːr.dɪŋ pæs/",
                    partOfSpeech = "noun phrase",
                    meaning = "The ticket (paper or digital) that lets you enter your airplane.",
                    exampleSentence = "Please keep your boarding pass handy at the security gate.",
                    categoryTag = "Travel"
                ),
                LessonStep.MissionDialogueStep(
                    id = "ita_2",
                    locationLabel = "Check-In Desk",
                    speakerName = "Agent",
                    speakerLine = "Would you prefer a window or an aisle seat?",
                    options = listOf(
                        "A window seat would be wonderful, if one is still available.",
                        "Window give me.",
                        "I am driving the bus."
                    ),
                    correctIndex = 0,
                    coachingNote = "Adding 'if one is still available' sounds courteous and natural."
                ),
                LessonStep.ListeningStep(
                    id = "ita_3",
                    spokenSentence = "Attention passengers: Flight two zero four to Singapore has moved to gate twelve.",
                    question = "Which gate should passengers go to now?",
                    options = listOf("Gate 4", "Gate 12", "Gate 20", "Gate 2"),
                    correctIndex = 1,
                    explanation = "Listen for the number right after 'moved to gate': twelve."
                ),
                LessonStep.FillBlankStep(
                    id = "ita_4",
                    sentenceWithBlank = "My suitcase is slightly ____ the weight limit.",
                    acceptedAnswers = listOf("over"),
                    wordChoices = listOf("over", "into", "between", "along"),
                    explanation = "Use 'over the limit' when baggage weighs more than allowed."
                )
            )
        ),
        CurriculumLesson(
            id = "int_tech_online",
            unitTitle = "Unit 4 • Real-World Fluency",
            title = "Tech Calls & Screen Sharing",
            description = "Sound crisp and confident on video meetings and online classes.",
            category = LessonCategory.VOCABULARY,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 55,
            iconKey = "laptop",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "ito_1",
                    word = "Breaking up",
                    phonetic = "/ˈbreɪ.kɪŋ ʌp/",
                    partOfSpeech = "phrasal verb",
                    meaning = "When someone's voice cuts out repeatedly during a call.",
                    exampleSentence = "Sorry, you're breaking up a bit — could you repeat that?",
                    categoryTag = "Calls"
                ),
                LessonStep.MultipleChoiceStep(
                    id = "ito_2",
                    question = "What is the politest way to tell someone their mic is off?",
                    options = listOf(
                        "You are silent forever!",
                        "I think you're still on mute.",
                        "Press button angrily."
                    ),
                    correctIndex = 1,
                    explanation = "'I think you're still on mute' is friendly, clear, and used globally."
                ),
                LessonStep.GrammarDetectiveStep(
                    id = "ito_3",
                    caseTitle = "Case #215: Video Call Phrase",
                    sentenceTokens = listOf("Can", "you", "able", "to", "see", "my", "screen?"),
                    errorTokenIndex = 0,
                    correction = "Are",
                    ruleExplanation = "Say either 'Are you able to see my screen?' or 'Can you see my screen?' — don't mix both."
                ),
                LessonStep.WordOrderStep(
                    id = "ito_4",
                    instruction = "Build a polite meeting follow-up:",
                    scrambledTokens = listOf("I", "will", "share", "the", "slides", "afterward"),
                    correctSentence = "I will share the slides afterward",
                    explanation = "Put 'afterward' cleanly at the end of the clause."
                )
            )
        ),
        CurriculumLesson(
            id = "int_feelings_advice",
            unitTitle = "Unit 4 • Real-World Fluency",
            title = "Giving Friendly Advice",
            description = "Use 'should', 'why don't you', and empathetic tones with friends.",
            category = LessonCategory.GRAMMAR,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 55,
            iconKey = "heart",
            steps = listOf(
                LessonStep.MultipleChoiceStep(
                    id = "ifa_1",
                    question = "Which phrase gives gentle, helpful advice to a tired friend?",
                    options = listOf(
                        "Why don't you take a short break and grab some tea?",
                        "You must never sleep.",
                        "Go away right now."
                    ),
                    correctIndex = 0,
                    explanation = "'Why don't you...' sounds supportive rather than bossy."
                ),
                LessonStep.FillBlankStep(
                    id = "ifa_2",
                    sentenceWithBlank = "If I ____ you, I would practice speaking for ten minutes daily.",
                    acceptedAnswers = listOf("were"),
                    wordChoices = listOf("were", "am", "will", "be"),
                    explanation = "Second conditional advice uses 'If I were you, I would...'."
                ),
                LessonStep.GrammarDetectiveStep(
                    id = "ifa_3",
                    caseTitle = "Case #218: Modal + Base Verb",
                    sentenceTokens = listOf("You", "should", "to", "drink", "more", "water", "today."),
                    errorTokenIndex = 2,
                    correction = "(remove 'to')",
                    ruleExplanation = "Never put 'to' after modal verbs like 'should', 'can', or 'must'."
                )
            )
        ),
        CurriculumLesson(
            id = "int_mission_hotel",
            unitTitle = "Unit 4 • Real-World Fluency",
            title = "Mission: Smooth Hotel Check-In",
            description = "Confirm reservations, ask about breakfast, and request late checkout.",
            category = LessonCategory.MISSION,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 60,
            iconKey = "hotel",
            steps = listOf(
                LessonStep.MissionDialogueStep(
                    id = "imh_1",
                    locationLabel = "Hotel Reception",
                    speakerName = "Receptionist",
                    speakerLine = "Welcome! Do you have a reservation with us?",
                    options = listOf(
                        "Yes, it's under the name Simran Kaur for two nights.",
                        "Maybe room yes.",
                        "I like beds."
                    ),
                    correctIndex = 0,
                    coachingNote = "'It's under the name...' is the exact phrase used at hotels and restaurants."
                ),
                LessonStep.MissionDialogueStep(
                    id = "imh_2",
                    locationLabel = "Hotel Reception",
                    speakerName = "Receptionist",
                    speakerLine = "Is there anything else I can assist you with?",
                    options = listOf(
                        "Could you share the Wi-Fi password and breakfast timings, please?",
                        "Tell me secrets.",
                        "No Wi-Fi talk."
                    ),
                    correctIndex = 0,
                    coachingNote = "Combining two polite requests in one sentence saves time and sounds effortless."
                ),
                LessonStep.ReadingStep(
                    id = "imh_3",
                    passageTitle = "Guest Welcome Card",
                    passage = "Breakfast is served on the rooftop from 7:00 AM to 10:30 AM. Checkout is at noon, though late checkout until 2:00 PM may be requested at the front desk.",
                    question = "Until what time can you request late checkout?",
                    options = listOf("10:30 AM", "12:00 PM", "2:00 PM", "5:00 PM"),
                    correctIndex = 2,
                    explanation = "The welcome card states late checkout is available until 2:00 PM."
                )
            )
        ),

        // ---------------- ADVANCED (+4 -> 14 total) ----------------
        CurriculumLesson(
            id = "adv_negotiation",
            unitTitle = "Unit 5 • Executive & Academic",
            title = "Diplomatic Negotiation Phrases",
            description = "Disagree gracefully, propose compromises, and build consensus.",
            category = LessonCategory.MISSION,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 6,
            xpReward = 70,
            iconKey = "handshake",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "aneg_1",
                    word = "Meet halfway",
                    phonetic = "/miːt ˌhæfˈweɪ/",
                    partOfSpeech = "idiom",
                    meaning = "To compromise so both sides adjust slightly and reach agreement.",
                    exampleSentence = "If you can confirm delivery by Friday, we can meet halfway on pricing.",
                    categoryTag = "Strategy"
                ),
                LessonStep.MissionDialogueStep(
                    id = "aneg_2",
                    locationLabel = "Vendor Call",
                    speakerName = "Partner",
                    speakerLine = "Our full rollout takes twelve weeks, not six.",
                    options = listOf(
                        "I appreciate the timeline constraint. Could we launch a lean pilot in six weeks instead?",
                        "That's totally impossible and unfair.",
                        "Okay, let's cancel everything."
                    ),
                    correctIndex = 0,
                    coachingNote = "Acknowledging constraints before proposing an alternative keeps discussions constructive."
                ),
                LessonStep.FillBlankStep(
                    id = "aneg_3",
                    sentenceWithBlank = "We are open to your proposal, ____ that QA testing stays unhurried.",
                    acceptedAnswers = listOf("provided"),
                    wordChoices = listOf("provided", "despite", "unless", "whereas"),
                    explanation = "'Provided that' introduces a clear condition formally and concisely."
                )
            )
        ),
        CurriculumLesson(
            id = "adv_storytelling_verbs",
            unitTitle = "Unit 5 • Executive & Academic",
            title = "Vivid Verbs for Storytelling",
            description = "Swap tired verbs like 'said' and 'went' for precise, memorable choices.",
            category = LessonCategory.VOCABULARY,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 5,
            xpReward = 65,
            iconKey = "sparkles",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "asv_1",
                    word = "Sparked",
                    phonetic = "/spɑːrkt/",
                    partOfSpeech = "verb",
                    meaning = "Caused a sudden lively reaction, idea, or discussion.",
                    exampleSentence = "Her honest question sparked a breakthrough across the design team.",
                    categoryTag = "Writing"
                ),
                LessonStep.MultipleChoiceStep(
                    id = "asv_2",
                    question = "Which verb best replaces 'very clearly explained'?",
                    options = listOf("Articulated", "Whispered", "Avoided", "Guessed"),
                    correctIndex = 0,
                    explanation = "'Articulated' conveys precision, fluency, and clarity in a single word."
                ),
                LessonStep.FillBlankStep(
                    id = "asv_3",
                    sentenceWithBlank = "The team ____ through the early setback and shipped ahead of target.",
                    acceptedAnswers = listOf("persevered"),
                    wordChoices = listOf("persevered", "vanished", "stumbled", "postponed"),
                    explanation = "'Persevered' means continuing steadily despite difficulty."
                )
            )
        ),
        CurriculumLesson(
            id = "adv_critical_reading",
            unitTitle = "Unit 5 • Executive & Academic",
            title = "Reading Between the Lines",
            description = "Detect subtle tone, assumptions, and implied meaning in articles.",
            category = LessonCategory.READING,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 6,
            xpReward = 70,
            iconKey = "book",
            steps = listOf(
                LessonStep.ReadingStep(
                    id = "acr_1",
                    passageTitle = "Urban Mobility Editorial",
                    passage = "While expanding expressways occasionally eases congestion for a single season, cities that invest simultaneously in rapid transit and shaded walkways consistently report cleaner air and steadier foot traffic for local shops.",
                    question = "What is the author's main takeaway?",
                    options = listOf(
                        "Wider highways alone permanently solve traffic.",
                        "Balanced transit and walkable streets create lasting city benefits.",
                        "Local shops dislike pedestrians.",
                        "Walking is slower than driving everywhere."
                    ),
                    correctIndex = 1,
                    explanation = "Notice the contrast between 'occasionally eases... for a single season' and 'consistently report'."
                ),
                LessonStep.GrammarDetectiveStep(
                    id = "acr_2",
                    caseTitle = "Case #312: Academic Precision",
                    sentenceTokens = listOf("The", "data", "strongly", "suggests", "that", "more", "research", "are", "needed."),
                    errorTokenIndex = 7,
                    correction = "is",
                    ruleExplanation = "'Research' is uncountable, so it pairs with singular 'is needed'."
                )
            )
        ),
        CurriculumLesson(
            id = "adv_mission_leadership",
            unitTitle = "Unit 5 • Executive & Academic",
            title = "Mission: Leading a Team Retro",
            description = "Celebrate wins, surface blockers safely, and align on next steps.",
            category = LessonCategory.MISSION,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 6,
            xpReward = 75,
            iconKey = "trophy",
            steps = listOf(
                LessonStep.MissionDialogueStep(
                    id = "aml_1",
                    locationLabel = "Sprint Retrospective",
                    speakerName = "Engineer",
                    speakerLine = "Honestly, unclear handoffs slowed us down twice this week.",
                    options = listOf(
                        "Thank you for flagging that early. What one checklist tweak would prevent it next sprint?",
                        "Stop complaining and work faster.",
                        "Ignore it until next year."
                    ),
                    correctIndex = 0,
                    coachingNote = "Strong leaders reward candor and immediately pivot to one practical solution."
                ),
                LessonStep.WritingStep(
                    id = "aml_2",
                    scenario = "Write a concise 1–2 sentence team note thanking everyone for a tough launch and inviting feedback.",
                    modelAnswer = "Huge thanks to everyone for pulling together on this launch — please share one thing we should keep or improve for next time.",
                    requiredKeywords = listOf("launch", "feedback"),
                    minWords = 8,
                    explanation = "Pairing appreciation with an open feedback invitation builds psychological safety."
                )
            )
        )
    )

    // --- PROCEDURAL ENDLESS BANKS (COMBINED INFINITELY WITH SEEDED VARIATIONS) ---

    private data class WordSeed(
        val level: EnglishLevel,
        val word: String,
        val phonetic: String,
        val partOfSpeech: String,
        val meaning: String,
        val example: String,
        val tag: String
    )

    private val endlessWords = listOf(
        // Beginner
        WordSeed(EnglishLevel.BEGINNER, "Cheerful", "/ˈtʃɪr.fəl/", "adjective", "Happy, bright, and full of positive energy.", "She gave a cheerful wave from the bus window.", "Feelings"),
        WordSeed(EnglishLevel.BEGINNER, "Borrow", "/ˈbɒr.oʊ/", "verb", "To take something for a short time and return it later.", "May I borrow your blue pen for a minute?", "Daily Life"),
        WordSeed(EnglishLevel.BEGINNER, "Arrive", "/əˈraɪv/", "verb", "To reach a place at the end of a trip.", "The morning train will arrive at seven sharp.", "Travel"),
        WordSeed(EnglishLevel.BEGINNER, "Helpful", "/ˈhelp.fəl/", "adjective", "Ready to assist others and solve problems.", "The shopkeeper was very helpful when I lost my bag.", "People"),
        WordSeed(EnglishLevel.BEGINNER, "Patient", "/ˈpeɪ.ʃənt/", "adjective", "Able to wait calmly without getting upset.", "Good teachers stay patient when students ask twice.", "Mindset"),
        WordSeed(EnglishLevel.BEGINNER, "Quiet", "/ˈkwaɪ.ət/", "adjective", "Making very little noise; peaceful.", "Let's study in the quiet corner near the window.", "Places"),
        WordSeed(EnglishLevel.BEGINNER, "Remember", "/rɪˈmem.bər/", "verb", "To keep something in your mind and not forget it.", "Please remember to lock the front gate tonight.", "Daily Life"),
        WordSeed(EnglishLevel.BEGINNER, "Healthy", "/ˈhel.θi/", "adjective", "Strong, well, and good for your body.", "Fresh fruit makes a healthy evening snack.", "Health"),
        WordSeed(EnglishLevel.BEGINNER, "Delicious", "/dɪˈlɪʃ.əs/", "adjective", "Tasting extremely good.", "My grandmother cooks delicious butter naan.", "Food"),
        WordSeed(EnglishLevel.BEGINNER, "Busy", "/ˈbɪz.i/", "adjective", "Having a lot of things to do.", "Tuesday is always my busiest day at college.", "Routine"),
        // Intermediate
        WordSeed(EnglishLevel.INTERMEDIATE, "Reliable", "/rɪˈlaɪ.ə.bəl/", "adjective", "Consistently trustworthy and easy to depend on.", "He is a reliable friend who always keeps his promise.", "Character"),
        WordSeed(EnglishLevel.INTERMEDIATE, "Postpone", "/poʊstˈpoʊn/", "verb", "To move an event or plan to a later time.", "We had to postpone the cricket match because of rain.", "Plans"),
        WordSeed(EnglishLevel.INTERMEDIATE, "Improve", "/ɪmˈpruːv/", "verb", "To become better step by step.", "Speaking aloud every day helps you improve fluency.", "Growth"),
        WordSeed(EnglishLevel.INTERMEDIATE, "Polite", "/pəˈlaɪt/", "adjective", "Showing respect and good manners when speaking.", "Adding 'please' makes requests polite and warm.", "Social"),
        WordSeed(EnglishLevel.INTERMEDIATE, "Schedule", "/ˈskedʒ.uːl/", "noun", "A plan showing when tasks or events happen.", "My study schedule keeps twenty minutes free for reading.", "Work"),
        WordSeed(EnglishLevel.INTERMEDIATE, "Encourage", "/ɪnˈkɜːr.ɪdʒ/", "verb", "To give someone confidence and hope.", "Her coach encouraged her to apply for the scholarship.", "People"),
        WordSeed(EnglishLevel.INTERMEDIATE, "Flexible", "/ˈflek.sə.bəl/", "adjective", "Able to change or adapt easily when needed.", "Our team stays flexible when client needs shift.", "Career"),
        WordSeed(EnglishLevel.INTERMEDIATE, "Recommend", "/ˌrek.əˈmend/", "verb", "To suggest something because it is good.", "Can you recommend a peaceful café nearby?", "Travel"),
        WordSeed(EnglishLevel.INTERMEDIATE, "Mistake", "/mɪˈsteɪk/", "noun", "An error that teaches you something new.", "Every mistake is simply practice in disguise.", "Mindset"),
        WordSeed(EnglishLevel.INTERMEDIATE, "Manage", "/ˈmæn.ɪdʒ/", "verb", "To handle a task or succeed despite challenges.", "How do you manage both work and evening classes?", "Career"),
        // Advanced
        WordSeed(EnglishLevel.ADVANCED, "Concise", "/kənˈsaɪs/", "adjective", "Giving full meaning clearly in very few words.", "Executives love concise updates that respect their time.", "Writing"),
        WordSeed(EnglishLevel.ADVANCED, "Insightful", "/ɪnˈsaɪt.fəl/", "adjective", "Showing deep, thoughtful understanding.", "She shared an insightful critique of our onboarding flow.", "Leadership"),
        WordSeed(EnglishLevel.ADVANCED, "Navigate", "/ˈnæv.ɪ.ɡeɪt/", "verb", "To handle a complex situation calmly and skillfully.", "Clear communication helps teams navigate ambiguity.", "Career"),
        WordSeed(EnglishLevel.ADVANCED, "Perspective", "/pərˈspek.tɪv/", "noun", "A thoughtful point of view or way of seeing something.", "Hearing another perspective sharpens your own thinking.", "Mindset"),
        WordSeed(EnglishLevel.ADVANCED, "Prioritize", "/praɪˈɔːr.ə.taɪz/", "verb", "To rank tasks by urgency and real impact.", "Great planners prioritize high-impact work first.", "Productivity"),
        WordSeed(EnglishLevel.ADVANCED, "Subtle", "/ˈsʌt.əl/", "adjective", "Delicate, understated, and not immediately obvious.", "Tone creates a subtle difference between firm and rude.", "Language"),
        WordSeed(EnglishLevel.ADVANCED, "Consensus", "/kənˈsen.səs/", "noun", "General agreement reached across a group.", "After ten minutes of debate, the team reached consensus.", "Leadership"),
        WordSeed(EnglishLevel.ADVANCED, "Adaptable", "/əˈdæp.tə.bəl/", "adjective", "Able to adjust rapidly to unfamiliar conditions.", "Adaptable learners thrive in changing industries.", "Career"),
        WordSeed(EnglishLevel.ADVANCED, "Empathy", "/ˈem.pə.θi/", "noun", "The ability to understand another person's feelings.", "Empathy transforms ordinary service into trust.", "Leadership"),
        WordSeed(EnglishLevel.ADVANCED, "Authentic", "/ɔːˈθen.tɪk/", "adjective", "Genuine, honest, and true to yourself.", "Learners connect fastest with authentic stories.", "Communication")
    )

    private data class FillSeed(
        val level: EnglishLevel,
        val sentence: String,
        val answer: String,
        val distractors: List<String>,
        val explanation: String
    )

    private val endlessFillBlanks = listOf(
        FillSeed(EnglishLevel.BEGINNER, "She ____ her teeth twice every day.", "brushes", listOf("brush", "brusheding", "brushing"), "Singular 'she' takes '-es' in simple present: 'brushes'."),
        FillSeed(EnglishLevel.BEGINNER, "There ____ three books on my study desk.", "are", listOf("is", "am", "be"), "Plural 'three books' uses 'are'."),
        FillSeed(EnglishLevel.BEGINNER, "I usually wake up ____ six in the morning.", "at", listOf("on", "in", "by"), "Use 'at' before exact clock times."),
        FillSeed(EnglishLevel.BEGINNER, "Yesterday we ____ a funny movie together.", "watched", listOf("watch", "watches", "watching"), "'Yesterday' calls for the past tense: 'watched'."),
        FillSeed(EnglishLevel.BEGINNER, "Could you please ____ the window? It is warm.", "open", listOf("opened", "opens", "opening"), "Use base verb 'open' right after 'Could you'."),
        FillSeed(EnglishLevel.INTERMEDIATE, "I have lived in this city ____ 2021.", "since", listOf("for", "during", "from"), "Use 'since' with a specific starting point like '2021'."),
        FillSeed(EnglishLevel.INTERMEDIATE, "By the time we arrived, the bus had already ____.", "left", listOf("leave", "leaving", "leaves"), "Past perfect uses 'had + past participle' ('left')."),
        FillSeed(EnglishLevel.INTERMEDIATE, "She looks forward to ____ her cousins this weekend.", "meeting", listOf("meet", "met", "meets"), "'Look forward to' is followed by the '-ing' gerund."),
        FillSeed(EnglishLevel.INTERMEDIATE, "He studied hard; ____, he scored top marks.", "therefore", listOf("although", "unless", "beside"), "'Therefore' clearly connects cause and result."),
        FillSeed(EnglishLevel.INTERMEDIATE, "Would you mind ____ down the music slightly?", "turning", listOf("turn", "turned", "to turn"), "'Would you mind' always takes the '-ing' form."),
        FillSeed(EnglishLevel.ADVANCED, "Had I known about the delay, I ____ left earlier.", "would have", listOf("will have", "am", "should be"), "Inverted third conditional uses 'would have + past participle'."),
        FillSeed(EnglishLevel.ADVANCED, "Her argument was persuasive ____ its occasional gaps.", "despite", listOf("although", "even", "unless"), "'Despite' takes a noun phrase ('its occasional gaps')."),
        FillSeed(EnglishLevel.ADVANCED, "The committee insisted that the report ____ submitted promptly.", "be", listOf("is", "was", "been"), "Formal subjunctive after 'insist that' uses base 'be'."),
        FillSeed(EnglishLevel.ADVANCED, "Not only did revenue grow, ____ customer satisfaction soared.", "but", listOf("or", "unless", "while"), "Pair 'Not only' with 'but (also)' for balanced emphasis.")
    )

    private data class DetectiveSeed(
        val level: EnglishLevel,
        val title: String,
        val tokens: List<String>,
        val errorIndex: Int,
        val correction: String,
        val rule: String
    )

    private val endlessDetectives = listOf(
        DetectiveSeed(EnglishLevel.BEGINNER, "Verb Match Check", listOf("He", "go", "to", "school", "by", "bus."), 1, "goes", "Use 'goes' with he/she/it in simple present."),
        DetectiveSeed(EnglishLevel.BEGINNER, "Past Tense Clue", listOf("I", "buyed", "fresh", "milk", "yesterday."), 1, "bought", "'Buy' is irregular — past tense is 'bought'."),
        DetectiveSeed(EnglishLevel.BEGINNER, "Article Spotter", listOf("She", "is", "eating", "a", "apple", "now."), 3, "an", "Use 'an' before vowel sounds like 'apple'."),
        DetectiveSeed(EnglishLevel.INTERMEDIATE, "Preposition Fix", listOf("I", "am", "good", "in", "speaking", "English."), 3, "at", "Always say 'good at' a skill or activity."),
        DetectiveSeed(EnglishLevel.INTERMEDIATE, "Since vs For", listOf("We", "waited", "here", "since", "two", "hours."), 3, "for", "Use 'for' with a duration ('two hours')."),
        DetectiveSeed(EnglishLevel.INTERMEDIATE, "Double Negative", listOf("He", "didn't", "say", "nothing", "about", "it."), 3, "anything", "After 'didn't', use 'anything' instead of 'nothing'."),
        DetectiveSeed(EnglishLevel.ADVANCED, "Redundant Word", listOf("They", "returned", "back", "to", "Delhi", "last", "night."), 2, "(remove 'back')", "'Return' already means 'go back'."),
        DetectiveSeed(EnglishLevel.ADVANCED, "Countable Trap", listOf("Thank", "you", "for", "the", "useful", "informations."), 5, "information", "'Information' is uncountable — never add '-s'."),
        DetectiveSeed(EnglishLevel.ADVANCED, "Parallel Flow", listOf("She", "enjoys", "reading,", "hiking,", "and", "to", "cook."), 5, "cooking", "Match all three items as '-ing' forms.")
    )

    private data class WordOrderSeed(
        val level: EnglishLevel,
        val tokens: List<String>,
        val sentence: String,
        val tip: String
    )

    private val endlessOrders = listOf(
        WordOrderSeed(EnglishLevel.BEGINNER, listOf("Please", "speak", "a", "little", "slower"), "Please speak a little slower", "Start polite requests with 'Please'."),
        WordOrderSeed(EnglishLevel.BEGINNER, listOf("My", "friend", "plays", "cricket", "well"), "My friend plays cricket well", "Adverbs like 'well' come after the object."),
        WordOrderSeed(EnglishLevel.INTERMEDIATE, listOf("Could", "you", "explain", "that", "again?"), "Could you explain that again?", "Polite questions invert 'Could' + subject."),
        WordOrderSeed(EnglishLevel.INTERMEDIATE, listOf("I", "practice", "English", "every", "morning"), "I practice English every morning", "Time expressions fit naturally at the end."),
        WordOrderSeed(EnglishLevel.ADVANCED, listOf("Clarity", "matters", "more", "than", "speed"), "Clarity matters more than speed", "Clean comparisons use 'more ... than'."),
        WordOrderSeed(EnglishLevel.ADVANCED, listOf("Let's", "align", "on", "our", "top", "goal"), "Let's align on our top goal", "'Align on' is crisp executive phrasing.")
    )

    private data class DialogueSeed(
        val level: EnglishLevel,
        val place: String,
        val speaker: String,
        val line: String,
        val options: List<String>,
        val correctIndex: Int,
        val note: String
    )

    private val endlessDialogues = listOf(
        DialogueSeed(EnglishLevel.BEGINNER, "Bus Stop", "Stranger", "Excuse me, does this bus go to the railway station?", listOf("Yes, it stops right outside the main gate.", "Station eat rice.", "No bus tomorrow sleep."), 0, "Friendly, direct answers help travelers feel welcome."),
        DialogueSeed(EnglishLevel.BEGINNER, "Bookstore", "Clerk", "Are you looking for anything special today?", listOf("Yes, I'm looking for a beginner English storybook.", "Book red go.", "I don't know chairs."), 0, "'I'm looking for...' is useful in every store."),
        DialogueSeed(EnglishLevel.INTERMEDIATE, "Team Standup", "Manager", "How is the report coming along?", listOf("Almost done — I'll send the final draft by 4 PM.", "Report sleeping.", "Very mystery today."), 0, "Give a status plus an exact time whenever possible."),
        DialogueSeed(EnglishLevel.INTERMEDIATE, "Coffee Shop", "Friend", "Sorry I'm ten minutes late! Traffic was crazy.", listOf("No worries at all, I just grabbed us a table.", "Late crime forever.", "Go back outside."), 0, "'No worries at all' is warm, relaxed, and forgiving."),
        DialogueSeed(EnglishLevel.ADVANCED, "Client Review", "Client", "Why should we prioritize phase one right now?", listOf("It delivers measurable value fastest while lowering rollout risk.", "Because I guessed.", "Let's avoid answering."), 0, "Tie recommendations directly to value and lower risk."),
        DialogueSeed(EnglishLevel.ADVANCED, "Panel Q&A", "Host", "That's a tough trade-off. How do you weigh speed against accuracy?", listOf("We move fast on reversible experiments and stay rigorous on final commitments.", "Speed always deletes quality.", "No trade-off exists anywhere."), 0, "Distinguishing reversible vs irreversible calls sounds deeply thoughtful.")
    )

    private val endlessThemes = listOf(
        "Daily Fluency Sprint",
        "Confidence Booster",
        "Real-World Express",
        "Smart Vocabulary Mix",
        "Grammar Power-Up",
        "Parroty Challenge",
        "Quick Mastery Drill",
        "Everyday Talk Studio",
        "Fluency Rocket",
        "Memory Spark Session"
    )

    /**
     * Generates a brand-new, endless, 100%-offline multi-step English lesson.
     * Can be called infinitely — each call mixes fresh items with a new session number.
     */
    fun generateEndlessOfflineLesson(
        level: EnglishLevel,
        focusCategory: LessonCategory? = null,
        sessionNumber: Int = 1
    ): CurriculumLesson {
        val stamp = System.currentTimeMillis()
        val rng = Random(stamp + sessionNumber * 31L)
        val steps = mutableListOf<LessonStep>()

        fun <T> pickForLevel(items: List<T>, levelOf: (T) -> EnglishLevel): List<T> {
            val matching = items.filter { levelOf(it) == level }
            val fallback = if (matching.size >= 2) matching else items
            return fallback.shuffled(rng)
        }

        val words = pickForLevel(endlessWords) { it.level }
        val fills = pickForLevel(endlessFillBlanks) { it.level }
        val detectives = pickForLevel(endlessDetectives) { it.level }
        val orders = pickForLevel(endlessOrders) { it.level }
        val dialogues = pickForLevel(endlessDialogues) { it.level }

        // Step 1: Word intro (+ optional second word)
        words.firstOrNull()?.let { w ->
            steps += LessonStep.WordIntroStep(
                id = "ew1_$stamp",
                word = w.word,
                phonetic = w.phonetic,
                partOfSpeech = w.partOfSpeech,
                meaning = w.meaning,
                exampleSentence = w.example,
                categoryTag = w.tag
            )
        }

        // Step 2: Vocab multiple choice built from a different word in the bank
        if (words.size >= 2) {
            val target = words[1]
            val wrongMeanings = endlessWords
                .filter { it.word != target.word }
                .shuffled(rng)
                .take(3)
                .map { it.meaning }
            val options = (listOf(target.meaning) + wrongMeanings).shuffled(rng)
            val correctIdx = options.indexOf(target.meaning).coerceAtLeast(0)
            steps += LessonStep.MultipleChoiceStep(
                id = "emc_$stamp",
                question = "What does \"${target.word}\" mean?",
                options = options,
                correctIndex = correctIdx,
                explanation = "\"${target.word}\" ${target.phonetic}: ${target.example}"
            )
        }

        // Step 3: Fill in the blank
        fills.firstOrNull()?.let { f ->
            steps += LessonStep.FillBlankStep(
                id = "efb_$stamp",
                sentenceWithBlank = f.sentence,
                acceptedAnswers = listOf(f.answer),
                wordChoices = (listOf(f.answer) + f.distractors).shuffled(rng),
                explanation = f.explanation
            )
        }

        // Step 4: Grammar Detective
        detectives.firstOrNull()?.let { d ->
            steps += LessonStep.GrammarDetectiveStep(
                id = "edet_$stamp",
                caseTitle = "Case #${100 + (sessionNumber % 899)}: ${d.title}",
                sentenceTokens = d.tokens,
                errorTokenIndex = d.errorIndex,
                correction = d.correction,
                ruleExplanation = d.rule
            )
        }

        // Step 5: Word order or Listening mix
        if (rng.nextBoolean() && orders.isNotEmpty()) {
            val o = orders.first()
            steps += LessonStep.WordOrderStep(
                id = "ewo_$stamp",
                instruction = "Put the words in the most natural order:",
                scrambledTokens = o.tokens.shuffled(rng),
                correctSentence = o.sentence,
                explanation = o.tip
            )
        } else {
            val w = words.getOrElse(2) { words.first() }
            val distractorWords = endlessWords
                .filter { it.word != w.word }
                .shuffled(rng)
                .take(3)
                .map { it.word }
            val options = (listOf(w.word) + distractorWords).shuffled(rng)
            steps += LessonStep.ListeningStep(
                id = "elis_$stamp",
                spokenSentence = w.example,
                question = "Which key word did you hear in the sentence?",
                options = options,
                correctIndex = options.indexOf(w.word).coerceAtLeast(0),
                explanation = "You heard: \"${w.example}\""
            )
        }

        // Step 6: Real-life dialogue
        dialogues.firstOrNull()?.let { dlg ->
            val correctText = dlg.options[dlg.correctIndex]
            val shuffledOpts = dlg.options.shuffled(rng)
            steps += LessonStep.MissionDialogueStep(
                id = "edlg_$stamp",
                locationLabel = dlg.place,
                speakerName = dlg.speaker,
                speakerLine = dlg.line,
                options = shuffledOpts,
                correctIndex = shuffledOpts.indexOf(correctText).coerceAtLeast(0),
                coachingNote = dlg.note
            )
        }

        val chosenCategory = focusCategory ?: listOf(
            LessonCategory.VOCABULARY,
            LessonCategory.GRAMMAR,
            LessonCategory.DETECTIVE,
            LessonCategory.MISSION,
            LessonCategory.LISTENING
        ).random(rng)

        val theme = endlessThemes[sessionNumber % endlessThemes.size]
        return CurriculumLesson(
            id = "endless_${level.name.lowercase()}_$stamp",
            unitTitle = "Endless Offline Studio • #$sessionNumber",
            title = "$theme #$sessionNumber",
            description = "Fresh ${level.displayName} ${chosenCategory.displayName.lowercase()} session generated offline — no daily limit.",
            category = chosenCategory,
            level = level,
            estimatedMinutes = 4,
            xpReward = 45,
            iconKey = "infinity",
            steps = steps
        )
    }
}
