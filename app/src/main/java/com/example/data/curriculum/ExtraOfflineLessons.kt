package com.example.data.curriculum

import com.example.data.model.CurriculumLesson
import com.example.data.model.EnglishLevel
import com.example.data.model.LessonCategory
import com.example.data.model.LessonStep

/**
 * Additional pre-bundled offline lessons expanding each level to 10 structured lessons
 * (30 total offline lessons with zero daily lock) plus a randomized unlimited offline mixer.
 */
object ExtraOfflineLessons {

    val items: List<CurriculumLesson> = listOf(
        // --- BEGINNER (+2 -> 10 total) ---
        CurriculumLesson(
            id = "beg_time_routines",
            unitTitle = "Unit 3 • Everyday World",
            title = "Time, Days & Routines",
            description = "Talk naturally about clock times, weekdays, and morning schedules.",
            category = LessonCategory.VOCABULARY,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 4,
            xpReward = 35,
            iconKey = "schedule",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "btr_1",
                    word = "Schedule",
                    phonetic = "/ˈskedʒuːl/",
                    partOfSpeech = "noun",
                    meaning = "A plan showing when tasks or events will happen.",
                    exampleSentence = "My morning schedule starts with tea at seven.",
                    categoryTag = "Daily Life"
                ),
                LessonStep.ListeningStep(
                    id = "btr_2",
                    spokenSentence = "The bus arrives at half past eight every Monday.",
                    question = "What time does the bus arrive?",
                    options = listOf("8:00", "8:15", "8:30", "9:30"),
                    correctIndex = 2,
                    explanation = "'Half past eight' means thirty minutes after eight (8:30)."
                ),
                LessonStep.FillBlankStep(
                    id = "btr_3",
                    sentenceWithBlank = "We always visit our grandparents ___ Sunday.",
                    acceptedAnswers = listOf("on"),
                    wordChoices = listOf("in", "on", "at", "by"),
                    explanation = "Use 'on' before specific days of the week (on Monday, on Sunday)."
                ),
                LessonStep.WordOrderStep(
                    id = "btr_4",
                    instruction = "Put the daily routine sentence in order:",
                    scrambledTokens = listOf("at", "I", "six", "up", "wake", "o'clock."),
                    correctSentence = "I wake up at six o'clock.",
                    explanation = "Use 'at' for exact clock times: wake up + at + time."
                )
            )
        ),
        CurriculumLesson(
            id = "beg_mission_clinic",
            unitTitle = "Unit 3 • Everyday World",
            title = "Mission: Visiting a Clinic",
            description = "Explain simple symptoms and book an appointment calmly.",
            category = LessonCategory.MISSION,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 4,
            xpReward = 40,
            iconKey = "medical_services",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "bmc_1",
                    word = "Appointment",
                    phonetic = "/əˈpɔɪntmənt/",
                    partOfSpeech = "noun",
                    meaning = "A fixed time arranged to meet someone, such as a doctor.",
                    exampleSentence = "I have a doctor's appointment at three o'clock.",
                    categoryTag = "Health"
                ),
                LessonStep.MissionDialogueStep(
                    id = "bmc_2",
                    locationLabel = "Neighborhood Clinic",
                    speakerName = "Receptionist",
                    speakerLine = "Good afternoon! How can I help you today?",
                    options = listOf(
                        "I would like to see a doctor. I have a sore throat.",
                        "Give medicine table now.",
                        "I am eating a chair."
                    ),
                    correctIndex = 0,
                    coachingNote = "'I would like to...' is polite and clear at any clinic desk."
                ),
                LessonStep.MultipleChoiceStep(
                    id = "bmc_3",
                    question = "Which sentence clearly says when a headache started?",
                    options = listOf(
                        "My head hurts since tomorrow.",
                        "I have had a headache since morning.",
                        "Headache is very blue today.",
                        "I am headache yesterday."
                    ),
                    correctIndex = 1,
                    explanation = "Use 'have had ... since [starting point]' for a symptom that is still happening."
                ),
                LessonStep.WritingStep(
                    id = "bmc_4",
                    scenario = "Write one polite line asking the receptionist for a morning appointment.",
                    modelAnswer = "Could I book a morning appointment with Dr. Mehta, please?",
                    requiredKeywords = listOf("appointment", "morning"),
                    minWords = 5,
                    explanation = "Pairing 'Could I book...' with 'please' sounds courteous and confident."
                )
            )
        ),

        // --- INTERMEDIATE (+3 -> 10 total) ---
        CurriculumLesson(
            id = "int_phrasal_verbs",
            unitTitle = "Unit 3 • Natural Fluency",
            title = "Everyday Phrasal Verbs",
            description = "Master figure out, catch up, look after, and give up in real talk.",
            category = LessonCategory.VOCABULARY,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 45,
            iconKey = "bolt",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "ipv_1",
                    word = "Figure out",
                    phonetic = "/ˈfɪɡjər aʊt/",
                    partOfSpeech = "phrasal verb",
                    meaning = "To understand or find the solution to a problem.",
                    exampleSentence = "Don't worry, we will figure out the fastest route together.",
                    categoryTag = "Phrasal Verbs"
                ),
                LessonStep.MultipleChoiceStep(
                    id = "ipv_2",
                    question = "Choose the best meaning of 'catch up with a friend':",
                    options = listOf(
                        "To argue about old plans",
                        "To talk and share recent news after some time apart",
                        "To forget someone's phone number",
                        "To lend them a raincoat"
                    ),
                    correctIndex = 1,
                    explanation = "'Catch up' is the most natural way to say talking about what's new in life."
                ),
                LessonStep.FillBlankStep(
                    id = "ipv_3",
                    sentenceWithBlank = "Could you ___ after my plants while I travel next week?",
                    acceptedAnswers = listOf("look"),
                    wordChoices = listOf("look", "make", "give", "run"),
                    explanation = "'Look after' means to take care of someone or something."
                ),
                LessonStep.WordOrderStep(
                    id = "ipv_4",
                    instruction = "Build the encouraging sentence:",
                    scrambledTokens = listOf("feels", "when", "give", "Never", "it", "up", "hard."),
                    correctSentence = "Never give up when it feels hard.",
                    explanation = "'Give up' means to stop trying."
                )
            )
        ),
        CurriculumLesson(
            id = "int_mission_phone",
            unitTitle = "Unit 3 • Natural Fluency",
            title = "Mission: Phone Calls & Bookings",
            description = "Handle noisy connections, confirm spellings, and reschedule smoothly.",
            category = LessonCategory.MISSION,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 50,
            iconKey = "call",
            steps = listOf(
                LessonStep.MissionDialogueStep(
                    id = "imp_1",
                    locationLabel = "Phone Call • Delivery Support",
                    speakerName = "Agent",
                    speakerLine = "Your parcel is set for 2 PM, though traffic is heavy—sorry, did you catch that?",
                    options = listOf(
                        "Your voice broke up slightly. Could you repeat the delivery time, please?",
                        "No, shout at the telephone immediately.",
                        "Thank you, the soup tastes wonderful."
                    ),
                    correctIndex = 0,
                    coachingNote = "'Your voice broke up slightly' is crisp, natural phone English."
                ),
                LessonStep.ListeningStep(
                    id = "imp_2",
                    spokenSentence = "Would it be possible to reschedule our Friday meeting to Tuesday at ten?",
                    question = "What is the caller asking to do?",
                    options = listOf(
                        "Cancel the project permanently",
                        "Move Friday's meeting to Tuesday at 10",
                        "Invite ten new customers",
                        "Meet on Friday night instead"
                    ),
                    correctIndex = 1,
                    explanation = "'Reschedule X to Y' politely proposes moving an existing appointment."
                ),
                LessonStep.FillBlankStep(
                    id = "imp_3",
                    sentenceWithBlank = "Hold ___ for just a second while I grab a pen.",
                    acceptedAnswers = listOf("on"),
                    wordChoices = listOf("on", "off", "in", "over"),
                    explanation = "'Hold on' is a friendly way to ask someone to wait briefly on a call."
                ),
                LessonStep.WritingStep(
                    id = "imp_4",
                    scenario = "Write a short message asking to reschedule your 4 PM call to tomorrow morning.",
                    modelAnswer = "Hi, could we please reschedule our 4 PM call to tomorrow morning?",
                    requiredKeywords = listOf("reschedule", "tomorrow"),
                    minWords = 6,
                    explanation = "Keep scheduling texts polite, specific, and easy to confirm."
                )
            )
        ),
        CurriculumLesson(
            id = "int_detective_tenses",
            unitTitle = "Unit 3 • Natural Fluency",
            title = "Detective: Past vs Present Perfect",
            description = "Track down classic tense slip-ups with 'yesterday', 'since', and 'already'.",
            category = LessonCategory.DETECTIVE,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 50,
            iconKey = "search",
            steps = listOf(
                LessonStep.GrammarDetectiveStep(
                    id = "idt_1",
                    caseTitle = "Case #101: Finished Past Time",
                    sentenceTokens = listOf("I", "have", "visited", "Amritsar", "last", "winter."),
                    errorTokenIndex = 1,
                    correction = "(remove 'have' -> visited)",
                    ruleExplanation = "Use simple past ('visited')—not present perfect—with finished time words like 'last winter' or 'yesterday'."
                ),
                LessonStep.GrammarDetectiveStep(
                    id = "idt_2",
                    caseTitle = "Case #102: Since vs For",
                    sentenceTokens = listOf("She", "has", "worked", "here", "since", "three", "years."),
                    errorTokenIndex = 4,
                    correction = "for",
                    ruleExplanation = "Use 'for' with a duration (three years) and 'since' with a starting point (2023)."
                ),
                LessonStep.MultipleChoiceStep(
                    id = "idt_3",
                    question = "Pick the grammatically accurate sentence:",
                    options = listOf(
                        "Did you ever ate Japanese ramen?",
                        "Have you ever tried masala chai with ginger?",
                        "I have seen that film two days ago.",
                        "He live in Chandigarh since 2020."
                    ),
                    correctIndex = 1,
                    explanation = "Life experience questions without a specific date use 'Have you ever + past participle'."
                ),
                LessonStep.FillBlankStep(
                    id = "idt_4",
                    sentenceWithBlank = "Thanks for reminding me — I have ___ emailed the notes.",
                    acceptedAnswers = listOf("already"),
                    wordChoices = listOf("already", "yet", "ago", "last"),
                    explanation = "Use 'already' in positive statements for something finished earlier than expected."
                )
            )
        ),

        // --- ADVANCED (+5 -> 10 total) ---
        CurriculumLesson(
            id = "adv_work_idioms",
            unitTitle = "Unit 3 • Executive Expression",
            title = "Workplace Idioms in Context",
            description = "Use 'on the same page', 'ballpark figure', and 'iron out' tastefully.",
            category = LessonCategory.VOCABULARY,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 5,
            xpReward = 60,
            iconKey = "work",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "awi_1",
                    word = "Iron out",
                    phonetic = "/ˈaɪərn aʊt/",
                    partOfSpeech = "idiom",
                    meaning = "To resolve small remaining problems or details smoothly.",
                    exampleSentence = "Let's meet briefly to iron out the launch checklist.",
                    categoryTag = "Business Idioms"
                ),
                LessonStep.MultipleChoiceStep(
                    id = "awi_2",
                    question = "If your manager asks for a 'ballpark figure', what do they want?",
                    options = listOf(
                        "An exact invoice down to the last cent",
                        "A rough, reasonable estimate",
                        "A seating chart for a stadium",
                        "A competitor's legal contract"
                    ),
                    correctIndex = 1,
                    explanation = "A 'ballpark figure' is an approximate number used during early planning."
                ),
                LessonStep.FillBlankStep(
                    id = "awi_3",
                    sentenceWithBlank = "Let's send a quick recap so everyone stays on the same ___.",
                    acceptedAnswers = listOf("page"),
                    wordChoices = listOf("page", "desk", "road", "ladder"),
                    explanation = "'On the same page' means sharing the same understanding of goals and next steps."
                ),
                LessonStep.ReadingStep(
                    id = "awi_4",
                    passageTitle = "Product Huddle Note",
                    passage = "After yesterday's usability test, the team agreed to go back to the drawing board on the checkout screen, while keeping the rest of the release on track.",
                    question = "What will happen to the checkout screen?",
                    options = listOf(
                        "It will ship unchanged tonight",
                        "It will be redesigned from a fresh start",
                        "It will be printed on posters",
                        "The entire release is canceled"
                    ),
                    correctIndex = 1,
                    explanation = "'Go back to the drawing board' means starting a design over with fresh insight."
                )
            )
        ),
        CurriculumLesson(
            id = "adv_conditionals",
            unitTitle = "Unit 3 • Executive Expression",
            title = "Hypothetical Conditionals",
            description = "Contrast second and third conditionals for strategy and hindsight.",
            category = LessonCategory.GRAMMAR,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 6,
            xpReward = 65,
            iconKey = "account_tree",
            steps = listOf(
                LessonStep.MultipleChoiceStep(
                    id = "ac_1",
                    question = "Complete the third conditional (past regret/hindsight): 'If we had tested earlier, we ___ the outage.'",
                    options = listOf(
                        "will prevent",
                        "would prevent",
                        "would have prevented",
                        "prevented"
                    ),
                    correctIndex = 2,
                    explanation = "Third conditional follows: If + past perfect, would have + past participle."
                ),
                LessonStep.FillBlankStep(
                    id = "ac_2",
                    sentenceWithBlank = "If I ___ in your position, I would negotiate a phased timeline.",
                    acceptedAnswers = listOf("were"),
                    wordChoices = listOf("were", "am", "will be", "had been"),
                    explanation = "Formal and fluent English uses subjunctive 'were' in 'If I were you / in your position'."
                ),
                LessonStep.WordOrderStep(
                    id = "ac_3",
                    instruction = "Arrange this crisp strategic hypothesis:",
                    scrambledTokens = listOf("grow.", "invested", "more,", "we", "retention", "If", "would"),
                    correctSentence = "If we invested more, retention would grow.",
                    explanation = "Second conditional pairs simple past in the 'if' clause with 'would + base verb'."
                ),
                LessonStep.WritingStep(
                    id = "ac_4",
                    scenario = "Write one sentence using 'If I had more free time, I would...' about a skill you want to build.",
                    modelAnswer = "If I had more free time, I would practice public speaking every weekend.",
                    requiredKeywords = listOf("if", "would"),
                    minWords = 8,
                    explanation = "Great hypothetical statements connect a clear condition to a concrete outcome."
                )
            )
        ),
        CurriculumLesson(
            id = "adv_listening_debate",
            unitTitle = "Unit 3 • Executive Expression",
            title = "Listening: Weighing Trade-Offs",
            description = "Catch nuance, contrast markers, and balanced viewpoints in spoken English.",
            category = LessonCategory.LISTENING,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 5,
            xpReward = 60,
            iconKey = "headphones",
            steps = listOf(
                LessonStep.ListeningStep(
                    id = "ald_1",
                    spokenSentence = "While remote work trims commute stress, hybrid schedules often spark quicker collaboration on new projects.",
                    question = "What is the speaker's main view?",
                    options = listOf(
                        "Remote work has zero benefits",
                        "Both remote and hybrid models offer distinct strengths",
                        "Commuting reduces collaboration",
                        "New projects should never be discussed"
                    ),
                    correctIndex = 1,
                    explanation = "'While...' signals a balanced concession comparing two valid advantages."
                ),
                LessonStep.ListeningStep(
                    id = "ald_2",
                    spokenSentence = "We opted for solar batteries not because they were the cheapest upfront, but because maintenance costs drop sharply over five years.",
                    question = "Why were solar batteries chosen?",
                    options = listOf(
                        "They had the lowest initial purchase price",
                        "They require lower long-term maintenance costs",
                        "They last only five days",
                        "No other batteries existed"
                    ),
                    correctIndex = 1,
                    explanation = "Listen for 'not because X, but because Y' to pinpoint the real justification."
                ),
                LessonStep.MultipleChoiceStep(
                    id = "ald_3",
                    question = "Which transition best introduces an unexpected contrast?",
                    options = listOf("Nevertheless", "Similarly", "For instance", "Therefore"),
                    correctIndex = 0,
                    explanation = "'Nevertheless' introduces a surprising contrast while keeping a formal, articulate tone."
                )
            )
        ),
        CurriculumLesson(
            id = "adv_detective_polish",
            unitTitle = "Unit 4 • Mastery Lab",
            title = "Detective: Prepositions & Flow",
            description = "Spot high-level errors that even fluent speakers occasionally miss.",
            category = LessonCategory.DETECTIVE,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 5,
            xpReward = 65,
            iconKey = "search",
            steps = listOf(
                LessonStep.GrammarDetectiveStep(
                    id = "adp_1",
                    caseTitle = "Case #301: Unnecessary Preposition",
                    sentenceTokens = listOf("Let's", "discuss", "about", "the", "quarterly", "budget."),
                    errorTokenIndex = 2,
                    correction = "(remove 'about')",
                    ruleExplanation = "'Discuss' already means 'talk about', so use 'discuss the budget' directly."
                ),
                LessonStep.GrammarDetectiveStep(
                    id = "adp_2",
                    caseTitle = "Case #302: Uncountable Noun",
                    sentenceTokens = listOf("She", "shared", "several", "helpful", "advices", "before", "my", "talk."),
                    errorTokenIndex = 4,
                    correction = "pieces of advice",
                    ruleExplanation = "'Advice' (like 'feedback' and 'information') is uncountable—never add '-s'."
                ),
                LessonStep.GrammarDetectiveStep(
                    id = "adp_3",
                    caseTitle = "Case #303: Parallel Structure",
                    sentenceTokens = listOf("Our", "goal", "is", "clarity,", "speed,", "and", "being", "accurate."),
                    errorTokenIndex = 6,
                    correction = "accuracy",
                    ruleExplanation = "Keep items in a list matching in form: three crisp nouns ('clarity, speed, and accuracy')."
                ),
                LessonStep.MultipleChoiceStep(
                    id = "adp_4",
                    question = "Which sentence is completely natural and error-free?",
                    options = listOf(
                        "Please revert back to me with your informations.",
                        "Please reply with your updated details by Friday.",
                        "I look forward to meet you tomorrow.",
                        "Despite of the delay, the launch succeeded."
                    ),
                    correctIndex = 1,
                    explanation = "Avoid redundant 'revert back' and uncountable 'informations'; 'reply with your details' is crisp globally."
                )
            )
        ),
        CurriculumLesson(
            id = "adv_mission_growth",
            unitTitle = "Unit 4 • Mastery Lab",
            title = "Mission: Career Growth Review",
            description = "Highlight measurable achievements and ask for constructive feedback.",
            category = LessonCategory.MISSION,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 6,
            xpReward = 70,
            iconKey = "trending_up",
            steps = listOf(
                LessonStep.MissionDialogueStep(
                    id = "amg_1",
                    locationLabel = "Annual Performance Check-In",
                    speakerName = "Director",
                    speakerLine = "What achievement are you most proud of this quarter?",
                    options = listOf(
                        "I streamlined our onboarding checklist, which cut setup time by 40% for new hires.",
                        "I showed up to the office on most days and typed emails.",
                        "Everything was fine, nothing really worth mentioning."
                    ),
                    correctIndex = 0,
                    coachingNote = "Strong career updates combine an action verb ('streamlined') with a concrete outcome ('40%')."
                ),
                LessonStep.MissionDialogueStep(
                    id = "amg_2",
                    locationLabel = "Annual Performance Check-In",
                    speakerName = "Director",
                    speakerLine = "Where would you like to stretch your skills over the next six months?",
                    options = listOf(
                        "I'd love to lead one cross-team project and strengthen my executive presentations.",
                        "I prefer never learning any new tools.",
                        "Give me a surprise next December."
                    ),
                    correctIndex = 0,
                    coachingNote = "Specific, forward-looking goals make it easy for mentors to sponsor your growth."
                ),
                LessonStep.WritingStep(
                    id = "amg_3",
                    scenario = "Write one confident sentence thanking a mentor and asking for one area you can improve.",
                    modelAnswer = "Thank you for the feedback — what is one skill I should focus on to improve next quarter?",
                    requiredKeywords = listOf("feedback", "improve"),
                    minWords = 8,
                    explanation = "Asking for 'one skill' invites specific, actionable advice instead of vague praise."
                )
            )
        )
    )

    /**
     * Builds an instant, freshly shuffled 6-step offline revision session from prepared lessons
     * so learners can practice endlessly even without an internet connection.
     */
    fun buildOfflinePracticeMix(level: EnglishLevel): CurriculumLesson {
        val pool = OfflineLessons.all
            .filter { it.level == level }
            .flatMap { it.steps }
            .filter { it !is LessonStep.WordIntroStep }
            .shuffled()
            .take(6)

        val fallbackPool = if (pool.size >= 4) pool else OfflineLessons.all.flatMap { it.steps }.shuffled().take(6)
        val stamp = System.currentTimeMillis()
        return CurriculumLesson(
            id = "mix_${level.name.lowercase()}_$stamp",
            unitTitle = "Unlimited Practice Mix",
            title = "${level.displayName} Speed Mix",
            description = "A freshly shuffled ${fallbackPool.size}-question offline review drawn from your ${level.displayName} lessons.",
            category = LessonCategory.VOCABULARY,
            level = level,
            estimatedMinutes = 4,
            xpReward = 40,
            iconKey = "shuffle",
            steps = fallbackPool
        )
    }
}
