# FrameTV

A premium art display app for Android TV / Google TV that transforms any television into a digital picture frame.

## Download

Install the app on your Android TV or emulator:

- **[Download FrameTV.apk](https://github.com/egecan12/AndroidTV-ArtFrame-App/raw/main/releases/FrameTV.apk)** — copy this APK to your TV (e.g. via USB or cloud) and install.

If the link above returns 404, the APK has not been added to the `releases/` folder yet. Build the app in Android Studio, copy `app/build/outputs/apk/debug/app-debug.apk` to `releases/FrameTV.apk`, then commit and push.

Displays high-resolution artworks one at a time, surrounded by a configurable mat border (passepartout), creating the illusion of a framed museum print on the wall.

## Features

- **Art Display Mode** — Single artwork centered with configurable white/cream mat border
- **Slideshow** — Automatic art rotation with smooth fade transitions
- **Burn-in Protection** — Subtle periodic pixel shifting to protect screens
- **TV Remote Controls** — D-pad navigation, OK for menu, Back to dismiss
- **Settings Panel** — Mat color, thickness, background, shadow, slideshow interval, overlays
- **Info Overlays** — Optional artwork title/artist and clock display

## Requirements

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 35
- Min SDK 26 (Android 8.0)

## Setup

1. Open the project in Android Studio
2. Sync Gradle
3. Run on an Android TV emulator or device

### Adding Real Artwork

The project includes gradient placeholder drawables. To use actual paintings:

```bash
chmod +x scripts/download_sample_art.sh
./scripts/download_sample_art.sh
```

This downloads public domain artworks from Wikimedia Commons. Then replace the drawable references in `BundledArtworkRepository` with the actual image files.

## Architecture

```
com.frametv.app
├── data/
│   ├── model/          # Artwork, DisplaySettings
│   ├── repository/     # ArtworkRepository interface + BundledArtworkRepository
│   └── preferences/    # SettingsDataStore (DataStore Preferences)
├── ui/
│   ├── display/        # ArtDisplayScreen + ViewModel
│   ├── settings/       # SettingsPanel composable
│   ├── components/     # FramedArtwork, QuickMenu, overlays
│   └── theme/          # Colors, typography
├── engine/
│   ├── slideshow/      # SlideshowController
│   └── burnin/         # BurnInProtectionController
├── di/                 # Hilt DI module
├── FrameTVApp.kt       # Application class
└── MainActivity.kt     # Entry point
```

## Remote Controls

| Key | Action |
|-----|--------|
| OK / Center | Toggle quick menu |
| Left / Right | Previous / Next artwork (when menu hidden) |
| Back | Dismiss menu or settings |
| D-pad | Navigate menu / settings buttons |

## Platform Notes

- This app **cannot** replicate Samsung's system-level Art Mode. Samsung controls brightness sensors, OLED pixel management, and wake/sleep at the OS level.
- `KEEP_SCREEN_ON` prevents the TV from sleeping while the app is in the foreground.
- Android TV `DreamService` (screensaver) can be implemented using the same composables, but Google TV devices often override Daydream with their own ambient mode.
- No standard API exists for ambient light sensor access from third-party apps on most TV manufacturers.

## Tech Stack

- Kotlin
- Jetpack Compose for TV (`tv-material`, `tv-foundation`)
- Coil (image loading)
- Hilt (dependency injection)
- DataStore Preferences (settings persistence)
- MVVM architecture
