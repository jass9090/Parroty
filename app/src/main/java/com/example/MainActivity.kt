package com.example

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.VoiceController
import com.example.data.curriculum.OfflineLessons
import com.example.data.model.LearnerProfile
import com.example.data.model.LessonCategory
import com.example.data.model.ScreenUiState
import com.example.data.repository.LearningRepository
import com.example.data.repository.ParrotAiRepository
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutUser
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearningPathScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.OnboardingFlowScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ProgressDashboardScreen
import com.example.ui.screens.SpeakingScreen
import com.example.ui.screens.StoryModeScreen
import com.example.ui.screens.VocabularyGardenScreen
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ParrotEnglishTheme
import com.example.ui.theme.ParrotGold
import com.example.ui.theme.ParrotLogoWordmark
import com.example.ui.theme.ParrotViolet
import com.example.ui.theme.ParrotVioletDark
import com.example.ui.theme.ParrotVioletSoft
import com.example.viewmodel.ParrotViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private object Routes {
    const val HOME = "home"
    const val LEARN = "learn"
    const val TUTOR = "tutor"
    const val GARDEN = "garden"
    const val PROGRESS = "progress"
    const val LESSON = "lesson/{lessonId}"
    const val SPEAKING = "speaking"
    const val STORIES = "stories"
    const val PROFILE = "profile"

    fun lesson(lessonId: String): String = "lesson/$lessonId"
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TOP_LEVEL_DESTINATIONS = listOf(
    TopLevelDestination(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    TopLevelDestination(Routes.LEARN, "Learn", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    TopLevelDestination(Routes.TUTOR, "AI Tutor", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    TopLevelDestination(Routes.GARDEN, "Garden", Icons.Rounded.LocalFlorist, Icons.Outlined.LocalFlorist),
    TopLevelDestination(Routes.PROGRESS, "Progress", Icons.Rounded.BarChart, Icons.Outlined.BarChart)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute before setContent, ViewModels, or any Firebase SDK call.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            ParrotEnglishTheme {
                ParrotEnglishApp()
            }
        }
    }
}

@Composable
private fun ParrotEnglishApp() {
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedRoot(user = user)
        }
    }
}

