package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.VoiceUiState
import com.example.data.curriculum.OfflineExtras
import com.example.data.model.EnglishLevel
import com.example.data.model.LearnerProfile
import com.example.data.model.SpeakingEvaluation
import com.example.data.model.SpeechScoring
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.CircularProgressRing
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.HeaderStatPill
import com.example.ui.theme.ParrotEmerald
import com.example.ui.theme.ParrotEmeraldSoft
import com.example.ui.theme.ParrotGold
import com.example.ui.theme.ParrotLogoWordmark
import com.example.ui.theme.ParrotViolet
import com.example.ui.theme.ParrotVioletDark
import com.example.ui.theme.ParrotVioletDeep
import com.example.ui.theme.ParrotVioletSoft
import com.example.ui.theme.SourceModeChip
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.TileBlueTop
import com.example.ui.theme.TileCyanBottom
import com.example.ui.theme.TilePinkBottom
import com.example.data.curriculum.LanguageSupport
import com.example.data.model.SupportLanguage
import com.example.ui.theme.OfflineTeal
import com.example.ui.theme.OfflineTealSoft
import com.example.viewmodel.AiCoachUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeakingScreen(
    profile: LearnerProfile,
    voiceState: VoiceUiState,
    coachState: AiCoachUiState,
    isOnline: Boolean,
    onSpeak: (String, Float) -> Unit,
    onStartListening: ((String) -> Unit) -> Unit,
    onStopListening: () -> Unit,
    onClearVoiceError: () -> Unit,
    onRecordSpeakingAccuracy: (Int) -> Unit,
    onRequestAiCoach: (target: String, spoken: String) -> Unit,
    onClearAiCoach: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedLevelName by rememberSaveable(profile.level) { mutableStateOf(profile.englishLevel.name) }
    val selectedLevel = EnglishLevel.fromRaw(selectedLevelName)
    val phrases = remember(selectedLevel) {
        OfflineExtras.speakingPhrases.filter { it.level == selectedLevel }
    }
    var phraseIdx by rememberSaveable(selectedLevelName) { mutableIntStateOf(0) }
    val phrase = phrases[phraseIdx.coerceIn(0, phrases.lastIndex)]

    var evaluation by remember(phrase.id) { mutableStateOf<SpeakingEvaluation?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            onStopListening()
            onClearVoiceError()
            onClearAiCoach()
        }
    }

    fun beginCapture() {
        permissionDenied = false
        onClearVoiceError()
        onClearAiCoach()
        onStartListening { recognized ->
            val result = SpeechScoring.evaluate(phrase.sentence, recognized)
            evaluation = result
            onRecordSpeakingAccuracy(result.accuracyPercent)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) beginCapture() else permissionDenied = true
    }

    fun handleMicTap() {
        if (voiceState.listening) {
            onStopListening()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) beginCapture() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ParrotVioletDeep, ParrotViolet, MaterialTheme.colorScheme.background)
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header bar matching Screenshot #5
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("speaking_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            }
            ParrotLogoWordmark(compact = true)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HeaderStatPill(Icons.Rounded.LocalFireDepartment, StreakFlame, "${profile.streakDays}")
                HeaderStatPill(Icons.Rounded.Star, ParrotGold, "${profile.xp} XP")
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Level tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EnglishLevel.entries.forEach { lvl ->
                    val active = lvl == selectedLevel
                    Surface(
                        shape = CircleShape,
                        color = if (active) Color.White else Color.White.copy(alpha = 0.18f),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(CircleShape)
                            .clickable {
                                selectedLevelName = lvl.name
                                phraseIdx = 0
                                evaluation = null
                                onClearAiCoach()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = lvl.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) ParrotVioletDeep else Color.White
                            )
                        }
                    }
                }
            }

            // Hero section with parrot mascot + target sentence bubble
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_parrot_tutor_1796963689502),
                    contentDescription = "Parrot speaking coach",
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .border(3.dp, Color.White, CircleShape)
                        .shadow(8.dp, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Speak & Correct",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Phrase ${phraseIdx + 1} of ${phrases.size} • ${phrase.topic}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(Modifier.height(4.dp))
                    SourceModeChip(isLiveAi = false, labelOverride = "Device Speech Check")
                }
            }

            // Say this sentence card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(26.dp)),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Say this sentence aloud:",
                        style = MaterialTheme.typography.labelMedium,
                        color = ParrotViolet
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ParrotVioletSoft,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .testTag("speaking_listen_button")
                                .clickable { onSpeak(phrase.sentence, profile.speechRate.toFloat()) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Hear model pronunciation",
                                    tint = ParrotViolet
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = phrase.sentence,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = phrase.phoneticGuide,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    val offlineMeaning = remember(phrase.id, profile.supportLanguage) {
                        LanguageSupport.offlineHintForKey(phrase.id, profile.supportLanguageEnum)
                    }
                    if (!offlineMeaning.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = OfflineTealSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = "${profile.supportLanguageEnum.nativeLabel} • Offline Hint",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = OfflineTeal
                                )
                                Text(
                                    text = offlineMeaning,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF0B4F44)
                                )
                            }
                        }
                    } else if (profile.supportLanguageEnum != SupportLanguage.ENGLISH) {
                        Text(
                            text = "Live AI pronunciation tips will be explained in ${profile.supportLanguageEnum.displayName} (${profile.supportLanguageEnum.nativeLabel}).",
                            style = MaterialTheme.typography.labelSmall,
                            color = ParrotViolet
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Focus: ${phrase.focusTip}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(CircleShape)
                                .testTag("speaking_slow_button")
                                .clickable { onSpeak(phrase.sentence, 0.62f) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "Slow playback", modifier = Modifier.size(16.dp), tint = ParrotViolet)
                                Text("Slow", style = MaterialTheme.typography.labelSmall, color = ParrotViolet)
                            }
                        }
                    }
                    voiceState.ttsError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                    }
                }
            }

            // Live equalizer + glowing microphone CTA matching Screenshot #5
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                VoiceWaveBars(level = voiceState.rmsLevel, active = voiceState.listening)
                Box(
                    modifier = Modifier
                        .size(98.dp)
                        .shadow(14.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(7.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                if (voiceState.listening) listOf(Color(0xFFFF6B9D), TilePinkBottom)
                                else listOf(Color(0xFF986BFF), ParrotVioletDark)
                            )
                        )
                        .testTag("speaking_mic_button")
                        .clickable { handleMicTap() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (voiceState.listening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (voiceState.listening) "Stop listening" else "Tap to speak",
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }
                VoiceWaveBars(level = voiceState.rmsLevel, active = voiceState.listening, mirrored = true)
            }

            Text(
                text = when {
                    voiceState.listening && voiceState.partialTranscript.isNotBlank() ->
                        "Listening: \"${voiceState.partialTranscript}\""
                    voiceState.listening -> "Listening now... speak the sentence clearly"
                    else -> "Tap the microphone to record your voice"
                },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            // Honest status notices when permission denied or service absent
            if (permissionDenied) {
                Surface(shape = RoundedCornerShape(18.dp), color = ErrorRedSoft, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Microphone access was denied. Grant microphone permission when prompted (or in Android Settings) to test pronunciation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRed,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            if (!voiceState.recognitionAvailable) {
                Surface(shape = RoundedCornerShape(18.dp), color = ErrorRedSoft, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = ErrorRed)
                        Text(
                            text = "No Android speech recognition engine is available on this device. Pronunciation scoring only runs on real recognized speech and will not display simulated scores.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed
                        )
                    }
                }
            }
            voiceState.recognitionError?.let { err ->
                Surface(shape = RoundedCornerShape(18.dp), color = ErrorRedSoft, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRed,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Results card — ONLY rendered after real SpeechRecognizer returns text
            val currentEval = evaluation
            if (currentEval == null) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = ParrotViolet, modifier = Modifier.size(30.dp))
                        Column {
                            Text("Ready when you are", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Your live accuracy percentage, word-by-word matches, and tips appear here right after you speak.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                val strong = currentEval.accuracyPercent >= 70
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (strong) ParrotEmeraldSoft else ErrorRedSoft,
                    border = BorderStroke(1.5.dp, if (strong) ParrotEmerald else ErrorRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("speaking_result_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = if (strong) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                            contentDescription = null,
                            tint = if (strong) ParrotEmerald else ErrorRed,
                            modifier = Modifier.size(34.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentEval.headline,
                                style = MaterialTheme.typography.titleLarge,
                                color = ParrotVioletDeep
                            )
                            Text(
                                text = currentEval.subline,
                                style = MaterialTheme.typography.bodySmall,
                                color = ParrotVioletDeep.copy(alpha = 0.8f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Heard: \"${currentEval.spokenTranscript}\"",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = ParrotVioletDeep
                            )
                        }
                        CircularProgressRing(
                            percent = currentEval.accuracyPercent,
                            size = 68.dp,
                            strokeWidth = 7.dp,
                            activeColor = if (strong) ParrotEmerald else ErrorRed,
                            trackColor = Color.White,
                            centerLabel = "Match",
                            textColor = ParrotVioletDeep
                        )
                    }
                }

                // Word-by-word highlight chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    currentEval.wordComparisons.forEach { wc ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (wc.matched) ParrotEmeraldSoft else ErrorRedSoft,
                            border = BorderStroke(1.dp, if (wc.matched) ParrotEmerald else ErrorRed)
                        ) {
                            Text(
                                text = wc.targetWord,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (wc.matched) ParrotEmerald else ErrorRed,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Exact tips derived from real mismatch
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = ParrotGold)
                        Text("Tips to sound even better", style = MaterialTheme.typography.titleMedium)
                    }
                    currentEval.tips.forEach { tip ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = tip,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }

                // Optional Live AI Coaching on the real transcript
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ParrotViolet.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SourceModeChip(isLiveAi = true, labelOverride = "Live AI Coach")
                            OutlinedButton(
                                onClick = { onRequestAiCoach(phrase.sentence, currentEval.spokenTranscript) },
                                enabled = !coachState.loading,
                                modifier = Modifier.testTag("speaking_ai_coach_button")
                            ) {
                                if (coachState.loading) {
                                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Analyzing...")
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isOnline) "Get Detailed Tips" else "Offline")
                                }
                            }
                        }
                        coachState.errorMessage?.let { err ->
                            Text(err, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                        }
                        coachState.feedback?.let { fb ->
                            Text(fb.summary, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                            fb.tips.forEach { t ->
                                Text("• $t", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // Bottom controls: Try Again + Next Practice
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    evaluation = null
                    onClearAiCoach()
                    handleMicTap()
                },
                modifier = Modifier
                    .weight(0.9f)
                    .height(52.dp)
                    .testTag("speaking_try_again_button"),
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Try Again")
            }
            ChunkyButton(
                text = "Next Practice",
                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = {
                    phraseIdx = (phraseIdx + 1) % phrases.size
                    evaluation = null
                    onClearAiCoach()
                },
                modifier = Modifier.weight(1.2f),
                tag = "speaking_next_button"
            )
        }
    }
}

@Composable
private fun VoiceWaveBars(level: Float, active: Boolean, mirrored: Boolean = false) {
    val baseWeights = if (mirrored) listOf(1.0f, 0.78f, 0.92f, 0.6f, 0.4f, 0.25f)
    else listOf(0.25f, 0.4f, 0.6f, 0.92f, 0.78f, 1.0f)

    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        baseWeights.forEach { w ->
            val targetHeight = if (active) {
                (12f + (36f * w * (0.35f + level * 0.65f))).dp
            } else {
                (10f + (20f * w)).dp
            }
            val height by animateDpAsState(targetHeight, tween(110), label = "wave_bar")
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(height)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(TileBlueTop, TileCyanBottom))
                    )
            )
        }
    }
}
