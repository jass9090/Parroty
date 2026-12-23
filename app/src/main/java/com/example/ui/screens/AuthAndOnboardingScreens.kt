package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.model.EnglishLevel
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.onGoogleSignInClicked
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.ParrotEmerald
import com.example.ui.theme.ParrotEmeraldSoft
import com.example.ui.theme.ParrotGold
import com.example.ui.theme.ParrotGoldDark
import com.example.ui.theme.ParrotViolet
import com.example.ui.theme.ParrotVioletDark
import com.example.ui.theme.ParrotVioletDeep
import com.example.ui.theme.ParrotVioletSoft
import com.example.ui.theme.TileBlueBottom
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.ExpandMore
import com.example.data.model.SupportLanguage
import com.example.ui.theme.LanguagePickerDialog
import com.example.ui.theme.TilePurpleBottom

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var checkingAutoSignIn by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                checkingAutoSignIn = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                checkingAutoSignIn = false
            },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ParrotVioletDark, Color(0xFF428BFF))))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_parrot_welcome_1796963688028),
            contentDescription = "Friendly Parroty mascot waving",
            modifier = Modifier
                .fillMaxWidth()
                .height(470.dp),
            contentScale = ContentScale.Crop
        )

        // Subtle scrim at top for logo contrast
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF28127A).copy(alpha = 0.72f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.padding(top = 18.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = ParrotGold,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(28.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Parrot",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Text(
                        text = "y",
                        style = MaterialTheme.typography.displaySmall,
                        color = ParrotGold
                    )
                }
                Text(
                    text = "Learn • Practice • Speak • Grow",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.94f)
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .shadow(16.dp, RoundedCornerShape(32.dp)),
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Build Your English Skills",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Learn with 42+ offline lessons, endless custom practice, real speech checks, Word Memory Garden, stories, and a live Parroty AI Tutor.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FeatureMiniBadge(Icons.Rounded.OfflinePin, "Offline Lessons", ParrotEmerald)
                        FeatureMiniBadge(Icons.Rounded.AutoAwesome, "Live AI Tutor", ParrotViolet)
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = ErrorRedSoft,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        },
                        enabled = !isLoading && !checkingAutoSignIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("google_sign_in_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ParrotViolet,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp)
                    ) {
                        if (isLoading || checkingAutoSignIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (checkingAutoSignIn) "Checking session..." else "Signing in...",
                                style = MaterialTheme.typography.labelLarge
                            )
                        } else {
                            Text(
                                text = "Sign in with Google",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Your streak, XP, and garden sync securely to your account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureMiniBadge(icon: ImageVector, label: String, tint: Color) {
    Surface(
        shape = CircleShape,
        color = tint.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
        }
    }
}

private data class OnboardingSlide(
    val title: String,
    val description: String,
    val badge: String,
    val icon: ImageVector
)

@Composable
fun OnboardingFlowScreen(
    initialName: String,
    isSaving: Boolean,
    onFinish: (displayName: String, level: EnglishLevel, supportLanguage: SupportLanguage, dailyGoalMinutes: Int) -> Unit
) {
    var step by rememberSaveable { mutableIntStateOf(0) } // 0..2 intro slides, 3 = level & goal
    var displayName by rememberSaveable { mutableStateOf(initialName.ifBlank { "Learner" }) }
    var selectedLevel by rememberSaveable { mutableStateOf(EnglishLevel.BEGINNER.name) }
    var selectedSupportLang by rememberSaveable { mutableStateOf(SupportLanguage.ENGLISH.name) }
    var dailyGoal by rememberSaveable { mutableIntStateOf(15) }

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    val slides = remember {
        listOf(
            OnboardingSlide(
                title = "Structured Daily Adventures",
                description = "Follow a guided path across vocabulary, grammar, listening, reading, writing, and Grammar Detective cases—ready offline anytime.",
                badge = "Offline Ready Curriculum",
                icon = Icons.Rounded.MenuBook
            ),
            OnboardingSlide(
                title = "Speak & Chat with Confidence",
                description = "Practice real pronunciation using device speech recognition and hold live streaming English chats with your Parroty AI Tutor.",
                badge = "Real Voice + Live AI",
                icon = Icons.Rounded.RecordVoiceOver
            ),
            OnboardingSlide(
                title = "Grow Your Memory Garden",
                description = "Plant new words from any lesson and water them with spaced revision so vocabulary stays rooted in long-term memory.",
                badge = "Spaced Repetition",
                icon = Icons.Rounded.Eco
            )
        )
    }

    AnimatedContent(targetState = step < slides.size, label = "onboarding_stage") { showingIntro ->
        if (showingIntro) {
            val slide = slides[step.coerceIn(0, slides.lastIndex)]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(ParrotVioletDark, Color(0xFF3E8BFF))))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_parrot_welcome_1796963688028),
                    contentDescription = "Parroty guide",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(440.dp),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.28f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .testTag("onboarding_skip_button")
                                .clickable { step = slides.size }
                        ) {
                            Text(
                                text = "Skip",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .padding(16.dp)
                            .shadow(16.dp, RoundedCornerShape(32.dp)),
                        shape = RoundedCornerShape(32.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            FeatureMiniBadge(slide.icon, slide.badge, ParrotViolet)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = slide.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = slide.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(18.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                slides.indices.forEach { i ->
                                    Box(
                                        modifier = Modifier
                                            .height(9.dp)
                                            .width(if (i == step) 26.dp else 9.dp)
                                            .clip(CircleShape)
                                            .background(if (i == step) ParrotViolet else ParrotVioletSoft)
                                    )
                                }
                            }
                            Spacer(Modifier.height(20.dp))
                            ChunkyButton(
                                text = if (step == slides.lastIndex) "Get Started" else "Next",
                                onClick = { step += 1 },
                                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                                modifier = Modifier.fillMaxWidth(),
                                tag = "onboarding_next_button"
                            )
                        }
                    }
                }
            }
        } else {
            LevelSelectionContent(
                displayName = displayName,
                onNameChange = { displayName = it.take(60) },
                selectedLevel = EnglishLevel.fromRaw(selectedLevel),
                onLevelSelect = { selectedLevel = it.name },
                selectedLanguage = SupportLanguage.fromRaw(selectedSupportLang),
                onLanguageSelect = { selectedSupportLang = it.name },
                dailyGoal = dailyGoal,
                onGoalSelect = { dailyGoal = it },
                isSaving = isSaving,
                onBack = { step = slides.lastIndex },
                onContinue = {
                    onFinish(
                        displayName.trim().ifBlank { "Learner" },
                        EnglishLevel.fromRaw(selectedLevel),
                        SupportLanguage.fromRaw(selectedSupportLang),
                        dailyGoal
                    )
                }
            )
        }
    }
}

