package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.EndlessLessonEngine
import com.example.data.curriculum.ExtraOfflineLessons
import com.example.data.curriculum.OfflineExtras
import com.example.data.curriculum.OfflineLessons
import com.example.data.model.AiCoachingFeedback
import com.example.data.model.CurriculumLesson
import com.example.data.model.EnglishLevel
import com.example.data.model.GardenWord
import com.example.data.model.LearnerProfile
import com.example.data.model.LessonCategory
import com.example.data.model.LessonProgress
import com.example.data.model.RewardEvent
import com.example.data.model.ScreenUiState
import com.example.data.model.SupportLanguage
import com.example.data.model.TutorMessage
import com.example.data.model.TutorSender
import com.example.data.repository.LearningRepository
import com.example.data.repository.ParrotAiRepository
import com.example.firebase.extractFirestoreException
import com.example.firebase.friendlyFirestoreMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TutorUiState(
    val selectedTopicId: String = OfflineExtras.tutorTopics.first().id,
    val loading: Boolean = false,
    val streamingReply: String = "",
    val errorMessage: String? = null,
    val autoSpeakReplies: Boolean = false
)

data class AiCoachUiState(
    val loading: Boolean = false,
    val feedback: AiCoachingFeedback? = null,
    val errorMessage: String? = null
)

data class ExplainUiState(
    val loading: Boolean = false,
    val explanation: String? = null,
    val errorMessage: String? = null
)

data class LessonGenUiState(
    val loading: Boolean = false,
    val errorMessage: String? = null
)

