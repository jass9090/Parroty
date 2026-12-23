package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class EnglishLevel(
    val displayName: String,
    val cefr: String,
    val subtitle: String
) {
    BEGINNER("Beginner", "A1–A2", "Start from the basics and learn step by step."),
    INTERMEDIATE("Intermediate", "B1–B2", "Build stronger speaking, grammar, and vocabulary."),
    ADVANCED("Advanced", "C1", "Use English with confidence for study and work.");

    companion object {
        fun fromRaw(raw: String?): EnglishLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BEGINNER
    }
}

enum class SupportLanguage(
    val displayName: String,
    val nativeLabel: String,
    val shortCode: String,
    val scriptHint: String,
    val isRomanizedHybrid: Boolean = false
) {
    ENGLISH("English", "English", "EN", "Clear English-only explanations"),
    HINGLISH("Hinglish", "Hinglish", "Hi-En", "Hindi in English letters (Aaj seekhte hain!)", true),
    HINDI("Hindi", "हिन्दी", "हिं", "हिन्दी में सरल अर्थ और नियम"),
    PINGLISH("Pinglish", "Pinglish", "Pa-En", "Punjabi in English letters (Chalo sikhiye!)", true),
    PUNJABI("Punjabi", "ਪੰਜਾਬੀ", "ਪੰ", "ਪੰਜਾਬੀ ਵਿੱਚ ਸੌਖੇ ਅਰਥ ਅਤੇ ਨਿਯਮ"),
    URDU("Urdu", "اردو", "اردو", "اردو میں آسان معنی اور گرامر"),
    URDULISH("Roman Urdu", "Roman Urdu", "Ur-En", "Urdu in English letters (Aaj seekhtay hain!)", true),
    BENGALI("Bengali", "বাংলা", "বাং", "বাংলায় সহজ অর্থ ও নিয়ম"),
    GUJARATI("Gujarati", "ગુજરાતી", "ગુ", "ગુજરાતીમાં સરળ અર્થ અને વ્યાકરણ"),
    MARATHI("Marathi", "मराठी", "म", "मराठीतून सोपे अर्थ आणि नियम"),
    TAMIL("Tamil", "தமிழ்", "த", "தமிழில் எளிய பொருள் மற்றும் இலக்கணம்"),
    SPANISH("Spanish", "Español", "ES", "Explicaciones claras en español"),
    FRENCH("French", "Français", "FR", "Explications simples en français"),
    ARABIC("Arabic", "العربية", "عر", "شرح مبسّط باللغة العربية");

    companion object {
        fun fromRaw(raw: String?): SupportLanguage =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ENGLISH

        val firestoreAllowedValues: Set<String> = entries.map { it.name }.toSet()
    }
}

enum class LessonCategory(
    val displayName: String,
    val shortLabel: String,
    val tagline: String
) {
    VOCABULARY("Vocabulary", "Vocab", "Build new words"),
    GRAMMAR("Grammar", "Grammar", "Learn the rules"),
    LISTENING("Listening", "Listening", "Train your ears"),
    SPEAKING("Speaking", "Speaking", "Practice & improve"),
    READING("Reading", "Reading", "Read with clarity"),
    WRITING("Writing", "Writing", "Craft real sentences"),
    DETECTIVE("Grammar Detective", "Detective", "Spot hidden errors"),
    MISSION("Real-Life Mission", "Mission", "Everyday scenarios");

    companion object {
        fun fromRaw(raw: String?): LessonCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: VOCABULARY
    }
}

enum class TutorSender {
    USER,
    TUTOR;

    companion object {
        fun fromRaw(raw: String?): TutorSender =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: TUTOR
    }
}

enum class MascotMood {
    WELCOME,
    ENCOURAGING,
    CELEBRATING,
    THINKING,
    TRY_AGAIN
}

// --- FIRESTORE DATA MODELS ---
// No `is`-prefixed Boolean fields to preserve 1:1 field names with firestore.rules.

