package com.example.data.curriculum

import com.example.data.model.AchievementBadge
import com.example.data.model.DailyMission
import com.example.data.model.DateUtils
import com.example.data.model.DictionaryEntry
import com.example.data.model.EnglishLevel
import com.example.data.model.LearnerProfile
import com.example.data.model.SpeakingPhrase
import com.example.data.model.StoryAdventure
import com.example.data.model.StoryChapter
import com.example.data.model.StoryChoice
import com.example.data.model.TutorTopic

object OfflineExtras {

    val speakingPhrases: List<SpeakingPhrase> = listOf(
        // Beginner
        SpeakingPhrase("sp_b1", EnglishLevel.BEGINNER, "Introductions", "I am learning English every day.", "/aɪ æm ˈlɜːrnɪŋ ˈɪŋɡlɪʃ ˈevri deɪ/", "Pronounce the '-ing' ending in 'learning' smoothly."),
        SpeakingPhrase("sp_b2", EnglishLevel.BEGINNER, "Greetings", "Good morning, how are you feeling today?", "/ɡʊd ˈmɔːrnɪŋ haʊ ɑːr juː ˈfiːlɪŋ təˈdeɪ/", "Let your voice rise gently at the end of the question."),
        SpeakingPhrase("sp_b3", EnglishLevel.BEGINNER, "Café", "Could I have a glass of warm water, please?", "/kʊd aɪ hæv ə ɡlæs əv wɔːrm ˈwɔːtər pliːz/", "Pause briefly before 'please' for polite rhythm."),
        SpeakingPhrase("sp_b4", EnglishLevel.BEGINNER, "Daily Life", "The park looks bright and peaceful this morning.", "/ðə pɑːrk lʊks braɪt ænd ˈpiːsfəl ðɪs ˈmɔːrnɪŋ/", "Touch your tongue lightly behind your teeth for 'the' and 'this'."),
        // Intermediate
        SpeakingPhrase("sp_i1", EnglishLevel.INTERMEDIATE, "Travel", "Could you tell me which platform goes to the airport?", "/kʊd juː tel mi wɪtʃ ˈplætfɔːrm ɡoʊz tu ði ˈerpɔːrt/", "Stress 'platform' and 'airport' as the key words."),
        SpeakingPhrase("sp_i2", EnglishLevel.INTERMEDIATE, "Work", "Let's double-check the schedule before sending the invite.", "/lets ˈdʌbəl tʃek ðə ˈskedʒuːl bɪˈfɔːr ˈsendɪŋ ði ˈɪnvaɪt/", "Keep 'schedule' crisp and separate both words in 'double-check'."),
        SpeakingPhrase("sp_i3", EnglishLevel.INTERMEDIATE, "Shopping", "I would prefer to exchange this sweater for a larger size.", "/aɪ wʊd prɪˈfɜːr tu ɪksˈtʃeɪndʒ ðɪs ˈswetər fɔːr ə ˈlɑːrdʒər saɪz/", "Hit the second syllable of 'pre-FER' and 'ex-CHANGE'."),
        SpeakingPhrase("sp_i4", EnglishLevel.INTERMEDIATE, "Social", "Thanks for inviting me; I had a wonderful afternoon.", "/θæŋks fɔːr ɪnˈvaɪtɪŋ mi aɪ hæd ə ˈwʌndərfəl ˌæftərˈnuːn/", "Use a clear soft 'th' sound at the start of 'Thanks'."),
        // Advanced
        SpeakingPhrase("sp_a1", EnglishLevel.ADVANCED, "Leadership", "A pragmatic strategy balances short-term wins with lasting quality.", "/ə præɡˈmætɪk ˈstrætədʒi ˈbælənsɪz ʃɔːrt tɜːrm wɪnz wɪð ˈlæstɪŋ ˈkwɑːləti/", "Stress the second syllable in 'prag-MA-tic'."),
        SpeakingPhrase("sp_a2", EnglishLevel.ADVANCED, "Negotiation", "Although timelines are tight, we can prioritize the essential features first.", "/ɔːlˈðoʊ ˈtaɪmlaɪnz ɑːr taɪt wi kæn praɪˈɔːrətaɪz ði ɪˈsenʃəl ˈfiːtʃərz fɜːrst/", "Use a brief rising pause right after 'tight'."),
        SpeakingPhrase("sp_a3", EnglishLevel.ADVANCED, "Interviews", "Clear documentation helped our engineering team launch ahead of schedule.", "/klɪr ˌdɑːkjəmenˈteɪʃən helpt ˈaʊər ˌendʒɪˈnɪrɪŋ tiːm lɔːntʃ əˈhed əv ˈskedʒuːl/", "Enunciate each syllable cleanly in 'doc-u-men-TA-tion'."),
        SpeakingPhrase("sp_a4", EnglishLevel.ADVANCED, "Presentation", "Interestingly, customer retention rose steadily throughout the fourth quarter.", "/ˈɪntrəstɪŋli ˈkʌstəmər rɪˈtenʃən roʊz ˈstedəli θruːˈaʊt ðə fɔːrθ ˈkwɔːrtər/", "Slow down slightly on 'throughout the fourth' for clean 'th' transitions.")
    )

