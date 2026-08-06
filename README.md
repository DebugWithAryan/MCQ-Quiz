# Mcq Quiz

An Android MCQ quiz app built with Jetpack Compose, Clean Architecture, and Gradle product flavors.

## Features

- Fetches 10 questions from a remote JSON API on launch
- Splash screen with loading indicator while questions prepare
- Interactive quiz flow with answer reveal and 2-second auto-advance
- Skip questions via button or swipe-right gesture
- Consecutive answer streak tracking with animated fire badge at 3+
- Results screen with score ring, stats, and restart
- Screen transition animations and question change animations

## Architecture

The project follows Clean Architecture with three layers:

```
app/src/main/java/com/mcqquiz/app/
├── data/           Remote API, DTOs, mappers, repository impl
├── domain/         Models, repository contracts, use cases
├── di/             Hilt modules (network, repository)
└── presentation/   Compose UI, ViewModels, navigation, theme
```

| Layer | Responsibility |
|-------|----------------|
| **Data** | Retrofit API service, JSON parsing, `QuizRepositoryImpl` |
| **Domain** | `Question` model, `QuizRepository`, `GetQuestionsUseCase` |
| **Presentation** | Screens, `QuizViewModel`, UI state, navigation |

## Tech Stack

- Kotlin 2.0 + Jetpack Compose (Material 3)
- Hilt for dependency injection
- Retrofit + kotlinx.serialization for API
- Navigation Compose with animated transitions
- Coroutines + StateFlow for state management

## Gradle Flavors

| Flavor | Application ID | Splash Delay |
|--------|---------------|--------------|
| `dev`  | `com.mcqquiz.app.dev` | 800ms |
| `prod` | `com.mcqquiz.app` | 1500ms |

Both flavors use the same questions API URL configured via `BuildConfig.QUESTIONS_URL`.

## Build & Run

```bash
./gradlew :app:assembleDevDebug
./gradlew :app:assembleProdDebug
./gradlew :app:assembleProdRelease
```

Open the project in Android Studio and run the `devDebug` or `prodDebug` variant.

## Quiz Flow

1. **Splash** — Loads questions from API, shows loading indicator
2. **Quiz** — 10 questions with 4 options each
   - Tap an option → reveals correct/incorrect → auto-advances after 2s
   - Skip button or swipe right → advances immediately
   - Streak badge tracks consecutive correct answers (lights up at 3+)
3. **Results** — Score summary with correct/total, skipped count, longest streak
4. **Restart** — Resets all counters and returns to question 1

## Implementation Phases

| Phase | Scope |
|-------|-------|
| 1 | Project setup, Gradle flavors, domain + data layers |
| 2 | Splash screen, navigation, quiz ViewModel, question UI |
| 3 | Answer reveal, 2s auto-advance, skip tracking |
| 4 | Streak logic with animated fire badge |
| 5 | Results screen with score ring and restart |
| 6 | Swipe gestures, screen animations, README |

## API

Questions are loaded from:

```
https://gist.githubusercontent.com/dr-samrat/53846277a8fcb034e482906ccc0d12b2/raw
```

## Accessibility

- Semantic content descriptions on all interactive elements
- Score and progress announced via accessibility labels
- Material components with proper touch targets

## Requirements

- Android SDK 26+ (minSdk 26, targetSdk 35)
- JDK 17
- Android Studio Ladybug or later
