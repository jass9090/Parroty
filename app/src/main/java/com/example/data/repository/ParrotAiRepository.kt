package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.data.curriculum.LanguageSupport
import com.example.data.model.AiCoachingFeedback
import com.example.data.model.CurriculumLesson
import com.example.data.model.EnglishLevel
import com.example.data.model.LessonCategory
import com.example.data.model.LessonStep
import com.example.data.model.SupportLanguage
import com.example.data.model.TutorMessage
import com.example.data.model.TutorSender
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ParrotAiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class TutorReplyResult(
    val replyText: String,
    val correctionTip: String
)

class ParrotAiRepository {

    private val coachingSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "One warm, encouraging sentence evaluating the learner."),
            "improvedVersion" to Schema.string(description = "Natural, clear English version of the response."),
            "tips" to Schema.array(
                items = Schema.string(),
                description = "Two or three concise, actionable tips."
            )
        )
    )

    private fun createTutorModel(
        modelName: String,
        thinkingLevel: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = content { text(systemPrompt) },
        generationConfig = generationConfig {
            maxOutputTokens = 1024
            this.thinkingConfig = thinkingConfig {
                this.thinkingLevel = thinkingLevel
            }
        }
    )

    private fun createCoachingModel(
        modelName: String,
        thinkingLevel: ThinkingLevel
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = coachingSchema
            maxOutputTokens = 2048
            this.thinkingConfig = thinkingConfig {
                this.thinkingLevel = thinkingLevel
            }
        }
    )

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "question" to Schema.string(description = "Clear English question for the learner."),
            "options" to Schema.array(
                items = Schema.string(),
                description = "Exactly 4 distinct short answer options."
            ),
            "correctIndex" to Schema.integer(description = "Zero-based index (0 to 3) of the correct option."),
            "explanation" to Schema.string(description = "Brief friendly explanation including support-language guidance when requested.")
        )
    )

    private val lessonSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short catchy English lesson title (3 to 6 words)."),
            "description" to Schema.string(description = "One concise sentence describing what the learner will practice."),
            "word" to Schema.obj(
                properties = mapOf(
                    "term" to Schema.string(description = "Key English word or short useful phrase for this topic."),
                    "phonetic" to Schema.string(description = "Simple phonetic guide like /ˈkɒn.fɪ.dənt/."),
                    "partOfSpeech" to Schema.string(description = "Part of speech such as noun, verb, adjective, or phrase."),
                    "meaning" to Schema.string(description = "Clear meaning plus brief translation in the learner's support language if not English."),
                    "example" to Schema.string(description = "One natural English example sentence using the term.")
                )
            ),
            "quiz1" to quizSchema,
            "fillBlank" to Schema.obj(
                properties = mapOf(
                    "sentenceWithBlank" to Schema.string(description = "One natural English sentence containing exactly one ____ blank."),
                    "answer" to Schema.string(description = "The exact word or short phrase that fills ____."),
                    "choices" to Schema.array(
                        items = Schema.string(),
                        description = "Exactly 4 short choices including the exact answer."
                    ),
                    "explanation" to Schema.string(description = "Short friendly explanation with support-language hint if requested.")
                )
            ),
            "dialogue" to Schema.obj(
                properties = mapOf(
                    "locationLabel" to Schema.string(description = "Short setting label, e.g. Cafe Counter or Office Call."),
                    "speakerName" to Schema.string(description = "First name or role of the other speaker."),
                    "speakerLine" to Schema.string(description = "One realistic spoken English sentence directed to the learner."),
                    "options" to Schema.array(
                        items = Schema.string(),
                        description = "Exactly 3 possible learner replies (one natural/polite, two weak or incorrect)."
                    ),
                    "correctIndex" to Schema.integer(description = "Zero-based index (0 to 2) of the best reply."),
                    "coachingNote" to Schema.string(description = "Concise tip explaining why that reply works best, with support-language hint if requested.")
                )
            ),
            "quiz2" to quizSchema
        )
    )

    private fun createLessonModel(
        modelName: String,
        thinkingLevel: ThinkingLevel
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = lessonSchema
            maxOutputTokens = 3072
            this.thinkingConfig = thinkingConfig {
                this.thinkingLevel = thinkingLevel
            }
        }
    )

    private val primaryCoachingModel by lazy {
        // gemini-4-hydrogen rejects ThinkingLevel.MINIMAL with HTTP 400; use LOW.
        createCoachingModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackCoachingModel by lazy {
        createCoachingModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val primaryLessonModel by lazy {
        // gemini-4-hydrogen rejects ThinkingLevel.MINIMAL with HTTP 400; use LOW.
        createLessonModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackLessonModel by lazy {
        createLessonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    /**
     * Normalizes stored messages so Gemini startChat() always receives strictly alternating
     * user -> model pairs (never starting with model, never ending with user right before sending).
     */
    private fun normalizeChatHistory(history: List<TutorMessage>): List<Content> {
        val merged = mutableListOf<Pair<String, StringBuilder>>()
        for (msg in history.takeLast(14)) {
            val clean = msg.text.trim()
            if (clean.isEmpty()) continue
            val role = if (msg.senderEnum == TutorSender.USER) "user" else "model"
            if (merged.isEmpty() && role != "user") continue
            val last = merged.lastOrNull()
            if (last != null && last.first == role) {
                last.second.append("\n").append(clean)
            } else {
                merged.add(role to StringBuilder(clean))
            }
        }
        if (merged.lastOrNull()?.first == "user") {
            merged.removeAt(merged.lastIndex)
        }
        return merged.map { (role, text) ->
            content(role) { text(text.toString()) }
        }
    }

    /**
     * Streams a live multi-turn Parrot AI Tutor reply via Firebase AI Logic.
     * Transparently propagates real failures without returning mocked dialogue.
     */
    suspend fun sendTutorMessageStreaming(
        topicTitle: String,
        level: EnglishLevel,
        supportLanguage: SupportLanguage,
        history: List<TutorMessage>,
        userMessage: String,
        onPartialText: (String) -> Unit
    ): Result<TutorReplyResult> {
        val bridgeInstruction = LanguageSupport.aiBridgeDirective(supportLanguage)
        val systemPrompt = """
            You are Parroty, a cheerful, patient, intelligent English-language tutor inside the Parroty app.
            The learner's level is ${level.displayName} (${level.cefr}). Conversation topic: $topicTitle.
            $bridgeInstruction
            Keep your reply concise (2 to 4 warm, clear sentences), natural for their level, and always end with one friendly English follow-up question (with a brief bracketed hint in their preferred language when not English).
            If the learner makes a clear grammar/phrasing mistake or writes in their native/hybrid language (such as Hindi, Hinglish, Punjabi, or Pinglish), append a single line at the very end starting with "TIP: " giving the natural English phrasing and a one-sentence explanation in their preferred language. If their English is already natural, omit the TIP line.
            Do not use markdown formatting or bullet asterisks.
        """.trimIndent()

        val primary = createTutorModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt)
        val fallback = createTutorModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt)
        val chatHistory = normalizeChatHistory(history)

        return try {
            val rawFull = runWithFallback(primary, fallback) { model ->
                val chat = model.startChat(history = chatHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        val preview = accumulated.toString().substringBefore("\nTIP:").trim()
                        if (preview.isNotEmpty()) {
                            onPartialText(preview)
                        }
                    }
                }
                accumulated.toString().trim()
            }
            if (rawFull.isBlank()) {
                return Result.failure(IllegalStateException("Parrot AI Tutor returned an empty response. Please try again."))
            }
            val tipMarkerIndex = rawFull.indexOf("TIP:")
            val reply = if (tipMarkerIndex >= 0) rawFull.substring(0, tipMarkerIndex).trim() else rawFull
            val tip = if (tipMarkerIndex >= 0) rawFull.substring(tipMarkerIndex + 4).trim() else ""
            Result.success(TutorReplyResult(replyText = reply.ifBlank { rawFull }, correctionTip = tip.take(900)))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Tutor stream timed out", e)
            Result.failure(Exception("The AI tutor took too long to respond. Please check your connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Tutor stream failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Live AI Tutor is currently unavailable."))
        }
    }

    suspend fun explainInLanguage(
        textToExplain: String,
        contextLabel: String,
        level: EnglishLevel,
        supportLanguage: SupportLanguage
    ): Result<String> {
        val bridgeInstruction = LanguageSupport.aiBridgeDirective(supportLanguage)
        val prompt = """
            You are Parrot, a friendly English teacher helping a ${level.displayName} (${level.cefr}) learner.
            Context: $contextLabel
            English content to explain/translate: "$textToExplain"
            $bridgeInstruction
            Give a short, clear translation and 1 easy tip in ${supportLanguage.displayName} (${supportLanguage.nativeLabel}) in 2 to 3 plain sentences.
            No markdown or bullet asterisks.
        """.trimIndent()
        val primary = createTutorModel(PRIMARY_MODEL, ThinkingLevel.LOW, "You are a concise multilingual English teacher.")
        val fallback = createTutorModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, "You are a concise multilingual English teacher.")
        return try {
            val output = runWithFallback(primary, fallback) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString().trim()
            }
            if (output.isBlank()) {
                Result.failure(IllegalStateException("Empty explanation received. Please try again."))
            } else {
                Result.success(output)
            }
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Translation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "explainInLanguage failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Live translation is currently unavailable."))
        }
    }

    suspend fun coachPronunciation(
        targetSentence: String,
        spokenTranscript: String,
        level: EnglishLevel,
        supportLanguage: SupportLanguage
    ): Result<AiCoachingFeedback> {
        val langRule = LanguageSupport.aiCoachingLanguageDirective(supportLanguage)
        val prompt = """
            You are an encouraging English pronunciation coach for a ${level.displayName} (${level.cefr}) learner.
            Target sentence: "$targetSentence"
            Speech-to-text recognized transcript: "$spokenTranscript"
            $langRule
            Compare the recognized transcript to the target sentence and give brief, practical pronunciation and rhythm tips.
            Be honest that feedback is based on the recognized speech transcript.
        """.trimIndent()
        return runStructuredCoaching(prompt)
    }

    suspend fun reviewWriting(
        scenario: String,
        userAnswer: String,
        level: EnglishLevel,
        supportLanguage: SupportLanguage
    ): Result<AiCoachingFeedback> {
        val langRule = LanguageSupport.aiCoachingLanguageDirective(supportLanguage)
        val prompt = """
            You are a supportive English writing tutor for a ${level.displayName} (${level.cefr}) learner.
            Writing prompt: "$scenario"
            Learner's answer: "$userAnswer"
            $langRule
            Evaluate clarity, grammar, and tone. Provide one improved natural English sentence and 2-3 short tips.
        """.trimIndent()
        return runStructuredCoaching(prompt)
    }

    /**
     * Generates a fresh 5-step interactive English lesson on any learner-chosen topic
     * using Firebase AI Logic structured JSON output. Never returns a mocked lesson on failure.
     */
    suspend fun generateCustomLesson(
        topic: String,
        level: EnglishLevel,
        category: LessonCategory,
        supportLanguage: SupportLanguage
    ): Result<CurriculumLesson> {
        val cleanTopic = topic.trim().take(80)
        if (cleanTopic.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter a short topic (at least 2 characters)."))
        }
        val bridgeInstruction = LanguageSupport.aiBridgeDirective(supportLanguage)
        val prompt = """
            Create an original, practical, fun 5-step interactive English lesson for a ${level.displayName} (${level.cefr}) learner.
            Topic: "$cleanTopic"
            Focus skill: ${category.displayName}
            $bridgeInstruction
            Keep all target English sentences, quiz options, fill-in-the-blank text, and dialogue replies natural, accurate English suited for ${level.displayName}.
            Write meaning, explanation, and coachingNote concisely in plain text (no markdown or asterisks), adding a warm, helpful translation/explanation in ${supportLanguage.displayName} (${supportLanguage.nativeLabel}) whenever the support language is not English.
            Ensure fillBlank.sentenceWithBlank contains "____" and fillBlank.choices includes fillBlank.answer verbatim.
        """.trimIndent()

        return try {
            val rawJson = runWithFallback(primaryLessonModel, fallbackLessonModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            val cleaned = stripJsonCodeFences(rawJson)
            if (cleaned.isBlank()) {
                return Result.failure(IllegalStateException("Parrot AI returned an empty lesson. Please try again."))
            }
            val root = JSONObject(cleaned)
            val stamp = System.currentTimeMillis()
            val steps = mutableListOf<LessonStep>()

            root.optJSONObject("word")?.let { w ->
                val term = w.optString("term", "").trim()
                val meaning = w.optString("meaning", "").trim()
                val example = w.optString("example", "").trim()
                if (term.isNotBlank() && meaning.isNotBlank()) {
                    steps += LessonStep.WordIntroStep(
                        id = "aiw_$stamp",
                        word = term,
                        phonetic = w.optString("phonetic", "/.../").trim().ifBlank { "/.../" },
                        partOfSpeech = w.optString("partOfSpeech", "phrase").trim().ifBlank { "phrase" },
                        meaning = meaning,
                        exampleSentence = example.ifBlank { "Practice using \"$term\" in a sentence today." },
                        categoryTag = cleanTopic.take(24)
                    )
                }
            }

            fun parseQuiz(obj: JSONObject?, stepId: String): LessonStep.MultipleChoiceStep? {
                if (obj == null) return null
                val question = obj.optString("question", "").trim()
                val arr = obj.optJSONArray("options") ?: return null
                val options = (0 until arr.length())
                    .map { arr.optString(it, "").trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                if (question.isBlank() || options.size < 2) return null
                val idx = obj.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
                val explanation = obj.optString("explanation", "Great choice!").trim().ifBlank { "Great choice!" }
                return LessonStep.MultipleChoiceStep(
                    id = stepId,
                    question = question,
                    options = options,
                    correctIndex = idx,
                    explanation = explanation
                )
            }

            parseQuiz(root.optJSONObject("quiz1"), "aiq1_$stamp")?.let { steps += it }

            root.optJSONObject("fillBlank")?.let { fb ->
                val rawSentence = fb.optString("sentenceWithBlank", "").trim()
                val answer = fb.optString("answer", "").trim()
                val arr = fb.optJSONArray("choices")
                val parsedChoices = if (arr != null) {
                    (0 until arr.length()).map { arr.optString(it, "").trim() }.filter { it.isNotBlank() }.distinct().toMutableList()
                } else {
                    mutableListOf()
                }
                if (rawSentence.isNotBlank() && answer.isNotBlank()) {
                    if (parsedChoices.none { it.equals(answer, ignoreCase = true) }) {
                        parsedChoices.add(0, answer)
                    }
                    if (parsedChoices.size >= 2) {
                        val sentence = if ("____" in rawSentence) rawSentence else "$rawSentence ____."
                        val explanation = fb.optString("explanation", "Use \"$answer\" here.").trim()
                        steps += LessonStep.FillBlankStep(
                            id = "aifb_$stamp",
                            sentenceWithBlank = sentence,
                            acceptedAnswers = listOf(answer),
                            wordChoices = parsedChoices.shuffled(),
                            explanation = explanation.ifBlank { "Use \"$answer\" here." }
                        )
                    }
                }
            }

            root.optJSONObject("dialogue")?.let { dlg ->
                val speakerLine = dlg.optString("speakerLine", "").trim()
                val arr = dlg.optJSONArray("options")
                val options = if (arr != null) {
                    (0 until arr.length()).map { arr.optString(it, "").trim() }.filter { it.isNotBlank() }.distinct()
                } else {
                    emptyList()
                }
                if (speakerLine.isNotBlank() && options.size >= 2) {
                    val idx = dlg.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
                    steps += LessonStep.MissionDialogueStep(
                        id = "aid_$stamp",
                        locationLabel = dlg.optString("locationLabel", cleanTopic.take(30)).trim().ifBlank { cleanTopic.take(30) },
                        speakerName = dlg.optString("speakerName", "Coach").trim().ifBlank { "Coach" },
                        speakerLine = speakerLine,
                        options = options,
                        correctIndex = idx,
                        coachingNote = dlg.optString("coachingNote", "Natural and polite reply!").trim().ifBlank { "Natural and polite reply!" }
                    )
                }
            }

            parseQuiz(root.optJSONObject("quiz2"), "aiq2_$stamp")?.let { steps += it }

            if (steps.size < 3) {
                return Result.failure(IllegalStateException("AI generated an incomplete lesson. Please try again with a slightly clearer topic."))
            }

            val title = root.optString("title", "").trim().ifBlank { cleanTopic.replaceFirstChar { it.uppercase() } }
            val description = root.optString("description", "").trim().ifBlank {
                "Custom ${level.displayName} ${category.displayName.lowercase()} lesson on $cleanTopic."
            }
            Result.success(
                CurriculumLesson(
                    id = "ai_$stamp",
                    unitTitle = "Custom AI Lesson • ${supportLanguage.nativeLabel}",
                    title = title.take(64),
                    description = description.take(160),
                    category = category,
                    level = level,
                    estimatedMinutes = 4,
                    xpReward = 50,
                    iconKey = "sparkles",
                    steps = steps
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Custom lesson generation timed out", e)
            Result.failure(Exception("Lesson generator timed out. Please try again or use Offline Speed Mix."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Custom lesson generation failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Live AI lesson generator is currently unavailable."))
        }
    }

    private fun stripJsonCodeFences(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        val withoutOpen = trimmed.substringAfter('\n', trimmed)
        return withoutOpen.substringBeforeLast("```").trim()
    }

    private suspend fun runStructuredCoaching(prompt: String): Result<AiCoachingFeedback> {
        return try {
            val jsonString = runWithFallback(primaryCoachingModel, fallbackCoachingModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            val cleaned = stripJsonCodeFences(jsonString)
            if (cleaned.isBlank()) {
                return Result.failure(IllegalStateException("AI coach returned an empty response."))
            }
            val json = JSONObject(cleaned)
            val summary = json.optString("summary", "").trim()
            val improved = json.optString("improvedVersion", "").trim()
            val tipsArray = json.optJSONArray("tips")
            val tips = if (tipsArray != null) {
                (0 until tipsArray.length()).map { tipsArray.optString(it, "").trim() }.filter { it.isNotBlank() }
            } else {
                emptyList()
            }
            if (summary.isBlank() && improved.isBlank()) {
                return Result.failure(IllegalStateException("AI coach returned an incomplete response. Please try again."))
            }
            Result.success(AiCoachingFeedback(summary = summary, improvedVersion = improved, tips = tips))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Structured coaching timed out", e)
            Result.failure(Exception("Live AI coach timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Structured coaching failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Live AI coach is currently unavailable."))
        }
    }

    companion object {
        fun isNetworkAvailable(context: Context): Boolean {
            return try {
                val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                    ?: return false
                val network = cm.activeNetwork ?: return false
                val caps = cm.getNetworkCapabilities(network) ?: return false
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            } catch (_: Exception) {
                false
            }
        }
    }
}
