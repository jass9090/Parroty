package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.VoiceUiState
import com.example.data.curriculum.OfflineExtras
import com.example.data.model.LearnerProfile
import com.example.data.model.TutorMessage
import com.example.data.model.TutorSender
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.ParrotGold
import com.example.ui.theme.ParrotLogoWordmark
import com.example.ui.theme.ParrotViolet
import com.example.ui.theme.ParrotVioletDark
import com.example.ui.theme.ParrotVioletDeep
import com.example.ui.theme.ParrotVioletSoft
import com.example.ui.theme.SourceModeChip
import com.example.ui.theme.TilePinkBottom
import com.example.ui.theme.TilePinkTop
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberSoft
import com.example.data.curriculum.LanguageSupport
import com.example.data.model.SupportLanguage
import com.example.ui.theme.LanguagePickerDialog
import com.example.ui.theme.LanguageQuickPill
import com.example.viewmodel.TutorUiState

@Composable
fun AiTutorScreen(
    profile: LearnerProfile,
    allMessages: List<TutorMessage>,
    tutorState: TutorUiState,
    voiceState: VoiceUiState,
    isOnline: Boolean,
    contentPadding: PaddingValues,
    onSelectTopic: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onToggleAutoSpeak: () -> Unit,
    onClearChat: () -> Unit,
    onSpeak: (String, Float) -> Unit,
    onSelectLanguage: (SupportLanguage) -> Unit,
    onStartVoiceInput: ((String) -> Unit) -> Unit,
    onStopVoiceInput: () -> Unit
) {
    val context = LocalContext.current
    var draft by rememberSaveable { mutableStateOf("") }
    var showLanguageDialog by remember { mutableStateOf(false) }
    val supportLang = profile.supportLanguageEnum
    val topic = remember(tutorState.selectedTopicId) {
        OfflineExtras.tutorTopics.firstOrNull { it.id == tutorState.selectedTopicId }
            ?: OfflineExtras.tutorTopics.first()
    }
    val topicMessages = remember(allMessages, topic.id) {
        allMessages.filter { it.topic == topic.id }
    }
    val listState = rememberLazyListState()

    LaunchedEffect(topicMessages.size, tutorState.streamingReply.length, tutorState.loading) {
        val total = topicMessages.size + 1 + if (tutorState.loading || tutorState.streamingReply.isNotBlank()) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopVoiceInput() }
    }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartVoiceInput { spoken ->
                draft = spoken
                onSendMessage(spoken)
                draft = ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cozy tutor hero banner matching Screenshot #3
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(188.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_parrot_tutor_1796963689502),
                contentDescription = "Parrot AI Tutor inside cozy study room",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF281270).copy(alpha = 0.78f), Color(0xFF281270).copy(alpha = 0.18f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ParrotLogoWordmark(compact = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        SourceModeChip(
                            isLiveAi = true,
                            labelOverride = if (isOnline) "Live AI" else "Offline"
                        )
                        if (allMessages.isNotEmpty()) {
                            Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.35f)) {
                                IconButton(
                                    onClick = onClearChat,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("tutor_clear_button")
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear chat history", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LanguageQuickPill(
                        language = supportLang,
                        onClick = { showLanguageDialog = true },
                        darkSurface = true,
                        tag = "tutor_language_pill"
                    )
                    Surface(
                        shape = CircleShape,
                        color = ParrotViolet.copy(alpha = 0.94f),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ParrotGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Parrot AI • ${profile.englishLevel.displayName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Topic chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OfflineExtras.tutorTopics.forEach { t ->
                val active = t.id == topic.id
                FilterChip(
                    selected = active,
                    onClick = { onSelectTopic(t.id) },
                    label = { Text(t.title) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ParrotViolet,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("tutor_topic_${t.id}")
                )
            }
        }

        // Conversation list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Live topic greeting prompt in English + chosen bridge language
            item(key = "opening_${topic.id}_${supportLang.name}") {
                val openingText = remember(topic.id, supportLang) {
                    LanguageSupport.tutorOpening(topic, supportLang)
                }
                TutorBubble(
                    text = openingText,
                    correction = "",
                    onSpeak = { onSpeak(topic.openingQuestion, profile.speechRate.toFloat()) }
                )
            }

            items(topicMessages, key = { it.id }) { msg ->
                if (msg.senderEnum == TutorSender.USER) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp),
                            color = ParrotViolet,
                            modifier = Modifier.widthIn(max = 290.dp)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                            )
                        }
                    }
                } else {
                    TutorBubble(
                        text = msg.text,
                        correction = msg.correction,
                        onSpeak = { onSpeak(msg.text, profile.speechRate.toFloat()) }
                    )
                }
            }

            if (tutorState.loading) {
                item(key = "streaming") {
                    if (tutorState.streamingReply.isNotBlank()) {
                        TutorBubble(
                            text = tutorState.streamingReply,
                            correction = "",
                            onSpeak = {}
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp, color = ParrotViolet)
                            Text(
                                text = "Parrot is thinking...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Suggested quick reply starters when thread is fresh
            if (topicMessages.isEmpty() && !tutorState.loading) {
                item(key = "starters_${topic.id}") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.TrackChanges, contentDescription = null, tint = TilePinkBottom, modifier = Modifier.size(18.dp))
                                Text("Choose a starter or say your own reply", style = MaterialTheme.typography.labelMedium)
                            }
                            topic.quickReplies.forEachIndexed { idx, reply ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ParrotVioletSoft.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .testTag("tutor_quick_reply_$idx")
                                        .clickable { onSendMessage(reply) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = ParrotViolet, modifier = Modifier.size(17.dp))
                                        Text(reply, style = MaterialTheme.typography.bodyMedium, color = ParrotVioletDeep)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Transparent AI / Speech error banner (never masks real failures)
        val activeError = tutorState.errorMessage ?: voiceState.recognitionError
        if (!activeError.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ErrorRedSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    text = activeError,
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorRed,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        // Bottom composer with auto-speak headphone toggle, text field, voice mic button, and send
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(
                        start = 10.dp,
                        end = 10.dp,
                        top = 8.dp,
                        bottom = contentPadding.calculateBottomPadding() + 10.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (tutorState.autoSpeakReplies) ParrotViolet else ParrotVioletSoft,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .testTag("tutor_autospeak_toggle")
                        .clickable(onClick = onToggleAutoSpeak)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Headphones,
                            contentDescription = "Toggle auto-read replies",
                            tint = if (tutorState.autoSpeakReplies) Color.White else ParrotViolet,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = if (voiceState.listening && voiceState.partialTranscript.isNotBlank()) voiceState.partialTranscript else draft,
                    onValueChange = { draft = it.take(1000) },
                    placeholder = {
                        Text(
                            if (voiceState.listening) "Listening..."
                            else LanguageSupport.tutorInputPlaceholder(supportLang)
                        )
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tutor_message_input")
                )

                val hasText = draft.isNotBlank()
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                if (hasText) listOf(ParrotViolet, ParrotVioletDark)
                                else listOf(TilePinkTop, TilePinkBottom)
                            )
                        )
                        .testTag(if (hasText) "tutor_send_button" else "tutor_mic_button")
                        .clickable(enabled = !tutorState.loading) {
                            if (hasText) {
                                val msg = draft.trim()
                                draft = ""
                                onSendMessage(msg)
                            } else if (voiceState.listening) {
                                onStopVoiceInput()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    onStartVoiceInput { spoken -> onSendMessage(spoken) }
                                } else {
                                    micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            hasText -> Icons.AutoMirrored.Rounded.Send
                            voiceState.listening -> Icons.Rounded.Stop
                            else -> Icons.Rounded.Mic
                        },
                        contentDescription = when {
                            hasText -> "Send message"
                            voiceState.listening -> "Stop voice input"
                            else -> "Speak in English"
                        },
                        tint = Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            selected = supportLang,
            onSelect = onSelectLanguage,
            onDismiss = { showLanguageDialog = false }
        )
    }
}

@Composable
private fun TutorBubble(
    text: String,
    correction: String,
    onSpeak: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_parrot_tutor_1796963689502),
            contentDescription = "Parrot tutor avatar",
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .border(2.dp, ParrotVioletSoft, CircleShape),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier.widthIn(max = 310.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = RoundedCornerShape(6.dp, 20.dp, 20.dp, 20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onSpeak, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Listen to tutor reply",
                            tint = ParrotViolet,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
            if (correction.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WarningAmberSoft,
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(15.dp))
                        Text(
                            text = correction,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ParrotVioletDeep
                        )
                    }
                }
            }
        }
    }
}
