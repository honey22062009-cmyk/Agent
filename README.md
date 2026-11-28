# VoiceAgent

A personal Android assistant for a Samsung Galaxy Tab A9+ and compatible Android devices.

## Current build

- App version: 0.3.0
- Package: `com.honey22062009.voiceagent`
- Minimum Android: 10 (API 29)
- Compile SDK: 37.1; target SDK: 36
- UI: pitch-black, minimal tablet-friendly chat interface
- Assistant: Hybrid online chat plus deterministic local device commands

## Device commands in this build

Commands are interpreted on the device before they are sent to online AI.

- `open YouTube`, `open Chrome`, `open Calculator`: resolve a visible launcher app by its label and open it.
- `open Wi-Fi`, `open Bluetooth`, `open Display`, `open Sound`, `open Settings`: open the relevant Android settings screen or panel.
- `set volume to 50%`: adjust media volume and show Android's volume UI.
- `set brightness to 60%`: Android first asks for the special Modify system settings access; after granting it, repeat the command.
- `install WhatsApp`: open a Google Play search for that app; the user reviews and installs it in Play.
- `uninstall WhatsApp`: VoiceAgent asks for an in-app confirmation, then Android displays its own uninstall confirmation. Nothing is removed before both confirmations.

Android retains final control of app installation, uninstallation, Wi-Fi and Bluetooth controls, and special settings access. System apps and apps without launcher activities may not be available through the app-name resolver.

## Voice and chat

- Hybrid and Offline modes.
- Tap-to-talk using Android SpeechRecognizer. On-device recognition is used when available; other installed speech services may need network access.
- Optional text-to-speech replies.
- Optional OpenAI-compatible Chat Completions endpoint configuration.
- API key encrypted using Android Keystore.
- Chat messages remain in memory and are not written to the database.

## Permission design

The Access panel lists the permissions and system approvals used by the app.

- Microphone: runtime permission is requested when the user taps the microphone or grants it from Access.
- Brightness: special Modify system settings access is opened only when a brightness command is issued.
- Uninstall: normal request permission plus two user confirmations, including Android's system prompt.
- App launching: a narrow launcher-intent visibility declaration is used. The app does not request broad visibility of every installed package.
- No background microphone service or hidden recording is enabled.

## Hybrid AI connection

1. Open VoiceAgent Settings.
2. Enter an HTTPS base URL for an OpenAI-compatible `/chat/completions` API.
3. Enter the model name and API key.
4. Save and use Hybrid mode.

Without a configured endpoint and API key, open-ended Hybrid chat cannot work. Local device commands still work without online AI. Online provider usage may incur charges under that provider's terms. Requests are sent directly to the endpoint configured by the user.

## Background automation limits

This build does not run as an always-listening or autonomous background agent. Android limits background microphone access and starts of microphone foreground services. Future scheduled routines must be explicitly configured by the user, and background microphone use would require a visible foreground notification and additional Android permissions.

## Build an APK from GitHub Actions

1. Open the repository's **Actions** tab.
2. Select **Android APK Build**.
3. Tap **Run workflow** and confirm.
4. When the workflow succeeds, open the run and download the `VoiceAgent-debug-apk` artifact.
5. Extract the ZIP and install `app-debug.apk`.

This is a debug-signed personal build. Debug signing keys can change between hosted runners, so a later debug build may require uninstalling the prior debug build first. Do not store production signing keys in the repository.

## Developer build

Requirements: JDK 17, Android SDK Platform 37.1, Build Tools 37.0.0.

```bash
./gradlew :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

## Verification

A successful GitHub Actions run confirms that the APK compiles and packages. Microphone, speech recognition, settings panels, and app matching still need to be tested on the physical Samsung tablet.