@Composable
private fun AuthenticatedRoot(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isOnline = rememberIsOnline(context)

    val voiceController = remember(context) { VoiceController(context) }
    DisposableEffect(voiceController) {
        onDispose { voiceController.release() }
    }

    val databaseId = remember(context) { context.getString(R.string.firestore_database_id) }
    val learningRepo = remember(databaseId) {
        LearningRepository(FirebaseFirestore.getInstance(databaseId))
    }
    val aiRepo = remember { ParrotAiRepository() }

    val viewModel: ParrotViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                ParrotViewModel(
                    currentUserId = user.uid,
                    initialDisplayName = user.displayName?.takeIf { it.isNotBlank() } ?: "Learner",
                    learningRepo = learningRepo,
                    aiRepo = aiRepo
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val profileInitError by viewModel.profileInitError.collectAsStateWithLifecycle()
    val savingProfile by viewModel.savingProfile.collectAsStateWithLifecycle()

    when (val state = profileState) {
        ScreenUiState.Loading -> BrandedLoadingScreen(message = "Loading your Parroty adventure...")
        is ScreenUiState.Error -> BrandedErrorScreen(
            message = state.message,
            onRetry = { viewModel.retryProfileInit() },
            onSignOut = { signOutUser(credentialManager, scope) }
        )
        is ScreenUiState.Success -> {
            val profile = state.data
            if (profile == null) {
                val initErr = profileInitError
                if (!initErr.isNullOrBlank()) {
                    BrandedErrorScreen(
                        message = initErr,
                        onRetry = { viewModel.retryProfileInit() },
                        onSignOut = { signOutUser(credentialManager, scope) }
                    )
                } else {
                    BrandedLoadingScreen(message = "Setting up your fresh learner profile...")
                }
            } else if (!profile.onboardingDone) {
                OnboardingFlowScreen(
                    initialName = profile.displayName.ifBlank { user.displayName ?: "Learner" },
                    isSaving = savingProfile,
                    onFinish = { name, level, supportLanguage, goal ->
                        viewModel.completeOnboarding(name, level, supportLanguage, goal)
                    }
                )
            } else {
                AuthenticatedShell(
                    profile = profile,
                    accountEmail = user.email.orEmpty(),
                    viewModel = viewModel,
                    voiceController = voiceController,
                    isOnline = isOnline
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedShell(
    profile: LearnerProfile,
    accountEmail: String,
    viewModel: ParrotViewModel,
    voiceController: VoiceController,
    isOnline: Boolean
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val lessonProgressState by viewModel.lessonProgressState.collectAsStateWithLifecycle()
    val gardenWordsState by viewModel.gardenWordsState.collectAsStateWithLifecycle()
    val tutorMessagesState by viewModel.tutorMessagesState.collectAsStateWithLifecycle()
    val tutorUiState by viewModel.tutorUiState.collectAsStateWithLifecycle()
    val speakingCoachState by viewModel.speakingCoachState.collectAsStateWithLifecycle()
    val writingCoachState by viewModel.writingCoachState.collectAsStateWithLifecycle()
    val lessonExplainState by viewModel.lessonExplainState.collectAsStateWithLifecycle()
    val dynamicLessons by viewModel.dynamicLessons.collectAsStateWithLifecycle()
    val lessonGenState by viewModel.lessonGenState.collectAsStateWithLifecycle()
    val unlimitedPracticeMode by viewModel.unlimitedPracticeMode.collectAsStateWithLifecycle()
    val voiceState by voiceController.state.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val savingProfile by viewModel.savingProfile.collectAsStateWithLifecycle()

    val lessonProgress = (lessonProgressState as? ScreenUiState.Success)?.data.orEmpty()
    val gardenWords = (gardenWordsState as? ScreenUiState.Success)?.data.orEmpty()
    val tutorMessages = (tutorMessagesState as? ScreenUiState.Success)?.data.orEmpty()

    var pendingCategoryFilter by remember { mutableStateOf<LessonCategory?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val message = snackbarMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeSnackbar()
        }
    }

    val topLevelRoutes = remember { TOP_LEVEL_DESTINATIONS.map { it.route }.toSet() }
    val showNavigationChrome = currentRoute in topLevelRoutes

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && showNavigationChrome) {
                NavigationRail(
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        IconButton(
                            onClick = { navController.navigate(Routes.PROFILE) },
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ParrotVioletSoft)
                                .testTag("rail_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Profile and settings",
                                tint = ParrotViolet
                            )
                        }
                    }
                ) {
                    Spacer(Modifier.height(12.dp))
                    TOP_LEVEL_DESTINATIONS.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                if (dest.route == Routes.LEARN) pendingCategoryFilter = null
                                navigateToTab(dest.route)
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = { Text(dest.label, fontWeight = FontWeight.Bold) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = ParrotViolet,
                                indicatorColor = ParrotViolet
                            ),
                            modifier = Modifier.testTag("nav_${dest.route}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    )
                },
                bottomBar = {
                    if (!useNavRail && showNavigationChrome) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 10.dp,
                            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                        ) {
                            NavigationBar(
                                containerColor = Color.Transparent,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                TOP_LEVEL_DESTINATIONS.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (dest.route == Routes.LEARN) pendingCategoryFilter = null
                                            navigateToTab(dest.route)
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                                ),
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color.White,
                                            selectedTextColor = ParrotViolet,
                                            indicatorColor = ParrotViolet,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                val tabPadding = if (useNavRail) PaddingValues(bottom = 0.dp) else innerPadding

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            profile = profile,
                            lessonProgress = lessonProgress,
                            gardenWords = gardenWords,
                            isOnline = isOnline,
                            contentPadding = tabPadding,
                            onOpenLearningPath = { category ->
                                pendingCategoryFilter = category
                                navigateToTab(Routes.LEARN)
                            },
                            onOpenLesson = { lessonId ->
                                navController.navigate(Routes.lesson(lessonId))
                            },
                            onOpenSpeaking = { navController.navigate(Routes.SPEAKING) },
                            onOpenAiTutor = { navigateToTab(Routes.TUTOR) },
                            onOpenGarden = { navigateToTab(Routes.GARDEN) },
                            onOpenStories = { navController.navigate(Routes.STORIES) },
                            onOpenProgress = { navigateToTab(Routes.PROGRESS) },
                            onOpenProfile = { navController.navigate(Routes.PROFILE) },
                            onSelectLanguage = { lang -> viewModel.updateSupportLanguage(lang) },
                            onRefillHearts = { spendGems -> viewModel.refillHearts(spendGems) },
                            onStartEndlessLesson = {
                                val next = viewModel.createEndlessOfflineLesson(profile.englishLevel)
                                navController.navigate(Routes.lesson(next.id))
                            }
                        )
                    }

                    composable(Routes.LEARN) {
                        LearningPathScreen(
                            profile = profile,
                            lessonProgress = lessonProgress,
                            dynamicLessons = dynamicLessons,
                            lessonGenState = lessonGenState,
                            unlimitedMode = unlimitedPracticeMode,
                            isOnline = isOnline,
                            initialCategory = pendingCategoryFilter,
                            contentPadding = tabPadding,
                            onToggleUnlimitedMode = { viewModel.toggleUnlimitedPracticeMode() },
                            onStartOfflineMix = { level ->
                                val mix = viewModel.createOfflineMixLesson(level)
                                navController.navigate(Routes.lesson(mix.id))
                            },
                            onStartEndlessLesson = { level, category ->
                                val endless = viewModel.createEndlessOfflineLesson(level, category)
                                navController.navigate(Routes.lesson(endless.id))
                            },
                            onGenerateAiLesson = { topic, level, category, onDone ->
                                viewModel.generateAiCustomLesson(topic, level, category, isOnline) { created ->
                                    onDone()
                                    navController.navigate(Routes.lesson(created.id))
                                }
                            },
                            onClearGenError = { viewModel.clearLessonGenError() },
                            onOpenLesson = { lessonId ->
                                navController.navigate(Routes.lesson(lessonId))
                            }
                        )
                    }

                    composable(Routes.TUTOR) {
                        AiTutorScreen(
                            profile = profile,
                            allMessages = tutorMessages,
                            tutorState = tutorUiState,
                            voiceState = voiceState,
                            isOnline = isOnline,
                            contentPadding = tabPadding,
                            onSelectTopic = { viewModel.selectTutorTopic(it) },
                            onSendMessage = { text ->
                                viewModel.sendTutorMessage(text, isOnline) { reply ->
                                    if (viewModel.tutorUiState.value.autoSpeakReplies) {
                                        voiceController.speak(reply, profile.speechRate.toFloat())
                                    }
                                }
                            },
                            onToggleAutoSpeak = { viewModel.toggleTutorAutoSpeak() },
                            onClearChat = { viewModel.clearTutorChat() },
                            onSpeak = { text, rate -> voiceController.speak(text, rate) },
                            onSelectLanguage = { lang -> viewModel.updateSupportLanguage(lang) },
                            onStartVoiceInput = { onResult -> voiceController.startListening(onResult) },
                            onStopVoiceInput = { voiceController.stopListening() }
                        )
                    }

                    composable(Routes.GARDEN) {
                        VocabularyGardenScreen(
                            profile = profile,
                            words = gardenWords,
                            contentPadding = tabPadding,
                            onSpeak = { text, rate -> voiceController.speak(text, rate) },
                            onPlantWord = { word, phonetic, meaning, example, category ->
                                viewModel.plantWord(word, phonetic, meaning, example, category)
                            },
                            onReviewWord = { word, remembered ->
                                viewModel.reviewWord(word, remembered)
                            },
                            onDeleteWord = { word ->
                                viewModel.deleteWord(word)
                            }
                        )
                    }

                    composable(Routes.PROGRESS) {
                        ProgressDashboardScreen(
                            profile = profile,
                            gardenWordCount = gardenWords.size,
                            isOnline = isOnline,
                            contentPadding = tabPadding,
                            onOpenLearn = {
                                pendingCategoryFilter = null
                                navigateToTab(Routes.LEARN)
                            },
                            onOpenSpeaking = { navController.navigate(Routes.SPEAKING) }
                        )
                    }

                    composable(
                        route = Routes.LESSON,
                        arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                    ) { entry ->
                        val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                        val resolvedLesson = remember(lessonId, dynamicLessons) {
                            viewModel.findLessonById(lessonId)
                        }
                        LessonScreen(
                            lessonId = lessonId,
                            profile = profile,
                            voiceState = voiceState,
                            writingCoachState = writingCoachState,
                            explainState = lessonExplainState,
                            isOnline = isOnline,
                            lessonOverride = resolvedLesson,
                            unlimitedMode = unlimitedPracticeMode,
                            onSpeak = { text, rate -> voiceController.speak(text, rate) },
                            onSelectLanguage = { lang -> viewModel.updateSupportLanguage(lang) },
                            onRequestExplain = { text, ctx ->
                                viewModel.requestLessonExplanation(text, ctx, isOnline)
                            },
                            onClearExplain = { viewModel.clearLessonExplanation() },
                            onPlantWord = { word, phonetic, meaning, example, category ->
                                viewModel.plantWord(word, phonetic, meaning, example, category)
                            },
                            onRequestWritingAiReview = { scenario, answer ->
                                viewModel.requestWritingAiReview(scenario, answer, isOnline)
                            },
                            onClearWritingAiReview = { viewModel.clearWritingAiReview() },
                            onWrongAnswer = { viewModel.consumeHeart() },
                            onCompleteLesson = { accuracy, onReward ->
                                val lesson = resolvedLesson ?: OfflineLessons.byId(lessonId)
                                if (lesson != null) {
                                    viewModel.finishLesson(lesson, accuracy, onReward)
                                }
                            },
                            onStartNextEndless = {
                                val nextLevel = resolvedLesson?.level ?: profile.englishLevel
                                val nextLesson = viewModel.createEndlessOfflineLesson(nextLevel)
                                navController.navigate(Routes.lesson(nextLesson.id)) {
                                    popUpTo(Routes.LESSON) { inclusive = true }
                                }
                            },
                            onExit = {
                                voiceController.stopSpeaking()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Routes.SPEAKING) {
                        SpeakingScreen(
                            profile = profile,
                            voiceState = voiceState,
                            coachState = speakingCoachState,
                            isOnline = isOnline,
                            onSpeak = { text, rate -> voiceController.speak(text, rate) },
                            onStartListening = { onResult -> voiceController.startListening(onResult) },
                            onStopListening = { voiceController.stopListening() },
                            onClearVoiceError = { voiceController.clearError() },
                            onRecordSpeakingAccuracy = { accuracy -> viewModel.recordSpeaking(accuracy) },
                            onRequestAiCoach = { target, spoken ->
                                viewModel.requestSpeakingAiCoach(target, spoken, isOnline)
                            },
                            onClearAiCoach = { viewModel.clearSpeakingAiCoach() },
                            onBack = {
                                voiceController.stopListening()
                                voiceController.stopSpeaking()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Routes.STORIES) {
                        StoryModeScreen(
                            profile = profile,
                            voiceState = voiceState,
                            onSpeak = { text, rate -> voiceController.speak(text, rate) },
                            onStopSpeaking = { voiceController.stopSpeaking() },
                            onPlantWord = { word, phonetic, meaning, example, category ->
                                viewModel.plantWord(word, phonetic, meaning, example, category)
                            },
                            onCompleteStory = { storyId, xpReward, onReward ->
                                viewModel.finishStory(storyId, xpReward, onReward)
                            },
                            onBack = {
                                voiceController.stopSpeaking()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileSettingsScreen(
                            profile = profile,
                            accountEmail = accountEmail,
                            isSaving = savingProfile,
                            isOnline = isOnline,
                            voiceState = voiceState,
                            onSpeak = { text, rate -> voiceController.speak(text, rate) },
                            onSavePreferences = { name, level, supportLanguage, goal, sound, rate ->
                                viewModel.updatePreferences(name, level, supportLanguage, goal, sound, rate)
                            },
                            onBuildBackupJson = { viewModel.buildBackupJson() },
                            onRestoreBackupJson = { json -> viewModel.restoreBackupJson(json) },
                            onShowMessage = { msg -> viewModel.showMessage(msg) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandedLoadingScreen(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ParrotVioletDark, ParrotViolet))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            ParrotLogoWordmark()
            CircularProgressIndicator(
                color = ParrotGold,
                trackColor = Color.White.copy(alpha = 0.25f),
                strokeWidth = 4.dp
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BrandedErrorScreen(
    message: String,
    onRetry: (() -> Unit)? = null,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 420.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = "Error",
                    tint = ErrorRed,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = "Something went wrong",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (onRetry != null) {
                        androidx.compose.material3.Button(
                            onClick = onRetry,
                            modifier = Modifier.testTag("error_retry_button")
                        ) {
                            Text("Retry")
                        }
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("error_sign_out_button")
                    ) {
                        Text("Sign Out")
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberIsOnline(context: Context): Boolean {
    val cm = remember(context) {
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }

    fun checkConnected(): Boolean {
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    var isOnline by remember { mutableStateOf(checkConnected()) }

    DisposableEffect(cm) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                isOnline = true
            }

            override fun onLost(network: Network) {
                isOnline = checkConnected()
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                isOnline = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            }
        }
        try {
            cm.registerDefaultNetworkCallback(callback)
        } catch (_: Exception) {
            isOnline = checkConnected()
        }
        onDispose {
            try {
                cm.unregisterNetworkCallback(callback)
            } catch (_: Exception) {
            }
        }
    }
    return isOnline
}
