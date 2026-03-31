# AI Music Application

> 🎵 A modern Android music experience combining AI-assisted playlist generation, local playback, and YouTube integration.

---

## ✨ Product Snapshot

AI Music Application is a portfolio-grade Android app built in Java that blends intelligent music discovery with a polished playback experience.  
It demonstrates production-style architecture decisions, secure API key handling, and a multi-screen UX flow suitable for enterprise portfolio presentation.

## 🚀 Core Features

- 🤖 AI playlist generation workflow
- 🎧 Local audio playback with ExoPlayer
- 📺 YouTube playlist browsing and playback screens
- 🗂️ Playlist and song list management UI
- 🖌️ Custom visual styling with modern gradient/card design
- 🔐 API keys loaded from `local.properties` via `BuildConfig` (not hardcoded)

## 🧰 Tech Stack

- **Language:** Java
- **Platform:** Android
- **UI:** XML layouts + Material components
- **Media Engine:** ExoPlayer (`com.google.android.exoplayer:exoplayer:2.19.1`)
- **Networking:** OkHttp (`com.squareup.okhttp3:okhttp:4.10.0`)
- **AI Integration:** Gemini API key via `BuildConfig.GEMINI_API_KEY`
- **YouTube Integration:** YouTube API key via `BuildConfig.YOUTUBE_API_KEY`

## 🏗️ Project Structure

```text
app/src/main/
  java/com/example/aimusicapp/
    MainActivity.java
    activities/
      AIPlaylistActivity.java
      PlayerActivity.java
      PlaylistActivity.java
      YouTubePlayerActivity.java
      YouTubePlaylistActivity.java
    adapter/
      SongAdapter.java
      YouTubeSongAdapter.java
    model/
      Song.java
      YouTubeSong.java
  res/
    layout/
    drawable/
    values/
```

## ⚙️ Setup Instructions

### 1) Prerequisites

- Android Studio (latest stable recommended)
- Android SDK (minSdk 24+)
- JDK 11
- Gemini API key
- YouTube API key

### 2) Local Secrets Configuration

Create/update `local.properties`:

```properties
sdk.dir=C\:\\Users\\<YourUser>\\AppData\\Local\\Android\\Sdk
GEMINI_API_KEY=YOUR_GEMINI_KEY
YOUTUBE_API_KEY=YOUR_YOUTUBE_KEY
```

The app reads keys through generated `BuildConfig` fields in `app/build.gradle.kts`.

### 3) Run the App

1. Open project in Android Studio
2. Sync Gradle
3. Build and run on emulator/device
4. Explore AI playlist and playback flows

## 🔐 Security & Repository Hygiene

- Sensitive files are excluded from source control via `.gitignore`
- `local.properties` remains local-only
- Signing artifacts and common secret files are ignored (`*.jks`, `*.keystore`, `.env*`, key/cert files)
- Recommended production hardening: route AI/provider calls through your backend service

## 🏢 Enterprise Portfolio Value

This project demonstrates:

- End-to-end Android feature delivery across multiple app flows
- Integration of external AI and media APIs with secure key loading
- Scalable app organization (`activities`, `adapter`, `model`)
- UX-focused interface design for a consumer media app

---

## 📄 License

This repository is intended for educational and portfolio use.
