import { getApps, initializeApp } from "https://www.gstatic.com/firebasejs/11.10.0/firebase-app.js";
import { getAuth } from "https://www.gstatic.com/firebasejs/11.10.0/firebase-auth.js";
import { getFirestore, doc, getDoc, getDocs, collection, runTransaction, serverTimestamp } from "https://www.gstatic.com/firebasejs/11.10.0/firebase-firestore.js";
import { firebaseConfig, firestoreDatabaseId } from "./firebase-config.js";

const app = getApps()[0] || initializeApp(firebaseConfig);
const auth = getAuth(app);
const db = getFirestore(app, firestoreDatabaseId);

function isoDate(date = new Date()) {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}
function yesterdayIso() {
  const d = new Date();
  d.setDate(d.getDate() - 1);
  return isoDate(d);
}
// Android Calendar(Locale.US) with Monday as first day and its US one-day
// minimum first week. Keep the calendar year (not ISO week-year) to mirror it.
function androidWeekKey(date = new Date()) {
  const year = date.getFullYear();
  const jan1 = new Date(year, 0, 1);
  const dayOffset = (jan1.getDay() + 6) % 7; // Monday = 0
  const dayOfYear = Math.floor((date - jan1) / 86400000);
  const week = Math.floor((dayOfYear + dayOffset) / 7) + 1;
  return `${year}-W${String(week).padStart(2, "0")}`;
}
function boost(current, score) {
  const target = Math.max(current, Math.min(100, current + Math.max(Math.trunc(score / 4), 8)));
  return Math.max(Math.min(100, current + 6), Math.min(100, Math.max(0, Math.trunc(current * 0.45 + target * 0.55))));
}
function boundedList(value, max) {
  return Array.isArray(value) ? value.filter(x => typeof x === "string").slice(-max) : [];
}