@Keep
@IgnoreExtraProperties
data class LearnerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val level: String = EnglishLevel.BEGINNER.name,
    val supportLanguage: String = SupportLanguage.ENGLISH.name,
    val onboardingDone: Boolean = false,
    val dailyGoalMinutes: Int = 15,
    val xp: Int = 0,
    val gems: Int = 0,
    val hearts: Int = 5,
    val streakDays: Int = 0,
    val lastPracticeDate: String = "",
    val todayXp: Int = 0,
    val weeklyXp: Int = 0,
    val weekKey: String = "",
    val lessonsCompletedCount: Int = 0,
    val speakingSessionsCount: Int = 0,
    val speakingAccuracySum: Int = 0,
    val vocabScore: Int = 0,
    val grammarScore: Int = 0,
    val listeningScore: Int = 0,
    val speakingScore: Int = 0,
    val readingScore: Int = 0,
    val writingScore: Int = 0,
    val soundEffectsEnabled: Boolean = true,
    val speechRate: Double = 0.9,
    val completedMissionIds: List<String> = emptyList(),
    val completedStoryIds: List<String> = emptyList(),
    val unlockedBadgeIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val englishLevel: EnglishLevel
        get() = EnglishLevel.fromRaw(level)

    val supportLanguageEnum: SupportLanguage
        get() = SupportLanguage.fromRaw(supportLanguage)

    val numericLevel: Int
        get() = (xp / 250) + 1

    val xpWithinCurrentLevel: Int
        get() = xp % 250

    val levelProgressFraction: Float
        get() = (xpWithinCurrentLevel / 250f).coerceIn(0f, 1f)

    val confidenceScore: Int
        get() = ((vocabScore + grammarScore + listeningScore + speakingScore + readingScore + writingScore) / 6.0)
            .toInt()
            .coerceIn(0, 100)

    val averageSpeakingAccuracy: Int
        get() = if (speakingSessionsCount <= 0) 0 else (speakingAccuracySum / speakingSessionsCount).coerceIn(0, 100)
}

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val category: String = LessonCategory.VOCABULARY.name,
    val level: String = EnglishLevel.BEGINNER.name,
    val bestAccuracy: Int = 0,
    val attempts: Int = 0,
    val xpEarned: Int = 0,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GardenWord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val word: String = "",
    val phonetic: String = "",
    val meaning: String = "",
    val example: String = "",
    val category: String = "General",
    val masteryStage: Int = 0,
    val intervalDays: Int = 0,
    val reviewCount: Int = 0,
    val nextReviewDate: String = "",
    val lastReviewedDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val stageLabel: String
        get() = when (masteryStage) {
            0 -> "Seed"
            1 -> "Sprout"
            2 -> "Bud"
            3 -> "Blooming"
            4 -> "Vibrant"
            else -> "Mastered"
        }

    fun isDueOn(todayIso: String): Boolean =
        nextReviewDate.isBlank() || nextReviewDate <= todayIso
}

@Keep
@IgnoreExtraProperties
data class TutorMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val topic: String = "daily_chat",
    val sender: String = TutorSender.TUTOR.name,
    val text: String = "",
    val correction: String = "",
    val createdAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val senderEnum: TutorSender
        get() = TutorSender.fromRaw(sender)
}

// --- OFFLINE CURRICULUM DOMAIN MODELS ---

data class CurriculumLesson(
    val id: String,
    val unitTitle: String,
    val title: String,
    val description: String,
    val category: LessonCategory,
    val level: EnglishLevel,
    val estimatedMinutes: Int,
    val xpReward: Int,
    val iconKey: String,
    val steps: List<LessonStep>
)

sealed interface LessonStep {
    val id: String
    val promptHint: String

    data class WordIntroStep(
        override val id: String,
        override val promptHint: String = "Tap the audio button to hear pronunciation.",
        val word: String,
        val phonetic: String,
        val partOfSpeech: String,
        val meaning: String,
        val exampleSentence: String,
        val categoryTag: String
    ) : LessonStep

