package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.OfflineLessons
import com.example.data.model.CurriculumLesson
import com.example.data.model.EnglishLevel
import com.example.data.model.LearnerProfile
import com.example.data.model.LessonCategory
import com.example.data.model.LessonProgress
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.HeaderStatPill
import com.example.ui.theme.LiveAiIndigo
import com.example.ui.theme.LiveAiSoft
import com.example.ui.theme.OfflineTeal
import com.example.ui.theme.OfflineTealSoft
import com.example.ui.theme.ParrotEmerald
import com.example.ui.theme.ParrotEmeraldDark
import com.example.ui.theme.ParrotEmeraldSoft
import com.example.ui.theme.ParrotGold
import com.example.ui.theme.ParrotGoldDark
import com.example.ui.theme.ParrotTilePalettes
import com.example.ui.theme.ParrotViolet
import com.example.ui.theme.ParrotVioletDark
import com.example.ui.theme.ParrotVioletDeep
import com.example.ui.theme.ParrotVioletSoft
import com.example.ui.theme.SourceModeChip
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.TileBlueBottom
import com.example.ui.theme.TileCyanBottom
import com.example.ui.theme.TileGreenBottom
import com.example.ui.theme.TileOrangeBottom
import com.example.ui.theme.TilePinkBottom
import com.example.ui.theme.TilePurpleBottom
import com.example.viewmodel.LessonGenUiState

private val QUICK_AI_TOPICS = listOf(
    "Ordering food",
    "Cricket & sports",
    "Job interview",
    "Making friends",
    "Bank & ATM",
    "Travel airport",
    "College presentation",
    "Daily home talk"
)

