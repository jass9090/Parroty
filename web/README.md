# Parroty Web Port — Phase 1 foundation

This folder is a separate browser/PWA implementation. The native Android app under `app/` is intentionally untouched.

## Included in this phase
- Mobile-first Parroty web shell and installable PWA manifest/service worker.
- Firebase Web SDK initialization.
- Google sign-in using the existing Firebase Authentication project.
- Explicit connection to the existing named Parroty Firestore database:
  `ai-studio-android-parroten-0e4abc32-da81-405a-944f-a27587b3974b`.
- Reads the signed-in learner profile and the existing `gardenWords`, `tutorMessages`, and `lessonProgress` subcollections.
- No Firestore writes and no Security Rules changes in this phase.

## Required configuration
1. Open `firebase-config.js`.
2. In Firebase Console, open Project settings > Your apps > the registered Web app. Copy the complete `firebaseConfig` object (apiKey, authDomain, projectId, storageBucket, messagingSenderId, appId) into `firebase-config.js`.
3. Keep the named Firestore database ID unchanged; it matches both the Android resource and `firebase.json`.
4. In Firebase Authentication > Settings > Authorized domains, add the eventual hosting domain (for GitHub Pages this is usually `jass9090.github.io`).

The Firebase Web API key and Web app config are public client identifiers. Never add service-account JSON, private keys, or server secrets to this folder.

## Current limitations
This is the connection and dashboard foundation, not yet the complete Android feature port. Lessons/lesson engine, AI tutor generation, voice scoring, stories, full onboarding and writes will be ported in later phases after matching each feature to the original Kotlin implementation and Firestore rules. AI Logic/App Check browser support and quota configuration must be verified before enabling AI requests.