class ParrotViewModel(
    val currentUserId: String,
    private val initialDisplayName: String,
    private val learningRepo: LearningRepository,
    private val aiRepo: ParrotAiRepository
) : ViewModel() {

    val profileState: StateFlow<ScreenUiState<LearnerProfile?>> = learningRepo.observeProfile()
        .map<LearnerProfile?, ScreenUiState<LearnerProfile?>> { ScreenUiState.Success(it) }
        .catch { error ->
            val fsError = extractFirestoreException(error)
            if (fsError == null && error is CancellationException) throw error
            emit(ScreenUiState.Error(friendlyFirestoreMessage(error, "Unable to load your learner profile.")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ScreenUiState.Loading
        )

    val lessonProgressState: StateFlow<ScreenUiState<List<LessonProgress>>> = learningRepo.observeLessonProgress()
        .map<List<LessonProgress>, ScreenUiState<List<LessonProgress>>> { ScreenUiState.Success(it) }
        .catch { error ->
            val fsError = extractFirestoreException(error)
            if (fsError == null && error is CancellationException) throw error
            emit(ScreenUiState.Error(friendlyFirestoreMessage(error, "Unable to load lesson progress.")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ScreenUiState.Loading
        )

    val gardenWordsState: StateFlow<ScreenUiState<List<GardenWord>>> = learningRepo.observeGardenWords()
        .map<List<GardenWord>, ScreenUiState<List<GardenWord>>> { ScreenUiState.Success(it) }
        .catch { error ->
            val fsError = extractFirestoreException(error)
            if (fsError == null && error is CancellationException) throw error
            emit(ScreenUiState.Error(friendlyFirestoreMessage(error, "Unable to load your Word Memory Garden.")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ScreenUiState.Loading
        )

    val tutorMessagesState: StateFlow<ScreenUiState<List<TutorMessage>>> = learningRepo.observeTutorMessages()
        .map<List<TutorMessage>, ScreenUiState<List<TutorMessage>>> { ScreenUiState.Success(it) }
        .catch { error ->
            val fsError = extractFirestoreException(error)
            if (fsError == null && error is CancellationException) throw error
            emit(ScreenUiState.Error(friendlyFirestoreMessage(error, "Unable to load chat history.")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ScreenUiState.Loading
        )

    private val _tutorUiState = MutableStateFlow(TutorUiState())
    val tutorUiState: StateFlow<TutorUiState> = _tutorUiState.asStateFlow()

    private val _speakingCoachState = MutableStateFlow(AiCoachUiState())
    val speakingCoachState: StateFlow<AiCoachUiState> = _speakingCoachState.asStateFlow()

    private val _writingCoachState = MutableStateFlow(AiCoachUiState())
    val writingCoachState: StateFlow<AiCoachUiState> = _writingCoachState.asStateFlow()

    private val _lessonExplainState = MutableStateFlow(ExplainUiState())
    val lessonExplainState: StateFlow<ExplainUiState> = _lessonExplainState.asStateFlow()

    private val _dynamicLessons = MutableStateFlow<List<CurriculumLesson>>(emptyList())
    val dynamicLessons: StateFlow<List<CurriculumLesson>> = _dynamicLessons.asStateFlow()

    private val _lessonGenState = MutableStateFlow(LessonGenUiState())
    val lessonGenState: StateFlow<LessonGenUiState> = _lessonGenState.asStateFlow()

    private val _unlimitedPracticeMode = MutableStateFlow(false)
    val unlimitedPracticeMode: StateFlow<Boolean> = _unlimitedPracticeMode.asStateFlow()

    private val _endlessSessionCount = MutableStateFlow(0)
    val endlessSessionCount: StateFlow<Int> = _endlessSessionCount.asStateFlow()

    private val _profileInitError = MutableStateFlow<String?>(null)
    val profileInitError: StateFlow<String?> = _profileInitError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _savingProfile = MutableStateFlow(false)
    val savingProfile: StateFlow<Boolean> = _savingProfile.asStateFlow()

    init {
        retryProfileInit()
    }

    fun retryProfileInit() {
        viewModelScope.launch {
            _profileInitError.value = null
            val result = learningRepo.ensureProfileExists(initialDisplayName)
            result.exceptionOrNull()?.let { err ->
                val friendly = friendlyFirestoreMessage(err, "Couldn't initialize profile. Check your connection and try again.")
                _profileInitError.value = friendly
                _snackbarMessage.value = friendly
            }
        }
    }

    private fun currentProfile(): LearnerProfile? =
        (profileState.value as? ScreenUiState.Success)?.data

    private fun currentGardenCount(): Int =
        (gardenWordsState.value as? ScreenUiState.Success)?.data?.size ?: 0

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun completeOnboarding(
        displayName: String,
        level: EnglishLevel,
        supportLanguage: SupportLanguage,
        dailyGoalMinutes: Int
    ) {
        viewModelScope.launch {
            _savingProfile.value = true
            val res = learningRepo.completeOnboarding(displayName, level, supportLanguage, dailyGoalMinutes)
            _savingProfile.value = false
            res.exceptionOrNull()?.let { err ->
                _snackbarMessage.value = friendlyFirestoreMessage(err, "Failed to save onboarding choices.")
            }
        }
    }

    fun updateSupportLanguage(supportLanguage: SupportLanguage) {
        viewModelScope.launch {
            _lessonExplainState.value = ExplainUiState()
            val res = learningRepo.updateSupportLanguage(supportLanguage)
            _snackbarMessage.value = res.fold(
                onSuccess = { "Learning language switched to ${supportLanguage.displayName} (${supportLanguage.nativeLabel})." },
                onFailure = { friendlyFirestoreMessage(it, "Could not switch language.") }
            )
        }
    }

    fun updatePreferences(
        displayName: String,
        level: EnglishLevel,
        supportLanguage: SupportLanguage,
        dailyGoalMinutes: Int,
        soundEffectsEnabled: Boolean,
        speechRate: Float
    ) {
        viewModelScope.launch {
            _savingProfile.value = true
            val res = learningRepo.updatePreferences(
                displayName,
                level,
                supportLanguage,
                dailyGoalMinutes,
                soundEffectsEnabled,
                speechRate
            )
            _savingProfile.value = false
            _snackbarMessage.value = res.fold(
                onSuccess = { "Settings saved to your cloud profile." },
                onFailure = { friendlyFirestoreMessage(it, "Could not update settings.") }
            )
        }
    }

    fun toggleUnlimitedPracticeMode() {
        val next = !_unlimitedPracticeMode.value
        _unlimitedPracticeMode.value = next
        _snackbarMessage.value = if (next) {
            "Unlimited Practice ON — no hearts lost on wrong answers."
        } else {
            "Unlimited Practice OFF — classic heart challenge restored."
        }
    }

    fun findLessonById(id: String): CurriculumLesson? =
        _dynamicLessons.value.firstOrNull { it.id == id } ?: OfflineLessons.byId(id)

    fun createOfflineMixLesson(level: EnglishLevel): CurriculumLesson {
        val mix = ExtraOfflineLessons.buildOfflinePracticeMix(level)
        _dynamicLessons.value = (listOf(mix) + _dynamicLessons.value).take(20)
        return mix
    }

    fun createEndlessOfflineLesson(
        level: EnglishLevel,
        focusCategory: LessonCategory? = null
    ): CurriculumLesson {
        val nextNum = _endlessSessionCount.value + 1
        _endlessSessionCount.value = nextNum
        val lesson = EndlessLessonEngine.generateEndlessOfflineLesson(
            level = level,
            focusCategory = focusCategory,
            sessionNumber = nextNum
        )
        _dynamicLessons.value = (listOf(lesson) + _dynamicLessons.value).take(24)
        return lesson
    }

    fun clearLessonGenError() {
        _lessonGenState.value = _lessonGenState.value.copy(errorMessage = null)
    }

    fun generateAiCustomLesson(
        topic: String,
        level: EnglishLevel,
        category: LessonCategory,
        isOnline: Boolean,
        onCreated: (CurriculumLesson) -> Unit
    ) {
        if (_lessonGenState.value.loading) return
        val trimmed = topic.trim()
        if (trimmed.length < 2) {
            _lessonGenState.value = LessonGenUiState(errorMessage = "Enter a topic like \"Ordering food\" or \"Job interview\".")
            return
        }
        if (!isOnline) {
            _lessonGenState.value = LessonGenUiState(
                errorMessage = "You are offline. Live AI lesson generation needs internet — tap Offline Speed Mix for instant unlimited offline practice."
            )
            return
        }
        val supportLang = currentProfile()?.supportLanguageEnum ?: SupportLanguage.ENGLISH
        viewModelScope.launch {
            _lessonGenState.value = LessonGenUiState(loading = true, errorMessage = null)
            val result = aiRepo.generateCustomLesson(trimmed, level, category, supportLang)
            result.fold(
                onSuccess = { lesson ->
                    _dynamicLessons.value = (listOf(lesson) + _dynamicLessons.value).take(20)
                    _lessonGenState.value = LessonGenUiState(loading = false, errorMessage = null)
                    onCreated(lesson)
                },
                onFailure = { err ->
                    _lessonGenState.value = LessonGenUiState(
                        loading = false,
                        errorMessage = err.localizedMessage ?: "Couldn't generate lesson right now. Please try again."
                    )
                }
            )
        }
    }

    fun consumeHeart() {
        if (_unlimitedPracticeMode.value) return
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            learningRepo.consumeHeart(profile.hearts)
        }
    }

    fun refillHearts(spendGems: Boolean) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            val res = learningRepo.refillHearts(profile, spendGems)
            _snackbarMessage.value = res.fold(
                onSuccess = { if (spendGems) "Hearts refilled to 5!" else "+1 Heart restored!" },
                onFailure = { it.localizedMessage ?: "Couldn't restore hearts." }
            )
        }
    }

    fun finishLesson(
        lesson: CurriculumLesson,
        accuracyPercent: Int,
        onComplete: (RewardEvent) -> Unit
    ) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            val res = learningRepo.recordLessonCompletion(profile, lesson, accuracyPercent, currentGardenCount())
            res.fold(
                onSuccess = { event -> onComplete(event) },
                onFailure = { err ->
                    _snackbarMessage.value = friendlyFirestoreMessage(err, "Could not save lesson result.")
                    onComplete(RewardEvent("Lesson Finished (Sync Pending)", lesson.xpReward, 0))
                }
            )
        }
    }

    fun recordSpeaking(accuracyPercent: Int) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            val res = learningRepo.recordSpeakingAttempt(profile, accuracyPercent, currentGardenCount())
            res.onSuccess { event ->
                _snackbarMessage.value = "+${event.xpEarned} XP saved (${accuracyPercent}% match)"
            }.onFailure { err ->
                _snackbarMessage.value = friendlyFirestoreMessage(err, "Could not save speaking score.")
            }
        }
    }

    fun finishStory(storyId: String, xpReward: Int, onComplete: (RewardEvent) -> Unit) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            val res = learningRepo.recordStoryCompletion(profile, storyId, xpReward, currentGardenCount())
            res.fold(
                onSuccess = onComplete,
                onFailure = { err ->
                    _snackbarMessage.value = friendlyFirestoreMessage(err, "Could not save story completion.")
                    onComplete(RewardEvent("Story Finished", xpReward, 0))
                }
            )
        }
    }

    fun plantWord(
        word: String,
        phonetic: String,
        meaning: String,
        example: String,
        category: String
    ) {
        viewModelScope.launch {
            val res = learningRepo.plantGardenWord(word, phonetic, meaning, example, category)
            _snackbarMessage.value = res.fold(
                onSuccess = { "Planted \"${word.trim()}\" in your Word Memory Garden!" },
                onFailure = { it.localizedMessage ?: "Could not add word." }
            )
        }
    }

    fun reviewWord(word: GardenWord, remembered: Boolean) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            val res = learningRepo.reviewGardenWord(profile, word, remembered, currentGardenCount())
            res.exceptionOrNull()?.let { err ->
                _snackbarMessage.value = friendlyFirestoreMessage(err, "Could not save review.")
            }
        }
    }

    fun deleteWord(word: GardenWord) {
        viewModelScope.launch {
            val res = learningRepo.deleteGardenWord(word.id)
            _snackbarMessage.value = res.fold(
                onSuccess = { "Removed \"${word.word}\" from your garden." },
                onFailure = { friendlyFirestoreMessage(it, "Could not remove word.") }
            )
        }
    }

    // --- LIVE AI TUTOR ---

    fun selectTutorTopic(topicId: String) {
        _tutorUiState.value = _tutorUiState.value.copy(selectedTopicId = topicId, errorMessage = null)
    }

    fun toggleTutorAutoSpeak() {
        _tutorUiState.value = _tutorUiState.value.copy(autoSpeakReplies = !_tutorUiState.value.autoSpeakReplies)
    }

    fun clearTutorChat() {
        viewModelScope.launch {
            val res = learningRepo.clearTutorMessages()
            _tutorUiState.value = _tutorUiState.value.copy(errorMessage = null, streamingReply = "")
            res.onSuccess {
                _snackbarMessage.value = "Conversation cleared."
            }.onFailure { err ->
                _snackbarMessage.value = friendlyFirestoreMessage(err, "Failed to clear messages.")
            }
        }
    }

    fun sendTutorMessage(
        rawMessage: String,
        isOnline: Boolean,
        onTutorReplyReady: (String) -> Unit
    ) {
        val text = rawMessage.trim().take(4000)
        if (text.isBlank() || _tutorUiState.value.loading) return

        if (!isOnline) {
            _tutorUiState.value = _tutorUiState.value.copy(
                errorMessage = "You appear to be offline. Live Parrot AI Tutor needs an internet connection — meanwhile all prepared lessons and stories work offline."
            )
            return
        }

        val topic = OfflineExtras.tutorTopics.firstOrNull { it.id == _tutorUiState.value.selectedTopicId }
            ?: OfflineExtras.tutorTopics.first()
        val level = currentProfile()?.englishLevel ?: EnglishLevel.BEGINNER
        val supportLang = currentProfile()?.supportLanguageEnum ?: SupportLanguage.ENGLISH
        val history = (tutorMessagesState.value as? ScreenUiState.Success)?.data
            ?.filter { it.topic == topic.id }
            .orEmpty()

        viewModelScope.launch {
            _tutorUiState.value = _tutorUiState.value.copy(
                loading = true,
                streamingReply = "",
                errorMessage = null
            )

            // Persist learner message first
            learningRepo.saveTutorMessage(topic.id, TutorSender.USER, text)

            val result = aiRepo.sendTutorMessageStreaming(
                topicTitle = topic.title,
                level = level,
                supportLanguage = supportLang,
                history = history,
                userMessage = text,
                onPartialText = { partial ->
                    _tutorUiState.value = _tutorUiState.value.copy(streamingReply = partial)
                }
            )

            result.fold(
                onSuccess = { reply ->
                    _tutorUiState.value = _tutorUiState.value.copy(
                        loading = false,
                        streamingReply = "",
                        errorMessage = null
                    )
                    learningRepo.saveTutorMessage(
                        topic = topic.id,
                        sender = TutorSender.TUTOR,
                        text = reply.replyText,
                        correction = reply.correctionTip
                    )
                    onTutorReplyReady(reply.replyText)
                },
                onFailure = { err ->
                    _tutorUiState.value = _tutorUiState.value.copy(
                        loading = false,
                        streamingReply = "",
                        errorMessage = err.localizedMessage ?: "Live AI Tutor could not reply. Please try again."
                    )
                }
            )
        }
    }

    // --- OPTIONAL LIVE AI COACHING ---

    fun requestSpeakingAiCoach(targetSentence: String, spokenTranscript: String, isOnline: Boolean) {
        if (!isOnline) {
            _speakingCoachState.value = AiCoachUiState(
                errorMessage = "Live AI coaching requires an internet connection. Your on-device word score above is already saved."
            )
            return
        }
        val level = currentProfile()?.englishLevel ?: EnglishLevel.BEGINNER
        val supportLang = currentProfile()?.supportLanguageEnum ?: SupportLanguage.ENGLISH
        viewModelScope.launch {
            _speakingCoachState.value = AiCoachUiState(loading = true)
            val res = aiRepo.coachPronunciation(targetSentence, spokenTranscript, level, supportLang)
            _speakingCoachState.value = res.fold(
                onSuccess = { AiCoachUiState(feedback = it) },
                onFailure = { AiCoachUiState(errorMessage = it.localizedMessage ?: "AI coaching failed.") }
            )
        }
    }

    fun clearSpeakingAiCoach() {
        _speakingCoachState.value = AiCoachUiState()
    }

    fun requestWritingAiReview(scenario: String, userAnswer: String, isOnline: Boolean) {
        if (!isOnline) {
            _writingCoachState.value = AiCoachUiState(
                errorMessage = "Live AI writing review requires an internet connection."
            )
            return
        }
        val level = currentProfile()?.englishLevel ?: EnglishLevel.BEGINNER
        val supportLang = currentProfile()?.supportLanguageEnum ?: SupportLanguage.ENGLISH
        viewModelScope.launch {
            _writingCoachState.value = AiCoachUiState(loading = true)
            val res = aiRepo.reviewWriting(scenario, userAnswer, level, supportLang)
            _writingCoachState.value = res.fold(
                onSuccess = { AiCoachUiState(feedback = it) },
                onFailure = { AiCoachUiState(errorMessage = it.localizedMessage ?: "AI writing review failed.") }
            )
        }
    }

    fun clearWritingAiReview() {
        _writingCoachState.value = AiCoachUiState()
    }

    fun requestLessonExplanation(textToExplain: String, contextLabel: String, isOnline: Boolean) {
        val supportLang = currentProfile()?.supportLanguageEnum ?: SupportLanguage.ENGLISH
        if (!isOnline) {
            _lessonExplainState.value = ExplainUiState(
                errorMessage = "Live ${supportLang.displayName} explanation needs an internet connection."
            )
            return
        }
        val level = currentProfile()?.englishLevel ?: EnglishLevel.BEGINNER
        viewModelScope.launch {
            _lessonExplainState.value = ExplainUiState(loading = true)
            val res = aiRepo.explainInLanguage(textToExplain, contextLabel, level, supportLang)
            _lessonExplainState.value = res.fold(
                onSuccess = { ExplainUiState(explanation = it) },
                onFailure = { ExplainUiState(errorMessage = it.localizedMessage ?: "Unable to translate right now.") }
            )
        }
    }

    fun clearLessonExplanation() {
        _lessonExplainState.value = ExplainUiState()
    }

    // --- BACKUP & RESTORE ---

    fun buildBackupJson(): String? {
        val profile = currentProfile() ?: return null
        val progress = (lessonProgressState.value as? ScreenUiState.Success)?.data.orEmpty()
        val words = (gardenWordsState.value as? ScreenUiState.Success)?.data.orEmpty()
        return learningRepo.buildBackupJson(profile, progress, words)
    }

    fun restoreBackupJson(rawJson: String) {
        viewModelScope.launch {
            val res = learningRepo.restoreFromBackupJson(rawJson)
            _snackbarMessage.value = res.fold(
                onSuccess = { it },
                onFailure = { it.localizedMessage ?: "Backup restore failed. Please check the JSON file." }
            )
        }
    }
}
