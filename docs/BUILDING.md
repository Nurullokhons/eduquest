# Building EduQuest

## Requirements
- Android Studio with Android SDK Platform 35
- JDK 17
- Gradle 8.9 (Android Gradle Plugin 8.7.3)

## Run
1. Clone the repository.
2. Open the project folder in Android Studio.
3. Allow Gradle sync to finish.
4. Run the `app` configuration on an Android phone, tablet or Android TV emulator/device.

## First prototype
The app opens the first interactive scene: **Алифбо → Саҳифаи 14 → Мактаби ман**. The current scene uses a local classroom background and simple touch/focus-friendly controls. It is an early prototype, not the complete lesson.

The GitHub Actions workflow builds a debug APK and stores it as a workflow artifact.
