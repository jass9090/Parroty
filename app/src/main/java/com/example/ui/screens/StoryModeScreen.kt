package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.VoiceUiState
import com.example.data.curriculum.LanguageSupport
import com.example.data.curriculum.OfflineExtras
import com.example.data.model.EnglishLevel
import com.example.data.model.LearnerProfile
import com.example.data.model.RewardEvent
import com.example.data.model.StoryAdventure
import com.example.data.model.SupportLanguage
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GemCyan
import com.example.ui.theme.HeaderStatPill
import com.example.ui.theme.ParrotEmerald
import com.example.ui.theme.ParrotEmeraldDark
import com.example.ui.theme.ParrotEmeraldSoft
import com.example.ui.theme.ParrotGold
import com.example.ui.theme.ParrotGoldDark
import com.example.ui.theme.ParrotTilePalettes
import com.example.ui.theme.ParrotViolet
import com.example.ui.theme.ParrotVioletDark
import com.example.ui.theme.ParrotVioletSoft
import com.example.ui.theme.SourceModeChip
import com.example.ui.theme.TileBlueBottom
import com.example.ui.theme.TileGreenBottom
import com.example.ui.theme.TileOrangeBottom
import com.example.ui.theme.TilePurpleBottom

@Composable
fun StoryModeScreen(
    profile: LearnerProfile,
    voiceState: VoiceUiState,
    onSpeak: (String, Float) -> Unit,
    onStopSpeaking: () -> Unit,
    onPlantWord: (word: String, phonetic: String, meaning: String, example: String, category: String) -> Unit,
    onCompleteStory: (storyId: String, xpReward: Int, onReward: (RewardEvent) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    var activeStoryId by rememberSaveable { mutableStateOf<String?>(null) }
    val activeStory = remember(activeStoryId) {
        OfflineExtras.stories.firstOrNull { it.id == activeStoryId }
    }

    DisposableEffect(Unit) {
        onDispose { onStopSpeaking() }
    }

    if (activeStory != null) {
        StoryReaderView(
            story = activeStory,
            supportLanguage = profile.supportLanguageEnum,
            speechRate = profile.speechRate.toFloat(),
            ttsReady = voiceState.ttsReady,
            onSpeak = onSpeak,
            onStopSpeaking = onStopSpeaking,
            onPlantWord = onPlantWord,
            onCompleteStory = onCompleteStory,
            onExitStory = {
                onStopSpeaking()
                activeStoryId = null
            }
        )
    } else {
        StoryCatalogView(
            profile = profile,
            onSelectStory = { story -> activeStoryId = story.id },
            onBack = onBack
        )
    }
}

@Composable
private fun StoryCatalogView(
    profile: LearnerProfile,
    onSelectStory: (StoryAdventure) -> Unit,
    onBack: () -> Unit
) {
    var selectedLevelFilter by rememberSaveable { mutableStateOf("ALL") }
    val filteredStories = remember(selectedLevelFilter) {
        if (selectedLevelFilter == "ALL") OfflineExtras.stories
        else OfflineExtras.stories.filter { it.level.name == selectedLevelFilter }
    }
    val completedCount = remember(profile.completedStoryIds) {
        OfflineExtras.stories.count { it.id in profile.completedStoryIds }
    }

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
                .background(
                    Brush.verticalGradient(listOf(TileGreenBottom, Color(0xFF0E7C3A)))
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                .testTag("stories_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text(
                                text = "Story Adventures",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Branching tales with audio & choices",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                    HeaderStatPill(
                        icon = Icons.Rounded.AutoStories,
                        iconTint = ParrotGold,
                        value = "$completedCount/${OfflineExtras.stories.size}",
                        contentDescription = "$completedCount of ${OfflineExtras.stories.size} stories completed"
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 12.dp)
                ) {
                    SourceModeChip(isLiveAi = false, labelOverride = "Offline Stories")
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "Tap any key word to plant in your Garden",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Level filter row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val options = listOf("ALL" to "All Levels") + EnglishLevel.entries.map { it.name to it.displayName }
            options.forEach { (key, label) ->
                val selected = selectedLevelFilter == key
                FilterChip(
                    selected = selected,
                    onClick = { selectedLevelFilter = key },
                    label = { Text(label, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("story_filter_${key.lowercase()}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TileGreenBottom,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredStories, key = { it.id }) { story ->
                    val completed = story.id in profile.completedStoryIds
                    val accent = when (story.level) {
                        EnglishLevel.BEGINNER -> TileGreenBottom
                        EnglishLevel.INTERMEDIATE -> TileOrangeBottom
                        EnglishLevel.ADVANCED -> TilePurpleBottom
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_card_${story.id}"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        border = BorderStroke(
                            width = if (completed) 2.dp else 1.dp,
                            color = if (completed) ParrotEmerald else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = accent.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "${story.level.displayName} • ${story.level.cefr}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = story.themeTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (completed) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Completed",
                                            tint = ParrotEmerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Done",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ParrotEmeraldDark
                                        )
                                    }
                                }
                            }

                            Text(
                                text = story.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = story.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = TileBlueBottom,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${story.estimatedMinutes} min",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = ParrotGoldDark,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "+${story.xpReward} XP",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ParrotGoldDark
                                    )
                                }
                                Text(
                                    text = "${story.chapters.size} scenes",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            ChunkyButton(
                                text = if (completed) "Replay Adventure" else "Start Adventure",
                                onClick = { onSelectStory(story) },
                                palette = if (completed) ParrotTilePalettes.Vocabulary else ParrotTilePalettes.Stories,
                                leadingIcon = if (completed) Icons.Rounded.Replay else Icons.Rounded.AutoStories,
                                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                                modifier = Modifier.fillMaxWidth(),
                                tag = "start_story_${story.id}"
                            )
                        }
                    }
                }
                item {
                    Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
                }
            }
        }
    }
}

