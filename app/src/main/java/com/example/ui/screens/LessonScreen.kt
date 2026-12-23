package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.VoiceUiState
import com.example.data.curriculum.OfflineLessons
import com.example.data.model.CurriculumLesson
import com.example.data.model.LearnerProfile
import com.example.data.model.LessonStep
import com.example.data.model.RewardEvent
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.CircularProgressRing
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.GemCyan
import com.example.ui.theme.HeaderStatPill
import com.example.ui.theme.HeartRed
import com.example.ui.theme.ParrotEmerald
import com.example.ui.theme.ParrotEmeraldSoft
import com.example.ui.theme.ParrotGold
import com.example.ui.theme.ParrotLogoWordmark
import com.example.ui.theme.ParrotTilePalettes
import com.example.ui.theme.ParrotViolet
import com.example.ui.theme.ParrotVioletDark
import com.example.ui.theme.ParrotVioletDeep
import com.example.ui.theme.ParrotVioletSoft
import com.example.ui.theme.SourceModeChip
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.WarningAmberSoft
import androidx.compose.material.icons.rounded.Translate
import com.example.data.curriculum.LanguageSupport
import com.example.data.model.SupportLanguage
import com.example.ui.theme.LanguagePickerDialog
import com.example.ui.theme.LanguageQuickPill
import com.example.ui.theme.LiveAiIndigo
import com.example.ui.theme.LiveAiSoft
import com.example.ui.theme.OfflineTeal
import com.example.ui.theme.OfflineTealSoft
import com.example.viewmodel.AiCoachUiState
import com.example.viewmodel.ExplainUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonScreen(
    lessonId: String,
    profile: LearnerProfile,
    voiceState: VoiceUiState,
    writingCoachState: AiCoachUiState,
    explainState: ExplainUiState,
    isOnline: Boolean,
    lessonOverride: CurriculumLesson? = null,
    unlimitedMode: Boolean = false,
    onSpeak: (String, Float) -> Unit,
    onSelectLanguage: (SupportLanguage) -> Unit,
    onRequestExplain: (text: String, contextLabel: String) -> Unit,
    onClearExplain: () -> Unit,
    onPlantWord: (word: String, phonetic: String, meaning: String, example: String, category: String) -> Unit,
    onRequestWritingAiReview: (scenario: String, answer: String) -> Unit,
    onClearWritingAiReview: () -> Unit,
    onWrongAnswer: () -> Unit,
    onCompleteLesson: (accuracyPercent: Int, onReward: (RewardEvent) -> Unit) -> Unit,
    onStartNextEndless: (() -> Unit)? = null,
    onExit: () -> Unit
) {
    val lesson = remember(lessonId, lessonOverride) { lessonOverride ?: OfflineLessons.byId(lessonId) }
    val isAiGeneratedLesson = lesson?.id?.startsWith("ai_") == true
    val recordMistake: () -> Unit = { if (!unlimitedMode) onWrongAnswer() }
    var showLanguageDialog by remember { mutableStateOf(false) }
    val supportLang = profile.supportLanguageEnum
    DisposableEffect(Unit) {
        onDispose {
            onClearWritingAiReview()
            onClearExplain()
        }
    }

    if (lesson == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Lesson not found", style = MaterialTheme.typography.headlineSmall)
                ChunkyButton(text = "Go Back", onClick = onExit)
            }
        }
        return
    }

    var stepIndex by remember { mutableIntStateOf(0) }
    var gradedCount by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var checked by remember { mutableStateOf(false) }
    var lastCorrect by remember { mutableStateOf(false) }
    var feedbackNote by remember { mutableStateOf("") }
    var rewardEvent by remember { mutableStateOf<RewardEvent?>(null) }

    // Per-step interactive state
    var selectedOptionIndex by remember(stepIndex) { mutableIntStateOf(-1) }
    var selectedBlankWord by remember(stepIndex) { mutableStateOf("") }
    val orderedTokenIndices = remember(stepIndex) { mutableStateListOf<Int>() }
    var selectedDetectiveIndex by remember(stepIndex) { mutableIntStateOf(-1) }
    var writtenText by remember(stepIndex) { mutableStateOf("") }
    var plantedCurrentWord by remember(stepIndex) { mutableStateOf(false) }

    val finished = rewardEvent != null
    if (finished) {
        val accuracy = if (gradedCount == 0) 100 else ((correctCount * 100.0) / gradedCount).toInt().coerceIn(0, 100)
        LessonCelebrationView(
            lessonTitle = lesson.title,
            accuracy = accuracy,
            reward = rewardEvent!!,
            onStartNextEndless = onStartNextEndless,
            onDone = onExit
        )
        return
    }

    val step = lesson.steps[stepIndex]
    val canSubmit = when (step) {
        is LessonStep.WordIntroStep -> true
        is LessonStep.MultipleChoiceStep -> selectedOptionIndex >= 0
        is LessonStep.FillBlankStep -> selectedBlankWord.isNotBlank()
        is LessonStep.WordOrderStep -> orderedTokenIndices.isNotEmpty()
        is LessonStep.GrammarDetectiveStep -> selectedDetectiveIndex >= 0
        is LessonStep.ListeningStep -> selectedOptionIndex >= 0
        is LessonStep.ReadingStep -> selectedOptionIndex >= 0
        is LessonStep.WritingStep -> writtenText.trim().length >= 3
        is LessonStep.MissionDialogueStep -> selectedOptionIndex >= 0
    }

    fun evaluateCurrentStep() {
        when (step) {
            is LessonStep.WordIntroStep -> {
                onClearWritingAiReview()
                onClearExplain()
                if (stepIndex < lesson.steps.lastIndex) {
                    stepIndex += 1
                    checked = false
                } else {
                    val accuracy = if (gradedCount == 0) 100 else ((correctCount * 100) / gradedCount)
                    onCompleteLesson(accuracy) { rewardEvent = it }
                }
                return
            }
            is LessonStep.MultipleChoiceStep -> {
                val ok = selectedOptionIndex == step.correctIndex
                gradedCount += 1
                if (ok) correctCount += 1 else recordMistake()
                lastCorrect = ok
                feedbackNote = step.explanation
                checked = true
            }
            is LessonStep.FillBlankStep -> {
                val ok = step.acceptedAnswers.any { it.equals(selectedBlankWord.trim(), ignoreCase = true) }
                gradedCount += 1
                if (ok) correctCount += 1 else recordMistake()
                lastCorrect = ok
                feedbackNote = step.explanation
                checked = true
            }
            is LessonStep.WordOrderStep -> {
                val built = orderedTokenIndices.joinToString(" ") { step.scrambledTokens[it] }.trim()
                val ok = built.equals(step.correctSentence.trim(), ignoreCase = true)
                gradedCount += 1
                if (ok) correctCount += 1 else recordMistake()
                lastCorrect = ok
                feedbackNote = if (ok) step.explanation else "Correct order: \"${step.correctSentence}\" — ${step.explanation}"
                checked = true
            }
            is LessonStep.GrammarDetectiveStep -> {
                val ok = selectedDetectiveIndex == step.errorTokenIndex
                gradedCount += 1
                if (ok) correctCount += 1 else recordMistake()
                lastCorrect = ok
                val culprit = step.sentenceTokens[step.errorTokenIndex]
                feedbackNote = "Fix \"$culprit\" -> \"${step.correction}\". ${step.ruleExplanation}"
                checked = true
            }
            is LessonStep.ListeningStep -> {
                val ok = selectedOptionIndex == step.correctIndex
                gradedCount += 1
                if (ok) correctCount += 1 else recordMistake()
                lastCorrect = ok
                feedbackNote = step.explanation
                checked = true
            }
            is LessonStep.ReadingStep -> {
                val ok = selectedOptionIndex == step.correctIndex
                gradedCount += 1
                if (ok) correctCount += 1 else recordMistake()
                lastCorrect = ok
                feedbackNote = step.explanation
                checked = true
            }
            is LessonStep.WritingStep -> {
                val words = writtenText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                val lower = writtenText.lowercase()
                val hasKeywords = step.requiredKeywords.all { it.lowercase() in lower }
                val ok = words.size >= step.minWords && hasKeywords
                gradedCount += 1
                if (ok) correctCount += 1
                lastCorrect = ok
                feedbackNote = if (ok) {
                    "Well written! Model example: \"${step.modelAnswer}\""
                } else {
                    "Aim for at least ${step.minWords} words and include: ${step.requiredKeywords.joinToString(", ")}. Example: \"${step.modelAnswer}\""
                }
                checked = true
            }
            is LessonStep.MissionDialogueStep -> {
                val ok = selectedOptionIndex == step.correctIndex
                gradedCount += 1
                if (ok) correctCount += 1 else recordMistake()
                lastCorrect = ok
                feedbackNote = step.coachingNote
                checked = true
            }
        }
    }

    fun advanceOrFinish() {
        onClearWritingAiReview()
        onClearExplain()
        if (stepIndex < lesson.steps.lastIndex) {
            stepIndex += 1
            checked = false
        } else {
            val accuracy = if (gradedCount == 0) 100 else ((correctCount * 100) / gradedCount).coerceIn(0, 100)
            onCompleteLesson(accuracy) { rewardEvent = it }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ParrotVioletDeep, ParrotVioletDark)))
            .imePadding()
    ) {
        // Top vibrant violet header matching Screenshot #2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("lesson_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Exit lesson",
                        tint = Color.White
                    )
                }
            }
            ParrotLogoWordmark(compact = true)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HeaderStatPill(Icons.Rounded.LocalFireDepartment, StreakFlame, "${profile.streakDays}")
                HeaderStatPill(Icons.Rounded.Favorite, HeartRed, if (unlimitedMode) "∞" else "${profile.hearts}")
            }
        }

        // Main rounded lavender-white sheet
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Lesson title + segmented green bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(ParrotVioletSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryIcon(lesson.category),
                                    contentDescription = null,
                                    tint = ParrotViolet,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Step ${stepIndex + 1}/${lesson.steps.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ParrotViolet
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        lesson.steps.indices.forEach { i ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            i < stepIndex || (i == stepIndex && checked) -> ParrotEmerald
                                            i == stepIndex -> ParrotViolet
                                            else -> ParrotVioletSoft
                                        }
                                    )
                            )
                        }
                    }

                    // Parrot mascot cue row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_parrot_hero_1796963685678),
                            contentDescription = "Parrot mascot hint",
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, Color.White, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = step.promptHint,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(6.dp))
                                SourceModeChip(
                                    isLiveAi = isAiGeneratedLesson,
                                    labelOverride = if (isAiGeneratedLesson) "Live AI" else "Offline"
                                )
                            }
                        }
                    }

                    // Multilingual learning bar: instant language switch + offline hint + on-demand Live AI explanation
                    val explainTarget = remember(step) {
                        when (step) {
                            is LessonStep.WordIntroStep -> "${step.word}: ${step.meaning}. Example: ${step.exampleSentence}"
                            is LessonStep.MultipleChoiceStep -> "${step.question} Options: ${step.options.joinToString(" | ")}"
                            is LessonStep.FillBlankStep -> step.sentenceWithBlank
                            is LessonStep.WordOrderStep -> "${step.instruction} (${step.correctSentence})"
                            is LessonStep.GrammarDetectiveStep -> step.sentenceTokens.joinToString(" ")
                            is LessonStep.ListeningStep -> "${step.spokenSentence} — Question: ${step.question}"
                            is LessonStep.ReadingStep -> "${step.passageTitle}: ${step.passage} Question: ${step.question}"
                            is LessonStep.WritingStep -> step.scenario
                            is LessonStep.MissionDialogueStep -> "${step.speakerName}: ${step.speakerLine}"
                        }
                    }
                    val offlineWordHint = remember(step, supportLang) {
                        if (step is LessonStep.WordIntroStep) {
                            LanguageSupport.offlineHintForKey(step.word, supportLang)
                        } else null
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LanguageQuickPill(
                            language = supportLang,
                            onClick = { showLanguageDialog = true },
                            darkSurface = false,
                            tag = "lesson_language_pill"
                        )
                        if (supportLang != SupportLanguage.ENGLISH) {
                            Surface(
                                shape = CircleShape,
                                color = LiveAiSoft,
                                border = BorderStroke(1.dp, LiveAiIndigo.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .testTag("lesson_explain_ai_button")
                                    .clip(CircleShape)
                                    .clickable(enabled = !explainState.loading) {
                                        onRequestExplain(explainTarget, "${lesson.title} (${lesson.category.displayName})")
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Translate,
                                        contentDescription = null,
                                        tint = LiveAiIndigo,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (explainState.loading) "Translating..." else "Explain in ${supportLang.nativeLabel} (AI)",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = LiveAiIndigo,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    if (!offlineWordHint.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = OfflineTealSoft,
                            border = BorderStroke(1.dp, OfflineTeal.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${supportLang.nativeLabel} (Offline): $offlineWordHint",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFF0B4F44),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                    if (!explainState.explanation.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = LiveAiSoft,
                            border = BorderStroke(1.dp, LiveAiIndigo.copy(alpha = 0.38f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Parrot AI • ${supportLang.displayName} (${supportLang.nativeLabel})",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = LiveAiIndigo
                                )
                                Text(
                                    text = explainState.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    } else if (!explainState.errorMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ErrorRedSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = explainState.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                    if (showLanguageDialog) {
                        LanguagePickerDialog(
                            selected = supportLang,
                            onSelect = onSelectLanguage,
                            onDismiss = { showLanguageDialog = false }
                        )
                    }

                    // Step Body
                    when (step) {
                        is LessonStep.WordIntroStep -> {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(6.dp, RoundedCornerShape(26.dp)),
                                shape = RoundedCornerShape(26.dp),
                                color = WarningAmberSoft.copy(alpha = 0.55f),
                                border = BorderStroke(2.dp, ParrotGold.copy(alpha = 0.7f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(shape = CircleShape, color = ParrotVioletSoft) {
                                        Text(
                                            text = "${step.categoryTag} • ${step.partOfSpeech}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ParrotVioletDeep,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = step.word,
                                        style = MaterialTheme.typography.displayLarge,
                                        color = ParrotVioletDeep,
                                        textAlign = TextAlign.Center
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(
                                            shape = CircleShape,
                                            color = ParrotViolet.copy(alpha = 0.14f),
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .testTag("word_intro_speak_button")
                                                .clickable { onSpeak(step.word, profile.speechRate.toFloat()) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", tint = ParrotViolet)
                                                Text(step.phonetic, style = MaterialTheme.typography.titleSmall, color = ParrotVioletDeep)
                                            }
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { onSpeak(step.exampleSentence, (profile.speechRate * 0.85).toFloat()) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "Hear sentence", tint = ParrotViolet, modifier = Modifier.size(18.dp))
                                                Text("Example", style = MaterialTheme.typography.labelSmall, color = ParrotVioletDeep)
                                            }
                                        }
                                    }
                                    if (!voiceState.ttsError.isNullOrBlank()) {
                                        Text(voiceState.ttsError, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                                    }
                                    Text(
                                        text = step.meaning,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = ParrotVioletDeep,
                                        textAlign = TextAlign.Center
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color.White.copy(alpha = 0.9f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "\"${step.exampleSentence}\"",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ParrotVioletDeep.copy(alpha = 0.85f),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            plantedCurrentWord = true
                                            onPlantWord(
                                                step.word,
                                                step.phonetic,
                                                step.meaning,
                                                step.exampleSentence,
                                                step.categoryTag
                                            )
                                        },
                                        enabled = !plantedCurrentWord,
                                        modifier = Modifier.testTag("plant_intro_word_button")
                                    ) {
                                        Icon(Icons.Rounded.Eco, contentDescription = null, tint = ParrotEmerald, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (plantedCurrentWord) "Planted in Garden" else "Plant in Word Garden")
                                    }
                                }
                            }
                        }

                        is LessonStep.MultipleChoiceStep -> {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = step.question,
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                            OptionListCard(
                                options = step.options,
                                selectedIndex = selectedOptionIndex,
                                correctIndex = step.correctIndex,
                                checked = checked,
                                onSelect = { if (!checked) selectedOptionIndex = it }
                            )
                        }

                        is LessonStep.FillBlankStep -> {
                            val rendered = step.sentenceWithBlank.replace(
                                "____",
                                if (selectedBlankWord.isBlank()) "______" else "[ $selectedBlankWord ]"
                            )
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = rendered,
                                    style = MaterialTheme.typography.headlineSmall,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(22.dp)
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                step.wordChoices.forEach { choice ->
                                    val selected = selectedBlankWord == choice
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) ParrotViolet else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(2.dp, if (selected) ParrotViolet else MaterialTheme.colorScheme.outline),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable(enabled = !checked) { selectedBlankWord = choice }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 18.dp)
                                        ) {
                                            Text(
                                                text = choice,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        is LessonStep.WordOrderStep -> {
                            Text(step.instruction, style = MaterialTheme.typography.titleLarge)
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, ParrotViolet.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                            ) {
                                Box(modifier = Modifier.padding(12.dp), contentAlignment = Alignment.CenterStart) {
                                    if (orderedTokenIndices.isEmpty()) {
                                        Text(
                                            text = "Tap the words below to assemble the sentence...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            orderedTokenIndices.forEachIndexed { pos, tokenIdx ->
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = ParrotViolet,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .clickable(enabled = !checked) { orderedTokenIndices.removeAt(pos) }
                                                ) {
                                                    Text(
                                                        text = step.scrambledTokens[tokenIdx],
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                step.scrambledTokens.forEachIndexed { idx, token ->
                                    val used = idx in orderedTokenIndices
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (used) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable(enabled = !checked && !used) { orderedTokenIndices.add(idx) }
                                    ) {
                                        Text(
                                            text = token,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (used) Color.Transparent else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        is LessonStep.GrammarDetectiveStep -> {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, Color(0xFFE25D16).copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFFE25D16))
                                        Text(step.caseTitle, style = MaterialTheme.typography.titleMedium, color = Color(0xFFE25D16))
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        step.sentenceTokens.forEachIndexed { idx, word ->
                                            val isSelected = idx == selectedDetectiveIndex
                                            val isCulprit = idx == step.errorTokenIndex
                                            val bg = when {
                                                checked && isCulprit -> ParrotEmeraldSoft
                                                checked && isSelected && !isCulprit -> ErrorRedSoft
                                                isSelected -> ParrotViolet
                                                else -> ParrotVioletSoft
                                            }
                                            val fg = when {
                                                checked && isCulprit -> ParrotEmerald
                                                checked && isSelected && !isCulprit -> ErrorRed
                                                isSelected -> Color.White
                                                else -> ParrotVioletDeep
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = bg,
                                                border = BorderStroke(
                                                    1.5.dp,
                                                    if (isSelected || (checked && isCulprit)) fg else Color.Transparent
                                                ),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .testTag("detective_token_$idx")
                                                    .clickable(enabled = !checked) { selectedDetectiveIndex = idx }
                                            ) {
                                                Text(
                                                    text = word,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = fg,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is LessonStep.ListeningStep -> {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        ChunkyButton(
                                            text = "Play Audio",
                                            leadingIcon = Icons.AutoMirrored.Rounded.VolumeUp,
                                            onClick = { onSpeak(step.spokenSentence, profile.speechRate.toFloat()) },
                                            palette = ParrotTilePalettes.Listening,
                                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                                            tag = "listening_play_button"
                                        )
                                        OutlinedButton(
                                            onClick = { onSpeak(step.spokenSentence, 0.62f) },
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("listening_slow_button")
                                        ) {
                                            Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Slow")
                                        }
                                    }
                                    if (!voiceState.ttsError.isNullOrBlank()) {
                                        Text(
                                            text = "${voiceState.ttsError} Transcript: \"${step.spokenSentence}\"",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ErrorRed
                                        )
                                    } else {
                                        Text(
                                            text = "Spoken using your Android device's Text-to-Speech voice.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = step.question,
                                        style = MaterialTheme.typography.titleMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            OptionListCard(
                                options = step.options,
                                selectedIndex = selectedOptionIndex,
                                correctIndex = step.correctIndex,
                                checked = checked,
                                onSelect = { if (!checked) selectedOptionIndex = it }
                            )
                        }

                        is LessonStep.ReadingStep -> {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(step.passageTitle, style = MaterialTheme.typography.titleLarge, color = ParrotViolet)
                                        IconButton(onClick = { onSpeak(step.passage, profile.speechRate.toFloat()) }) {
                                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Read passage aloud", tint = ParrotViolet)
                                        }
                                    }
                                    Text(step.passage, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                            Text(step.question, style = MaterialTheme.typography.titleMedium)
                            OptionListCard(
                                options = step.options,
                                selectedIndex = selectedOptionIndex,
                                correctIndex = step.correctIndex,
                                checked = checked,
                                onSelect = { if (!checked) selectedOptionIndex = it }
                            )
                        }

                        is LessonStep.WritingStep -> {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(step.scenario, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Offline check: at least ${step.minWords} words • include ${step.requiredKeywords.joinToString(", ") { "'$it'" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedTextField(
                                        value = writtenText,
                                        onValueChange = { writtenText = it.take(500) },
                                        placeholder = { Text("Type your English sentence here...") },
                                        minLines = 3,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("writing_step_input")
                                    )
                                    if (checked && writtenText.trim().length >= 3) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            SourceModeChip(isLiveAi = true)
                                            OutlinedButton(
                                                onClick = { onRequestWritingAiReview(step.scenario, writtenText.trim()) },
                                                enabled = !writingCoachState.loading,
                                                modifier = Modifier.testTag("writing_ai_review_button")
                                            ) {
                                                if (writingCoachState.loading) {
                                                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Reviewing...")
                                                } else {
                                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(if (isOnline) "Live AI Feedback" else "Offline")
                                                }
                                            }
                                        }
                                    }
                                    writingCoachState.errorMessage?.let { err ->
                                        Text(err, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                                    }
                                    writingCoachState.feedback?.let { fb ->
                                        Surface(shape = RoundedCornerShape(16.dp), color = ParrotVioletSoft, modifier = Modifier.fillMaxWidth()) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("Parrot AI Review", style = MaterialTheme.typography.labelMedium, color = ParrotVioletDeep)
                                                Text(fb.summary, style = MaterialTheme.typography.bodySmall, color = ParrotVioletDeep)
                                                Text("Natural phrasing: \"${fb.improvedVersion}\"", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = ParrotVioletDeep)
                                                fb.tips.forEach { tip ->
                                                    Text("• $tip", style = MaterialTheme.typography.bodySmall, color = ParrotVioletDeep)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is LessonStep.MissionDialogueStep -> {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(shape = CircleShape, color = ParrotVioletSoft) {
                                            Text(
                                                text = "${step.locationLabel} • ${step.speakerName}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ParrotVioletDeep,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        IconButton(onClick = { onSpeak(step.speakerLine, profile.speechRate.toFloat()) }) {
                                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen to dialogue", tint = ParrotViolet)
                                        }
                                    }
                                    Text(
                                        text = "\"${step.speakerLine}\"",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            }
                            OptionListCard(
                                options = step.options,
                                selectedIndex = selectedOptionIndex,
                                correctIndex = step.correctIndex,
                                checked = checked,
                                onSelect = { if (!checked) selectedOptionIndex = it }
                            )
                        }
                    }

                    // Instant feedback card
                    AnimatedVisibility(visible = checked) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (lastCorrect) ParrotEmeraldSoft else ErrorRedSoft,
                            border = BorderStroke(1.5.dp, if (lastCorrect) ParrotEmerald else ErrorRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (lastCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = if (lastCorrect) ParrotEmerald else ErrorRed,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column {
                                    Text(
                                        text = if (lastCorrect) "Great job!" else "Almost there!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (lastCorrect) ParrotEmerald else ErrorRed
                                    )
                                    Text(
                                        text = feedbackNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Sticky bottom bar with +XP pill + Chunky CTA matching Screenshot #2
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ParrotVioletSoft,
                            border = BorderStroke(1.dp, ParrotViolet.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = ParrotGold, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "+${lesson.xpReward} XP",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ParrotVioletDeep
                                )
                            }
                        }
                        val buttonText = when {
                            step is LessonStep.WordIntroStep -> if (stepIndex == lesson.steps.lastIndex) "Finish" else "Got It"
                            !checked -> "Check Answer"
                            stepIndex == lesson.steps.lastIndex -> "Complete Lesson"
                            else -> "Continue"
                        }
                        ChunkyButton(
                            text = buttonText,
                            enabled = checked || canSubmit,
                            palette = if (checked && !lastCorrect) ParrotTilePalettes.Speaking else ParrotTilePalettes.Emerald,
                            trailingIcon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            onClick = {
                                if (!checked) evaluateCurrentStep() else advanceOrFinish()
                            },
                            modifier = Modifier.weight(1f),
                            tag = "lesson_primary_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionListCard(
    options: List<String>,
    selectedIndex: Int,
    correctIndex: Int,
    checked: Boolean,
    onSelect: (Int) -> Unit
) {
    val letters = listOf("A", "B", "C", "D")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEachIndexed { idx, option ->
            val selected = idx == selectedIndex
            val isCorrect = idx == correctIndex
            val bg = when {
                checked && isCorrect -> ParrotEmeraldSoft
                checked && selected && !isCorrect -> ErrorRedSoft
                selected -> ParrotVioletSoft
                else -> MaterialTheme.colorScheme.surface
            }
            val border = when {
                checked && isCorrect -> ParrotEmerald
                checked && selected && !isCorrect -> ErrorRed
                selected -> ParrotViolet
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .testTag("lesson_option_$idx")
                    .clickable(enabled = !checked) { onSelect(idx) },
                shape = RoundedCornerShape(18.dp),
                color = bg,
                border = BorderStroke(if (selected || (checked && isCorrect)) 2.dp else 1.dp, border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (selected || (checked && isCorrect)) border else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letters.getOrElse(idx) { "${idx + 1}" },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected || (checked && isCorrect)) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonCelebrationView(
    lessonTitle: String,
    accuracy: Int,
    reward: RewardEvent,
    onStartNextEndless: (() -> Unit)? = null,
    onDone: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ParrotVioletDeep, ParrotViolet)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .shadow(16.dp, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = ParrotGold,
                    modifier = Modifier.size(58.dp)
                )
                Text(
                    text = reward.title,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = lessonTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                CircularProgressRing(
                    percent = accuracy,
                    size = 96.dp,
                    strokeWidth = 9.dp,
                    centerLabel = "Accuracy"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(16.dp), color = WarningAmberSoft) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = ParrotGold)
                            Text("+${reward.xpEarned} XP", style = MaterialTheme.typography.titleMedium, color = ParrotVioletDeep)
                        }
                    }
                    Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFE0F7FF)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = GemCyan)
                            Text("+${reward.gemsEarned} Gems", style = MaterialTheme.typography.titleMedium, color = ParrotVioletDeep)
                        }
                    }
                }
                if (reward.newBadges.isNotEmpty()) {
                    Surface(shape = RoundedCornerShape(14.dp), color = ParrotEmeraldSoft) {
                        Text(
                            text = "New badge unlocked! Check your Progress tab.",
                            style = MaterialTheme.typography.labelMedium,
                            color = ParrotEmerald,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                if (onStartNextEndless != null) {
                    ChunkyButton(
                        text = "Next Endless Lesson ∞",
                        palette = ParrotTilePalettes.Emerald,
                        onClick = onStartNextEndless,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "lesson_next_endless_button"
                    )
                    OutlinedButton(
                        onClick = onDone,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("lesson_done_button")
                    ) {
                        Text("Back to Path", fontWeight = FontWeight.Bold)
                    }
                } else {
                    ChunkyButton(
                        text = "Back to Path",
                        palette = ParrotTilePalettes.Emerald,
                        onClick = onDone,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "lesson_done_button"
                    )
                }
            }
        }
    }
}
