# SARA AI — Android Voice Assistant

**SARA AI** is a modern hands-free AI voice assistant built for Android using Kotlin, Jetpack Compose, Material 3, and Gemini AI intelligence.

---

## Key Features

- **Hands-Free AI Intelligence**: Powered by Gemini models for intent understanding and natural conversation in English, Hindi, and Hinglish.
- **Speech Recognition & TTS**: Voice capture via Android `SpeechRecognizer` with real-time waveform animation and clear male voice synthesis (`TextToSpeech`).
- **Structured Device Control**: `CommandRouter` translates natural language requests into safe Android intent actions:
  - `OPEN_APP`: Launch YouTube, Chrome, WhatsApp, Camera, Maps, etc. with installed package resolution.
  - `WEB_SEARCH`: Web search for queries.
  - `YOUTUBE_SEARCH`: Direct search on YouTube.
  - `GO_HOME`, `GO_BACK`, `OPEN_RECENTS`: System navigation (via Accessibility helper when enabled).
  - `OPEN_SETTINGS`, `WIFI_SETTINGS`, `BLUETOOTH_SETTINGS`: System settings panels.
  - `VOLUME_CONTROL`: Precise media volume adjustment via `AudioManager`.
  - `CALL_CONTACT`, `SEND_MESSAGE`: Quick phone and SMS intent opening.
- **Local Persistence**: Conversation history saved locally using Room Database with action badges and replay/copy options.
- **Futuristic UI**: High-contrast dark void theme (`#0B0E14`), glowing animated AI Orb, glassmorphism cards, and quick action command chips.
- **Accessibility Integration**: Optional `SaraAccessibilityService` for global navigation actions (Home/Back/Recents) with user consent.

---

## Supported Voice Commands (English, Hindi & Hinglish)

- *"Hey SARA, open YouTube"*
- *"Chrome खोलो"*
- *"Search YouTube for AI news"*
- *"Go Home"* / *"Home screen पर जाओ"*
- *"Go Back"*
- *"Show recent apps"*
- *"Bluetooth settings खोलो"*
- *"Set volume to 50 percent"*
- *"What time is it?"* / *"समय क्या हुआ है?"*
- *"What's the weather?"* / *"आज मौसम कैसा है?"*
- *"Tell me a joke"* / *"एक joke बताओ"*

---

## Project Structure

```
app/src/main/java/com/example/
├── MainActivity.kt                  // Entry point with NavHost routing
├── saraai/
│   ├── accessibility/
│   │   └── SaraAccessibilityService.kt // Helper for Home/Back/Recents global actions
│   ├── ai/
│   │   └── GeminiAiService.kt       // Direct REST call to Gemini 3.5 Flash
│   ├── commands/
│   │   ├── Command.kt              // Action types & models
│   │   └── CommandRouter.kt        // Intent executor & local language parser
│   ├── data/
│   │   ├── ConversationEntity.kt   // Room DB table
│   │   ├── ConversationDao.kt      // DAO queries
│   │   ├── AppDatabase.kt          // Room Database
│   │   └── ConversationRepository.kt // Repository layer
│   ├── ui/
│   │   ├── settings/
│   │   │   └── SettingsScreen.kt   // Gemini API & Accessibility setup guide
│   │   └── voice/
│   │       ├── MainScreen.kt       // Futuristic home UI with conversation list
│   │       ├── SaraOrb.kt          // Glowing animated voice orb & wave canvas
│   │       └── VoiceAssistantViewModel.kt // Core MVVM StateFlow manager
│   └── voice/
│       ├── SpeechRecognizerManager.kt // SpeechToText listener
│       └── TtsManager.kt              // TextToSpeech engine
└── ui/theme/                        // Futuristic M3 Dark Theme & Colors
```

---

## Configuring the Gemini API Key

1. SARA AI reads the API key via `BuildConfig.GEMINI_API_KEY`.
2. To configure your key, add `GEMINI_API_KEY=YOUR_ACTUAL_KEY` in the **Secrets Panel** in Google AI Studio or your local environment `.env` file.
3. If no key is set, SARA AI gracefully falls back to local command routing and informs you via voice.

---

## Accessibility Service Guide

Commands like "Go Back" or "Show Recent Apps" require system-level privileges. 
- SARA AI includes `SaraAccessibilityService` which is **strictly optional**.
- To enable it, navigate to **Settings** inside SARA AI and tap **"Open Accessibility Settings"**, then toggle **SARA AI Helper Service**.
- It is **never enabled automatically** and performs **no hidden background tasks**.

---

## Verification & Compilation

Run the compile tool to verify the build:
```bash
compile_applet
```