    data class MultipleChoiceStep(
        override val id: String,
        override val promptHint: String = "Choose the best answer.",
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val explanation: String,
        val spokenText: String? = null
    ) : LessonStep

    data class FillBlankStep(
        override val id: String,
        override val promptHint: String = "Complete the sentence carefully.",
        val sentenceWithBlank: String,
        val acceptedAnswers: List<String>,
        val wordChoices: List<String>,
        val explanation: String
    ) : LessonStep

    data class WordOrderStep(
        override val id: String,
        override val promptHint: String = "Tap the words in the right order.",
        val instruction: String,
        val scrambledTokens: List<String>,
        val correctSentence: String,
        val explanation: String
    ) : LessonStep

    data class GrammarDetectiveStep(
        override val id: String,
        override val promptHint: String = "Tap the word with the grammar mistake!",
        val caseTitle: String,
        val sentenceTokens: List<String>,
        val errorTokenIndex: Int,
        val correction: String,
        val ruleExplanation: String
    ) : LessonStep

    data class ListeningStep(
        override val id: String,
        override val promptHint: String = "Listen closely, then answer.",
        val spokenSentence: String,
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val explanation: String
    ) : LessonStep

    data class ReadingStep(
        override val id: String,
        override val promptHint: String = "Read the short passage, then answer.",
        val passageTitle: String,
        val passage: String,
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val explanation: String
    ) : LessonStep

    data class WritingStep(
        override val id: String,
        override val promptHint: String = "Write your own response in complete English.",
        val scenario: String,
        val modelAnswer: String,
        val requiredKeywords: List<String>,
        val minWords: Int = 4,
        val explanation: String
    ) : LessonStep

    data class MissionDialogueStep(
        override val id: String,
        override val promptHint: String = "Pick the most natural reply for this situation.",
        val locationLabel: String,
        val speakerName: String,
        val speakerLine: String,
        val options: List<String>,
        val correctIndex: Int,
        val coachingNote: String
    ) : LessonStep
}

data class SpeakingPhrase(
    val id: String,
    val level: EnglishLevel,
    val topic: String,
    val sentence: String,
    val phoneticGuide: String,
    val focusTip: String
)

data class StoryChoice(
    val label: String,
    val nextChapterId: String?,
    val feedback: String,
    val bonusXp: Int = 5
)

data class StoryChapter(
    val id: String,
    val title: String,
    val narrative: String,
    val keyWord: String,
    val keyWordMeaning: String,
    val question: String,
    val choices: List<StoryChoice>
)

data class StoryAdventure(
    val id: String,
    val title: String,
    val subtitle: String,
    val level: EnglishLevel,
    val estimatedMinutes: Int,
    val xpReward: Int,
    val themeTag: String,
    val chapters: List<StoryChapter>
)

data class DictionaryEntry(
    val word: String,
    val phonetic: String,
    val meaning: String,
    val example: String,
    val category: String,
    val level: EnglishLevel
)

data class TutorTopic(
    val id: String,
    val title: String,
    val openingQuestion: String,
    val quickReplies: List<String>
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val requirementLabel: String
)

data class DailyMission(
    val id: String,
    val title: String,
    val subtitle: String,
    val xpBonus: Int,
    val progress: Int,
    val target: Int,
    val completed: Boolean
)

data class RewardEvent(
    val title: String,
    val xpEarned: Int,
    val gemsEarned: Int,
    val newBadges: List<String> = emptyList()
)

data class AiCoachingFeedback(
    val summary: String,
    val improvedVersion: String,
    val tips: List<String>
)

sealed interface ScreenUiState<out T> {
    data object Loading : ScreenUiState<Nothing>
    data class Success<T>(val data: T) : ScreenUiState<T>
    data class Error(val message: String) : ScreenUiState<Nothing>
}
