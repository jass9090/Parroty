const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_learner_1";
const BOB_UID = "bob_learner_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    displayName: "Maya",
    level: "BEGINNER",
    supportLanguage: "ENGLISH",
    onboardingDone: false,
    dailyGoalMinutes: 15,
    xp: 0,
    gems: 0,
    hearts: 5,
    streakDays: 0,
    lastPracticeDate: "",
    todayXp: 0,
    weeklyXp: 0,
    weekKey: "",
    lessonsCompletedCount: 0,
    speakingSessionsCount: 0,
    speakingAccuracySum: 0,
    vocabScore: 0,
    grammarScore: 0,
    listeningScore: 0,
    speakingScore: 0,
    readingScore: 0,
    writingScore: 0,
    soundEffectsEnabled: true,
    speechRate: 0.9,
    completedMissionIds: [],
    completedStoryIds: [],
    unlockedBadgeIds: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validLessonProgress(uid, lessonId, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    lessonId,
    category: "VOCABULARY",
    level: "BEGINNER",
    bestAccuracy: 100,
    attempts: 1,
    xpEarned: 30,
    completed: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validGardenWord(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    word: "curious",
    phonetic: "/ˈkjʊəriəs/",
    meaning: "Eager to know or learn something new.",
    example: "She is curious about how languages evolve.",
    category: "Daily Life",
    masteryStage: 0,
    intervalDays: 0,
    reviewCount: 0,
    nextReviewDate: "2026-12-10",
    lastReviewedDate: "",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validTutorMessage(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    topic: "daily_chat",
    sender: "USER",
    text: "Hello Parrot, how are you today?",
    correction: "",
    createdAtMs: Date.now() - 2000,
    createdAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users are denied on all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("lessonProgress").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("gardenWords").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("tutorMessages").get());
});

test("Owner can create, read, and partially update LearnerProfile", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = alice.collection("users").doc(ALICE_UID);
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(ref.set(validProfile(ALICE_UID, created)));
  await assertSucceeds(ref.get());

  // Preferences update
  await assertSucceeds(
    ref.update({
      level: "INTERMEDIATE",
      onboardingDone: true,
      dailyGoalMinutes: 20,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Progress update
  await assertSucceeds(
    ref.update({
      xp: 30,
      gems: 10,
      streakDays: 1,
      lastPracticeDate: "2026-12-10",
      todayXp: 30,
      weeklyXp: 30,
      weekKey: "2026-W50",
      lessonsCompletedCount: 1,
      vocabScore: 25,
      completedMissionIds: ["2026-12-10_lesson"],
      unlockedBadgeIds: ["first_lesson"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field, future timestamp, immutable createdAt, invalid level, excess hearts
  await assertFails(ref.update({ isAdmin: true, updatedAt: new Date(Date.now() - 100) }));
  await assertFails(ref.update({ xp: 50, updatedAt: new Date(Date.now() + 60000) }));
  await assertFails(ref.update({ createdAt: new Date(Date.now() - 100), updatedAt: new Date(Date.now() - 100) }));
  await assertFails(ref.update({ level: "EXPERT", updatedAt: new Date(Date.now() - 100) }));
  await assertFails(ref.update({ hearts: 9, updatedAt: new Date(Date.now() - 100) }));
});

test("Cross-user isolation blocks Bob from accessing Alice's profile and subcollections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID));
    await db.collection("users").doc(ALICE_UID).collection("lessonProgress").doc("vocab_b1").set(validLessonProgress(ALICE_UID, "vocab_b1"));
    await db.collection("users").doc(ALICE_UID).collection("gardenWords").doc("w1").set(validGardenWord(ALICE_UID));
    await db.collection("users").doc(ALICE_UID).collection("tutorMessages").doc("m1").set(validTutorMessage(ALICE_UID));
  });

  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ xp: 9999, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("lessonProgress").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("gardenWords").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("tutorMessages").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("gardenWords").doc("w1").delete());
});

test("LessonProgress create, list, update, and validation parity", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = alice.collection("users").doc(ALICE_UID).collection("lessonProgress");
  const created = new Date(Date.now() - 8000);

  // Empty list must succeed
  await assertSucceeds(col.get());

  await assertSucceeds(col.doc("vocab_beg_1").set(validLessonProgress(ALICE_UID, "vocab_beg_1", created)));
  await assertSucceeds(col.get());
  await assertSucceeds(
    col.doc("vocab_beg_1").update({
      bestAccuracy: 100,
      attempts: 2,
      xpEarned: 60,
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mismatched lessonId, @DocumentId id field, immutable lessonId update
  await assertFails(col.doc("vocab_beg_2").set(validLessonProgress(ALICE_UID, "wrong_id", created)));
  await assertFails(col.doc("vocab_beg_2").set({ id: "vocab_beg_2", ...validLessonProgress(ALICE_UID, "vocab_beg_2", created) }));
  await assertFails(col.doc("vocab_beg_1").update({ lessonId: "hacked", updatedAt: new Date(Date.now() - 500) }));
});

test("GardenWords create, list, spaced-review update, delete, and bounds", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = alice.collection("users").doc(ALICE_UID).collection("gardenWords");
  const created = new Date(Date.now() - 8000);

  await assertSucceeds(col.doc("word_curious").set(validGardenWord(ALICE_UID, created)));
  await assertSucceeds(col.get());
  await assertSucceeds(
    col.doc("word_curious").update({
      masteryStage: 1,
      intervalDays: 1,
      reviewCount: 1,
      nextReviewDate: "2026-12-11",
      lastReviewedDate: "2026-12-10",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(col.doc("word_curious").update({ masteryStage: 9, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(col.doc("word_bad").set({ ...validGardenWord(ALICE_UID, created), word: "" }));
  await assertSucceeds(col.doc("word_curious").delete());
});

test("TutorMessages are append-only, ordered query succeeds, updates denied", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = alice.collection("users").doc(ALICE_UID).collection("tutorMessages");

  await assertSucceeds(col.doc("msg_1").set(validTutorMessage(ALICE_UID)));
  await assertSucceeds(col.orderBy("createdAtMs", "asc").get());
  await assertFails(col.doc("msg_1").update({ text: "Tampered" }));
  await assertFails(col.doc("msg_2").set({ ...validTutorMessage(ALICE_UID), sender: "SYSTEM" }));
  await assertSucceeds(col.doc("msg_1").delete());
});

test("LearnerProfile validates supportLanguage including Hinglish/Pinglish and upgrades legacy profiles", async () => {
  const created = new Date(Date.now() - 8000);
  const legacy = validProfile(ALICE_UID, created);
  delete legacy.supportLanguage;

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set(legacy);
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = alice.collection("users").doc(ALICE_UID);

  await assertSucceeds(ref.update({ supportLanguage: "HINGLISH", updatedAt: new Date(Date.now() - 2000) }));
  await assertSucceeds(ref.update({ supportLanguage: "PINGLISH", updatedAt: new Date(Date.now() - 1500) }));
  await assertSucceeds(ref.update({ supportLanguage: "PUNJABI", updatedAt: new Date(Date.now() - 1000) }));
  await assertSucceeds(ref.update({ supportLanguage: "HINDI", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(ref.update({ supportLanguage: "KLINGON", updatedAt: new Date(Date.now() - 100) }));
});

