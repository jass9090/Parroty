import { initializeApp } from "https://www.gstatic.com/firebasejs/11.10.0/firebase-app.js";
import { getAuth, GoogleAuthProvider, signInWithPopup, signInWithRedirect, getRedirectResult, onAuthStateChanged, signOut } from "https://www.gstatic.com/firebasejs/11.10.0/firebase-auth.js";
import { getFirestore, doc, getDoc, setDoc, collection, getDocs, query, orderBy, limit, serverTimestamp } from "https://www.gstatic.com/firebasejs/11.10.0/firebase-firestore.js";
import { firebaseConfig, firestoreDatabaseId } from "./firebase-config.js";

const $ = (id) => document.getElementById(id);
const welcome = $("welcome"), dashboard = $("dashboard"), signInButton = $("signin");
const languageSelect = $("support-language");
if (languageSelect) {
  languageSelect.value = localStorage.getItem("parrotySupportLanguage") || "ENGLISH";
  languageSelect.addEventListener("change", () => {
    localStorage.setItem("parrotySupportLanguage", languageSelect.value);
    $("language-status").textContent = "Saved on this device. Full translated explanations are not connected yet.";
  });
}
let auth, db, provider;
const showError = (message) => { $("error-panel").textContent = message; $("error-panel").classList.remove("hidden"); };
const clearError = () => { $("error-panel").textContent = ""; $("error-panel").classList.add("hidden"); };
const configReady = firebaseConfig.apiKey && !firebaseConfig.apiKey.startsWith("PASTE_");

if (!configReady) {
  signInButton.disabled = true;
  signInButton.textContent = "Firebase setup needed";
  showError("The Parroty Web App is registered. Add its Web API key to web/firebase-config.js in the GitHub web-port branch. Never add service-account keys or private secrets.");
} else {
  try {
    const app = initializeApp(firebaseConfig);
    auth = getAuth(app);
    db = getFirestore(app, firestoreDatabaseId);
    provider = new GoogleAuthProvider();
    provider.setCustomParameters({ prompt: "select_account" });
    signInButton.addEventListener("click", async () => {
      clearError(); signInButton.disabled = true; signInButton.textContent = "Opening Google sign-in…";
      try { await signInWithPopup(auth, provider); }
      catch (error) {
        if (["auth/popup-blocked","auth/operation-not-supported-in-this-environment"].includes(error.code)) {
          try { await signInWithRedirect(auth, provider); }
          catch (redirectError) { showError(redirectError.message); }
        } else showError(error.message || "Google sign-in could not start.");
      } finally { signInButton.disabled = false; signInButton.textContent = "Continue with Google →"; }
    });
    $("signout").addEventListener("click", () => signOut(auth).catch(e => showError(e.message)));
    getRedirectResult(auth).catch(e => showError(e.message));
    onAuthStateChanged(auth, async user => {
      clearError();
      $("signout").classList.toggle("hidden", !user);
      welcome.classList.toggle("hidden", !!user);
      dashboard.classList.toggle("hidden", !user);
      if (user) await loadLearnerData(user);
    });
  } catch (error) { showError("Firebase could not initialize: " + error.message); }
}

// Mirrors LearningRepository.freshProfileMap() in the Android app.
// Creates a profile only when this Google account has no existing learner document.
async function createDefaultLearnerProfile(user, profileRef) {
  const displayName = (user.displayName || "Learner").trim().slice(0, 60) || "Learner";
  await setDoc(profileRef, {
    userId: user.uid,
    displayName,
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
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
}

async function loadLearnerData(user) {
  $("sync-status").textContent = "Connecting securely to your existing Parroty profile…";
  try {
    const profileRef = doc(db, "users", user.uid);
    let profileSnap = await getDoc(profileRef);
    if (!profileSnap.exists()) {
      await createDefaultLearnerProfile(user, profileRef);
      profileSnap = await getDoc(profileRef);
    }
    if (!profileSnap.exists()) throw new Error("Profile creation did not return a learner document.");
    const p = profileSnap.data();
    $("greeting").textContent = "Welcome back, " + (p.displayName || user.displayName || "learner") + "!";
    $("subgreeting").textContent = p.onboardingDone
      ? "A little practice today keeps your progress growing."
      : "Your account is ready. Your learning profile is using the beginner defaults for now.";
    $("level").textContent = (p.level || "BEGINNER").replaceAll("_"," ");
    $("xp").textContent = p.xp ?? 0; $("gems").textContent = p.gems ?? 0;
    $("hearts").textContent = p.hearts ?? 5; $("lessons").textContent = p.lessonsCompletedCount ?? 0;
    $("streak").textContent = "🔥 " + (p.streakDays ?? 0) + " day streak";
    if (languageSelect) languageSelect.value = p.supportLanguage || "ENGLISH";
    if ($("progress-note")) $("progress-note").textContent = (p.supportLanguage || "ENGLISH") + " • " + (p.dailyGoalMinutes ?? 15) + " min daily goal";
    const [words, messages, progress] = await Promise.all([
      getDocs(collection(db, "users", user.uid, "gardenWords")),
      getDocs(query(collection(db, "users", user.uid, "tutorMessages"), orderBy("createdAtMs","desc"), limit(50))),
      getDocs(collection(db, "users", user.uid, "lessonProgress"))
    ]);
    $("word-count").textContent = words.size;
    $("message-count").textContent = messages.size;
    $("sync-status").textContent = "Synced with your Parroty account • " + progress.size + " lesson records, " + words.size + " saved words.";
  } catch (error) {
    console.error(error);
    $("sync-status").textContent = "Google sign-in succeeded, but data could not be loaded.";
    showError(error.code === "permission-denied"
      ? "Firestore denied this request. Check that the existing Firestore rules are published for the named Parroty database."
      : "Could not load Parroty data: " + (error.message || "Unknown error"));
  }
}

if ("serviceWorker" in navigator && location.protocol.startsWith("http")) {
  window.addEventListener("load", () => navigator.serviceWorker.register("./sw.js").catch(console.warn));
}
