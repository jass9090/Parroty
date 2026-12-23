package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.CurriculumLesson
import com.example.data.model.DateUtils
import com.example.data.model.EnglishLevel
import com.example.data.model.GardenWord
import com.example.data.model.LearnerProfile
import com.example.data.model.LessonCategory
import com.example.data.model.LessonProgress
import com.example.data.model.RewardEvent
import com.example.data.model.SupportLanguage
import com.example.data.model.TutorMessage
import com.example.data.model.TutorSender
import com.example.firebase.OperationType
import com.example.firebase.extractFirestoreException
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class LearningRepository(private val db: FirebaseFirestore) {

    // Always bind explicitly to the provisioned named Firestore database.
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun progressCol(uid: String) = userDoc(uid).collection("lessonProgress")
    private fun gardenCol(uid: String) = userDoc(uid).collection("gardenWords")
    private fun tutorCol(uid: String) = userDoc(uid).collection("tutorMessages")

    private fun freshProfileMap(uid: String, displayName: String): Map<String, Any> {
        val safeName = displayName.trim().ifBlank { "Learner" }.take(60)
        return mapOf(
            "userId" to uid,
            "displayName" to safeName,
            "level" to EnglishLevel.BEGINNER.name,
            "supportLanguage" to SupportLanguage.ENGLISH.name,
            "onboardingDone" to false,
            "dailyGoalMinutes" to 15,
            "xp" to 0,
            "gems" to 0,
            "hearts" to 5,
            "streakDays" to 0,
            "lastPracticeDate" to "",
            "todayXp" to 0,
            "weeklyXp" to 0,
            "weekKey" to "",
            "lessonsCompletedCount" to 0,
            "speakingSessionsCount" to 0,
            "speakingAccuracySum" to 0,
            "vocabScore" to 0,
            "grammarScore" to 0,
            "listeningScore" to 0,
            "speakingScore" to 0,
            "readingScore" to 0,
            "writingScore" to 0,
            "soundEffectsEnabled" to true,
            "speechRate" to 0.9,
            "completedMissionIds" to emptyList<String>(),
            "completedStoryIds" to emptyList<String>(),
            "unlockedBadgeIds" to emptyList<String>(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    suspend fun ensureProfileExists(defaultDisplayName: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                ref.set(freshProfileMap(uid, defaultDisplayName)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeProfile(): Flow<LearnerProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDoc(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(LearnerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = extractFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLessonProgress(): Flow<List<LessonProgress>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/lessonProgress"
        emitAll(
            progressCol(uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = extractFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeGardenWords(): Flow<List<GardenWord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/gardenWords"
        emitAll(
            gardenCol(uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GardenWord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.word.lowercase() }
                }
                .catch { error ->
                    val fsErr = extractFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTutorMessages(): Flow<List<TutorMessage>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/tutorMessages"
        emitAll(
            tutorCol(uid)
                .orderBy("createdAtMs", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TutorMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = extractFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun completeOnboarding(
        displayName: String,
        level: EnglishLevel,
        supportLanguage: SupportLanguage,
        dailyGoalMinutes: Int
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val safeName = displayName.trim().ifBlank { "Learner" }.take(60)
            val safeGoal = dailyGoalMinutes.coerceIn(5, 120)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val initial = freshProfileMap(uid, safeName).toMutableMap()
                initial["level"] = level.name
                initial["supportLanguage"] = supportLanguage.name
                initial["onboardingDone"] = true
                initial["dailyGoalMinutes"] = safeGoal
                ref.set(initial).await()
            } else {
                ref.update(
                    mapOf(
                        "displayName" to safeName,
                        "level" to level.name,
                        "supportLanguage" to supportLanguage.name,
                        "onboardingDone" to true,
                        "dailyGoalMinutes" to safeGoal,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSupportLanguage(supportLanguage: SupportLanguage): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            ref.update(
                mapOf(
                    "supportLanguage" to supportLanguage.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(
        displayName: String,
        level: EnglishLevel,
        supportLanguage: SupportLanguage,
        dailyGoalMinutes: Int,
        soundEffectsEnabled: Boolean,
        speechRate: Float
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            ref.update(
                mapOf(
                    "displayName" to displayName.trim().ifBlank { "Learner" }.take(60),
                    "level" to level.name,
                    "supportLanguage" to supportLanguage.name,
                    "dailyGoalMinutes" to dailyGoalMinutes.coerceIn(5, 120),
                    "soundEffectsEnabled" to soundEffectsEnabled,
                    "speechRate" to speechRate.toDouble().coerceIn(0.5, 1.5),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun consumeHeart(currentHearts: Int): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            ref.update(
                mapOf(
                    "hearts" to (currentHearts - 1).coerceIn(0, 5),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun refillHearts(profile: LearnerProfile, spendGems: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            if (spendGems && profile.gems < 20) {
                return Result.failure(IllegalStateException("Earn 20 gems from lessons to refill all hearts, or recover 1 heart via practice."))
            }
            val ref = userDoc(uid)
            path = ref.path
            val newHearts = if (spendGems) 5 else (profile.hearts + 1).coerceAtMost(5)
            val newGems = if (spendGems) (profile.gems - 20).coerceAtLeast(0) else profile.gems
            ref.update(
                mapOf(
                    "hearts" to newHearts,
                    "gems" to newGems,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordLessonCompletion(
        profile: LearnerProfile,
        lesson: CurriculumLesson,
        accuracyPercent: Int,
        gardenWordCount: Int
    ): Result<RewardEvent> {
        val safeAccuracy = accuracyPercent.coerceIn(0, 100)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/lessonProgress/${lesson.id}"
        return try {
            val uid = requireUserId()
            val progressRef = progressCol(uid).document(lesson.id)
            path = progressRef.path

            val xpEarned = maxOf(10, (lesson.xpReward * (0.6 + 0.4 * (safeAccuracy / 100.0))).toInt())
            val gemsEarned = if (safeAccuracy >= 90) 10 else if (safeAccuracy >= 70) 6 else 3
            val existingSnap = progressRef.get().await()
            val passed = safeAccuracy >= 50

            if (!existingSnap.exists()) {
                progressRef.set(
                    mapOf(
                        "userId" to uid,
                        "lessonId" to lesson.id,
                        "category" to lesson.category.name,
                        "level" to lesson.level.name,
                        "bestAccuracy" to safeAccuracy,
                        "attempts" to 1,
                        "xpEarned" to xpEarned,
                        "completed" to passed,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val prevBest = (existingSnap.get("bestAccuracy") as? Number)?.toInt() ?: 0
                val prevAttempts = (existingSnap.get("attempts") as? Number)?.toInt() ?: 0
                val prevXp = (existingSnap.get("xpEarned") as? Number)?.toInt() ?: 0
                val prevCompleted = existingSnap.getBoolean("completed") ?: false
                progressRef.update(
                    mapOf(
                        "category" to lesson.category.name,
                        "level" to lesson.level.name,
                        "bestAccuracy" to maxOf(prevBest, safeAccuracy),
                        "attempts" to (prevAttempts + 1).coerceAtMost(10000),
                        "xpEarned" to (prevXp + xpEarned).coerceAtMost(100000),
                        "completed" to (prevCompleted || passed),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val today = DateUtils.todayIso()
            val weekKey = DateUtils.currentWeekKey()
            val newXp = (profile.xp + xpEarned).coerceAtMost(10_000_000)
            val newGems = (profile.gems + gemsEarned).coerceAtMost(1_000_000)
            val newStreak = DateUtils.computeNextStreak(profile.lastPracticeDate, profile.streakDays, today)
            val newTodayXp = (if (profile.lastPracticeDate == today) profile.todayXp + xpEarned else xpEarned).coerceAtMost(100_000)
            val newWeeklyXp = (if (profile.weekKey == weekKey) profile.weeklyXp + xpEarned else xpEarned).coerceAtMost(500_000)
            val newLessonsCount = (profile.lessonsCompletedCount + 1).coerceAtMost(100_000)

            var vocab = profile.vocabScore
            var grammar = profile.grammarScore
            var listening = profile.listeningScore
            var reading = profile.readingScore
            var writing = profile.writingScore

            fun boost(current: Int, score: Int): Int {
                val target = maxOf(current, minOf(100, current + (score / 4).coerceAtLeast(8)))
                return ((current * 0.45) + (target * 0.55)).toInt().coerceIn(0, 100).coerceAtLeast(minOf(100, current + 6))
            }

            when (lesson.category) {
                LessonCategory.VOCABULARY -> vocab = boost(vocab, safeAccuracy)
                LessonCategory.GRAMMAR, LessonCategory.DETECTIVE -> grammar = boost(grammar, safeAccuracy)
                LessonCategory.LISTENING -> listening = boost(listening, safeAccuracy)
                LessonCategory.READING -> reading = boost(reading, safeAccuracy)
                LessonCategory.WRITING -> writing = boost(writing, safeAccuracy)
                LessonCategory.MISSION -> {
                    vocab = boost(vocab, safeAccuracy)
                    reading = boost(reading, safeAccuracy)
                }
                LessonCategory.SPEAKING -> {}
            }

            val missions = profile.completedMissionIds.toMutableSet()
            missions.add("${today}_lesson")
            if (newTodayXp >= 50) missions.add("${today}_xp50")
            if (lesson.category == LessonCategory.MISSION) missions.add("mission_${lesson.id}")

            val updatedProfile = profile.copy(
                xp = newXp,
                gems = newGems,
                streakDays = newStreak,
                lastPracticeDate = today,
                todayXp = newTodayXp,
                weeklyXp = newWeeklyXp,
                weekKey = weekKey,
                lessonsCompletedCount = newLessonsCount,
                vocabScore = vocab,
                grammarScore = grammar,
                listeningScore = listening,
                readingScore = reading,
                writingScore = writing,
                completedMissionIds = missions.toList().takeLast(100)
            )
            val newBadges = computeUnlockedBadges(updatedProfile, gardenWordCount)
            val newlyEarned = newBadges - profile.unlockedBadgeIds.toSet()

            path = userDoc(uid).path
            userDoc(uid).update(
                mapOf(
                    "xp" to newXp,
                    "gems" to newGems,
                    "hearts" to (if (profile.hearts == 0) 1 else profile.hearts).coerceIn(0, 5),
                    "streakDays" to newStreak,
                    "lastPracticeDate" to today,
                    "todayXp" to newTodayXp,
                    "weeklyXp" to newWeeklyXp,
                    "weekKey" to weekKey,
                    "lessonsCompletedCount" to newLessonsCount,
                    "vocabScore" to vocab,
                    "grammarScore" to grammar,
                    "listeningScore" to listening,
                    "readingScore" to reading,
                    "writingScore" to writing,
                    "completedMissionIds" to updatedProfile.completedMissionIds,
                    "unlockedBadgeIds" to newBadges.take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                RewardEvent(
                    title = if (safeAccuracy >= 80) "Lesson Mastered!" else "Lesson Complete!",
                    xpEarned = xpEarned,
                    gemsEarned = gemsEarned,
                    newBadges = newlyEarned
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordSpeakingAttempt(
        profile: LearnerProfile,
        accuracyPercent: Int,
        gardenWordCount: Int
    ): Result<RewardEvent> {
        val safeAcc = accuracyPercent.coerceIn(0, 100)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            path = userDoc(uid).path
            val xpEarned = if (safeAcc >= 85) 20 else if (safeAcc >= 60) 12 else 5
            val gemsEarned = if (safeAcc >= 85) 5 else 2
            val today = DateUtils.todayIso()
            val weekKey = DateUtils.currentWeekKey()
            val newCount = (profile.speakingSessionsCount + 1).coerceAtMost(100_000)
            val newSum = (profile.speakingAccuracySum + safeAcc).coerceAtMost(10_000_000)
            val newSpeakingScore = if (profile.speakingScore == 0) safeAcc else ((profile.speakingScore * 0.6) + (safeAcc * 0.4)).toInt().coerceIn(0, 100)
            val newXp = (profile.xp + xpEarned).coerceAtMost(10_000_000)
            val newGems = (profile.gems + gemsEarned).coerceAtMost(1_000_000)
            val newTodayXp = (if (profile.lastPracticeDate == today) profile.todayXp + xpEarned else xpEarned).coerceAtMost(100_000)
            val newWeeklyXp = (if (profile.weekKey == weekKey) profile.weeklyXp + xpEarned else xpEarned).coerceAtMost(500_000)
            val newStreak = DateUtils.computeNextStreak(profile.lastPracticeDate, profile.streakDays, today)

            val missions = profile.completedMissionIds.toMutableSet()
            missions.add("${today}_speak")
            if (newTodayXp >= 50) missions.add("${today}_xp50")

            val nextProfile = profile.copy(
                xp = newXp,
                gems = newGems,
                streakDays = newStreak,
                lastPracticeDate = today,
                todayXp = newTodayXp,
                weeklyXp = newWeeklyXp,
                weekKey = weekKey,
                speakingSessionsCount = newCount,
                speakingAccuracySum = newSum,
                speakingScore = newSpeakingScore,
                completedMissionIds = missions.toList().takeLast(100)
            )
            val badges = computeUnlockedBadges(nextProfile, gardenWordCount)

            userDoc(uid).update(
                mapOf(
                    "xp" to newXp,
                    "gems" to newGems,
                    "streakDays" to newStreak,
                    "lastPracticeDate" to today,
                    "todayXp" to newTodayXp,
                    "weeklyXp" to newWeeklyXp,
                    "weekKey" to weekKey,
                    "speakingSessionsCount" to newCount,
                    "speakingAccuracySum" to newSum,
                    "speakingScore" to newSpeakingScore,
                    "completedMissionIds" to nextProfile.completedMissionIds,
                    "unlockedBadgeIds" to badges.take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                RewardEvent(
                    title = "Speaking Recorded!",
                    xpEarned = xpEarned,
                    gemsEarned = gemsEarned,
                    newBadges = badges - profile.unlockedBadgeIds.toSet()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordStoryCompletion(
        profile: LearnerProfile,
        storyId: String,
        xpReward: Int,
        gardenWordCount: Int
    ): Result<RewardEvent> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            path = userDoc(uid).path
            val today = DateUtils.todayIso()
            val weekKey = DateUtils.currentWeekKey()
            val gemsEarned = 12
            val newXp = (profile.xp + xpReward).coerceAtMost(10_000_000)
            val newGems = (profile.gems + gemsEarned).coerceAtMost(1_000_000)
            val newTodayXp = (if (profile.lastPracticeDate == today) profile.todayXp + xpReward else xpReward).coerceAtMost(100_000)
            val newWeeklyXp = (if (profile.weekKey == weekKey) profile.weeklyXp + xpReward else xpReward).coerceAtMost(500_000)
            val newStreak = DateUtils.computeNextStreak(profile.lastPracticeDate, profile.streakDays, today)
            val newReading = (profile.readingScore + 15).coerceIn(0, 100)
            val stories = (profile.completedStoryIds + storyId.take(64)).distinct().takeLast(100)
            val missions = profile.completedMissionIds.toMutableSet()
            if (newTodayXp >= 50) missions.add("${today}_xp50")

            val nextProfile = profile.copy(
                xp = newXp,
                gems = newGems,
                streakDays = newStreak,
                lastPracticeDate = today,
                todayXp = newTodayXp,
                weeklyXp = newWeeklyXp,
                weekKey = weekKey,
                readingScore = newReading,
                completedStoryIds = stories,
                completedMissionIds = missions.toList().takeLast(100)
            )
            val badges = computeUnlockedBadges(nextProfile, gardenWordCount)

            userDoc(uid).update(
                mapOf(
                    "xp" to newXp,
                    "gems" to newGems,
                    "streakDays" to newStreak,
                    "lastPracticeDate" to today,
                    "todayXp" to newTodayXp,
                    "weeklyXp" to newWeeklyXp,
                    "weekKey" to weekKey,
                    "readingScore" to newReading,
                    "completedStoryIds" to stories,
                    "completedMissionIds" to nextProfile.completedMissionIds,
                    "unlockedBadgeIds" to badges.take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                RewardEvent(
                    title = "Story Complete!",
                    xpEarned = xpReward,
                    gemsEarned = gemsEarned,
                    newBadges = badges - profile.unlockedBadgeIds.toSet()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun plantGardenWord(
        word: String,
        phonetic: String,
        meaning: String,
        example: String,
        category: String
    ): Result<Unit> {
        val cleanWord = word.trim().take(80)
        val cleanMeaning = meaning.trim().take(300)
        if (cleanWord.isEmpty() || cleanMeaning.isEmpty()) {
            return Result.failure(IllegalArgumentException("Word and meaning are required."))
        }
        val slug = cleanWord.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank {
            "word_${UUID.randomUUID().toString().take(8)}"
        }.take(60)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/gardenWords/w_$slug"
        return try {
            val uid = requireUserId()
            val ref = gardenCol(uid).document("w_$slug")
            path = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                return Result.failure(IllegalStateException("\"$cleanWord\" is already planted in your garden."))
            }
            ref.set(
                mapOf(
                    "userId" to uid,
                    "word" to cleanWord,
                    "phonetic" to phonetic.trim().take(80),
                    "meaning" to cleanMeaning,
                    "example" to example.trim().take(300),
                    "category" to category.trim().ifBlank { "General" }.take(40),
                    "masteryStage" to 0,
                    "intervalDays" to 0,
                    "reviewCount" to 0,
                    "nextReviewDate" to DateUtils.todayIso(),
                    "lastReviewedDate" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewGardenWord(
        profile: LearnerProfile,
        word: GardenWord,
        remembered: Boolean,
        totalWords: Int
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/gardenWords/${word.id}"
        return try {
            val uid = requireUserId()
            require(word.id.isNotBlank()) { "Word ID cannot be blank." }
            val today = DateUtils.todayIso()
            val nextStage = if (remembered) (word.masteryStage + 1).coerceAtMost(5) else maxOf(0, word.masteryStage - 1)
            val nextInterval = if (remembered) DateUtils.nextSpacedIntervalDays(nextStage) else 1
            val nextDate = DateUtils.addDaysToToday(nextInterval)

            val ref = gardenCol(uid).document(word.id)
            path = ref.path
            ref.update(
                mapOf(
                    "masteryStage" to nextStage,
                    "intervalDays" to nextInterval.coerceIn(0, 365),
                    "reviewCount" to (word.reviewCount + 1).coerceAtMost(10000),
                    "nextReviewDate" to nextDate,
                    "lastReviewedDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val xpBonus = if (remembered) 8 else 3
            val weekKey = DateUtils.currentWeekKey()
            val newXp = (profile.xp + xpBonus).coerceAtMost(10_000_000)
            val newTodayXp = (if (profile.lastPracticeDate == today) profile.todayXp + xpBonus else xpBonus).coerceAtMost(100_000)
            val newWeeklyXp = (if (profile.weekKey == weekKey) profile.weeklyXp + xpBonus else xpBonus).coerceAtMost(500_000)
            val newStreak = DateUtils.computeNextStreak(profile.lastPracticeDate, profile.streakDays, today)
            val newVocab = (profile.vocabScore + if (remembered) 3 else 1).coerceIn(0, 100)
            val missions = profile.completedMissionIds.toMutableSet()
            missions.add("${today}_garden")
            if (newTodayXp >= 50) missions.add("${today}_xp50")
            val nextProfile = profile.copy(
                xp = newXp,
                streakDays = newStreak,
                todayXp = newTodayXp,
                weeklyXp = newWeeklyXp,
                vocabScore = newVocab,
                completedMissionIds = missions.toList().takeLast(100)
            )
            val badges = computeUnlockedBadges(nextProfile, totalWords)

            path = userDoc(uid).path
            userDoc(uid).update(
                mapOf(
                    "xp" to newXp,
                    "streakDays" to newStreak,
                    "lastPracticeDate" to today,
                    "todayXp" to newTodayXp,
                    "weeklyXp" to newWeeklyXp,
                    "weekKey" to weekKey,
                    "vocabScore" to newVocab,
                    "completedMissionIds" to nextProfile.completedMissionIds,
                    "unlockedBadgeIds" to badges.take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGardenWord(wordId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/gardenWords/$wordId"
        return try {
            val uid = requireUserId()
            require(wordId.isNotBlank()) { "Word ID cannot be blank." }
            val ref = gardenCol(uid).document(wordId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTutorMessage(
        topic: String,
        sender: TutorSender,
        text: String,
        correction: String = ""
    ): Result<Unit> {
        val cleanText = text.trim().take(4000)
        if (cleanText.isEmpty()) return Result.success(Unit)
        val docId = "msg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tutorMessages/$docId"
        return try {
            val uid = requireUserId()
            val ref = tutorCol(uid).document(docId)
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "topic" to topic.trim().ifBlank { "daily_chat" }.take(60),
                    "sender" to sender.name,
                    "text" to cleanText,
                    "correction" to correction.trim().take(1000),
                    "createdAtMs" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearTutorMessages(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tutorMessages"
        return try {
            val uid = requireUserId()
            val col = tutorCol(uid)
            path = col.path
            val snap = col.get().await()
            if (snap.isEmpty) return Result.success(Unit)
            val batch = db.batch()
            snap.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun buildBackupJson(
        profile: LearnerProfile,
        progressList: List<LessonProgress>,
        words: List<GardenWord>
    ): String {
        val root = JSONObject()
        root.put("app", "Parroty")
        root.put("schemaVersion", 1)
        root.put("exportedAt", DateUtils.todayIso())

        val p = JSONObject().apply {
            put("displayName", profile.displayName)
            put("level", profile.level)
            put("supportLanguage", profile.supportLanguage)
            put("onboardingDone", profile.onboardingDone)
            put("dailyGoalMinutes", profile.dailyGoalMinutes)
            put("xp", profile.xp)
            put("gems", profile.gems)
            put("hearts", profile.hearts)
            put("streakDays", profile.streakDays)
            put("lastPracticeDate", profile.lastPracticeDate)
            put("todayXp", profile.todayXp)
            put("weeklyXp", profile.weeklyXp)
            put("weekKey", profile.weekKey)
            put("lessonsCompletedCount", profile.lessonsCompletedCount)
            put("speakingSessionsCount", profile.speakingSessionsCount)
            put("speakingAccuracySum", profile.speakingAccuracySum)
            put("vocabScore", profile.vocabScore)
            put("grammarScore", profile.grammarScore)
            put("listeningScore", profile.listeningScore)
            put("speakingScore", profile.speakingScore)
            put("readingScore", profile.readingScore)
            put("writingScore", profile.writingScore)
            put("soundEffectsEnabled", profile.soundEffectsEnabled)
            put("speechRate", profile.speechRate)
            put("completedMissionIds", JSONArray(profile.completedMissionIds))
            put("completedStoryIds", JSONArray(profile.completedStoryIds))
            put("unlockedBadgeIds", JSONArray(profile.unlockedBadgeIds))
        }
        root.put("profile", p)

        val progressArr = JSONArray()
        progressList.forEach { item ->
            progressArr.put(
                JSONObject().apply {
                    put("lessonId", item.lessonId)
                    put("category", item.category)
                    put("level", item.level)
                    put("bestAccuracy", item.bestAccuracy)
                    put("attempts", item.attempts)
                    put("xpEarned", item.xpEarned)
                    put("completed", item.completed)
                }
            )
        }
        root.put("lessonProgress", progressArr)

        val wordsArr = JSONArray()
        words.forEach { w ->
            wordsArr.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("word", w.word)
                    put("phonetic", w.phonetic)
                    put("meaning", w.meaning)
                    put("example", w.example)
                    put("category", w.category)
                    put("masteryStage", w.masteryStage)
                    put("intervalDays", w.intervalDays)
                    put("reviewCount", w.reviewCount)
                    put("nextReviewDate", w.nextReviewDate)
                    put("lastReviewedDate", w.lastReviewedDate)
                }
            )
        }
        root.put("gardenWords", wordsArr)
        return root.toString(2)
    }

    suspend fun restoreFromBackupJson(rawJson: String): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val root = JSONObject(rawJson)
            val appTag = root.optString("app")
            if (appTag != "Parroty" && appTag != "Parrot English") {
                return Result.failure(IllegalArgumentException("This file is not a valid Parroty backup."))
            }
            val p = root.getJSONObject("profile")
            fun jsonStringList(arr: JSONArray?, max: Int): List<String> {
                if (arr == null) return emptyList()
                return (0 until minOf(arr.length(), max)).mapNotNull {
                    arr.optString(it).trim().take(80).ifBlank { null }
                }
            }

            val ref = userDoc(uid)
            path = ref.path
            val snap = ref.get().await()
            val updateFields = mapOf(
                "displayName" to p.optString("displayName", "Learner").trim().ifBlank { "Learner" }.take(60),
                "level" to EnglishLevel.fromRaw(p.optString("level")).name,
                "supportLanguage" to SupportLanguage.fromRaw(p.optString("supportLanguage")).name,
                "onboardingDone" to p.optBoolean("onboardingDone", true),
                "dailyGoalMinutes" to p.optInt("dailyGoalMinutes", 15).coerceIn(5, 120),
                "xp" to p.optInt("xp", 0).coerceIn(0, 10_000_000),
                "gems" to p.optInt("gems", 0).coerceIn(0, 1_000_000),
                "hearts" to p.optInt("hearts", 5).coerceIn(0, 5),
                "streakDays" to p.optInt("streakDays", 0).coerceIn(0, 100_000),
                "lastPracticeDate" to p.optString("lastPracticeDate", "").take(20),
                "todayXp" to p.optInt("todayXp", 0).coerceIn(0, 100_000),
                "weeklyXp" to p.optInt("weeklyXp", 0).coerceIn(0, 500_000),
                "weekKey" to p.optString("weekKey", "").take(20),
                "lessonsCompletedCount" to p.optInt("lessonsCompletedCount", 0).coerceIn(0, 100_000),
                "speakingSessionsCount" to p.optInt("speakingSessionsCount", 0).coerceIn(0, 100_000),
                "speakingAccuracySum" to p.optInt("speakingAccuracySum", 0).coerceIn(0, 10_000_000),
                "vocabScore" to p.optInt("vocabScore", 0).coerceIn(0, 100),
                "grammarScore" to p.optInt("grammarScore", 0).coerceIn(0, 100),
                "listeningScore" to p.optInt("listeningScore", 0).coerceIn(0, 100),
                "speakingScore" to p.optInt("speakingScore", 0).coerceIn(0, 100),
                "readingScore" to p.optInt("readingScore", 0).coerceIn(0, 100),
                "writingScore" to p.optInt("writingScore", 0).coerceIn(0, 100),
                "soundEffectsEnabled" to p.optBoolean("soundEffectsEnabled", true),
                "speechRate" to p.optDouble("speechRate", 0.9).coerceIn(0.5, 1.5),
                "completedMissionIds" to jsonStringList(p.optJSONArray("completedMissionIds"), 100),
                "completedStoryIds" to jsonStringList(p.optJSONArray("completedStoryIds"), 100),
                "unlockedBadgeIds" to jsonStringList(p.optJSONArray("unlockedBadgeIds"), 50),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                ref.update(updateFields).await()
            } else {
                val createFields = updateFields.toMutableMap()
                createFields["userId"] = uid
                createFields["createdAt"] = FieldValue.serverTimestamp()
                ref.set(createFields).await()
            }

            val idRegex = Regex("^[a-zA-Z0-9_\\-]+$")
            var restoredLessons = 0
            val progressArr = root.optJSONArray("lessonProgress")
            if (progressArr != null) {
                for (i in 0 until minOf(progressArr.length(), 100)) {
                    val obj = progressArr.optJSONObject(i) ?: continue
                    val lessonId = obj.optString("lessonId").trim().take(64)
                    if (lessonId.isBlank() || !idRegex.matches(lessonId)) continue
                    val lRef = progressCol(uid).document(lessonId)
                    val lSnap = lRef.get().await()
                    val fields = mapOf(
                        "category" to LessonCategory.fromRaw(obj.optString("category")).name,
                        "level" to EnglishLevel.fromRaw(obj.optString("level")).name,
                        "bestAccuracy" to obj.optInt("bestAccuracy", 0).coerceIn(0, 100),
                        "attempts" to obj.optInt("attempts", 1).coerceIn(1, 10000),
                        "xpEarned" to obj.optInt("xpEarned", 0).coerceIn(0, 100000),
                        "completed" to obj.optBoolean("completed", false),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (lSnap.exists()) {
                        lRef.update(fields).await()
                    } else {
                        lRef.set(fields + mapOf("userId" to uid, "lessonId" to lessonId, "createdAt" to FieldValue.serverTimestamp())).await()
                    }
                    restoredLessons++
                }
            }

            var restoredWords = 0
            val wordsArr = root.optJSONArray("gardenWords")
            if (wordsArr != null) {
                for (i in 0 until minOf(wordsArr.length(), 200)) {
                    val obj = wordsArr.optJSONObject(i) ?: continue
                    val wordText = obj.optString("word").trim().take(80)
                    val meaningText = obj.optString("meaning").trim().take(300)
                    if (wordText.isBlank() || meaningText.isBlank()) continue
                    val rawId = obj.optString("id").trim().take(64)
                    val docId = if (rawId.isNotBlank() && idRegex.matches(rawId)) rawId else {
                        "w_" + wordText.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(50)
                    }
                    if (!idRegex.matches(docId)) continue
                    val wRef = gardenCol(uid).document(docId)
                    val wSnap = wRef.get().await()
                    val fields = mapOf(
                        "word" to wordText,
                        "phonetic" to obj.optString("phonetic", "").trim().take(80),
                        "meaning" to meaningText,
                        "example" to obj.optString("example", "").trim().take(300),
                        "category" to obj.optString("category", "General").trim().ifBlank { "General" }.take(40),
                        "masteryStage" to obj.optInt("masteryStage", 0).coerceIn(0, 5),
                        "intervalDays" to obj.optInt("intervalDays", 0).coerceIn(0, 365),
                        "reviewCount" to obj.optInt("reviewCount", 0).coerceIn(0, 10000),
                        "nextReviewDate" to obj.optString("nextReviewDate", DateUtils.todayIso()).ifBlank { DateUtils.todayIso() }.take(20),
                        "lastReviewedDate" to obj.optString("lastReviewedDate", "").take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (wSnap.exists()) {
                        wRef.update(fields).await()
                    } else {
                        wRef.set(fields + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
                    }
                    restoredWords++
                }
            }

            Result.success("Restored profile, $restoredLessons lesson records, and $restoredWords garden words.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun computeUnlockedBadges(profile: LearnerProfile, gardenWordCount: Int): List<String> {
        val badges = profile.unlockedBadgeIds.toMutableSet()
        if (profile.lessonsCompletedCount >= 1) badges.add("first_lesson")
        if (profile.lessonsCompletedCount >= 5) badges.add("five_lessons")
        if (profile.streakDays >= 3) badges.add("streak_3")
        if (profile.streakDays >= 7) badges.add("streak_7")
        if (profile.xp >= 100) badges.add("xp_100")
        if (profile.xp >= 500) badges.add("xp_500")
        if (profile.speakingSessionsCount >= 1) badges.add("first_speak")
        if (gardenWordCount >= 5) badges.add("garden_5")
        if (profile.completedStoryIds.isNotEmpty()) badges.add("first_story")
        if (profile.confidenceScore >= 50) badges.add("confidence_50")
        return badges.toList().take(50)
    }
}