    val stories: List<StoryAdventure> = listOf(
        StoryAdventure(
            id = "story_train_ticket",
            title = "The Missing Train Ticket",
            subtitle = "Catch the coastal express from Willow Station before 8:15.",
            level = EnglishLevel.BEGINNER,
            estimatedMinutes = 4,
            xpReward = 50,
            themeTag = "Travel",
            chapters = listOf(
                StoryChapter(
                    id = "ch1",
                    title = "Platform 3",
                    narrative = "Rain taps softly on the glass roof of Willow Station. You reach into your coat pocket for your green ticket to Harbor Town, but your pocket is empty! The clock above the café reads 8:05.",
                    keyWord = "Departure",
                    keyWordMeaning = "The act of leaving, especially on a train or flight.",
                    question = "What do you do first?",
                    choices = listOf(
                        StoryChoice(
                            label = "Ask the ticket clerk politely for help.",
                            nextChapterId = "ch2_clerk",
                            feedback = "Smart choice! Clear, calm questions solve travel surprises quickly."
                        ),
                        StoryChoice(
                            label = "Check the café counter where you bought tea.",
                            nextChapterId = "ch2_cafe",
                            feedback = "Good instinct — retracing your steps often works!"
                        )
                    )
                ),
                StoryChapter(
                    id = "ch2_clerk",
                    title = "At the Information Desk",
                    narrative = "You smile and say, 'Excuse me, I misplaced my ticket to Harbor Town. I have my booking confirmation on my phone.' The clerk nods kindly and taps the keyboard.",
                    keyWord = "Misplaced",
                    keyWordMeaning = "Temporarily lost by putting something in the wrong spot.",
                    question = "How does the clerk ask to verify you?",
                    choices = listOf(
                        StoryChoice(
                            label = "'Could I see your ID and booking number, please?'",
                            nextChapterId = "ch3_board",
                            feedback = "Natural and accurate! You show your code and get a printed replacement."
                        ),
                        StoryChoice(
                            label = "'Please paint a picture of the ocean.'",
                            nextChapterId = "ch3_board",
                            feedback = "Haha, ticket clerks actually ask for your ID and booking number—still, you find your code in time!"
                        )
                    )
                ),
                StoryChapter(
                    id = "ch2_cafe",
                    title = "Back at the Steam & Cup",
                    narrative = "The friendly baker spots you waving. 'Looking for this?' she asks, holding up a crisp green ticket tucked beside a paper napkin.",
                    keyWord = "Grateful",
                    keyWordMeaning = "Feeling or showing warm thanks.",
                    question = "Choose the warmest response:",
                    choices = listOf(
                        StoryChoice(
                            label = "'Yes! Thank you so much—you just saved my trip!'",
                            nextChapterId = "ch3_board",
                            feedback = "Warm, expressive, and completely natural English!"
                        ),
                        StoryChoice(
                            label = "'That napkin is square.'",
                            nextChapterId = "ch3_board",
                            feedback = "Better to say 'Thank you so much!' before dashing to Platform 3."
                        )
                    )
                ),
                StoryChapter(
                    id = "ch3_board",
                    title = "All Aboard",
                    narrative = "At 8:12, you settle into a sunny window seat as the coastal express glides forward. Sparkles of ocean light appear past the green hills—your adventure has begun!",
                    keyWord = "Relieved",
                    keyWordMeaning = "Happy because something stressful ended safely.",
                    question = "Which word best describes how you feel now?",
                    choices = listOf(
                        StoryChoice(
                            label = "Relieved and excited",
                            nextChapterId = null,
                            feedback = "Spot on! You finished the story with great travel phrases."
                        ),
                        StoryChoice(
                            label = "Confused about dinner",
                            nextChapterId = null,
                            feedback = "Tip: 'Relieved' is the ideal word after solving a stressful problem!"
                        )
                    )
                )
            )
        ),
        StoryAdventure(
            id = "story_neighborhood_cafe",
            title = "Opening Day at Maple Bakery",
            subtitle = "Help Chef Tariq welcome his first wave of curious guests.",
            level = EnglishLevel.INTERMEDIATE,
            estimatedMinutes = 5,
            xpReward = 60,
            themeTag = "Everyday Life",
            chapters = listOf(
                StoryChapter(
                    id = "mc1",
                    title = "The Cinnamon Rush",
                    narrative = "At 7:30 AM, the scent of cardamom rolls drifts down Maple Street. Suddenly, twelve neighbors line up at once, and a traveler asks whether the almond tart contains dairy.",
                    keyWord = "Ingredients",
                    keyWordMeaning = "The specific food items combined to make a dish.",
                    question = "What is the most reliable reply?",
                    choices = listOf(
                        StoryChoice(
                            label = "'Let me double-check the recipe card with the chef right away.'",
                            nextChapterId = "mc2",
                            feedback = "Excellent! For allergies and diets, accuracy and honesty matter most."
                        ),
                        StoryChoice(
                            label = "'Probably not, it looks very light.'",
                            nextChapterId = "mc2",
                            feedback = "Careful—never guess with dietary questions. 'Let me double-check' is much safer."
                        )
                    )
                ),
                StoryChapter(
                    id = "mc2",
                    title = "A Surprise Compliment",
                    narrative = "The traveler appreciates your care and buys two dairy-free oat scones instead. By noon, a local writer asks what inspired the bakery's cozy reading corner.",
                    keyWord = "Community",
                    keyWordMeaning = "A group of people living in the same area with shared ties.",
                    question = "How do you describe the vision?",
                    choices = listOf(
                        StoryChoice(
                            label = "'We wanted neighbors to slow down, swap stories, and feel at home.'",
                            nextChapterId = null,
                            feedback = "Vivid, inviting phrasing! Maple Bakery earns a glowing neighborhood review."
                        ),
                        StoryChoice(
                            label = "'Chairs were discounted on Thursday.'",
                            nextChapterId = null,
                            feedback = "Talking about purpose ('feel at home') connects much better with readers!"
                        )
                    )
                )
            )
        ),
        StoryAdventure(
            id = "story_pitch_day",
            title = "The Five-Minute Pitch",
            subtitle = "Present a solar-powered water sensor to curious investors.",
            level = EnglishLevel.ADVANCED,
            estimatedMinutes = 5,
            xpReward = 70,
            themeTag = "Career",
            chapters = listOf(
                StoryChapter(
                    id = "pc1",
                    title = "The Opening Hook",
                    narrative = "The boardroom projector flickers to life. You have five minutes to show how your low-cost sensor helps small farms save thirty percent of their irrigation water.",
                    keyWord = "Compelling",
                    keyWordMeaning = "Evoking strong interest and attention in a convincing way.",
                    question = "Choose the strongest executive opening:",
                    choices = listOf(
                        StoryChoice(
                            label = "'Last drought season, farmers lost a third of their yield—our sensor cuts water waste by 30% in week one.'",
                            nextChapterId = "pc2",
                            feedback = "Outstanding hook: concrete problem paired immediately with measurable impact."
                        ),
                        StoryChoice(
                            label = "'Before I begin, let me read every resistor spec on slide forty.'",
                            nextChapterId = "pc2",
                            feedback = "Lead with impact first; save deep technical specs for follow-up questions."
                        )
                    )
                ),
                StoryChapter(
                    id = "pc2",
                    title = "Handling Skepticism",
                    narrative = "An investor leans forward: 'What happens if rural cell service drops out for two days?' The room goes quiet.",
                    keyWord = "Resilient",
                    keyWordMeaning = "Able to recover quickly or keep working through tough conditions.",
                    question = "Pick the most composed answer:",
                    choices = listOf(
                        StoryChoice(
                            label = "'Great question. Each unit buffers thirty days of readings offline and syncs automatically once signal returns.'",
                            nextChapterId = null,
                            feedback = "Composed, specific, and credible. The panel invites your team to a pilot trial!"
                        ),
                        StoryChoice(
                            label = "'Hopefully the weather stays clear everywhere.'",
                            nextChapterId = null,
                            feedback = "Investors look for concrete resilience plans rather than hope."
                        )
                    )
                )
            )
        )
    )