export async function syncLessonCompletion(lesson, accuracyPercent) {
  const user = auth.currentUser;
  if (!user) throw new Error("Google sign-in required before cloud progress can sync.");
  const lessonId = String(lesson.id || lesson.sourceId || "").trim();
  if (!/^[a-zA-Z0-9_-]{1,64}$/.test(lessonId)) throw new Error("This generated lesson has no valid permanent lesson ID; cloud progress was not changed.");
  const categories = ["VOCABULARY","GRAMMAR","LISTENING","SPEAKING","READING","WRITING","DETECTIVE","MISSION"];
  const levels = ["BEGINNER","INTERMEDIATE","ADVANCED"];
  const category = String(lesson.category || "").toUpperCase();
  const level = String(lesson.level || "BEGINNER").toUpperCase();
  if (!categories.includes(category) || !levels.includes(level)) throw new Error("Lesson category or level does not match the Android Firestore schema.");
  const safeAccuracy = Math.max(0, Math.min(100, Math.trunc(accuracyPercent)));
  const reward = Math.max(0, Math.trunc(Number(lesson.xp || lesson.xpReward || 0)));
  const xpEarned = Math.min(100000, Math.max(10, Math.trunc(reward * (0.6 + 0.4 * safeAccuracy / 100))));
  const gemsEarned = safeAccuracy >= 90 ? 10 : safeAccuracy >= 70 ? 6 : 3;
  const today = isoDate();
  const weekKey = androidWeekKey();
  const profileRef = doc(db, "users", user.uid);
  const progressRef = doc(db, "users", user.uid, "lessonProgress", lessonId);
  const gardenSnap = await getDocs(collection(db, "users", user.uid, "gardenWords"));
  const gardenWordCount = gardenSnap.size;

  return runTransaction(db, async tx => {
    const profileSnap = await tx.get(profileRef);
    const progressSnap = await tx.get(progressRef);
    if (!profileSnap.exists()) throw new Error("Learner profile is missing. Open the Parroty home screen and finish account setup first.");
    const p = profileSnap.data();
    if (p.userId !== user.uid || !(p.createdAt instanceof Object) || !(p.updatedAt instanceof Object)) {
      throw new Error("Learner profile is incomplete or does not match this signed-in account. No cloud progress was changed.");
    }
    const previous = progressSnap.exists() ? progressSnap.data() : {};
    const passed = safeAccuracy >= 50;
    const progress = {
      userId: user.uid,
      lessonId,
      category,
      level,
      bestAccuracy: Math.max(Number(previous.bestAccuracy || 0), safeAccuracy),
      attempts: Math.min(10000, Number(previous.attempts || 0) + 1),
      xpEarned: Math.min(100000, Number(previous.xpEarned || 0) + xpEarned),
      completed: Boolean(previous.completed || passed),
      createdAt: progressSnap.exists() ? previous.createdAt : serverTimestamp(),
      updatedAt: serverTimestamp()
    };
    const newXp = Math.min(10000000, Number(p.xp || 0) + xpEarned);
    const newGems = Math.min(1000000, Number(p.gems || 0) + gemsEarned);
    const newStreak = p.lastPracticeDate === today ? Math.max(Number(p.streakDays || 0), 1)
      : p.lastPracticeDate === yesterdayIso() ? Number(p.streakDays || 0) + 1 : 1;
    const newTodayXp = Math.min(100000, (p.lastPracticeDate === today ? Number(p.todayXp || 0) : 0) + xpEarned);
    const newWeeklyXp = Math.min(500000, (p.weekKey === weekKey ? Number(p.weeklyXp || 0) : 0) + xpEarned);
    const newLessonsCount = Math.min(100000, Number(p.lessonsCompletedCount || 0) + 1);
    let vocab = Number(p.vocabScore || 0), grammar = Number(p.grammarScore || 0);
    let listening = Number(p.listeningScore || 0), reading = Number(p.readingScore || 0), writing = Number(p.writingScore || 0);
    if (category === "VOCABULARY") vocab = boost(vocab, safeAccuracy);
    if (category === "GRAMMAR" || category === "DETECTIVE") grammar = boost(grammar, safeAccuracy);
    if (category === "LISTENING") listening = boost(listening, safeAccuracy);
    if (category === "READING") reading = boost(reading, safeAccuracy);
    if (category === "WRITING") writing = boost(writing, safeAccuracy);
    if (category === "MISSION") { vocab = boost(vocab, safeAccuracy); reading = boost(reading, safeAccuracy); }
    const missions = new Set(boundedList(p.completedMissionIds, 100));
    missions.add(`${today}_lesson`);
    if (newTodayXp >= 50) missions.add(`${today}_xp50`);
    if (category === "MISSION") missions.add(`mission_${lessonId}`);
    const updatedMissions = [...missions].slice(-100);
    const badges = new Set(boundedList(p.unlockedBadgeIds, 50));
    if (newLessonsCount >= 1) badges.add("first_lesson");
    if (newLessonsCount >= 5) badges.add("five_lessons");
    if (newStreak >= 3) badges.add("streak_3");
    if (newStreak >= 7) badges.add("streak_7");
    if (newXp >= 100) badges.add("xp_100");
    if (newXp >= 500) badges.add("xp_500");
    if (Number(p.speakingSessionsCount || 0) >= 1) badges.add("first_speak");
    if (gardenWordCount >= 5) badges.add("garden_5");
    if (boundedList(p.completedStoryIds, 100).length) badges.add("first_story");
    const confidence = Math.trunc((vocab + grammar + listening + Number(p.speakingScore || 0) + reading + writing) / 6);
    if (confidence >= 50) badges.add("confidence_50");
    tx.set(progressRef, progress);
    tx.update(profileRef, {
      xp: newXp, gems: newGems, hearts: Math.max(0, Math.min(5, Number(p.hearts || 0) === 0 ? 1 : Number(p.hearts || 0))),
      streakDays: newStreak, lastPracticeDate: today, todayXp: newTodayXp, weeklyXp: newWeeklyXp, weekKey,
      lessonsCompletedCount: newLessonsCount, vocabScore: vocab, grammarScore: grammar,
      listeningScore: listening, readingScore: reading, writingScore: writing,
      completedMissionIds: updatedMissions, unlockedBadgeIds: [...badges].slice(0, 50), updatedAt: serverTimestamp()
    });
    return { xpEarned, gemsEarned, accuracy: safeAccuracy, cloudSynced: true };
  });
}
