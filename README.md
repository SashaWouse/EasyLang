# EasyLang

is an Android app built with Kotlin + Jetpack Compose that uses Google Gemini Vision to scan real-world objects, name them, translate them into your target language, and help you remember them through spaced repetition review.

### Features

📷 Scan objects with CameraX and Gemini Vision API
🌐 Instant translation into your chosen language
🗣 IPA & example sentences for pronunciation help
💾 Save vocabulary to a local Room database
⏳ Spaced repetition review system (SM-2 algorithm)
📴 Offline fallback via ML Kit for basic object labeling

### Tech Stack
1. Kotlin
2. Jetpack Compose (Material 3)
5. CameraX (image capture/stream)
6. Google AI SDK (Gemini) for multimodal vision + text
7. Room for local storage
8. Coroutines (suspend calls)
9. [Animated NavBar](https://github.com/exyte/AndroidAnimatedNavigationBar)
