package com.example.data.curriculum

import com.example.data.model.CurriculumLesson
import com.example.data.model.EnglishLevel
import com.example.data.model.LessonCategory
import com.example.data.model.LessonStep

object OfflineLessons {
    val all: List<CurriculumLesson> = listOf(
        // ==================== BEGINNER ====================
        CurriculumLesson(
            id = "beg_vocab_greetings",
            unitTitle = "Unit 1 · Foundations",
            title = "Warm Greetings & Basics",
            description = "Greet people naturally and introduce yourself politely.",
            category = LessonCategory.VOCABULARY,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 4,
            xpReward = 30,
            iconKey = "book",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "bg1",
                    word = "Welcome",
                    phonetic = "/ˈwelkəm/",
                    partOfSpeech = "exclamation",
                    meaning = "A friendly greeting when someone arrives.",
                    exampleSentence = "Welcome to our English club!",
                    categoryTag = "Greetings"
                ),
                LessonStep.WordIntroStep(
                    id = "bg2",
                    word = "Neighbor",
                    phonetic = "/ˈneɪbər/",
                    partOfSpeech = "noun",
                    meaning = "A person who lives near your home.",
                    exampleSentence = "My neighbor waves hello every morning.",
                    categoryTag = "People"
                ),
                LessonStep.MultipleChoiceStep(
                    id = "bg3",
                    question = "Which greeting sounds most polite when meeting a teacher at 9:00 AM?",
                    options = listOf("Good morning!", "Good night!", "See you later!", "What's gone?"),
                    correctIndex = 0,
                    explanation = "Use 'Good morning!' before noon when greeting someone politely."
                ),
                LessonStep.WordOrderStep(
                    id = "bg4",
                    instruction = "Build a polite self-introduction:",
                    scrambledTokens = listOf("meet", "Nice", "you.", "to"),
                    correctSentence = "Nice to meet you.",
                    explanation = "'Nice to meet you.' is the standard warm phrase for first introductions."
                ),
                LessonStep.FillBlankStep(
                    id = "bg5",
                    sentenceWithBlank = "Thank you very much! — You're ____.",
                    acceptedAnswers = listOf("welcome"),
                    wordChoices = listOf("welcome", "sorry", "morning", "name"),
                    explanation = "Respond to 'Thank you' with 'You're welcome.'"
                )
            )
        ),
        CurriculumLesson(
            id = "beg_vocab_home",
            unitTitle = "Unit 1 · Foundations",
            title = "Around the Home",
            description = "Essential everyday words for rooms and familiar objects.",
            category = LessonCategory.VOCABULARY,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 4,
            xpReward = 30,
            iconKey = "home",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "bh1",
                    word = "Kitchen",
                    phonetic = "/ˈkɪtʃən/",
                    partOfSpeech = "noun",
                    meaning = "The room where people prepare and cook food.",
                    exampleSentence = "We brew fresh tea in the kitchen.",
                    categoryTag = "Home"
                ),
                LessonStep.WordIntroStep(
                    id = "bh2",
                    word = "Window",
                    phonetic = "/ˈwɪndoʊ/",
                    partOfSpeech = "noun",
                    meaning = "An opening with glass that lets light and air inside.",
                    exampleSentence = "Please open the window for some fresh air.",
                    categoryTag = "Home"
                ),
                LessonStep.MultipleChoiceStep(
                    id = "bh3",
                    question = "Where do you usually keep books neatly arranged?",
                    options = listOf("On a bookshelf", "Inside a sink", "Under a stove", "On a pillowcase"),
                    correctIndex = 0,
                    explanation = "A bookshelf is designed for storing books neatly."
                ),
                LessonStep.FillBlankStep(
                    id = "bh4",
                    sentenceWithBlank = "I always lock the front ____ before sleeping.",
                    acceptedAnswers = listOf("door"),
                    wordChoices = listOf("door", "spoon", "cloud", "garden"),
                    explanation = "You lock a door for safety."
                )
            )
        ),
        CurriculumLesson(
            id = "beg_grammar_present",
            unitTitle = "Unit 1 · Foundations",
            title = "Present Simple Habits",
            description = "Talk about daily routines using correct subject-verb agreement.",
            category = LessonCategory.GRAMMAR,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 5,
            xpReward = 35,
            iconKey = "checklist",
            steps = listOf(
                LessonStep.MultipleChoiceStep(
                    id = "bgp1",
                    question = "She ____ English for fifteen minutes every evening.",
                    options = listOf("study", "studies", "studying", "studied"),
                    correctIndex = 1,
                    explanation = "With he, she, or it in present simple, change consonant + y to '-ies' (studies)."
                ),
                LessonStep.FillBlankStep(
                    id = "bgp2",
                    sentenceWithBlank = "My friends ____ soccer on Saturday afternoons.",
                    acceptedAnswers = listOf("play"),
                    wordChoices = listOf("play", "plays", "playing", "is play"),
                    explanation = "Plural subjects ('My friends') take the base verb 'play'."
                ),
                LessonStep.WordOrderStep(
                    id = "bgp3",
                    instruction = "Form a correct present simple question:",
                    scrambledTokens = listOf("coffee?", "you", "like", "Do"),
                    correctSentence = "Do you like coffee?",
                    explanation = "Use 'Do + you + base verb' to ask yes/no habit questions."
                ),
                LessonStep.MultipleChoiceStep(
                    id = "bgp4",
                    question = "Choose the correct negative sentence:",
                    options = listOf(
                        "He doesn't wake up late.",
                        "He don't wakes up late.",
                        "He not wake up late.",
                        "He doesn't wakes up late."
                    ),
                    correctIndex = 0,
                    explanation = "After 'doesn't', always use the base verb without '-s'."
                )
            )
        ),
        CurriculumLesson(
            id = "beg_detective_1",
            unitTitle = "Unit 2 · Daily Talk",
            title = "Case 1: Everyday Slips",
            description = "Act as Grammar Detective and catch missing 's' and verb slips.",
            category = LessonCategory.DETECTIVE,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 4,
            xpReward = 40,
            iconKey = "search",
            steps = listOf(
                LessonStep.GrammarDetectiveStep(
                    id = "bd1",
                    caseTitle = "The Bus Stop Clue",
                    sentenceTokens = listOf("He", "go", "to", "school", "by", "bus."),
                    errorTokenIndex = 1,
                    correction = "goes",
                    ruleExplanation = "Third-person singular 'He' takes 'goes' in the present simple."
                ),
                LessonStep.GrammarDetectiveStep(
                    id = "bd2",
                    caseTitle = "The Fruit Basket Clue",
                    sentenceTokens = listOf("She", "has", "three", "apple", "in", "her", "bag."),
                    errorTokenIndex = 3,
                    correction = "apples",
                    ruleExplanation = "Use the plural noun 'apples' after a number greater than one."
                ),
                LessonStep.GrammarDetectiveStep(
                    id = "bd3",
                    caseTitle = "The Afternoon Note",
                    sentenceTokens = listOf("We", "is", "ready", "for", "our", "lesson."),
                    errorTokenIndex = 1,
                    correction = "are",
                    ruleExplanation = "Pair the plural pronoun 'We' with 'are', not 'is'."
                )
            )
        ),
        CurriculumLesson(
            id = "beg_listening_daily",
            unitTitle = "Unit 2 · Daily Talk",
            title = "Everyday Ear Training",
            description = "Hear clear spoken English using device voice playback.",
            category = LessonCategory.LISTENING,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 4,
            xpReward = 35,
            iconKey = "headphones",
            steps = listOf(
                LessonStep.ListeningStep(
                    id = "bl1",
                    spokenSentence = "The library opens at nine o'clock every Tuesday morning.",
                    question = "What time does the library open on Tuesdays?",
                    options = listOf("8:00 AM", "9:00 AM", "10:00 AM", "2:00 PM"),
                    correctIndex = 1,
                    explanation = "The sentence clearly states 'nine o'clock every Tuesday morning.'"
                ),
                LessonStep.ListeningStep(
                    id = "bl2",
                    spokenSentence = "Please bring an umbrella because it might rain this afternoon.",
                    question = "Why should you carry an umbrella?",
                    options = listOf("It is snowing", "It might rain", "It is very windy", "A friend needs it"),
                    correctIndex = 1,
                    explanation = "'It might rain this afternoon' tells us there is a chance of rain."
                ),
                LessonStep.ListeningStep(
                    id = "bl3",
                    spokenSentence = "Sam bought two notebooks and a blue pen at the corner shop.",
                    question = "How many notebooks did Sam buy?",
                    options = listOf("One", "Two", "Three", "Four"),
                    correctIndex = 1,
                    explanation = "Sam bought 'two notebooks and a blue pen.'"
                )
            )
        ),
        CurriculumLesson(
            id = "beg_reading_park",
            unitTitle = "Unit 2 · Daily Talk",
            title = "Morning at Cedar Park",
            description = "Read a friendly short story and check key details.",
            category = LessonCategory.READING,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 5,
            xpReward = 35,
            iconKey = "menu_book",
            steps = listOf(
                LessonStep.ReadingStep(
                    id = "br1",
                    passageTitle = "Morning at Cedar Park",
                    passage = "Every Sunday, Elena walks to Cedar Park with her small dog, Milo. She sits on a wooden bench near the pond and reads a paperback novel for thirty minutes. After reading, Elena buys a warm blueberry muffin from the bakery cart across the path.",
                    question = "How long does Elena read at the park?",
                    options = listOf("Ten minutes", "Twenty minutes", "Thirty minutes", "One hour"),
                    correctIndex = 2,
                    explanation = "The passage says she reads a paperback novel for thirty minutes."
                ),
                LessonStep.ReadingStep(
                    id = "br2",
                    passageTitle = "Morning at Cedar Park",
                    passage = "Every Sunday, Elena walks to Cedar Park with her small dog, Milo. She sits on a wooden bench near the pond and reads a paperback novel for thirty minutes. After reading, Elena buys a warm blueberry muffin from the bakery cart across the path.",
                    question = "Where does she buy the muffin?",
                    options = listOf("At a supermarket", "From the bakery cart", "Inside a library", "At home"),
                    correctIndex = 1,
                    explanation = "She buys it 'from the bakery cart across the path.'"
                )
            )
        ),
        CurriculumLesson(
            id = "beg_writing_intro",
            unitTitle = "Unit 2 · Daily Talk",
            title = "Write About Your Day",
            description = "Draft real short English sentences with instant feedback.",
            category = LessonCategory.WRITING,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 5,
            xpReward = 40,
            iconKey = "edit",
            steps = listOf(
                LessonStep.WritingStep(
                    id = "bw1",
                    scenario = "Introduce yourself in one or two sentences. Mention your name and that you are learning English.",
                    modelAnswer = "Hi, my name is Priya and I am learning English every day.",
                    requiredKeywords = listOf("english"),
                    minWords = 5,
                    explanation = "Include a clear greeting, your name, and a complete verb like 'am learning'."
                ),
                LessonStep.WritingStep(
                    id = "bw2",
                    scenario = "Write one sentence about something you enjoy doing in the morning.",
                    modelAnswer = "In the morning, I drink tea and listen to calm music.",
                    requiredKeywords = listOf("morning"),
                    minWords = 5,
                    explanation = "Time expressions like 'In the morning' make simple sentences vivid and natural."
                )
            )
        ),
        CurriculumLesson(
            id = "beg_mission_cafe",
            unitTitle = "Unit 2 · Real-Life Mission",
            title = "Mission: Order at a Café",
            description = "Practice ordering food and drinks politely at a busy counter.",
            category = LessonCategory.MISSION,
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 5,
            xpReward = 45,
            iconKey = "target",
            steps = listOf(
                LessonStep.MissionDialogueStep(
                    id = "bmc1",
                    locationLabel = "Sunnybean Café",
                    speakerName = "Barista",
                    speakerLine = "Good afternoon! What can I get started for you today?",
                    options = listOf(
                        "I'd like a medium iced latte, please.",
                        "Give me coffee right now.",
                        "Coffee is brown and hot.",
                        "Yesterday I drank juice."
                    ),
                    correctIndex = 0,
                    coachingNote = "'I'd like..., please' is warm, natural, and polite in any café."
                ),
                LessonStep.MissionDialogueStep(
                    id = "bmc2",
                    locationLabel = "Sunnybean Café",
                    speakerName = "Barista",
                    speakerLine = "Sure thing! Would you like that for here or to go?",
                    options = listOf(
                        "Yes, I go to work.",
                        "To go, please.",
                        "Here is my phone number.",
                        "No, thank you yesterday."
                    ),
                    correctIndex = 1,
                    coachingNote = "Say 'For here' to stay inside, or 'To go, please' for takeaway."
                ),
                LessonStep.MissionDialogueStep(
                    id = "bmc3",
                    locationLabel = "Sunnybean Café",
                    speakerName = "Barista",
                    speakerLine = "Your total is four dollars and fifty cents. Card or cash?",
                    options = listOf(
                        "I'll pay by card, thank you.",
                        "Four dollars is a tall tree.",
                        "Please eat the receipt.",
                        "I don't know my beverage."
                    ),
                    correctIndex = 0,
                    coachingNote = "'I'll pay by card' or 'In cash, please' keeps checkout smooth."
                )
            )
        ),

        // ==================== INTERMEDIATE ====================
        CurriculumLesson(
            id = "int_vocab_travel",
            unitTitle = "Unit 3 · Travel & Work",
            title = "Smart Travel Vocabulary",
            description = "Navigate itineraries, boarding passes, and local transport.",
            category = LessonCategory.VOCABULARY,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 40,
            iconKey = "flight",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "iv1",
                    word = "Itinerary",
                    phonetic = "/aɪˈtɪnəreri/",
                    partOfSpeech = "noun",
                    meaning = "A planned route or detailed schedule for a trip.",
                    exampleSentence = "I saved our flight and hotel itinerary on my phone.",
                    categoryTag = "Travel"
                ),
                LessonStep.WordIntroStep(
                    id = "iv2",
                    word = "Layover",
                    phonetic = "/ˈleɪoʊvər/",
                    partOfSpeech = "noun",
                    meaning = "A short stop between two connecting flights.",
                    exampleSentence = "We have a two-hour layover in Singapore.",
                    categoryTag = "Travel"
                ),
                LessonStep.MultipleChoiceStep(
                    id = "iv3",
                    question = "Which phrase means a hotel or airline has sold more seats than available?",
                    options = listOf("Overbooked", "Underpacked", "Delayed gently", "Round-trip"),
                    correctIndex = 0,
                    explanation = "'Overbooked' refers to accepting more reservations than capacity."
                ),
                LessonStep.FillBlankStep(
                    id = "iv4",
                    sentenceWithBlank = "Keep your boarding ____ ready at the security checkpoint.",
                    acceptedAnswers = listOf("pass"),
                    wordChoices = listOf("pass", "pillow", "wallet", "receipt"),
                    explanation = "A 'boarding pass' allows you to enter security and board your plane."
                )
            )
        ),
        CurriculumLesson(
            id = "int_grammar_perfect",
            unitTitle = "Unit 3 · Travel & Work",
            title = "Past vs. Present Perfect",
            description = "Know when to use 'did' versus 'have done' with confidence.",
            category = LessonCategory.GRAMMAR,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 6,
            xpReward = 45,
            iconKey = "checklist",
            steps = listOf(
                LessonStep.MultipleChoiceStep(
                    id = "ig1",
                    question = "I ____ to Kyoto last spring with my sister.",
                    options = listOf("have traveled", "traveled", "am traveling", "has traveled"),
                    correctIndex = 1,
                    explanation = "Specific finished time expressions like 'last spring' require the past simple."
                ),
                LessonStep.FillBlankStep(
                    id = "ig2",
                    sentenceWithBlank = "She ____ lived in three different countries so far.",
                    acceptedAnswers = listOf("has"),
                    wordChoices = listOf("has", "have", "did", "was"),
                    explanation = "'So far' connects past experience to the present, so use 'has lived'."
                ),
                LessonStep.WordOrderStep(
                    id = "ig3",
                    instruction = "Arrange a natural life-experience question:",
                    scrambledTokens = listOf("you", "Have", "tried", "ever", "kayaking?"),
                    correctSentence = "Have you ever tried kayaking?",
                    explanation = "Place 'ever' right before the past participle in experience questions."
                )
            )
        ),
        CurriculumLesson(
            id = "int_detective_2",
            unitTitle = "Unit 3 · Travel & Work",
            title = "Case 2: Tricky Tenses",
            description = "Track down subtle tense and preposition errors.",
            category = LessonCategory.DETECTIVE,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 50,
            iconKey = "search",
            steps = listOf(
                LessonStep.GrammarDetectiveStep(
                    id = "id1",
                    caseTitle = "The Conference Report",
                    sentenceTokens = listOf("We", "have", "finished", "the", "slides", "yesterday."),
                    errorTokenIndex = 1,
                    correction = "(remove 'have' -> finished)",
                    ruleExplanation = "Drop 'have' when a finished past time like 'yesterday' is stated."
                ),
                LessonStep.GrammarDetectiveStep(
                    id = "id2",
                    caseTitle = "The Team Email",
                    sentenceTokens = listOf("I", "am", "looking", "forward", "to", "meet", "everyone."),
                    errorTokenIndex = 5,
                    correction = "meeting",
                    ruleExplanation = "'Look forward to' is followed by a gerund (-ing form): 'meeting'."
                ),
                LessonStep.GrammarDetectiveStep(
                    id = "id3",
                    caseTitle = "The Advice Column",
                    sentenceTokens = listOf("He", "gave", "me", "a", "helpful", "advices."),
                    errorTokenIndex = 5,
                    correction = "piece of advice",
                    ruleExplanation = "'Advice' is uncountable in English; never add '-s'."
                )
            )
        ),
        CurriculumLesson(
            id = "int_listening_airport",
            unitTitle = "Unit 3 · Travel & Work",
            title = "Airport Announcements",
            description = "Catch gate changes, times, and boarding instructions.",
            category = LessonCategory.LISTENING,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 45,
            iconKey = "headphones",
            steps = listOf(
                LessonStep.ListeningStep(
                    id = "il1",
                    spokenSentence = "Attention passengers on flight four twelve to Lisbon. Your departure gate has moved from B six to C fourteen.",
                    question = "Which gate should passengers on flight 412 walk to now?",
                    options = listOf("Gate B6", "Gate C14", "Gate C4", "Gate B14"),
                    correctIndex = 1,
                    explanation = "The announcement moves the gate 'from B6 to C14'."
                ),
                LessonStep.ListeningStep(
                    id = "il2",
                    spokenSentence = "Final boarding will close in fifteen minutes. Please have your passport open to the photo page.",
                    question = "How much time remains before boarding closes?",
                    options = listOf("Five minutes", "Ten minutes", "Fifteen minutes", "Fifty minutes"),
                    correctIndex = 2,
                    explanation = "Listen closely to the stress difference between fif-TEEN (15) and FIF-ty (50)."
                )
            )
        ),
        CurriculumLesson(
            id = "int_reading_library",
            unitTitle = "Unit 4 · Fluent Thinking",
            title = "The Bicycle Library",
            description = "Understand main ideas and author intent in a short article.",
            category = LessonCategory.READING,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 45,
            iconKey = "menu_book",
            steps = listOf(
                LessonStep.ReadingStep(
                    id = "ir1",
                    passageTitle = "The Bicycle Library",
                    passage = "Instead of waiting for readers to travel downtown, a volunteer collective in Riverside loads waterproof baskets onto electric bicycles and delivers novels to neighborhood parks. Members borrow up to three books free of charge and swap them the following weekend.",
                    question = "What problem does the bicycle library mainly solve?",
                    options = listOf(
                        "Books are too heavy to print",
                        "Residents do not have to travel downtown for books",
                        "Parks lack comfortable benches",
                        "Volunteers need racing practice"
                    ),
                    correctIndex = 1,
                    explanation = "The first sentence explains they bring books directly to local parks instead of requiring a trip downtown."
                ),
                LessonStep.ReadingStep(
                    id = "ir2",
                    passageTitle = "The Bicycle Library",
                    passage = "Instead of waiting for readers to travel downtown, a volunteer collective in Riverside loads waterproof baskets onto electric bicycles and delivers novels to neighborhood parks. Members borrow up to three books free of charge and swap them the following weekend.",
                    question = "What does 'swap' mean in this context?",
                    options = listOf("Purchase", "Repair", "Exchange", "Donate permanently"),
                    correctIndex = 2,
                    explanation = "In everyday English, 'swap' means to exchange one item for another."
                )
            )
        ),
        CurriculumLesson(
            id = "int_writing_email",
            unitTitle = "Unit 4 · Fluent Thinking",
            title = "Clear Workplace Emails",
            description = "Write polite reschedule messages with optional Live AI Review.",
            category = LessonCategory.WRITING,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 6,
            xpReward = 50,
            iconKey = "edit",
            steps = listOf(
                LessonStep.WritingStep(
                    id = "iw1",
                    scenario = "Write a polite two-sentence message asking a teammate to reschedule tomorrow's meeting to Thursday afternoon.",
                    modelAnswer = "Hi Alex, would it be possible to reschedule tomorrow's meeting to Thursday afternoon? Please let me know what time works best for you.",
                    requiredKeywords = listOf("meeting", "thursday"),
                    minWords = 8,
                    explanation = "Softeners like 'Would it be possible to...' keep professional requests courteous."
                )
            )
        ),
        CurriculumLesson(
            id = "int_mission_shopping",
            unitTitle = "Unit 4 · Real-Life Mission",
            title = "Mission: Shopping & Returns",
            description = "Ask about sizes, receipts, and polite store exchanges.",
            category = LessonCategory.MISSION,
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 50,
            iconKey = "target",
            steps = listOf(
                LessonStep.MissionDialogueStep(
                    id = "ims1",
                    locationLabel = "Harbor Outfitters",
                    speakerName = "Store Associate",
                    speakerLine = "Hi there! How can I help you today?",
                    options = listOf(
                        "Hi, I bought this jacket yesterday and I'd like to exchange it for a medium.",
                        "This jacket is angry with my arms.",
                        "Tell me how many buttons live here.",
                        "I am flying a jacket tomorrow."
                    ),
                    correctIndex = 0,
                    coachingNote = "Stating when you bought the item and what you need gets fast, polite help."
                ),
                LessonStep.MissionDialogueStep(
                    id = "ims2",
                    locationLabel = "Harbor Outfitters",
                    speakerName = "Store Associate",
                    speakerLine = "Of course! Do you happen to have the receipt handy?",
                    options = listOf(
                        "Yes, I have it right here in my bag.",
                        "No, my shoes are blue.",
                        "Receipts are usually made of glass.",
                        "Maybe next winter."
                    ),
                    correctIndex = 0,
                    coachingNote = "'Have ... handy' simply means having something nearby and easy to reach."
                )
            )
        ),

        // ==================== ADVANCED ====================
        CurriculumLesson(
            id = "adv_vocab_nuance",
            unitTitle = "Unit 5 · Executive & Academic",
            title = "Precision & Idioms",
            description = "Express nuanced viewpoints using crisp high-level vocabulary.",
            category = LessonCategory.VOCABULARY,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 6,
            xpReward = 55,
            iconKey = "auto_awesome",
            steps = listOf(
                LessonStep.WordIntroStep(
                    id = "av1",
                    word = "Pragmatic",
                    phonetic = "/præɡˈmætɪk/",
                    partOfSpeech = "adjective",
                    meaning = "Focused on practical, realistic results rather than pure theory.",
                    exampleSentence = "The team chose a pragmatic timeline that everyone could meet.",
                    categoryTag = "Leadership"
                ),
                LessonStep.WordIntroStep(
                    id = "av2",
                    word = "Articulate",
                    phonetic = "/ɑːrˈtɪkjələt/",
                    partOfSpeech = "adjective / verb",
                    meaning = "Able to express complex thoughts clearly and persuasively.",
                    exampleSentence = "She articulated the core risk in fewer than thirty seconds.",
                    categoryTag = "Communication"
                ),
                LessonStep.MultipleChoiceStep(
                    id = "av3",
                    question = "In a meeting, what does 'let's play devil's advocate' mean?",
                    options = listOf(
                        "Cancel the discussion immediately",
                        "Test an idea by arguing the opposite viewpoint",
                        "Agree without asking questions",
                        "Assign blame for a past mistake"
                    ),
                    correctIndex = 1,
                    explanation = "Playing devil's advocate stress-tests a plan by exploring thoughtful counterarguments."
                )
            )
        ),
        CurriculumLesson(
            id = "adv_grammar_inversion",
            unitTitle = "Unit 5 · Executive & Academic",
            title = "Conditionals & Inversion",
            description = "Add rhetorical emphasis and hypothetical precision.",
            category = LessonCategory.GRAMMAR,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 6,
            xpReward = 60,
            iconKey = "checklist",
            steps = listOf(
                LessonStep.MultipleChoiceStep(
                    id = "ag1",
                    question = "Not only ____ the budget cut costs, but it also sped up delivery.",
                    options = listOf("did", "was", "has been", "it did"),
                    correctIndex = 0,
                    explanation = "Negative adverbs at the start of a clause ('Not only') trigger auxiliary inversion: 'did the budget cut'."
                ),
                LessonStep.WordOrderStep(
                    id = "ag2",
                    instruction = "Construct a formal inverted third conditional:",
                    scrambledTokens = listOf("known,", "Had", "I", "helped.", "I", "would", "have"),
                    correctSentence = "Had I known, I would have helped.",
                    explanation = "'Had I known' is a polished equivalent of 'If I had known'."
                )
            )
        ),
        CurriculumLesson(
            id = "adv_detective_3",
            unitTitle = "Unit 5 · Executive & Academic",
            title = "Case 3: Subtle Precision",
            description = "Spot register, concord, and modifier slips like an editor.",
            category = LessonCategory.DETECTIVE,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 5,
            xpReward = 60,
            iconKey = "search",
            steps = listOf(
                LessonStep.GrammarDetectiveStep(
                    id = "ad1",
                    caseTitle = "The Research Abstract",
                    sentenceTokens = listOf("The", "number", "of", "remote", "applicants", "have", "doubled."),
                    errorTokenIndex = 5,
                    correction = "has",
                    ruleExplanation = "'The number of + plural noun' takes a singular verb ('has'); 'A number of' takes plural."
                ),
                LessonStep.GrammarDetectiveStep(
                    id = "ad2",
                    caseTitle = "The Policy Memo",
                    sentenceTokens = listOf("Fewer", "information", "was", "shared", "before", "launch."),
                    errorTokenIndex = 0,
                    correction = "Less",
                    ruleExplanation = "Use 'Less' with uncountable nouns such as 'information', and 'Fewer' with countable plurals."
                )
            )
        ),
        CurriculumLesson(
            id = "adv_mission_interview",
            unitTitle = "Unit 5 · Real-Life Mission",
            title = "Mission: Job Interview Panel",
            description = "Handle tough behavioral questions using structured framing.",
            category = LessonCategory.MISSION,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 6,
            xpReward = 65,
            iconKey = "target",
            steps = listOf(
                LessonStep.MissionDialogueStep(
                    id = "ami1",
                    locationLabel = "Final Round Interview",
                    speakerName = "Hiring Manager",
                    speakerLine = "Tell me about a time a project didn't go as planned.",
                    options = listOf(
                        "When a vendor delayed delivery, I re-sequenced our milestones, updated stakeholders early, and still hit launch week.",
                        "Nothing has ever gone wrong in my entire career.",
                        "My coworkers usually cause delays and I ignore them.",
                        "I prefer not to talk about past work."
                    ),
                    correctIndex = 0,
                    coachingNote = "Strong answers follow Situation -> Action -> Result without blaming teammates."
                ),
                LessonStep.MissionDialogueStep(
                    id = "ami2",
                    locationLabel = "Final Round Interview",
                    speakerName = "Hiring Manager",
                    speakerLine = "Do you have any questions for our team before we wrap up?",
                    options = listOf(
                        "What would meaningful success look like in the first ninety days of this role?",
                        "No, I didn't read the job description.",
                        "How soon can I leave early on Fridays?",
                        "Can we start the interview over?"
                    ),
                    correctIndex = 0,
                    coachingNote = "Asking about 90-day outcomes shows strategic focus and genuine curiosity."
                )
            )
        ),
        CurriculumLesson(
            id = "adv_writing_argument",
            unitTitle = "Unit 5 · Executive & Academic",
            title = "Structured Opinion Writing",
            description = "Craft a balanced viewpoint with transitions and optional AI Review.",
            category = LessonCategory.WRITING,
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 6,
            xpReward = 60,
            iconKey = "edit",
            steps = listOf(
                LessonStep.WritingStep(
                    id = "aw1",
                    scenario = "In two sentences, explain one benefit and one drawback of hybrid work using a contrast connector such as 'however' or 'although'.",
                    modelAnswer = "Although hybrid work gives employees greater flexibility and focus time, teams must communicate intentionally to preserve spontaneous collaboration.",
                    requiredKeywords = listOf("work"),
                    minWords = 10,
                    explanation = "Pairing concession ('Although...') with a concrete main clause makes arguments balanced and memorable."
                )
            )
        )
    ) + ExtraOfflineLessons.items + EndlessLessonEngine.extraCuratedLessons

    fun byId(id: String): CurriculumLesson? = all.firstOrNull { it.id == id }
}
