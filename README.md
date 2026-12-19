# DualSaver

AMOLED Jetpack Compose Android downloader for YouTube (`youtube.com`, `youtu.be`, Shorts) and Facebook (`facebook.com`, `fb.watch`, Reels) powered by `youtubedl-android` (`0.18.1`) and FFmpeg.

**Created by Durvish**

## Features
- **Formats & Quality**: `Best MP4`, `1080p`, `720p`, `480p`, and `MP3` audio extraction (`--audio-quality 0`).
- **Share Sheet Integration**: Share links directly from the YouTube or Facebook Android apps (`ACTION_SEND`).
- **Live Progress & Cancel**: Real-time `%` progress, ETA countdown, and process cancellation via `destroyProcessById`.
- **In-App Engine Updater**: Update `yt-dlp` on the `STABLE` channel without rebuilding the APK.
- **cookies.txt Support**: Import `cookies.txt` via Android Storage Access Framework for private/restricted videos.
- **Recent Downloads**: Lists files saved in `Downloads/DualSaver` with tap-to-open via `FileProvider`.

## Building
```bash
./gradlew assembleDebug
```
The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`, and GitHub Actions automatically builds and uploads it on pushes to `main` or manual `workflow_dispatch`.
