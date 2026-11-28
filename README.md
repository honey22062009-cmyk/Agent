# VoiceAgent

A personal Android assistant for the Samsung Galaxy Tab A9+ and other Android devices.

## Current build

- App version: 0.2.0
- Package: `com.honey22062009.voiceagent`
- Minimum Android: 10 (API 29)
- Compile SDK: 37.1; target SDK: 36
- UI: pitch-black, minimal tablet-friendly chat interface
- Assistant: hybrid, with local offline basics and an optional online chat endpoint

## Features in this build

- Chat-style assistant interface with Hybrid and Offline modes.
- Offline replies for greetings, time, date, basic arithmetic, and help.
- Tap-to-talk using the Android speech recognition service. On-device recognition is selected when the device provides it; Android's default recognizer is used otherwise.
- Optional text-to-speech replies.
- Optional OpenAI-compatible Chat Completions endpoint configuration.
- API key stored encrypted using Android Keystore.
- HTTPS required for online AI requests.
- Conversation messages are kept in memory only and are not persisted to the app database.
- Microphone permission is requested only when the microphone button is tapped.
- No background microphone service, device-owner provisioning, or automatic high-impact device actions.

## Configure online AI

1. Open the app and tap the settings icon.
2. Enter an HTTPS base URL for an OpenAI-compatible `/chat/completions` API.
3. Enter the model name and your provider's API key.
4. Save, then select Hybrid mode.

Online provider usage may incur charges under that provider's terms. The app sends chat messages to the configured endpoint when Hybrid mode is selected and a key is saved. Select Offline mode to prevent online AI requests.

## Offline behaviour

Offline mode supports basic greetings, current date/time, simple arithmetic, and feature help. Open-ended conversational answers require a working online endpoint. Speech recognition may depend on the installed Android recognizer; on-device recognition is used when available, while some devices may require a network connection for speech-to-text.

## Build an APK from GitHub Actions

1. Open the repository's **Actions** tab.
2. Select **Android APK Build**.
3. Tap **Run workflow** and confirm.
4. When the workflow succeeds, open the run and download the `VoiceAgent-debug-apk` artifact.
5. Extract the ZIP and install `app-debug.apk` on your Android device.

The APK is a debug-signed personal build. Because GitHub-hosted runners are temporary, each run may use a different debug signing key; a later debug build may require uninstalling the previous build first. Do not store sensitive production signing keys in the public repository.

## Developer build

Requirements: JDK 17, Android SDK Platform 37.1, Build Tools 37.0.0.

```bash
./gradlew :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

## Verification status

The project is built in GitHub Actions. A successful workflow run is required before treating any APK as installable. Device-specific microphone, speech recognition, and Android 16 behaviour still require on-device testing.