private val AI_LESSON_CATEGORIES = listOf(
    LessonCategory.VOCABULARY,
    LessonCategory.GRAMMAR,
    LessonCategory.MISSION,
    LessonCategory.READING
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearningPathScreen(
    profile: LearnerProfile,
    lessonProgress: List<LessonProgress>,
    dynamicLessons: List<CurriculumLesson>,
    lessonGenState: LessonGenUiState,
    unlimitedMode: Boolean,
    isOnline: Boolean,
    initialCategory: LessonCategory?,
    contentPadding: PaddingValues,
    onToggleUnlimitedMode: () -> Unit,
    onStartOfflineMix: (EnglishLevel) -> Unit,
    onStartEndlessLesson: (EnglishLevel, LessonCategory?) -> Unit,
    onGenerateAiLesson: (topic: String, level: EnglishLevel, category: LessonCategory, onDone: () -> Unit) -> Unit,
    onClearGenError: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    var selectedLevel by rememberSaveable(profile.level) { mutableStateOf(profile.englishLevel.name) }
    var selectedCategoryName by rememberSaveable(initialCategory) { mutableStateOf(initialCategory?.name ?: "ALL") }
    var showJourneyMap by rememberSaveable { mutableStateOf(true) }
    var showAiGeneratorDialog by remember { mutableStateOf(false) }

    val progressMap = remember(lessonProgress) { lessonProgress.associateBy { it.lessonId } }
    val activeLevel = EnglishLevel.fromRaw(selectedLevel)
    val activeCategory = if (selectedCategoryName == "ALL") null else LessonCategory.fromRaw(selectedCategoryName)

    val filteredLessons = remember(activeLevel, activeCategory) {
        OfflineLessons.all.filter { lesson ->
            lesson.level == activeLevel && (activeCategory == null || lesson.category == activeCategory)
        }
    }
    val completedInLevel = remember(activeLevel, progressMap) {
        OfflineLessons.all.count { it.level == activeLevel && progressMap[it.id]?.completed == true }
    }
    val totalInLevel = remember(activeLevel) {
        OfflineLessons.all.count { it.level == activeLevel }
    }

    val filterCategories = listOf(
        LessonCategory.VOCABULARY,
        LessonCategory.GRAMMAR,
        LessonCategory.DETECTIVE,
        LessonCategory.LISTENING,
        LessonCategory.READING,
        LessonCategory.WRITING,
        LessonCategory.MISSION
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Vibrant Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(ParrotVioletDeep, ParrotViolet)))
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.Center)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Learning Journey",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "$completedInLevel/$totalInLevel ${activeLevel.displayName} • ${OfflineLessons.all.size} Curated + ∞ Endless",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeaderStatPill(Icons.Rounded.LocalFireDepartment, StreakFlame, "${profile.streakDays}")
                        HeaderStatPill(Icons.Rounded.Star, ParrotGold, "${profile.xp} XP")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EnglishLevel.entries.forEach { lvl ->
                        val active = lvl == activeLevel
                        Surface(
                            shape = CircleShape,
                            color = if (active) Color.White else Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(CircleShape)
                                .testTag("path_level_${lvl.name.lowercase()}")
                                .clickable { selectedLevel = lvl.name }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = lvl.displayName,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (active) ParrotVioletDeep else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category chips row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = activeCategory == null,
                onClick = { selectedCategoryName = "ALL" },
                label = { Text("All") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ParrotViolet,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("filter_cat_all")
            )
            filterCategories.forEach { cat ->
                FilterChip(
                    selected = activeCategory == cat,
                    onClick = { selectedCategoryName = cat.name },
                    label = { Text(cat.shortLabel) },
                    leadingIcon = {
                        Icon(
                            imageVector = categoryIcon(cat),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = categoryAccent(cat),
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_cat_${cat.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Vibrant Unlimited Studio Hero Card
            item(key = "unlimited_studio_card") {
                UnlimitedLearningStudioCard(
                    activeLevel = activeLevel,
                    activeCategory = activeCategory,
                    supportLanguageLabel = profile.supportLanguageEnum.nativeLabel,
                    unlimitedMode = unlimitedMode,
                    isOnline = isOnline,
                    onToggleUnlimitedMode = onToggleUnlimitedMode,
                    onStartEndless = { onStartEndlessLesson(activeLevel, activeCategory) },
                    onStartOfflineMix = { onStartOfflineMix(activeLevel) },
                    onOpenAiGenerator = {
                        onClearGenError()
                        showAiGeneratorDialog = true
                    }
                )
            }

            // Recent session-created Endless, AI & Offline Mix lessons
            if (dynamicLessons.isNotEmpty()) {
                item(key = "dynamic_lessons_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Your Fresh Sessions (${dynamicLessons.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SourceModeChip(isLiveAi = false, labelOverride = "∞ Generated")
                    }
                }
                itemsIndexed(dynamicLessons, key = { _, item -> "dyn_${item.id}" }) { index, lesson ->
                    val isAi = lesson.id.startsWith("ai_")
                    val isEndless = lesson.id.startsWith("endless_")
                    LessonPathCard(
                        stepNumber = index + 1,
                        lesson = lesson,
                        progress = progressMap[lesson.id],
                        sourceBadge = when {
                            isAi -> "Live AI"
                            isEndless -> "Endless ∞"
                            else -> "Speed Mix"
                        },
                        isLiveAiBadge = isAi,
                        onClick = { onOpenLesson(lesson.id) }
                    )
                }
            }

            // View Mode Toggle + Section Title
            item(key = "prepared_lessons_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = if (dynamicLessons.isNotEmpty()) 8.dp else 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${filteredLessons.size} Curated Lessons",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "All unlocked • Tap any step to play",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = ParrotVioletSoft,
                        border = BorderStroke(1.dp, ParrotViolet.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (showJourneyMap) ParrotViolet else Color.Transparent,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .testTag("view_mode_map")
                                    .clickable { showJourneyMap = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Route,
                                        contentDescription = "Journey map view",
                                        tint = if (showJourneyMap) Color.White else ParrotVioletDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        "Map",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (showJourneyMap) Color.White else ParrotVioletDeep
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (!showJourneyMap) ParrotViolet else Color.Transparent,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .testTag("view_mode_list")
                                    .clickable { showJourneyMap = false }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.FormatListBulleted,
                                        contentDescription = "List view",
                                        tint = if (!showJourneyMap) Color.White else ParrotVioletDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        "List",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (!showJourneyMap) Color.White else ParrotVioletDeep
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filteredLessons.isEmpty()) {
                item(key = "empty_filter_card") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("No prepared lessons in this filter", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Launch an instant Endless Lesson above or generate a custom AI lesson on any topic!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            ChunkyButton(
                                text = "Generate Endless ∞",
                                palette = ParrotTilePalettes.Emerald,
                                onClick = { onStartEndlessLesson(activeLevel, activeCategory) }
                            )
                        }
                    }
                }
            } else {
                val firstIncompleteIdx = filteredLessons.indexOfFirst { progressMap[it.id]?.completed != true }
                itemsIndexed(filteredLessons, key = { _, item -> item.id }) { index, lesson ->
                    val showUnitHeader = index == 0 || filteredLessons[index - 1].unitTitle != lesson.unitTitle
                    val progress = progressMap[lesson.id]
                    val isCurrent = index == firstIncompleteIdx
                    val hasNextInUnit = index < filteredLessons.lastIndex &&
                        filteredLessons[index + 1].unitTitle == lesson.unitTitle

                    Column {
                        if (showUnitHeader) {
                            UnitMilestoneBanner(
                                unitTitle = lesson.unitTitle,
                                accent = categoryAccent(lesson.category),
                                modifier = Modifier.padding(top = if (index == 0) 4.dp else 12.dp, bottom = 10.dp)
                            )
                        }

                        if (showJourneyMap) {
                            WindingJourneyNodeRow(
                                index = index,
                                lesson = lesson,
                                progress = progress,
                                isCurrent = isCurrent,
                                drawConnectorBelow = hasNextInUnit,
                                onClick = { onOpenLesson(lesson.id) }
                            )
                        } else {
                            LessonPathCard(
                                stepNumber = index + 1,
                                lesson = lesson,
                                progress = progress,
                                onClick = { onOpenLesson(lesson.id) }
                            )
                            if (hasNextInUnit) {
                                Box(
                                    modifier = Modifier
                                        .padding(start = 42.dp)
                                        .width(4.dp)
                                        .height(12.dp)
                                        .background(
                                            if (progress?.completed == true) ParrotEmerald else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                            CircleShape
                                        )
                                )
                            }
                        }
                    }
                }

                // Infinite Endless Footer Milestone at the bottom of the path!
                item(key = "endless_footer_milestone") {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp)
                            .shadow(6.dp, RoundedCornerShape(26.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(ParrotEmeraldDark, ParrotEmerald)
                                    )
                                )
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AllInclusive,
                                contentDescription = null,
                                tint = ParrotGold,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = "The Journey Never Ends!",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Keep generating brand-new ${activeLevel.displayName} lessons offline forever — or create custom AI topic lessons.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(2.dp))
                            ChunkyButton(
                                text = "Next Endless Lesson ∞",
                                palette = ParrotTilePalettes.Gold,
                                onClick = { onStartEndlessLesson(activeLevel, activeCategory) },
                                tag = "path_footer_endless_button"
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAiGeneratorDialog) {
        AiLessonGeneratorDialog(
            initialLevel = activeLevel,
            supportLanguageLabel = profile.supportLanguageEnum.nativeLabel,
            isOnline = isOnline,
            genState = lessonGenState,
            onDismiss = {
                if (!lessonGenState.loading) {
                    onClearGenError()
                    showAiGeneratorDialog = false
                }
            },
            onGenerate = { topic, level, category ->
                onGenerateAiLesson(topic, level, category) {
                    showAiGeneratorDialog = false
                }
            }
        )
    }
}

@Composable
private fun UnitMilestoneBanner(
    unitTitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(accent, accent.copy(alpha = 0.78f))
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = ParrotGold,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = unitTitle,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                ),
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.2f)
            ) {
                Text(
                    text = "OPEN",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun WindingJourneyNodeRow(
    index: Int,
    lesson: CurriculumLesson,
    progress: LessonProgress?,
    isCurrent: Boolean,
    drawConnectorBelow: Boolean,
    onClick: () -> Unit
) {
    // Smooth winding offset pattern: left -> center -> right -> center
    val pattern = listOf(0.20f, 0.50f, 0.80f, 0.50f)
    val xFraction = pattern[index % pattern.size]
    val nextXFraction = pattern[(index + 1) % pattern.size]
    val accent = categoryAccent(lesson.category)
    val completed = progress?.completed == true
    val placeLabelOnRight = xFraction <= 0.5f

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (xFraction >= 0.7f) {
                Spacer(Modifier.weight(0.55f))
                JourneyLabelCard(
                    lesson = lesson,
                    progress = progress,
                    accent = accent,
                    completed = completed,
                    isCurrent = isCurrent,
                    alignEnd = true,
                    onClick = onClick,
                    modifier = Modifier.weight(1.7f)
                )
                Spacer(Modifier.width(12.dp))
                JourneyNodeBubble(
                    lesson = lesson,
                    accent = accent,
                    completed = completed,
                    isCurrent = isCurrent,
                    onClick = onClick
                )
                Spacer(Modifier.width(16.dp))
            } else if (xFraction <= 0.3f) {
                Spacer(Modifier.width(16.dp))
                JourneyNodeBubble(
                    lesson = lesson,
                    accent = accent,
                    completed = completed,
                    isCurrent = isCurrent,
                    onClick = onClick
                )
                Spacer(Modifier.width(12.dp))
                JourneyLabelCard(
                    lesson = lesson,
                    progress = progress,
                    accent = accent,
                    completed = completed,
                    isCurrent = isCurrent,
                    alignEnd = false,
                    onClick = onClick,
                    modifier = Modifier.weight(1.7f)
                )
                Spacer(Modifier.weight(0.55f))
            } else {
                Spacer(Modifier.weight(if (placeLabelOnRight) 0.25f else 0.1f))
                JourneyNodeBubble(
                    lesson = lesson,
                    accent = accent,
                    completed = completed,
                    isCurrent = isCurrent,
                    onClick = onClick
                )
                Spacer(Modifier.width(12.dp))
                JourneyLabelCard(
                    lesson = lesson,
                    progress = progress,
                    accent = accent,
                    completed = completed,
                    isCurrent = isCurrent,
                    alignEnd = false,
                    onClick = onClick,
                    modifier = Modifier.weight(1.8f)
                )
            }
        }

        if (drawConnectorBelow) {
            val lineColor = if (completed) ParrotEmerald else accent.copy(alpha = 0.42f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
            ) {
                val startX = when {
                    xFraction <= 0.3f -> 56.dp.toPx()
                    xFraction >= 0.7f -> size.width - 56.dp.toPx()
                    else -> size.width * 0.22f
                }
                val endX = when {
                    nextXFraction <= 0.3f -> 56.dp.toPx()
                    nextXFraction >= 0.7f -> size.width - 56.dp.toPx()
                    else -> size.width * 0.22f
                }
                val path = Path().apply {
                    moveTo(startX, 0f)
                    cubicTo(
                        startX, size.height * 0.55f,
                        endX, size.height * 0.45f,
                        endX, size.height
                    )
                }
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(
                        width = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                    )
                )
                drawCircle(
                    color = lineColor,
                    radius = 3.dp.toPx(),
                    center = Offset((startX + endX) / 2f, size.height / 2f)
                )
            }
        }
    }
}

@Composable
private fun JourneyNodeBubble(
    lesson: CurriculumLesson,
    accent: Color,
    completed: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val nodeColor = if (completed) ParrotEmerald else accent
    val rimColor = if (completed) ParrotEmeraldDark else nodeColor.copy(alpha = 0.72f)
    Box(contentAlignment = Alignment.Center) {
        if (isCurrent) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(nodeColor.copy(alpha = 0.18f))
                    .border(2.dp, nodeColor.copy(alpha = 0.55f), CircleShape)
            )
        }
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(rimColor)
                .padding(bottom = 6.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(listOf(nodeColor.copy(alpha = 0.9f), nodeColor))
                )
                .border(3.dp, Color.White, CircleShape)
                .testTag("lesson_card_${lesson.id}")
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (completed) Icons.Rounded.Star else categoryIcon(lesson.category),
                contentDescription = lesson.title,
                tint = if (completed) ParrotGold else Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
        if (completed) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Completed",
                tint = ParrotEmerald,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
                    .background(Color.White, CircleShape)
            )
        }
    }
}

