# DARKX TECH — Video Downloader
**Developed by MrX Developer**

Native Android (Kotlin, XML, MVVM) app with a cyber-tech dark UI. Everything runs on-device; no backend.

## What it does (and doesn't)
- **TikTok links** → preview (author, caption, thumbnail) via TikTok's documented **oEmbed** endpoint. TikTok exposes no public API for video files, so no file is fetched from TikTok pages and no restrictions are bypassed.
- **Direct `https` video links** you're authorized to download → validated with a HEAD request (`video/*` only), then downloaded with **Android DownloadManager** to `Downloads/DARKX/`.
- Clipboard link detection, live progress, library with play / share / delete / retry, Wi-Fi-only option.
- Files are named `dx_<8 random chars>.<ext>`; the extension comes from the server's real MIME type.
- Pause/resume: DownloadManager has no public pause API; it auto-resumes after connectivity loss. Cancel and Retry are provided.

## Build
Open in Android Studio (JDK 17) and run, or: `gradle assembleDebug`.
(Android Studio generates the Gradle wrapper; run `gradle wrapper --gradle-version 8.9` to commit one.)

## Install
Download the APK from **Releases**, allow "install unknown apps", open the file.

## CI/CD
`.github/workflows/android.yml` builds, tests, lints and uploads a debug APK on every push/PR. Pushing a tag like `v1.0.0` builds a **signed release APK** and publishes a GitHub Release.

Repository secrets (Settings → Secrets → Actions): `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
Create the keystore with `keytool -genkey -v -keystore darkx.jks -alias darkx -keyalg RSA -keysize 2048 -validity 10000`, then `base64 -w0 darkx.jks`.

Version name comes from the tag; version code from the run number. Application ID: `com.darkxtech.tiktokdl`.

## Structure
`ui/` screens + ViewModel · `data/` repository, DownloadManager wrapper, history store · `util/` file naming, URL checks.

## Legal
Only download content you own or have permission to save. Not affiliated with TikTok. MIT License.

© DARKX TECH — Developed by MrX Developer
