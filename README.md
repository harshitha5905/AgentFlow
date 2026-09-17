# Android AI Assistant

A clean, modern Android application built with Kotlin that connects to an AI Chat API (OpenAI compatible).

## Features
- **Clean Chat UI**: Uses `ViewBinding` and `ConstraintLayout` for a responsive interface.
- **Retrofit Integration**: Robust networking with `Retrofit` and `Gson`.
- **Coroutines**: Asynchronous API calls to keep the UI smooth.
- **Secure Configuration**: API keys are handled via `local.properties` and `BuildConfig` to prevent accidental exposure.
- **Error Handling**: Includes loading indicators, empty input validation, and network error reporting.

## Setup
1. Clone the repository.
2. Open `local.properties` in the root folder.
3. Add your API key: `AI_API_KEY=your_key_here`.
4. Build and Run.

## Tech Stack
- Kotlin
- Retrofit 2
- Kotlin Coroutines
- ViewBinding
- Material Design 3