    val dictionaryWordBank: List<DictionaryEntry> = listOf(
        DictionaryEntry("Curious", "/ˈkjʊəriəs/", "Eager to know or learn something new.", "She is curious about how languages evolve.", "Daily Life", EnglishLevel.BEGINNER),
        DictionaryEntry("Journey", "/ˈdʒɜːrni/", "An act of traveling from one place to another.", "Every fluent speaker began with a single journey.", "Travel", EnglishLevel.BEGINNER),
        DictionaryEntry("Journal", "/ˈdʒɜːrnəl/", "A notebook for writing thoughts or daily notes.", "I write three English lines in my journal nightly.", "Study", EnglishLevel.BEGINNER),
        DictionaryEntry("Library", "/ˈlaɪbreri/", "A quiet place where you can read or borrow books.", "The city library hosts free reading circles.", "Study", EnglishLevel.BEGINNER),
        DictionaryEntry("Discover", "/dɪˈskʌvər/", "To find or learn something for the first time.", "Reading stories helps you discover vivid idioms.", "Growth", EnglishLevel.BEGINNER),
        DictionaryEntry("Practice", "/ˈpræktɪs/", "Repeated exercise to improve a skill.", "Short daily practice builds lasting fluency.", "Growth", EnglishLevel.BEGINNER),
        DictionaryEntry("Confident", "/ˈkɑːnfɪdənt/", "Feeling sure of your own ability.", "He sounded confident during the team update.", "Mindset", EnglishLevel.INTERMEDIATE),
        DictionaryEntry("Itinerary", "/aɪˈtɪnəreri/", "A detailed plan or route for a trip.", "Our itinerary leaves time for a museum visit.", "Travel", EnglishLevel.INTERMEDIATE),
        DictionaryEntry("Collaborate", "/kəˈlæbəreɪt/", "To work jointly with others toward a shared goal.", "Designers and engineers collaborate closely.", "Career", EnglishLevel.INTERMEDIATE),
        DictionaryEntry("Clarify", "/ˈklærəfaɪ/", "To make a statement easier to understand.", "Could you clarify the deadline for this draft?", "Communication", EnglishLevel.INTERMEDIATE),
        DictionaryEntry("Consistent", "/kənˈsɪstənt/", "Acting or performing steadily over time.", "Consistent effort beats occasional cramming.", "Mindset", EnglishLevel.INTERMEDIATE),
        DictionaryEntry("Pragmatic", "/præɡˈmætɪk/", "Dealing with situations practically and realistically.", "Let's take a pragmatic approach to phase one.", "Leadership", EnglishLevel.ADVANCED),
        DictionaryEntry("Articulate", "/ɑːrˈtɪkjələt/", "Expressing ideas clearly and fluently.", "She gave an articulate summary of the findings.", "Communication", EnglishLevel.ADVANCED),
        DictionaryEntry("Resilient", "/rɪˈzɪliənt/", "Able to withstand or recover quickly from difficulty.", "A resilient mindset treats errors as clues.", "Mindset", EnglishLevel.ADVANCED),
        DictionaryEntry("Nuance", "/ˈnuːɑːns/", "A subtle difference in meaning or tone.", "Tone of voice adds nuance to polite requests.", "Communication", EnglishLevel.ADVANCED),
        DictionaryEntry("Compelling", "/kəmˈpelɪŋ/", "Persuasive and deeply interesting.", "He shared a compelling vision for clean transit.", "Leadership", EnglishLevel.ADVANCED)
    )