@Composable
private fun JourneyLabelCard(
    lesson: CurriculumLesson,
    progress: LessonProgress?,
    accent: Color,
    completed: Boolean,
    isCurrent: Boolean,
    alignEnd: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(if (isCurrent) 6.dp else 3.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isCurrent || completed) 1.8.dp else 1.dp,
            color = when {
                completed -> ParrotEmerald
                isCurrent -> accent
                else -> accent.copy(alpha = 0.25f)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = lesson.category.shortLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                ),
                color = if (completed) ParrotEmeraldDark else accent
            )
            Text(
                text = lesson.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (alignEnd) TextAlign.End else TextAlign.Start
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "+${lesson.xpReward} XP",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ParrotGoldDark
                )
                Text(
                    text = "${lesson.steps.size} steps",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (progress != null && progress.bestAccuracy > 0) {
                    Text(
                        text = "${progress.bestAccuracy}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ParrotEmerald
                    )
                }
            }
        }
    }
}

@Composable
private fun UnlimitedLearningStudioCard(
    activeLevel: EnglishLevel,
    activeCategory: LessonCategory?,
    supportLanguageLabel: String,
    unlimitedMode: Boolean,
    isOnline: Boolean,
    onToggleUnlimitedMode: () -> Unit,
    onStartEndless: () -> Unit,
    onStartOfflineMix: () -> Unit,
    onOpenAiGenerator: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(26.dp))
            .testTag("unlimited_learning_studio_card")
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(ParrotVioletDeep, ParrotViolet, ParrotVioletDark)
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(26.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Unlimited Studio ∞",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "Endless offline drills + AI lessons in $supportLanguageLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
                Spacer(Modifier.width(8.dp))
                FilterChip(
                    selected = unlimitedMode,
                    onClick = onToggleUnlimitedMode,
                    label = {
                        Text(
                            text = if (unlimitedMode) "∞ Hearts" else "No Hearts",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.AllInclusive,
                            contentDescription = "Toggle unlimited hearts mode",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ParrotEmerald,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                        containerColor = Color.White.copy(alpha = 0.16f),
                        labelColor = Color.White,
                        iconColor = ParrotGold
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = unlimitedMode,
                        borderColor = Color.White.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.testTag("toggle_unlimited_hearts_chip")
                )
            }

            ChunkyButton(
                text = "Generate Endless ${activeCategory?.shortLabel ?: activeLevel.displayName} Lesson ∞",
                palette = ParrotTilePalettes.Emerald,
                leadingIcon = Icons.Rounded.AllInclusive,
                onClick = onStartEndless,
                modifier = Modifier.fillMaxWidth(),
                tag = "start_endless_offline_button"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onStartOfflineMix,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White.copy(alpha = 0.14f),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("start_offline_mix_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = null,
                        tint = ParrotGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Speed Mix",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onOpenAiGenerator,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOnline) ParrotGold else Color.White.copy(alpha = 0.25f),
                        contentColor = if (isOnline) ParrotVioletDeep else Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_ai_lesson_generator_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Create AI Lesson",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiLessonGeneratorDialog(
    initialLevel: EnglishLevel,
    supportLanguageLabel: String,
    isOnline: Boolean,
    genState: LessonGenUiState,
    onDismiss: () -> Unit,
    onGenerate: (topic: String, level: EnglishLevel, category: LessonCategory) -> Unit
) {
    var topic by remember { mutableStateOf("") }
    var level by remember { mutableStateOf(initialLevel) }
    var category by remember { mutableStateOf(LessonCategory.VOCABULARY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = CircleShape, color = LiveAiSoft, modifier = Modifier.size(36.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = LiveAiIndigo, modifier = Modifier.size(20.dp))
                    }
                }
                Column {
                    Text("Create Custom Lesson", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Live AI • Tips in $supportLanguageLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = LiveAiIndigo
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = topic,
                    onValueChange = { if (it.length <= 80) topic = it },
                    label = { Text("Any topic you want to learn") },
                    placeholder = { Text("e.g., Doctor visit, IPL cricket, Hotel check-in") },
                    singleLine = true,
                    enabled = !genState.loading,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_lesson_topic_input")
                )

                Text(
                    text = "Quick ideas",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QUICK_AI_TOPICS.forEach { idea ->
                        FilterChip(
                            selected = topic.equals(idea, ignoreCase = true),
                            onClick = { if (!genState.loading) topic = idea },
                            label = { Text(idea, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text(
                    text = "Level",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EnglishLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = level == lvl,
                            onClick = { if (!genState.loading) level = lvl },
                            label = { Text(lvl.displayName, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text(
                    text = "Focus skill",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AI_LESSON_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { if (!genState.loading) category = cat },
                            label = { Text(cat.shortLabel, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                if (!isOnline && genState.errorMessage == null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ErrorRedSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "You appear offline. Connect to the internet for Live AI lessons, or close this dialog and tap Endless Lesson for instant unlimited offline practice.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (genState.loading) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LiveAiSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = LiveAiIndigo,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Parroty AI is crafting your 5-step lesson...",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = LiveAiIndigo
                            )
                        }
                    }
                }

                if (!genState.errorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ErrorRedSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = genState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onGenerate(topic, level, category) },
                enabled = !genState.loading && topic.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = LiveAiIndigo),
                modifier = Modifier.testTag("confirm_generate_ai_lesson_button")
            ) {
                Text(if (genState.loading) "Creating..." else "Generate & Start")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !genState.loading) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun LessonPathCard(
    stepNumber: Int,
    lesson: CurriculumLesson,
    progress: LessonProgress?,
    sourceBadge: String? = null,
    isLiveAiBadge: Boolean = false,
    onClick: () -> Unit
) {
    val accent = categoryAccent(lesson.category)
    val completed = progress?.completed == true

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .testTag("lesson_card_${lesson.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (completed) 2.dp else 1.dp,
            color = if (completed) ParrotEmerald else accent.copy(alpha = 0.28f)
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(listOf(accent.copy(alpha = 0.85f), accent))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(lesson.category),
                        contentDescription = lesson.category.displayName,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                if (completed) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Completed",
                        tint = ParrotEmerald,
                        modifier = Modifier
                            .size(22.dp)
                            .background(Color.White, CircleShape)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$stepNumber. ${lesson.category.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    if (!sourceBadge.isNullOrBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = if (isLiveAiBadge) LiveAiSoft else OfflineTealSoft
                        ) {
                            Text(
                                text = sourceBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isLiveAiBadge) LiveAiIndigo else OfflineTeal,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                    if (progress != null && progress.attempts > 0) {
                        Surface(shape = CircleShape, color = ParrotEmeraldSoft) {
                            Text(
                                text = "Best ${progress.bestAccuracy}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = ParrotEmerald,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = lesson.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                        Text("${lesson.estimatedMinutes} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = ParrotGold, modifier = Modifier.size(14.dp))
                        Text("+${lesson.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${lesson.steps.size} steps", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Surface(
                shape = CircleShape,
                color = if (completed) ParrotEmeraldSoft else accent.copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = if (completed) "Replay lesson" else "Start lesson",
                        tint = if (completed) ParrotEmerald else accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

fun categoryAccent(category: LessonCategory): Color = when (category) {
    LessonCategory.VOCABULARY -> TileBlueBottom
    LessonCategory.GRAMMAR -> TilePurpleBottom
    LessonCategory.LISTENING -> TileOrangeBottom
    LessonCategory.SPEAKING -> TilePinkBottom
    LessonCategory.READING -> TileGreenBottom
    LessonCategory.WRITING -> Color(0xFFC02677)
    LessonCategory.DETECTIVE -> Color(0xFFE25D16)
    LessonCategory.MISSION -> TileCyanBottom
}
