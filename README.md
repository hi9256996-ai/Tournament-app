# ARENA X — Android Tournament App Starter

This is a native Android Kotlin + Jetpack Compose starter project.

## Open and run
1. Install Android Studio (latest stable).
2. Extract this ZIP.
3. In Android Studio choose **Open** and select the `ArenaX_Android_Project` folder.
4. Let Gradle sync finish.
5. Run on an Android emulator or connected Android phone.

## Included in this starter
- Native Android app shell and premium dark esports visual style
- Home, Matches, Leaderboard and Profile tabs
- Demo tournament cards
- Demo registration state
- Admin preview switch
- Create-match form
- Android system photo picker for selecting a thumbnail

## Important limitations
This is a runnable starter/demo, not a production tournament service.
- The Admin switch is only a local preview toggle, NOT secure admin authentication.
- Match and registration data are in memory and reset when the app restarts.
- Gallery selection is included, but cloud image upload is not connected.
- Firebase Authentication, Firestore, Storage, notifications, real leaderboard, payments and secure admin authorization still need configuration and implementation.
- Do not collect entry fees or publish real prizes through this demo until you have appropriate rules, safeguards, and verified backend authorization.

## About Google AI Studio
Google AI Studio Build mode primarily builds web applications. It does not directly compile this native Kotlin project into an APK. Use Android Studio to build and run this project. You can also give the source files to an AI coding assistant to extend them.
