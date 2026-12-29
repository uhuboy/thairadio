# คลื่นไทย (Thai Radio)

Modern Android live radio streaming app built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **AndroidX Media3 (ExoPlayer)**. Based on the station catalog from [uhuboy/thai-radio](https://github.com/uhuboy/thai-radio), rewritten with an updated studio interface, offline station artwork, favorites, recently played history, and a sleep timer.

## Features

- **104 Live Thai Radio Stations**: Popular Bangkok stations (COOL Fahrenheit, Green Wave 106.5, FLEX 104.5, EFM 94.0), Lukthung, News/Talk, MCOT & Radio Thailand regional stations, and online streams.
- **Broad Format Support**: Streams **MP3**, **AAC**, and **HLS (`.m3u8`)** via `ExoPlayer` backed by `OkHttpDataSource`.
- **Background Playback & Media Controls**: `MediaSessionService` (`mediaPlayback` foreground service) with audio focus handling, headphone disconnect pause (`handleAudioBecomingNoisy`), network wake lock, and lock-screen/notification controls.
- **Bundled Offline Station Logos**: All 104 station icons are optimized (220×220 max PNG) and packaged in `app/src/main/assets/station_logos/` for instant offline loading in station cards, the mini-player, and system media notifications.
- **Search & Category Filtering**: Real-time search by station name, frequency, category, or stream format, plus quick filter chips (`ทั้งหมด`, `ยอดนิยม`, `ลูกทุ่ง`, `ข่าว/ทอล์ก`, `ภูมิภาค`, `ออนไลน์`, `HLS`).
- **Favorites & Recently Played**: Locally persisted with Jetpack **DataStore Preferences**.
- **Now Playing Sheet & Sleep Timer**: Expandable modal player with animated equalizer, pulsing broadcast rings, transport controls (Previous / Play-Pause / Next / Stop / Retry), and auto-stop sleep timer (`15`, `30`, or `60` minutes).
- **Adaptive & Thai-Ready UI**: Custom deep-teal, jade, and mint theme with light and dark modes, bundled `Prompt` and `Noto Sans Thai` fonts, bottom `NavigationBar` on phones, and `NavigationRail` on larger screens (`>= 700.dp`).

## Tech Stack

- **Package / Application ID**: `com.voidfullstack.thairadio`
- **Language & UI**: Kotlin, Jetpack Compose, Material 3, Edge-to-Edge
- **Architecture**: MVVM (`RadioViewModel` + `StateFlow` + `RadioPreferencesRepository`)
- **Media & Streaming**: AndroidX Media3 `1.5.1` (`media3-exoplayer`, `media3-exoplayer-hls`, `media3-session`, `media3-datasource-okhttp`, `media3-common`) + OkHttp
- **Images & Persistence**: Coil `2.7.0` (loads local `file:///android_asset/` logos), DataStore Preferences
- **SDK Targets**: `minSdk 24`, `compileSdk 37`, `targetSdk 37`

## Project Structure

```text
app/src/main/
├── assets/
│   └── station_logos/                  # 104 bundled station logos (st_001.png .. st_104.png)
├── java/com/voidfullstack/thairadio/
│   ├── MainActivity.kt                 # Edge-to-edge activity hosting ThaiRadioApp
│   ├── data/
│   │   ├── RadioPreferencesRepository.kt  # DataStore for favorites & recents
│   │   └── ThaiRadioCatalog.kt         # 104 station definitions & categories
│   ├── model/
│   │   └── Station.kt                  # Station, filters, tabs, PlaybackStatus
│   ├── service/
│   │   └── RadioService.kt             # Media3 MediaSessionService + ExoPlayer
│   └── ui/
│       ├── RadioViewModel.kt           # MediaController bridge, filters, sleep timer
│       ├── ThaiRadioApp.kt             # Adaptive Explore & Favorites screens
│       ├── components/
│       │   ├── NowPlayingSheet.kt      # Expanded player & sleep timer sheet
│       │   └── RadioComponents.kt      # Hero banner, StationCard, MiniPlayerBar, equalizer
│       └── theme/
│           ├── Color.kt
│           ├── Theme.kt
│           └── Type.kt                 # Prompt + Noto Sans Thai typography
└── res/
    ├── drawable/                       # Hero banner, placeholder, empty state & launcher art
    ├── font/                           # prompt.ttf, noto_sans_thai.ttf
    └── values/                         # Localized Thai strings & app themes
```

## Permissions

Declared in `app/src/main/AndroidManifest.xml`:

- `INTERNET` / `ACCESS_NETWORK_STATE` — audio streaming and connectivity checks
- `WAKE_LOCK` — keeps streaming active when the screen turns off (`C.WAKE_MODE_NETWORK`)
- `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_MEDIA_PLAYBACK` — background media playback service
- `POST_NOTIFICATIONS` — media playback notification controls on Android 13+ (requested gently on first playback)

## Getting Started

1. Clone this repository and open it in **Android Studio** (or build via CLI).
2. Ensure JDK 11+ and Android SDK matching `compileSdk 37` are configured.
3. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
4. Install and run on a device or emulator running Android 7.0 (API 24) or higher with an internet connection for live audio streams.

## Credits

- Original station list and concept: [uhuboy/thai-radio](https://github.com/uhuboy/thai-radio)
