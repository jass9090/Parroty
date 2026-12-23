package com.example.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.DateUtils
import com.example.data.model.GardenWord
import com.example.data.model.LearnerProfile
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.CircularProgressRing
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GardenGoldText
import com.example.ui.theme.GardenWoodBorder
import com.example.ui.theme.GardenWoodBottom
import com.example.ui.theme.GardenWoodTop
import com.example.ui.theme.GemCyan
import com.example.ui.theme.HeaderStatPill
import com.example.ui.theme.HeartRed
import com.example.ui.theme.ParrotEmerald
import com.example.ui.theme.ParrotEmeraldSoft
import com.example.ui.theme.ParrotGold
import com.example.ui.theme.ParrotTilePalettes
import com.example.ui.theme.ParrotViolet
import com.example.ui.theme.ParrotVioletDeep
import com.example.ui.theme.ParrotVioletSoft
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.TileBlueBottom
import com.example.ui.theme.TileCyanBottom
import com.example.ui.theme.TileOrangeBottom
import com.example.ui.theme.TilePalette
import com.example.ui.theme.TilePinkBottom
import com.example.ui.theme.TilePurpleBottom

@Composable
fun VocabularyGardenScreen(
    profile: LearnerProfile,
    words: List<GardenWord>,
    contentPadding: PaddingValues,
    onSpeak: (String, Float) -> Unit,
    onPlantWord: (word: String, phonetic: String, meaning: String, example: String, category: String) -> Unit,
    onReviewWord: (GardenWord, Boolean) -> Unit,
    onDeleteWord: (GardenWord) -> Unit
) {
    val today = remember { DateUtils.todayIso() }
    val dueWords = remember(words, today) { words.filter { it.isDueOn(today) } }
    val reviewedTodayCount = remember(words, today) { words.count { it.lastReviewedDate == today } }
    val grownCount = remember(words) { words.count { it.masteryStage >= 3 } }
    val retentionPercent = remember(words) {
        if (words.isEmpty()) 0
        else ((words.sumOf { it.masteryStage } / (words.size * 5.0)) * 100.0).toInt().coerceIn(0, 100)
    }
    val nextReviewLabel = remember(words, today) {
        if (words.isEmpty()) "Plant a word"
        else if (dueWords.isNotEmpty()) "${dueWords.size} due now"
        else DateUtils.formatRelativeReviewDate(words.minOf { it.nextReviewDate }, today)
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var showWordBankDialog by remember { mutableStateOf(false) }
    var showAllWordsDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var inspectedWord by remember { mutableStateOf<GardenWord?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Lush illustrated garden background matching Screenshot #6
        Image(
            painter = painterResource(id = R.drawable.img_garden_bg_1796963689904),
            contentDescription = "Word Memory Garden storybook background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0E1D4D).copy(alpha = 0.65f),
                            Color.Transparent,
                            Color(0xFF0A2E14).copy(alpha = 0.72f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = contentPadding.calculateBottomPadding() + 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with real stats
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HeaderStatPill(Icons.Rounded.LocalFireDepartment, StreakFlame, "${profile.streakDays}")
                    HeaderStatPill(Icons.Rounded.Star, ParrotGold, "${profile.xp} XP")
                    HeaderStatPill(Icons.Rounded.Diamond, GemCyan, "${profile.gems}")
                    HeaderStatPill(Icons.Rounded.Favorite, HeartRed, "${profile.hearts}")
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Wooden hanging sign banner
                Box(
                    modifier = Modifier
                        .shadow(10.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.verticalGradient(listOf(GardenWoodTop, GardenWoodBottom)))
                        .border(3.dp, GardenWoodBorder, RoundedCornerShape(22.dp))
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Word Memory Garden",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Learn • Grow • Remember",
                            style = MaterialTheme.typography.labelSmall,
                            color = GardenGoldText
                        )
                    }
                }

                // Mascot + Spaced Revision wooden status board
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_parrot_hero_1796963685678),
                        contentDescription = "Garden guide parrot",
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .border(3.dp, ParrotGold, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(8.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.verticalGradient(listOf(GardenWoodTop.copy(alpha = 0.94f), GardenWoodBottom.copy(alpha = 0.96f))))
                            .border(2.dp, GardenWoodBorder, RoundedCornerShape(20.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressRing(
                                percent = retentionPercent,
                                size = 62.dp,
                                strokeWidth = 6.dp,
                                activeColor = Color(0xFF4ADE59),
                                trackColor = Color.White.copy(alpha = 0.25f),
                                textColor = Color.White
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "Spaced Revision",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GardenGoldText
                                )
                                Text(
                                    text = "Reviewed today: $reviewedTodayCount",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White
                                )
                                Text(
                                    text = "Next: $nextReviewLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA7F3D0)
                                )
                            }
                        }
                    }
                }

                // Flower Bed Area — Honest empty state or real planted blooms
                if (words.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color.White.copy(alpha = 0.94f),
                        border = BorderStroke(2.dp, ParrotEmerald.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp)
                            .testTag("garden_empty_state")
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Eco,
                                contentDescription = null,
                                tint = ParrotEmerald,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Your garden bed is ready!",
                                style = MaterialTheme.typography.headlineSmall,
                                color = ParrotVioletDeep,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "No sample words have been faked here. Plant words from the offline Word Bank, save new words during lessons, or type your own.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ParrotVioletDeep.copy(alpha = 0.78f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            ChunkyButton(
                                text = "Browse Word Bank",
                                leadingIcon = Icons.Rounded.MenuBook,
                                palette = ParrotTilePalettes.Emerald,
                                onClick = { showWordBankDialog = true },
                                tag = "garden_empty_bank_button"
                            )
                        }
                    }
                } else {
                    val displayed = words.take(6)
                    val petalColors = listOf(
                        ParrotEmerald,
                        ParrotGold,
                        TilePinkBottom,
                        TilePurpleBottom,
                        TileCyanBottom,
                        TileOrangeBottom
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        displayed.chunked(3).forEachIndexed { rowIdx, rowWords ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowWords.forEachIndexed { colIdx, w ->
                                    val petal = petalColors[(rowIdx * 3 + colIdx) % petalColors.size]
                                    val due = w.isDueOn(today)
                                    GardenFlowerTile(
                                        word = w,
                                        petalColor = petal,
                                        isDue = due,
                                        onClick = { inspectedWord = w },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(3 - rowWords.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Wooden progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.verticalGradient(listOf(GardenWoodTop, GardenWoodBottom)))
                        .border(2.5.dp, GardenWoodBorder, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Eco, contentDescription = null, tint = Color(0xFF7DF987), modifier = Modifier.size(20.dp))
                                Text("My Garden Progress", style = MaterialTheme.typography.titleSmall, color = Color.White)
                            }
                            Text(
                                text = "$grownCount / ${words.size} Blooming",
                                style = MaterialTheme.typography.labelMedium,
                                color = GardenGoldText
                            )
                        }
                        LinearProgressIndicator(
                            progress = { if (words.isEmpty()) 0f else (grownCount.toFloat() / words.size).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape),
                            color = Color(0xFF4ADE59),
                            trackColor = Color.Black.copy(alpha = 0.35f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }

                // 4 glossy bottom action tiles matching Screenshot #6
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GardenActionSquare(
                        label = "Review\n(${dueWords.size} due)",
                        icon = Icons.Rounded.Refresh,
                        palette = ParrotTilePalettes.Grammar,
                        onClick = { showReviewDialog = true },
                        modifier = Modifier.weight(1f),
                        tag = "garden_review_button"
                    )
                    GardenActionSquare(
                        label = "Add\nWord",
                        icon = Icons.Rounded.Add,
                        palette = ParrotTilePalettes.Stories,
                        onClick = { showAddDialog = true },
                        modifier = Modifier.weight(1f),
                        tag = "garden_add_button"
                    )
                    GardenActionSquare(
                        label = "My Words\n(${words.size})",
                        icon = Icons.Rounded.BarChart,
                        palette = ParrotTilePalettes.Vocabulary,
                        onClick = { showAllWordsDialog = true },
                        modifier = Modifier.weight(1f),
                        tag = "garden_list_button"
                    )
                    GardenActionSquare(
                        label = "Word\nBank",
                        icon = Icons.Rounded.MenuBook,
                        palette = ParrotTilePalettes.Gold,
                        onClick = { showWordBankDialog = true },
                        modifier = Modifier.weight(1f),
                        tag = "garden_bank_button"
                    )
                }
            }
        }
    }

    // Add Custom Word Dialog
    if (showAddDialog) {
        var wordText by remember { mutableStateOf("") }
        var phoneticText by remember { mutableStateOf("") }
        var meaningText by remember { mutableStateOf("") }
        var exampleText by remember { mutableStateOf("") }
        var categoryText by remember { mutableStateOf("Daily Life") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Plant a New Word") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = wordText,
                        onValueChange = { wordText = it.take(80) },
                        label = { Text("English word *") },
                        singleLine = true,
                        modifier = Modifier.testTag("add_word_input")
                    )
                    OutlinedTextField(
                        value = phoneticText,
                        onValueChange = { phoneticText = it.take(80) },
                        label = { Text("Pronunciation (optional)") },
                        placeholder = { Text("/ˈkʌmfərt/") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = meaningText,
                        onValueChange = { meaningText = it.take(300) },
                        label = { Text("Meaning *") },
                        minLines = 2,
                        modifier = Modifier.testTag("add_meaning_input")
                    )
                    OutlinedTextField(
                        value = exampleText,
                        onValueChange = { exampleText = it.take(300) },
                        label = { Text("Example sentence (optional)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = categoryText,
                        onValueChange = { categoryText = it.take(40) },
                        label = { Text("Topic") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                ChunkyButton(
                    text = "Plant Seed",
                    enabled = wordText.isNotBlank() && meaningText.isNotBlank(),
                    palette = ParrotTilePalettes.Emerald,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    onClick = {
                        onPlantWord(wordText, phoneticText, meaningText, exampleText, categoryText)
                        showAddDialog = false
                    },
                    tag = "confirm_plant_word_button"
                )
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Offline Dictionary Word Bank Dialog
    if (showWordBankDialog) {
        val existingLower = remember(words) { words.map { it.word.lowercase() }.toSet() }
        AlertDialog(
            onDismissRequest = { showWordBankDialog = false },
            title = { Text("Offline Word Bank") },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(OfflineExtras.dictionaryWordBank, key = { it.word }) { entry ->
                        val planted = entry.word.lowercase() in existingLower
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${entry.word}  ${entry.phonetic}", style = MaterialTheme.typography.titleSmall)
                                    Text(entry.meaning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${entry.level.displayName} • ${entry.category}", style = MaterialTheme.typography.labelSmall, color = ParrotViolet)
                                }
                                if (planted) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Already planted", tint = ParrotEmerald)
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            onPlantWord(entry.word, entry.phonetic, entry.meaning, entry.example, entry.category)
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("bank_plant_${entry.word.lowercase()}")
                                    ) {
                                        Text("Plant")
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWordBankDialog = false }) { Text("Done") }
            }
        )
    }

    // All Planted Words Dialog
    if (showAllWordsDialog) {
        AlertDialog(
            onDismissRequest = { showAllWordsDialog = false },
            title = { Text("My Planted Words (${words.size})") },
            text = {
                if (words.isEmpty()) {
                    Text("No words planted yet. Use Add Word or Word Bank to grow your collection.")
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(words, key = { it.id }) { w ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.clickable {
                                    showAllWordsDialog = false
                                    inspectedWord = w
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(w.word, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${w.stageLabel} • Next: ${DateUtils.formatRelativeReviewDate(w.nextReviewDate, today)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ParrotEmerald
                                        )
                                    }
                                    IconButton(onClick = { onSpeak(w.word, profile.speechRate.toFloat()) }) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak ${w.word}", tint = ParrotViolet)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAllWordsDialog = false }) { Text("Close") }
            }
        )
    }

    // Spaced Repetition Review Flashcard Dialog
    if (showReviewDialog) {
        val queue = remember(showReviewDialog) { if (dueWords.isNotEmpty()) dueWords else words }
        var idx by remember(showReviewDialog) { mutableIntStateOf(0) }
        var revealed by remember(showReviewDialog, idx) { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = {
                Text(if (queue.isEmpty()) "Spaced Revision" else "Review ${idx + 1}/${queue.size}")
            },
            text = {
                if (queue.isEmpty()) {
                    Text("Plant at least one word first to start a spaced-revision session.")
                } else {
                    val card = queue[idx.coerceIn(0, queue.lastIndex)]
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(shape = CircleShape, color = ParrotVioletSoft) {
                            Text(
                                text = "${card.stageLabel} • ${card.category}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ParrotVioletDeep,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(card.word, style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
                        if (card.phonetic.isNotBlank()) {
                            Text(card.phonetic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(onClick = { onSpeak(card.word, profile.speechRate.toFloat()) }) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Listen")
                        }
                        if (revealed) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ParrotEmeraldSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(card.meaning, style = MaterialTheme.typography.bodyMedium, color = ParrotVioletDeep)
                                    if (card.example.isNotBlank()) {
                                        Text("\"${card.example}\"", style = MaterialTheme.typography.bodySmall, color = ParrotVioletDeep.copy(alpha = 0.8f))
                                    }
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = { revealed = true },
                                modifier = Modifier.testTag("review_reveal_button")
                            ) {
                                Text("Show Meaning")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (queue.isNotEmpty() && revealed) {
                    val card = queue[idx.coerceIn(0, queue.lastIndex)]
                    ChunkyButton(
                        text = "Remembered",
                        palette = ParrotTilePalettes.Emerald,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                        onClick = {
                            onReviewWord(card, true)
                            if (idx < queue.lastIndex) idx += 1 else showReviewDialog = false
                        },
                        tag = "review_remembered_button"
                    )
                }
            },
            dismissButton = {
                if (queue.isNotEmpty() && revealed) {
                    val card = queue[idx.coerceIn(0, queue.lastIndex)]
                    OutlinedButton(
                        onClick = {
                            onReviewWord(card, false)
                            if (idx < queue.lastIndex) idx += 1 else showReviewDialog = false
                        }
                    ) {
                        Text("Practice Again")
                    }
                } else {
                    TextButton(onClick = { showReviewDialog = false }) { Text("Close") }
                }
            }
        )
    }

    // Inspect Single Planted Word Dialog
    inspectedWord?.let { w ->
        AlertDialog(
            onDismissRequest = { inspectedWord = null },
            title = { Text(w.word) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (w.phonetic.isNotBlank()) {
                        Text(w.phonetic, style = MaterialTheme.typography.bodySmall, color = ParrotViolet)
                    }
                    Text(w.meaning, style = MaterialTheme.typography.bodyLarge)
                    if (w.example.isNotBlank()) {
                        Text("\"${w.example}\"", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Stage: ${w.stageLabel} (${w.masteryStage}/5) • Reviews: ${w.reviewCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ParrotEmerald
                    )
                    Text(
                        text = "Next review: ${DateUtils.formatRelativeReviewDate(w.nextReviewDate, today)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { onSpeak(w.word, profile.speechRate.toFloat()) }) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hear")
                    }
                    TextButton(onClick = { inspectedWord = null }) { Text("Done") }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onDeleteWord(w)
                        inspectedWord = null
                    }
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Remove", color = ErrorRed)
                }
            }
        )
    }
}

@Composable
private fun GardenFlowerTile(
    word: GardenWord,
    petalColor: Color,
    isDue: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(petalColor)
                .border(2.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (word.masteryStage >= 2) Icons.Rounded.LocalFlorist else Icons.Rounded.Eco,
                contentDescription = word.stageLabel,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White.copy(alpha = 0.96f),
            border = BorderStroke(2.dp, if (isDue) ParrotGold else petalColor),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = word.word,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                    color = ParrotVioletDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isDue) "Review" else word.stageLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (isDue) TileOrangeBottom else TileBlueBottom
                )
            }
        }
    }
}

@Composable
private fun GardenActionSquare(
    label: String,
    icon: ImageVector,
    palette: TilePalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String = ""
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .then(if (tag.isNotBlank()) Modifier.testTag(tag) else Modifier)
            .clip(shape)
            .background(palette.rim)
            .padding(bottom = 3.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(palette.top, palette.bottom)))
            .border(1.2.dp, Color.White.copy(alpha = 0.45f), shape)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.ExtraBold),
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
