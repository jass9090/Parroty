package com.example.ui.screens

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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.OfflineExtras
import com.example.data.curriculum.OfflineLessons
import com.example.data.model.DateUtils
import com.example.data.model.GardenWord
import com.example.data.model.LearnerProfile
import com.example.data.model.LessonCategory
import com.example.data.model.LessonProgress
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.CircularProgressRing
import com.example.ui.theme.CloudSyncBadge
import com.example.ui.theme.GemCyan
import com.example.ui.theme.GlossyActionTile
import com.example.ui.theme.HeartRed
import com.example.ui.theme.ParrotEmerald
import com.example.ui.theme.ParrotGold
import com.example.ui.theme.ParrotGoldDark
import com.example.ui.theme.ParrotLogoWordmark
import com.example.ui.theme.ParrotTilePalettes
import com.example.ui.theme.ParrotViolet
import com.example.ui.theme.ParrotVioletDeep
import com.example.ui.theme.ParrotVioletSoft
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.StreakFlame
import com.example.data.curriculum.LanguageSupport
import com.example.data.model.SupportLanguage
import com.example.ui.theme.LanguagePickerDialog
import com.example.ui.theme.LanguageQuickPill
import com.example.ui.theme.WarningAmberSoft

@Composable
fun HomeScreen(
    profile: LearnerProfile,
    lessonProgress: List<LessonProgress>,
    gardenWords: List<GardenWord>,
    isOnline: Boolean,
    contentPadding: PaddingValues,
    onOpenLearningPath: (LessonCategory?) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenSpeaking: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenGarden: () -> Unit,
    onOpenStories: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenProfile: () -> Unit,
    onSelectLanguage: (SupportLanguage) -> Unit,
    onRefillHearts: (spendGems: Boolean) -> Unit,
    onStartEndlessLesson: () -> Unit = {}
) {
    var showHeartsDialog by remember { mutableStateOf(false) }
    var showMissionsDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    val supportLang = profile.supportLanguageEnum

    val progressMap = remember(lessonProgress) { lessonProgress.associateBy { it.lessonId } }
    val levelLessons = remember(profile.level) {
        OfflineLessons.all.filter { it.level == profile.englishLevel }
    }
    val previewLessons = remember(levelLessons) { levelLessons.take(4) }
    val dueGardenCount = remember(gardenWords) {
        val today = DateUtils.todayIso()
        gardenWords.count { it.isDueOn(today) }
    }
    val dailyMissions = remember(profile) { OfflineExtras.dailyMissionsFor(profile) }
    val missionsDoneCount = dailyMissions.count { it.completed }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = contentPadding.calculateBottomPadding() + 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Full-bleed Parrot hero banner matching the vibrant storybook top section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(278.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_parrot_hero_1796963685678),
                contentDescription = "Parroty mascot greeting banner",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1F4FA8).copy(alpha = 0.55f), Color.Transparent)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                ParrotLogoWordmark()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CloudSyncBadge(isOnline = isOnline)
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(2.5.dp, ParrotGold),
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .testTag("home_profile_button")
                            .clickable(onClick = onOpenProfile)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Profile and settings",
                                tint = ParrotViolet,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            // Floating speech bubble on the right open sky zone
            Surface(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp, top = 46.dp)
                    .widthIn(max = 186.dp)
                    .shadow(8.dp, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                color = Color.White.copy(alpha = 0.96f),
                border = BorderStroke(1.5.dp, Color.White)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = LanguageSupport.homeGreeting(
                            supportLang,
                            profile.displayName.substringBefore(" ")
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ParrotVioletDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = LanguageSupport.homeSubtitle(
                            supportLang,
                            profile.lessonsCompletedCount == 0
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                        color = ParrotVioletDeep.copy(alpha = 0.84f)
                    )
                    Spacer(Modifier.height(6.dp))
                    LanguageQuickPill(
                        language = supportLang,
                        onClick = { showLanguageDialog = true },
                        darkSurface = false,
                        tag = "home_language_pill"
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .offset(y = (-24).dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Overlapping white stats strip (100% live Firestore counts)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(24.dp))
                    .testTag("home_stats_card"),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Streak
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Daily streak",
                            tint = if (profile.streakDays > 0) StreakFlame else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(30.dp)
                        )
                        Column {
                            Text(
                                text = "${profile.streakDays} ${if (profile.streakDays == 1) "Day" else "Days"}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "Streak",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    )

                    // XP + Level progress bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .weight(1.28f)
                            .padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Experience points",
                            tint = ParrotGold,
                            modifier = Modifier.size(29.dp)
                        )
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "${profile.xp} XP",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "Level ${profile.numericLevel}",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(3.dp))
                            LinearProgressIndicator(
                                progress = { profile.levelProgressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = ParrotEmerald,
                                trackColor = ParrotVioletSoft,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    )

                    // Hearts + refill trigger
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .weight(0.95f)
                            .padding(start = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .testTag("home_hearts_button")
                            .clickable { showHeartsDialog = true }
                            .padding(vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Hearts remaining",
                            tint = HeartRed,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${profile.hearts}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Hearts",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(ParrotViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Restore hearts",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Vibrant Endless Learning Spotlight Hero Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(26.dp))
                    .clip(RoundedCornerShape(26.dp))
                    .testTag("home_endless_spotlight_card"),
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(ParrotVioletDeep, ParrotViolet, Color(0xFF8C3EFF))
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(26.dp))
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ParrotGold.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, ParrotGold.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "42 CURATED  •  ∞ ENDLESS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = ParrotGold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "Unlimited Practice",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Fresh ${profile.englishLevel.displayName} lessons anytime — even offline!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        ChunkyButton(
                            text = "Start ∞",
                            palette = ParrotTilePalettes.Emerald,
                            onClick = onStartEndlessLesson,
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                            tag = "home_start_endless_button"
                        )
                    }
                }
            }

            // Your Learning Path horizontal preview
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "Your Learning Path",
                        icon = Icons.Rounded.LocationOn,
                        iconTint = HeartRed,
                        actionLabel = "View Path",
                        onActionClick = { onOpenLearningPath(null) },
                        actionTag = "home_view_path_button"
                    )
                    Text(
                        text = "${profile.englishLevel.displayName} (${profile.englishLevel.cefr}) • Offline Ready",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 30.dp, top = 2.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Subtle glowing track line behind preview nodes
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 36.dp, vertical = 27.dp)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ParrotEmerald.copy(alpha = 0.45f), ParrotVioletSoft)
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            val firstIncompleteIndex = previewLessons.indexOfFirst {
                                progressMap[it.id]?.completed != true
                            }.let { if (it == -1) previewLessons.lastIndex else it }

                        previewLessons.forEachIndexed { index, lesson ->
                            val isCompleted = progressMap[lesson.id]?.completed == true
                            val isCurrent = index == firstIncompleteIndex && !isCompleted
                            val isLocked = index > firstIncompleteIndex && !isCompleted

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .testTag("path_preview_${lesson.id}")
                                    .clickable { onOpenLesson(lesson.id) }
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    Surface(
                                        modifier = Modifier.size(58.dp),
                                        shape = if (isCompleted || isCurrent) RoundedCornerShape(18.dp) else CircleShape,
                                        color = when {
                                            isCompleted -> MaterialTheme.colorScheme.surface
                                            isCurrent -> ParrotVioletSoft
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        border = BorderStroke(
                                            width = if (isCompleted || isCurrent) 2.5.dp else 1.dp,
                                            color = when {
                                                isCompleted -> ParrotEmerald
                                                isCurrent -> ParrotViolet
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                            }
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isLocked) Icons.Rounded.Lock else categoryIcon(lesson.category),
                                                contentDescription = lesson.title,
                                                tint = when {
                                                    isCompleted -> ParrotEmerald
                                                    isCurrent -> ParrotViolet
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    if (isCompleted) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Completed",
                                            tint = ParrotEmerald,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .background(Color.White, CircleShape)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${index + 1}. ${lesson.category.shortLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                            }
                        }
                    }
                }
            }

            // 3x2 Glossy Module Grid matching Screenshot #1
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlossyActionTile(
                        title = "Vocabulary",
                        subtitle = "Build new words",
                        icon = Icons.Rounded.Abc,
                        palette = ParrotTilePalettes.Vocabulary,
                        onClick = { onOpenLearningPath(LessonCategory.VOCABULARY) },
                        modifier = Modifier.weight(1f),
                        tag = "tile_vocabulary"
                    )
                    GlossyActionTile(
                        title = "Grammar",
                        subtitle = "Learn the rules",
                        icon = Icons.Rounded.Checklist,
                        palette = ParrotTilePalettes.Grammar,
                        onClick = { onOpenLearningPath(LessonCategory.GRAMMAR) },
                        modifier = Modifier.weight(1f),
                        tag = "tile_grammar"
                    )
                    GlossyActionTile(
                        title = "Listening",
                        subtitle = "Train your ears",
                        icon = Icons.Rounded.Headphones,
                        palette = ParrotTilePalettes.Listening,
                        onClick = { onOpenLearningPath(LessonCategory.LISTENING) },
                        modifier = Modifier.weight(1f),
                        tag = "tile_listening"
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlossyActionTile(
                        title = "Speaking",
                        subtitle = "Practice & improve",
                        icon = Icons.Rounded.Mic,
                        palette = ParrotTilePalettes.Speaking,
                        onClick = onOpenSpeaking,
                        modifier = Modifier.weight(1f),
                        tag = "tile_speaking"
                    )
                    GlossyActionTile(
                        title = "Stories",
                        subtitle = "Read & learn",
                        icon = Icons.Rounded.AutoStories,
                        palette = ParrotTilePalettes.Stories,
                        onClick = onOpenStories,
                        modifier = Modifier.weight(1f),
                        tag = "tile_stories"
                    )
                    GlossyActionTile(
                        title = "Daily Mission",
                        subtitle = "$missionsDoneCount/${dailyMissions.size} done today",
                        icon = Icons.Rounded.TrackChanges,
                        palette = ParrotTilePalettes.Mission,
                        onClick = { showMissionsDialog = true },
                        modifier = Modifier.weight(1f),
                        tag = "tile_daily_mission"
                    )
                }
            }

            // Quick shortcuts for signature Parrot features (clearly tagged Offline vs Live AI)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShortcutFeaturePill(
                    title = "Parroty AI Tutor",
                    tagLabel = "Live AI",
                    icon = Icons.Rounded.AutoAwesome,
                    tint = ParrotViolet,
                    onClick = onOpenAiTutor,
                    testTag = "shortcut_ai_tutor"
                )
                ShortcutFeaturePill(
                    title = "Word Garden",
                    tagLabel = if (dueGardenCount > 0) "$dueGardenCount due" else "${gardenWords.size} words",
                    icon = Icons.Rounded.Eco,
                    tint = ParrotEmerald,
                    onClick = onOpenGarden,
                    testTag = "shortcut_word_garden"
                )
                ShortcutFeaturePill(
                    title = "Grammar Detective",
                    tagLabel = "Offline",
                    icon = Icons.Rounded.Search,
                    tint = Color(0xFFE25D16),
                    onClick = { onOpenLearningPath(LessonCategory.DETECTIVE) },
                    testTag = "shortcut_detective"
                )
                ShortcutFeaturePill(
                    title = "Reading",
                    tagLabel = "Offline",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    tint = Color(0xFF176EE6),
                    onClick = { onOpenLearningPath(LessonCategory.READING) },
                    testTag = "shortcut_reading"
                )
                ShortcutFeaturePill(
                    title = "Writing",
                    tagLabel = "Offline + AI",
                    icon = Icons.Rounded.EditNote,
                    tint = Color(0xFFC02677),
                    onClick = { onOpenLearningPath(LessonCategory.WRITING) },
                    testTag = "shortcut_writing"
                )
            }

            // Confidence Score banner card matching Screenshot #1
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .testTag("home_confidence_card")
                    .clickable(onClick = onOpenProgress),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(WarningAmberSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Confidence trophy",
                            tint = ParrotGoldDark,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Confidence Score",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (profile.confidenceScore == 0) {
                                "Complete lessons & speaking to build your score"
                            } else {
                                "Your overall English progress across 6 skills"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CircularProgressRing(
                        percent = profile.confidenceScore,
                        size = 58.dp,
                        strokeWidth = 6.dp
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "View progress details",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showHeartsDialog) {
        AlertDialog(
            onDismissRequest = { showHeartsDialog = false },
            icon = {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = HeartRed, modifier = Modifier.size(36.dp))
            },
            title = { Text("Hearts & Energy (${profile.hearts}/5)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Each incorrect quiz answer uses 1 heart. You currently have ${profile.gems} gems earned from completed lessons and stories.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Diamond, contentDescription = null, tint = GemCyan, modifier = Modifier.size(18.dp))
                        Text("${profile.gems} Gems available", style = MaterialTheme.typography.titleSmall)
                    }
                }
            },
            confirmButton = {
                if (profile.hearts < 5) {
                    ChunkyButton(
                        text = "Refill (20 Gems)",
                        enabled = profile.gems >= 20,
                        onClick = {
                            onRefillHearts(true)
                            showHeartsDialog = false
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        tag = "refill_hearts_gems_button"
                    )
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (profile.hearts < 5) {
                        OutlinedButton(
                            onClick = {
                                onRefillHearts(false)
                                showHeartsDialog = false
                            },
                            modifier = Modifier.testTag("recover_one_heart_button")
                        ) {
                            Text("+1 Free")
                        }
                    }
                    TextButton(onClick = { showHeartsDialog = false }) {
                        Text("Close")
                    }
                }
            }
        )
    }

    if (showMissionsDialog) {
        AlertDialog(
            onDismissRequest = { showMissionsDialog = false },
            icon = {
                Icon(Icons.Rounded.TrackChanges, contentDescription = null, tint = ParrotViolet, modifier = Modifier.size(34.dp))
            },
            title = { Text("Today's Missions") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    dailyMissions.forEach { mission ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(mission.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (mission.completed) "Done" else "${mission.progress}/${mission.target}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (mission.completed) ParrotEmerald else ParrotViolet
                                )
                            }
                            Text(
                                text = mission.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LinearProgressIndicator(
                                progress = { (mission.progress.toFloat() / mission.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = if (mission.completed) ParrotEmerald else ParrotViolet,
                                trackColor = ParrotVioletSoft
                            )
                        }
                        if (mission != dailyMissions.last()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showMissionsDialog = false
                        onOpenLearningPath(LessonCategory.MISSION)
                    }
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Real-Life Missions")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMissionsDialog = false }) {
                    Text("Close")
                }
            }
        )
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
private fun ShortcutFeaturePill(
    title: String,
    tagLabel: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .height(52.dp)
            .clip(RoundedCornerShape(18.dp))
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, tint.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp))
                Text(tagLabel, style = MaterialTheme.typography.labelSmall, color = tint)
            }
        }
    }
}

fun categoryIcon(category: LessonCategory): ImageVector = when (category) {
    LessonCategory.VOCABULARY -> Icons.Rounded.Abc
    LessonCategory.GRAMMAR -> Icons.Rounded.Checklist
    LessonCategory.LISTENING -> Icons.Rounded.Headphones
    LessonCategory.SPEAKING -> Icons.Rounded.Mic
    LessonCategory.READING -> Icons.AutoMirrored.Rounded.MenuBook
    LessonCategory.WRITING -> Icons.Rounded.EditNote
    LessonCategory.DETECTIVE -> Icons.Rounded.Search
    LessonCategory.MISSION -> Icons.Rounded.TrackChanges
}