    val tutorTopics: List<TutorTopic> = listOf(
        TutorTopic(
            id = "daily_chat",
            title = "Daily Chat",
            openingQuestion = "Hi! I'm Parrot, your live AI tutor. How has your day been so far?",
            quickReplies = listOf("It has been a good day.", "Busy, but productive!", "I just started learning.")
        ),
        TutorTopic(
            id = "travel",
            title = "Travel",
            openingQuestion = "Let's imagine we're at an international airport! Where are you flying to today?",
            quickReplies = listOf("I'm heading to Tokyo.", "Could you help me find Gate B4?", "I'd like a window seat, please.")
        ),
        TutorTopic(
            id = "shopping",
            title = "Shopping",
            openingQuestion = "Welcome to my shop! What are you looking for today?",
            quickReplies = listOf("I'm looking for a warm jacket.", "Do you have this in medium?", "How much does this cost?")
        ),
        TutorTopic(
            id = "interview",
            title = "Job Interview",
            openingQuestion = "Thanks for joining today's practice interview. Could you tell me a little about yourself?",
            quickReplies = listOf("I enjoy solving practical problems.", "I'm a student building my career.", "Let's practice a behavioral question.")
        ),
        TutorTopic(
            id = "grammar_help",
            title = "Grammar Q&A",
            openingQuestion = "Ask me any English grammar question or send a sentence you'd like me to check!",
            quickReplies = listOf("When do I use 'since' vs 'for'?", "Check: I didn't went there.", "Explain 'make' vs 'do'.")
        )
    )

