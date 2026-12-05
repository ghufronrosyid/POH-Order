# POH Order Admin

Android admin app (Kotlin, Jetpack Compose) for managing store orders. It talks to the order backend at https://order.mazpoh.site.

## Features

- Admin login with encrypted session cookie (Android Keystore, AES-256-GCM)
- Order list with polling every 45 seconds while the app is open
- Order alerts, receipt printing, CSV export
- Push notifications for new orders via Firebase Cloud Messaging (setup: `docs/FCM_SETUP.md`)
- Image upload with validation and automatic compression

## Requirements

- Android Studio (recent stable)
- JDK 17 or newer
- Android SDK matching `compileSdk` in `app/build.gradle.kts`

## Build

1. Copy `.env.example` to `.env` and fill in the values. Never commit `.env`.
2. Open the project in Android Studio and sync Gradle, or run:

```
./gradlew assembleDebug
```

3. Run unit tests:

```
./gradlew test
```

## Release signing

Keep your upload key (`*.jks`, `*.keystore`) outside the repo or in an ignored path. Both extensions are listed in `.gitignore`.

## Project layout

- `app/src/main/java/com/example/data` - models, Retrofit API service, repository, cookie jar
- `app/src/main/java/com/example/ui` - Compose screens, components, theme
- `app/src/main/java/com/example/viewmodel` - app state
- `app/src/main/java/com/example/util` - helpers (coordinates, printing, notifications)
