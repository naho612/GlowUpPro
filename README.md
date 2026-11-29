# GlowUp Pro — Android project

A native Android starter app built with Kotlin + Jetpack Compose. Includes:
- Weekly plan: Monday Push, Tuesday Pull, Wednesday recovery, Thursday Push, Friday Pull, Saturday Legs, Sunday rest.
- Exercise sets/reps, technique notes, check-off progress and rest timer.
- Animated screen transitions and a pulsing timer ring.
- Face/skin care, temporary puffiness guidance, jaw/neck comfort and gentle posture habits.
- Optional local weight log, weekly reflection, and hydration check-ins.
- Local-only preferences; no account, analytics, camera, or network permissions.

## Build an APK
1. Install Android Studio (current stable) and its Android SDK Platform 35.
2. Open this folder in Android Studio.
3. Let Gradle sync complete (internet is needed the first time to download Android Gradle Plugin and dependencies).
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

Or from a terminal with Gradle installed and Android SDK configured:
`gradle assembleDebug`

## Safety notes
This app is a general fitness and self-care planner, not a medical assessment. Because the user reported a rounded upper back present for years and not previously assessed, the app explicitly recommends assessment by a qualified clinician/physiotherapist. Do not force posture straight or train through pain. Stop if exercise causes pain, dizziness or unusual symptoms. The app does not claim that exercises reshape facial bones or jawlines.

## Requirements
- Android Studio with JDK 17
- Android SDK Platform 35
- Minimum Android 8.0 (API 26)