@Composable
private fun LevelSelectionContent(
    displayName: String,
    onNameChange: (String) -> Unit,
    selectedLevel: EnglishLevel,
    onLevelSelect: (EnglishLevel) -> Unit,
    selectedLanguage: SupportLanguage,
    onLanguageSelect: (SupportLanguage) -> Unit,
    dailyGoal: Int,
    onGoalSelect: (Int) -> Unit,
    isSaving: Boolean,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    var showLanguageDialog by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF9F7BFF), Color(0xFFCADBFF), MaterialTheme.colorScheme.background)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.85f)) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("level_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = ParrotVioletDeep
                        )
                    }
                }
            }
            Text(
                text = "Choose Your Level",
                style = MaterialTheme.typography.displaySmall,
                color = ParrotVioletDeep,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Select the level that best matches your current English skills. You can switch anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = ParrotVioletDeep.copy(alpha = 0.82f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            Image(
                painter = painterResource(id = R.drawable.img_parrot_hero_1796963685678),
                contentDescription = "Parrot encouraging level selection",
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .border(4.dp, Color.White, CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = displayName,
                onValueChange = onNameChange,
                label = { Text("Your display name") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input")
            )

            Spacer(Modifier.height(14.dp))

            LevelOptionCard(
                level = EnglishLevel.BEGINNER,
                icon = Icons.Rounded.Eco,
                accentColor = ParrotEmerald,
                tintBg = ParrotEmeraldSoft,
                selected = selectedLevel == EnglishLevel.BEGINNER,
                onClick = { onLevelSelect(EnglishLevel.BEGINNER) }
            )
            Spacer(Modifier.height(10.dp))
            LevelOptionCard(
                level = EnglishLevel.INTERMEDIATE,
                icon = Icons.Rounded.Landscape,
                accentColor = TileBlueBottom,
                tintBg = Color(0xFFE0F2FF),
                selected = selectedLevel == EnglishLevel.INTERMEDIATE,
                onClick = { onLevelSelect(EnglishLevel.INTERMEDIATE) }
            )
            Spacer(Modifier.height(10.dp))
            LevelOptionCard(
                level = EnglishLevel.ADVANCED,
                icon = Icons.Rounded.EmojiEvents,
                accentColor = TilePurpleBottom,
                tintBg = ParrotVioletSoft,
                selected = selectedLevel == EnglishLevel.ADVANCED,
                onClick = { onLevelSelect(EnglishLevel.ADVANCED) }
            )

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Learn English Using",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_language_selector")
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { showLanguageDialog = true },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, ParrotViolet.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ParrotVioletSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = ParrotViolet
                        )
                    }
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
                            text = "Tap to choose Hindi, Hinglish, Punjabi, Pinglish & more",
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

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Daily Practice Goal",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(10, 15, 20, 30).forEach { mins ->
                    val isSelected = dailyGoal == mins
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) ParrotViolet else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.5.dp,
                            if (isSelected) ParrotViolet else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .testTag("goal_${mins}_button")
                            .clickable { onGoalSelect(mins) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${mins}m",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            ChunkyButton(
                text = if (isSaving) "Saving..." else "Continue",
                enabled = !isSaving,
                onClick = onContinue,
                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                modifier = Modifier.fillMaxWidth(),
                tag = "level_continue_button"
            )
            Spacer(Modifier.height(16.dp))
        }
    }
    if (showLanguageDialog) {
        LanguagePickerDialog(
            selected = selectedLanguage,
            onSelect = onLanguageSelect,
            onDismiss = { showLanguageDialog = false }
        )
    }
}

@Composable
private fun LevelOptionCard(
    level: EnglishLevel,
    icon: ImageVector,
    accentColor: Color,
    tintBg: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .testTag("level_card_${level.name.lowercase()}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = tintBg,
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.dp,
            color = if (selected) accentColor else accentColor.copy(alpha = 0.25f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = level.displayName,
                    tint = if (level == EnglishLevel.ADVANCED) ParrotGoldDark else accentColor,
                    modifier = Modifier.size(30.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = level.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = ParrotVioletDeep
                    )
                    Surface(shape = CircleShape, color = accentColor.copy(alpha = 0.16f)) {
                        Text(
                            text = level.cefr,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = level.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ParrotVioletDeep.copy(alpha = 0.78f)
                )
            }
            Icon(
                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (selected) "Selected" else "Not selected",
                tint = accentColor,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}