@Composable
private fun StoryReaderView(
    story: StoryAdventure,
    supportLanguage: SupportLanguage,
    speechRate: Float,
    ttsReady: Boolean,
    onSpeak: (String, Float) -> Unit,
    onStopSpeaking: () -> Unit,
    onPlantWord: (word: String, phonetic: String, meaning: String, example: String, category: String) -> Unit,
    onCompleteStory: (storyId: String, xpReward: Int, onReward: (RewardEvent) -> Unit) -> Unit,
    onExitStory: () -> Unit
) {
    var currentChapterId by rememberSaveable(story.id) { mutableStateOf(story.chapters.first().id) }
    var visitedCount by rememberSaveable(story.id) { mutableIntStateOf(1) }
    var selectedChoiceIndex by rememberSaveable(story.id, currentChapterId) { mutableIntStateOf(-1) }
    var bonusXpEarned by rememberSaveable(story.id) { mutableIntStateOf(0) }
    var rewardEvent by remember(story.id) { mutableStateOf<RewardEvent?>(null) }
    var plantedCurrentWord by rememberSaveable(story.id, currentChapterId) { mutableStateOf(false) }

    BackHandler(onBack = onExitStory)

    val chapter = remember(story, currentChapterId) {
        story.chapters.firstOrNull { it.id == currentChapterId } ?: story.chapters.first()
    }
    val chosen = chapter.choices.getOrNull(selectedChoiceIndex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top reading bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(ParrotVioletDark, ParrotViolet)))
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onExitStory,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("story_reader_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Exit story",
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = story.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "Scene $visitedCount • ${story.level.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
                HeaderStatPill(
                    icon = Icons.Rounded.Star,
                    iconTint = ParrotGold,
                    value = "+${story.xpReward + bonusXpEarned}",
                    contentDescription = "Story reward XP"
                )
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (rewardEvent != null) {
                val reward = rewardEvent!!
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(ParrotGold, ParrotGoldDark))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Story complete",
                            tint = Color.White,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                    Text(
                        text = reward.title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "You completed \"${story.title}\" and practiced real-world reading decisions.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ParrotGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, ParrotGoldDark.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = ParrotGoldDark)
                                Text(
                                    text = "+${reward.xpEarned} XP",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ParrotGoldDark
                                )
                            }
                        }
                        if (reward.gemsEarned > 0) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = GemCyan.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, GemCyan.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Diamond, contentDescription = null, tint = GemCyan)
                                    Text(
                                        text = "+${reward.gemsEarned} Gems",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = GemCyan
                                    )
                                }
                            }
                        }
                    }
                    if (reward.newBadges.isNotEmpty()) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = ParrotEmeraldSoft),
                            border = BorderStroke(1.dp, ParrotEmerald.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "New badge unlocked: ${reward.newBadges.joinToString(", ")}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ParrotEmeraldDark,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    ChunkyButton(
                        text = "Back to Stories",
                        onClick = onExitStory,
                        palette = ParrotTilePalettes.Stories,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "story_finish_done"
                    )
                    OutlinedButton(
                        onClick = {
                            currentChapterId = story.chapters.first().id
                            visitedCount = 1
                            selectedChoiceIndex = -1
                            bonusXpEarned = 0
                            plantedCurrentWord = false
                            rewardEvent = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("story_replay_button")
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Read Again & Try Other Choices")
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 660.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Narrative card
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = ParrotVioletSoft,
                                    modifier = Modifier
                                        .testTag("story_listen_button")
                                        .clip(CircleShape)
                                        .clickable(enabled = ttsReady) {
                                            onSpeak(chapter.narrative, speechRate)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Listen to scene",
                                            tint = if (ttsReady) ParrotViolet else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (ttsReady) "Listen" else "No TTS",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (ttsReady) ParrotViolet else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Text(
                                text = chapter.narrative,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 17.sp,
                                    lineHeight = 26.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Key Word Spotlight card
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = ParrotEmeraldSoft),
                        border = BorderStroke(1.dp, ParrotEmerald.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(
                                onClick = { onSpeak(chapter.keyWord, speechRate) },
                                enabled = ttsReady,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .testTag("story_keyword_speak")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Pronounce ${chapter.keyWord}",
                                    tint = ParrotEmeraldDark
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "KEY WORD: ${chapter.keyWord}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ParrotEmeraldDark
                                )
                                Text(
                                    text = chapter.keyWordMeaning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF174D24)
                                )
                                val localHint = remember(chapter.keyWord, supportLanguage) {
                                    LanguageSupport.offlineHintForKey(chapter.keyWord, supportLanguage)
                                }
                                if (!localHint.isNullOrBlank()) {
                                    Text(
                                        text = "${supportLanguage.nativeLabel}: $localHint",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ParrotEmeraldDark
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (plantedCurrentWord) Color.White else ParrotEmerald,
                                modifier = Modifier
                                    .testTag("story_plant_keyword")
                                    .clip(CircleShape)
                                    .clickable(enabled = !plantedCurrentWord) {
                                        plantedCurrentWord = true
                                        onPlantWord(
                                            chapter.keyWord,
                                            "",
                                            chapter.keyWordMeaning,
                                            chapter.narrative.take(180),
                                            story.themeTag
                                        )
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (plantedCurrentWord) Icons.Rounded.CheckCircle else Icons.Rounded.LocalFlorist,
                                        contentDescription = "Save word to garden",
                                        tint = if (plantedCurrentWord) ParrotEmeraldDark else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (plantedCurrentWord) "Saved" else "Plant",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (plantedCurrentWord) ParrotEmeraldDark else Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Decision question
                    Text(
                        text = chapter.question,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    chapter.choices.forEachIndexed { idx, choice ->
                        val isSelected = selectedChoiceIndex == idx
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("story_choice_$idx")
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = selectedChoiceIndex == -1) {
                                    selectedChoiceIndex = idx
                                    bonusXpEarned += choice.bonusXp
                                },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    isSelected -> ParrotVioletSoft
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) ParrotViolet else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) ParrotViolet else MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ('A' + idx).toString(),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = choice.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = chosen != null,
                        enter = fadeIn() + slideInVertically { it / 3 }
                    ) {
                        chosen?.let { selected ->
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = ParrotGold.copy(alpha = 0.16f)),
                                    border = BorderStroke(1.dp, ParrotGoldDark.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = null,
                                            tint = ParrotGoldDark,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = selected.feedback,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                val nextId = selected.nextChapterId
                                ChunkyButton(
                                    text = if (nextId != null) "Next Scene" else "Complete Adventure",
                                    onClick = {
                                        onStopSpeaking()
                                        if (nextId != null) {
                                            currentChapterId = nextId
                                            visitedCount += 1
                                            selectedChoiceIndex = -1
                                            plantedCurrentWord = false
                                        } else {
                                            onCompleteStory(story.id, story.xpReward + bonusXpEarned) { event ->
                                                rewardEvent = event
                                            }
                                        }
                                    },
                                    palette = if (nextId != null) ParrotTilePalettes.Grammar else ParrotTilePalettes.Emerald,
                                    trailingIcon = if (nextId != null) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.CheckCircle,
                                    modifier = Modifier.fillMaxWidth(),
                                    tag = "story_continue_button"
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
