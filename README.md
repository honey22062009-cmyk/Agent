# VoiceAgent

Private, sideload-only Android assistant for a Samsung Galaxy Tab A9+ on Android 16 / One UI 8.

## Phase 1
- Package: `com.honey22062009.voiceagent`
- minSdk 29 / compileSdk 36 / targetSdk 36
- Kotlin + Jetpack Compose
- Room v2 action-audit foundation
- Android Keystore AES-GCM helper
- No runtime permissions requested
- No voice listener, accessibility service, SMS/call automation, app blocking, file deletion, app installation, or Device Owner enrollment

## Toolchain
- Android Gradle Plugin 9.4.1
- Gradle 9.6.0 wrapper
- JDK 17
- Android Studio 2026.2.1 (Rabbit 1) or newer supporting AGP 9.4
- Kotlin Compose plugin 2.2.10
- Compose BOM 2026.11.01
- Room 2.8.5 / KSP 2.2.10-2.0.2

Install Android SDK Platform 36 and Build-Tools 36.0.0 in SDK Manager.

## Build
Open this repository root in Android Studio and sync Gradle.

Windows:
```bat
gradlew.bat :app:assembleDebug
```

macOS/Linux:
```sh
./gradlew :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

This project has not yet been built on your computer or tested on the tablet. Gradle sync/build and on-device install are the Phase 1 verification gate.

## Safety and storage
- High-impact actions require an explicit on-screen confirmation. Voice recognition alone is not authorization.
- Blocklist enforcement/removal requires separate user approval.
- The Keystore helper encrypts bytes but does not persist them; callers must persist IV + ciphertext.
- The Room database is lazy and starts at schema version 1. Future changes require explicit migrations; destructive migration fallback is not enabled.
- Do not store secrets, message bodies, or phone numbers in the action audit table.
- Do not factory-reset the tablet for Phase 1.

## Phase 1 checklist
- [ ] Gradle sync succeeds.
- [ ] `:app:assembleDebug` succeeds.
- [ ] APK installs and opens on the Tab A9+.
- [ ] Home screen shows listening is off.
- [ ] App permissions screen shows no runtime permissions requested.

Do not start Phase 2 until these checks pass.
