package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.OfflineExtras
import com.example.data.model.AchievementBadge
import com.example.data.model.DateUtils
import com.example.data.model.LearnerProfile
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.CircularProgressRing
import com.example.ui.theme.CloudSyncBadge
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.ParrotEmerald
import com.example.ui.theme.ParrotEmeraldDark
import com.example.ui.theme.ParrotEmeraldSoft
import com.example.ui.theme.ParrotGold
import com.example.ui.theme.ParrotGoldDark
import com.example.ui.theme.ParrotTilePalettes
import com.example.ui.theme.ParrotViolet
import com.example.ui.theme.ParrotVioletDark
import com.example.ui.theme.ParrotVioletSoft
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.TileBlueBottom
import com.example.ui.theme.TileCyanBottom
import com.example.ui.theme.TileGreenBottom
import com.example.ui.theme.TileOrangeBottom
import com.example.ui.theme.TilePinkBottom
import com.example.ui.theme.TilePurpleBottom

private data class SkillMetric(
    val label: String,
    val score: Int,
    val color: Color,
    val icon: ImageVector
)

private const val WEEKLY_XP_TARGET = 250

@Composable
fun ProgressDashboardScreen(
    profile: LearnerProfile,
    gardenWordCount: Int,
    isOnline: Boolean,
    contentPadding: PaddingValues,
    onOpenLearn: () -> Unit,
    onOpenSpeaking: () -> Unit
) {
    val skills = remember(profile) {
        listOf(
            SkillMetric("Vocabulary", profile.vocabScore, TileBlueBottom, Icons.Rounded.MenuBook),
            SkillMetric("Grammar", profile.grammarScore, TilePurpleBottom, Icons.Rounded.Spellcheck),
            SkillMetric("Listening", profile.listeningScore, TileOrangeBottom, Icons.Rounded.Headphones),
            SkillMetric("Speaking", profile.speakingScore, TilePinkBottom, Icons.Rounded.Mic),
            SkillMetric("Reading", profile.readingScore, TileGreenBottom, Icons.Rounded.AutoStories),
            SkillMetric("Writing", profile.writingScore, TileCyanBottom, Icons.Rounded.EditNote)
        )
    }
    val missions = remember(profile) { OfflineExtras.dailyMissionsFor(profile) }
    val currentWeekXp = remember(profile.weeklyXp, profile.weekKey) {
        if (profile.weekKey == DateUtils.currentWeekKey()) profile.weeklyXp else 0
    }
    val weeklyFraction by animateFloatAsState(
        targetValue = (currentWeekXp.toFloat() / WEEKLY_XP_TARGET).coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "weekly_xp"
    )
    val unlockedSet = remember(profile.unlockedBadgeIds) { profile.unlockedBadgeIds.toSet() }
    val badgeRows = remember { OfflineExtras.badges.chunked(2) }
    val hasStartedLearning = profile.lessonsCompletedCount > 0 || profile.speakingSessionsCount > 0 || profile.xp > 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Curved header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(Brush.verticalGradient(listOf(ParrotVioletDark, ParrotViolet)))
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "My Progress",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "Level ${profile.numericLevel} • ${profile.englishLevel.displayName} (${profile.englishLevel.cefr})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                            CloudSyncBadge(isOnline = isOnline)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HeaderMiniStat(
                                label = "Total XP",
                                value = "${profile.xp}",
                                icon = Icons.Rounded.Star,
                                tint = ParrotGold,
                                modifier = Modifier.weight(1f)
                            )
                            HeaderMiniStat(
                                label = "Streak",
                                value = "${profile.streakDays}d",
                                icon = Icons.Rounded.LocalFireDepartment,
                                tint = StreakFlame,
                                modifier = Modifier.weight(1f)
                            )
                            HeaderMiniStat(
                                label = "Lessons",
                                value = "${profile.lessonsCompletedCount}",
                                icon = Icons.Rounded.School,
                                tint = Color(0xFF7BE8FF),
                                modifier = Modifier.weight(1f)
                            )
                            HeaderMiniStat(
                                label = "Words",
                                value = "$gardenWordCount",
                                icon = Icons.Rounded.Eco,
                                tint = Color(0xFF7BF79A),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Confidence Score Hero Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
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
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            CircularProgressRing(
                                percent = profile.confidenceScore,
                                size = 96.dp,
                                strokeWidth = 10.dp,
                                activeColor = if (profile.confidenceScore >= 50) ParrotEmerald else ParrotViolet,
                                centerLabel = "Score"
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Confidence Score",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (!hasStartedLearning) {
                                        "You're starting fresh at 0%. Complete your first lesson or voice check to build your real score."
                                    } else {
                                        when {
                                            profile.confidenceScore >= 80 -> "Strong momentum across your English skills!"
                                            profile.confidenceScore >= 50 -> "Great progress! Keep rounding out every skill area."
                                            else -> "Every finished lesson and speaking check raises your score."
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${profile.xpWithinCurrentLevel} / 250 XP to Level ${profile.numericLevel + 1}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (!hasStartedLearning) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ChunkyButton(
                                    text = "Start a Lesson",
                                    onClick = onOpenLearn,
                                    palette = ParrotTilePalettes.Vocabulary,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier.weight(1f),
                                    tag = "progress_start_lesson"
                                )
                                ChunkyButton(
                                    text = "Speak Check",
                                    onClick = onOpenSpeaking,
                                    palette = ParrotTilePalettes.Speaking,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier.weight(1f),
                                    tag = "progress_start_speaking"
                                )
                            }
                        }
                    }
                }
            }

            // Skill-wise progress
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SectionHeader(
                            title = "Skill Breakdown",
                            icon = Icons.Rounded.BarChart,
                            iconTint = ParrotViolet
                        )
                        skills.forEach { skill ->
                            SkillProgressRow(skill = skill)
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Voice match average",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (profile.speakingSessionsCount == 0) {
                                        "No sessions yet"
                                    } else {
                                        "${profile.averageSpeakingAccuracy}% (${profile.speakingSessionsCount} checks)"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Weekly XP Challenge
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = ParrotGoldDark,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Weekly Challenge",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "$currentWeekXp / $WEEKLY_XP_TARGET XP",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (currentWeekXp >= WEEKLY_XP_TARGET) ParrotEmeraldDark else ParrotViolet
                            )
                        }
                        Text(
                            text = if (currentWeekXp >= WEEKLY_XP_TARGET) {
                                "Goal reached this week! Keep soaring for bonus consistency."
                            } else {
                                "Earn ${WEEKLY_XP_TARGET - currentWeekXp} more XP before Sunday to hit your weekly milestone."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(14.dp)
                                .clip(CircleShape)
                                .background(ParrotVioletSoft)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(weeklyFraction)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            if (currentWeekXp >= WEEKLY_XP_TARGET) {
                                                listOf(ParrotEmerald, ParrotEmeraldDark)
                                            } else {
                                                listOf(ParrotGold, TileOrangeBottom)
                                            }
                                        )
                                    )
                            )
                        }
                    }
                }
            }

            // Daily Missions
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            title = "Daily Missions",
                            icon = Icons.Rounded.TrackChanges,
                            iconTint = TileCyanBottom
                        )
                        missions.forEach { mission ->
                            val frac = (mission.progress.toFloat() / mission.target.coerceAtLeast(1)).coerceIn(0f, 1f)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (mission.completed) ParrotEmeraldSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    1.dp,
                                    if (mission.completed) ParrotEmerald.copy(alpha = 0.45f) else Color.Transparent
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = mission.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (mission.completed) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Mission completed",
                                                tint = ParrotEmerald,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "${mission.progress}/${mission.target} • +${mission.xpBonus} XP",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ParrotViolet
                                            )
                                        }
                                    }
                                    Text(
                                        text = mission.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.8f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(frac)
                                                .fillMaxHeight()
                                                .clip(CircleShape)
                                                .background(if (mission.completed) ParrotEmerald else TileCyanBottom)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Achievement Badges
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SectionHeader(
                            title = "Achievement Badges",
                            icon = Icons.Rounded.WorkspacePremium,
                            iconTint = ParrotGoldDark,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${unlockedSet.size}/${OfflineExtras.badges.size}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    badgeRows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { badge ->
                                BadgeGridCard(
                                    badge = badge,
                                    unlocked = badge.id in unlockedSet,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderMiniStat(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color.White.copy(alpha = 0.84f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SkillProgressRow(skill: SkillMetric) {
    val fraction by animateFloatAsState(
        targetValue = (skill.score.coerceIn(0, 100) / 100f),
        animationSpec = tween(650),
        label = "skill_${skill.label}"
    )
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(skill.color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = skill.icon,
                        contentDescription = null,
                        tint = skill.color,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = skill.label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "${skill.score}%",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = skill.color
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(skill.color.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(skill.color)
            )
        }
    }
}

@Composable
private fun BadgeGridCard(
    badge: AchievementBadge,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.alpha(if (unlocked) 1f else 0.72f),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) ParrotGold.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (unlocked) 1.5.dp else 1.dp,
            color = if (unlocked) ParrotGoldDark.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        if (unlocked) Brush.verticalGradient(listOf(ParrotGold, ParrotGoldDark))
                        else Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (unlocked) badgeIcon(badge.iconKey) else Icons.Rounded.Lock,
                    contentDescription = if (unlocked) "${badge.title} unlocked" else "${badge.title} locked",
                    tint = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = badge.description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            Surface(
                shape = CircleShape,
                color = if (unlocked) ParrotEmeraldSoft else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = if (unlocked) "Unlocked" else badge.requirementLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                    color = if (unlocked) ParrotEmeraldDark else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

private fun badgeIcon(key: String): ImageVector = when (key) {
    "flight" -> Icons.Rounded.FlightTakeoff
    "workspace_premium" -> Icons.Rounded.WorkspacePremium
    "flame" -> Icons.Rounded.LocalFireDepartment
    "star" -> Icons.Rounded.Star
    "bolt" -> Icons.Rounded.Bolt
    "trophy" -> Icons.Rounded.EmojiEvents
    "mic" -> Icons.Rounded.Mic
    "eco" -> Icons.Rounded.Eco
    "auto_stories" -> Icons.Rounded.AutoStories
    "verified" -> Icons.Rounded.Verified
    else -> Icons.Rounded.EmojiEvents
}
