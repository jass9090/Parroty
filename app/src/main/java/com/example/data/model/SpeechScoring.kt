package com.example.data.model

import kotlin.math.max
import kotlin.math.min

data class WordComparison(
    val targetWord: String,
    val matched: Boolean,
    val heardWord: String? = null
)

data class SpeakingEvaluation(
    val targetSentence: String,
    val spokenTranscript: String,
    val accuracyPercent: Int,
    val wordComparisons: List<WordComparison>,
    val tips: List<String>,
    val headline: String,
    val subline: String,
    val mood: MascotMood
)

object SpeechScoring {
    private val NON_WORD_REGEX = Regex("[^a-z0-9' ]")
    private val MULTI_SPACE_REGEX = Regex("\\s+")

    fun normalizeTokens(text: String): List<String> =
        text.lowercase()
            .replace("’", "'")
            .replace(NON_WORD_REGEX, " ")
            .trim()
            .split(MULTI_SPACE_REGEX)
            .filter { it.isNotBlank() }

    /**
     * Evaluates real SpeechRecognizer text against the target English phrase using
     * normalized token similarity and character-level Levenshtein distance.
     */
    fun evaluate(targetSentence: String, spokenTranscript: String): SpeakingEvaluation {
        val displayTargetTokens = targetSentence.trim().split(MULTI_SPACE_REGEX).filter { it.isNotBlank() }
        val targetNorm = displayTargetTokens.map { it.lowercase().replace("’", "'").replace(NON_WORD_REGEX, "") }
        val spokenNorm = normalizeTokens(spokenTranscript)

        if (targetNorm.isEmpty() || spokenNorm.isEmpty()) {
            return SpeakingEvaluation(
                targetSentence = targetSentence,
                spokenTranscript = spokenTranscript,
                accuracyPercent = 0,
                wordComparisons = displayTargetTokens.map { WordComparison(it, matched = false) },
                tips = listOf("Tap the microphone and speak clearly in a quiet space."),
                headline = "No speech detected",
                subline = "Give it another try closer to your microphone.",
                mood = MascotMood.TRY_AGAIN
            )
        }

        val usedSpokenIndices = mutableSetOf<Int>()
        val comparisons = mutableListOf<WordComparison>()
        var scoreAccumulator = 0.0

        for (i in targetNorm.indices) {
            val expected = targetNorm[i]
            val display = displayTargetTokens[i]
            if (expected.isEmpty()) {
                comparisons.add(WordComparison(display, matched = true, heardWord = display))
                scoreAccumulator += 1.0
                continue
            }

            var bestIdx = -1
            var bestSim = 0.0
            for (j in spokenNorm.indices) {
                if (j in usedSpokenIndices) continue
                val positionPenalty = min(0.18, kotlin.math.abs(i - j) * 0.03)
                val rawSim = wordSimilarity(expected, spokenNorm[j])
                val adjusted = (rawSim - positionPenalty).coerceAtLeast(0.0)
                if (adjusted > bestSim) {
                    bestSim = adjusted
                    bestIdx = j
                }
            }

            if (bestIdx != -1) {
                val rawSim = wordSimilarity(expected, spokenNorm[bestIdx])
                if (rawSim >= 0.78) {
                    usedSpokenIndices.add(bestIdx)
                    comparisons.add(WordComparison(display, matched = true, heardWord = spokenNorm[bestIdx]))
                    scoreAccumulator += rawSim
                } else {
                    comparisons.add(WordComparison(display, matched = false, heardWord = spokenNorm[bestIdx]))
                    scoreAccumulator += rawSim * 0.45
                }
            } else {
                comparisons.add(WordComparison(display, matched = false, heardWord = null))
            }
        }

        val extraWords = (spokenNorm.size - targetNorm.size).coerceAtLeast(0)
        val lengthPenalty = min(0.20, extraWords * 0.05)
        val rawPercent = ((scoreAccumulator / targetNorm.size) - lengthPenalty).coerceIn(0.0, 1.0) * 100.0
        val accuracy = rawPercent.toInt()

        val missedWords = comparisons.filter { !it.matched }
        val tips = buildList {
            missedWords.take(3).forEach { miss ->
                val clean = miss.targetWord.trimEnd('.', ',', '!', '?')
                if (miss.heardWord != null && miss.heardWord != clean.lowercase()) {
                    add("Pronounce \"$clean\" clearly (heard \"${miss.heardWord}\").")
                } else {
                    add("Include and stress the word \"$clean\".")
                }
            }
            if (extraWords > 0) {
                add("Match the exact sentence length ($extraWords extra word${if (extraWords == 1) "" else "s"} heard).")
            }
            if (isEmpty()) {
                add("Every word matched! Try repeating once more at a natural conversational pace.")
            }
        }

        val (headline, subline, mood) = when {
            accuracy >= 90 -> Triple("Outstanding!", "Your pronunciation came through clearly.", MascotMood.CELEBRATING)
            accuracy >= 70 -> Triple("Great effort!", "Almost there — refine the highlighted words.", MascotMood.ENCOURAGING)
            else -> Triple("Keep practicing!", "Listen once on slow mode and try again.", MascotMood.TRY_AGAIN)
        }

        return SpeakingEvaluation(
            targetSentence = targetSentence,
            spokenTranscript = spokenTranscript.trim(),
            accuracyPercent = accuracy,
            wordComparisons = comparisons,
            tips = tips,
            headline = headline,
            subline = subline,
            mood = mood
        )
    }

    private fun wordSimilarity(a: String, b: String): Double {
        if (a == b) return 1.0
        val maxLen = max(a.length, b.length)
        if (maxLen == 0) return 1.0
        val dist = levenshtein(a, b)
        return (1.0 - dist.toDouble() / maxLen.toDouble()).coerceIn(0.0, 1.0)
    }

    private fun levenshtein(a: String, b: String): Int {
        val prev = IntArray(b.length + 1) { it }
        val curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost)
            }
            for (j in 0..b.length) prev[j] = curr[j]
        }
        return prev[b.length]
    }
}
