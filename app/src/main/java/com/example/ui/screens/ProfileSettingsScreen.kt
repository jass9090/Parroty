package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Translate
import com.example.audio.VoiceUiState
import com.example.data.model.DateUtils
import com.example.data.model.EnglishLevel
import com.example.data.model.LearnerProfile
import com.example.data.model.SupportLanguage
import com.example.firebase.signOutUser
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.CloudSyncBadge
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LanguagePickerDialog
import com.example.ui.theme.LiveAiIndigo
import com.example.ui.theme.LiveAiSoft
import com.example.ui.theme.OfflineTeal
import com.example.ui.theme.OfflineTealSoft
import com.example.ui.theme.ParrotEmerald
import com.example.ui.theme.ParrotGold
import com.example.ui.theme.ParrotTilePalettes
import com.example.ui.theme.ParrotViolet
import com.example.ui.theme.ParrotVioletDark
import com.example.ui.theme.ParrotVioletSoft
import com.example.ui.theme.SectionHeader
import java.util.Locale

private const val MAX_BACKUP_BYTES = 2 * 1024 * 1024

@Composable
fun ProfileSettingsScreen(
    profile: LearnerProfile,
    accountEmail: String,
    isSaving: Boolean,
    isOnline: Boolean,
    voiceState: VoiceUiState,
    onSpeak: (String, Float) -> Unit,
    onSavePreferences: (
        displayName: String,
        level: EnglishLevel,
        supportLanguage: SupportLanguage,
        dailyGoalMinutes: Int,
        soundEffectsEnabled: Boolean,
        speechRate: Float
    ) -> Unit,
    onBuildBackupJson: () -> String?,
    onRestoreBackupJson: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var displayName by rememberSaveable(profile.displayName) { mutableStateOf(profile.displayName) }
    var selectedLevelName by rememberSaveable(profile.level) { mutableStateOf(profile.englishLevel.name) }
    var selectedLanguageName by rememberSaveable(profile.supportLanguage) { mutableStateOf(profile.supportLanguageEnum.name) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var dailyGoal by rememberSaveable(profile.dailyGoalMinutes) { mutableIntStateOf(profile.dailyGoalMinutes) }
    var soundEnabled by rememberSaveable(profile.soundEffectsEnabled) { mutableStateOf(profile.soundEffectsEnabled) }
    var speechRate by rememberSaveable(profile.speechRate) {
        mutableFloatStateOf(profile.speechRate.toFloat().coerceIn(0.6f, 1.3f))
    }
    var showSignOutDialog by remember { mutableStateOf(false) }
    val selectedLanguage = SupportLanguage.fromRaw(selectedLanguageName)

    // Zero-permission Android Storage Access Framework export launcher
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val json = onBuildBackupJson()
        if (json == null) {
            onShowMessage("Profile is still loading. Try exporting again in a moment.")
            return@rememberLauncherForActivityResult
        }
        try {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(json.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: error("Unable to open destination file.")
            onShowMessage("Backup exported successfully.")
        } catch (e: Exception) {
            onShowMessage(e.localizedMessage ?: "Failed to export backup file.")
        }
    }

    // Zero-permission Android Storage Access Framework restore launcher
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.readBytes()
            } ?: error("Unable to open selected file.")
            if (bytes.size > MAX_BACKUP_BYTES) {
                onShowMessage("Backup file is too large (max 2 MB).")
                return@rememberLauncherForActivityResult
            }
            onRestoreBackupJson(bytes.toString(Charsets.UTF_8))
        } catch (e: Exception) {
            onShowMessage(e.localizedMessage ?: "Failed to read backup file.")
        }
    }

    val initial = displayName.trim().firstOrNull()?.uppercase() ?: "L"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(Brush.verticalGradient(listOf(ParrotVioletDark, ParrotViolet)))
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("profile_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        Text(
                            text = "Profile & Settings",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                    CloudSyncBadge(isOnline = isOnline)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(ParrotGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ParrotVioletDark
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.displayName.ifBlank { "Learner" },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1
                        )
                        if (accountEmail.isNotBlank()) {
                            Text(
                                text = accountEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "Level ${profile.numericLevel} • ${profile.xp} XP • ${profile.streakDays}-day streak",
                            style = MaterialTheme.typography.labelMedium,
                            color = ParrotGold
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Learning Preferences
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SectionHeader(
                            title = "Learning Preferences",
                            icon = Icons.Rounded.Tune,
                            iconTint = ParrotViolet
                        )

                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it.take(40) },
                            label = { Text("Display Name") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_name_input")
                        )

                        Text(
                            text = "English Level",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            EnglishLevel.entries.forEach { level ->
                                val selected = selectedLevelName == level.name
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_level_${level.name.lowercase()}")
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { selectedLevelName = level.name },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) ParrotVioletSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) ParrotViolet else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${level.displayName} (${level.cefr})",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = level.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (selected) ParrotEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Learn English Using (Teaching Language)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_language_picker")
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { showLanguageDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            color = ParrotVioletSoft,
                            border = BorderStroke(1.5.dp, ParrotViolet.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = null,
                                    tint = ParrotViolet
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (selectedLanguage.nativeLabel == selectedLanguage.displayName) {
                                            selectedLanguage.displayName
                                        } else {
                                            "${selectedLanguage.displayName} • ${selectedLanguage.nativeLabel}"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = selectedLanguage.scriptHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ExpandMore,
                                    contentDescription = "Choose teaching language",
                                    tint = ParrotViolet
                                )
                            }
                        }

                        Text(
                            text = "Daily Goal",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(10, 15, 20, 30).forEach { mins ->
                                FilterChip(
                                    selected = dailyGoal == mins,
                                    onClick = { dailyGoal = mins },
                                    label = { Text("${mins}m", fontWeight = FontWeight.Bold) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_goal_$mins"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ParrotViolet,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Audio Speech Rate",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1fx", speechRate),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = ParrotViolet
                                )
                            }
                            Slider(
                                value = speechRate,
                                onValueChange = { speechRate = (Math.round(it * 10f) / 10f).coerceIn(0.6f, 1.3f) },
                                valueRange = 0.6f..1.3f,
                                steps = 6,
                                colors = SliderDefaults.colors(
                                    thumbColor = ParrotViolet,
                                    activeTrackColor = ParrotViolet
                                ),
                                modifier = Modifier.testTag("settings_speech_slider")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = voiceState.ttsError ?: "Used in lessons, stories, garden, and AI Tutor.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        onSpeak("Hello! Welcome back to Parroty.", speechRate)
                                    },
                                    enabled = voiceState.ttsReady,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("settings_test_tts")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Test speech speed",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Test")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Feedback Cues",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Show celebratory hints during exercises",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = soundEnabled,
                                onCheckedChange = { soundEnabled = it },
                                modifier = Modifier.testTag("settings_sound_switch")
                            )
                        }

                        ChunkyButton(
                            text = if (isSaving) "Saving..." else "Save Settings",
                            enabled = !isSaving,
                            leadingIcon = Icons.Rounded.Save,
                            onClick = {
                                onSavePreferences(
                                    displayName.trim().ifBlank { "Learner" },
                                    EnglishLevel.fromRaw(selectedLevelName),
                                    selectedLanguage,
                                    dailyGoal,
                                    soundEnabled,
                                    speechRate
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            tag = "settings_save_button"
                        )
                    }
                }

                // Cloud Sync & JSON Backup
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            title = "Cloud Sync & Backup",
                            icon = Icons.Rounded.Backup,
                            iconTint = OfflineTeal
                        )
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = OfflineTeal,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Your XP, streak, completed lessons, Word Memory Garden, and AI Tutor messages automatically sync to your signed-in Google account. You can also export or restore a portable JSON copy anytime.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    exportLauncher.launch("parroty-backup-${DateUtils.todayIso()}.json")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_export_backup")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export JSON")
                            }
                            OutlinedButton(
                                onClick = {
                                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_import_backup")
                            ) {
                                Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restore JSON")
                            }
                        }
                    }
                }

                // Offline vs Live AI transparency
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Offline vs. Live AI Features",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = OfflineTealSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = OfflineTeal, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "Offline Ready: 42 curated lessons, Endless Lesson Generator (unlimited unique offline sets), 3 branching Story Adventures, Word Bank entries, Android Text-to-Speech, and word-match scoring.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF0B4F44)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = LiveAiSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = LiveAiIndigo, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "Live AI (Internet Required): Parroty AI Tutor streaming replies, custom topic AI lesson creator, optional AI pronunciation coaching, and optional AI writing review. Nothing is simulated offline.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ParrotVioletDark
                                )
                            }
                        }
                    }
                }

                // Sign Out
                OutlinedButton(
                    onClick = { showSignOutDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                    border = BorderStroke(1.5.dp, ErrorRed.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("settings_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            selected = selectedLanguage,
            onSelect = { selectedLanguageName = it.name },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign out of Parroty?") },
            text = { Text("Your synced progress stays safely linked to your Google account. You can sign right back in anytime.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        signOutUser(credentialManager = credentialManager, scope = scope)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ErrorRed),
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