    val badges: List<AchievementBadge> = listOf(
        AchievementBadge("first_lesson", "First Flight", "Complete your very first lesson.", "flight", "1 lesson"),
        AchievementBadge("five_lessons", "Steady Wings", "Complete 5 lesson sessions.", "workspace_premium", "5 lessons"),
        AchievementBadge("streak_3", "3-Day Spark", "Practice 3 days in a row.", "flame", "3-day streak"),
        AchievementBadge("streak_7", "Week Warrior", "Practice 7 days in a row.", "star", "7-day streak"),
        AchievementBadge("xp_100", "Century Club", "Earn 100 total XP.", "bolt", "100 XP"),
        AchievementBadge("xp_500", "Sky Scholar", "Earn 500 total XP.", "trophy", "500 XP"),
        AchievementBadge("first_speak", "Clear Voice", "Complete a real voice practice check.", "mic", "1 speak check"),
        AchievementBadge("garden_5", "Seed Keeper", "Plant 5 words in your Memory Garden.", "eco", "5 words"),
        AchievementBadge("first_story", "Story Explorer", "Finish an interactive Story Adventure.", "auto_stories", "1 story"),
        AchievementBadge("confidence_50", "Rising Confidence", "Reach 50% overall Confidence Score.", "verified", "50% score")
    )

    fun dailyMissionsFor(profile: LearnerProfile): List<DailyMission> {
        val today = DateUtils.todayIso()
        val lessonDone = "${today}_lesson" in profile.completedMissionIds
        val todayXpActual = if (profile.lastPracticeDate == today) profile.todayXp else 0
        val speakOrGardenDone = "${today}_speak" in profile.completedMissionIds ||
            "${today}_garden" in profile.completedMissionIds
        return listOf(
            DailyMission(
                id = "${today}_lesson",
                title = "Complete 1 Lesson",
                subtitle = "Finish any offline vocab, grammar, listening, or mission lesson.",
                xpBonus = 15,
                progress = if (lessonDone) 1 else 0,
                target = 1,
                completed = lessonDone
            ),
            DailyMission(
                id = "${today}_xp50",
                title = "Earn 50 XP Today",
                subtitle = "Stack XP across lessons, speaking, garden reviews, or stories.",
                xpBonus = 20,
                progress = todayXpActual.coerceAtMost(50),
                target = 50,
                completed = todayXpActual >= 50
            ),
            DailyMission(
                id = "${today}_speak",
                title = "Voice or Garden Check",
                subtitle = "Practice 1 sentence in Speak & Correct or review 1 garden word.",
                xpBonus = 15,
                progress = if (speakOrGardenDone) 1 else 0,
                target = 1,
                completed = speakOrGardenDone
            )
        )
    }
}
