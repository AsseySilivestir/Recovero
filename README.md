# Recovero

Android file & SMS recovery app — Java, Material 3, minSdk 26, targetSdk 34.

## Categories

| Category | Source | What you get |
|---|---|---|
| Images | `MediaStore.Images` | JPG / PNG / WEBP / GIF |
| Documents | `MediaStore.Files` filtered | PDF / DOC / DOCX / XLS / XLSX / PPT / PPTX / TXT / CSV / RTF |
| Apps (APK) | `PackageManager.getInstalledPackages()` | Source APK of every installed app |
| SMS | `content://sms/` | Inbox + sent, exported as JSON |
| Videos | `MediaStore.Video` | MP4 / 3GP / MKV |
| Audio | `MediaStore.Audio` | MP3 / M4A / OGG / WAV |

## Build

```bash
# 1. Set your Android SDK path
echo "sdk.dir=/path/to/your/Android/Sdk" > local.properties

# 2. Build with Gradle wrapper (or open in Android Studio)
./gradlew assembleDebug

# 3. APK output
ls app/build/outputs/apk/debug/app-debug.apk
```

Or open the project folder in Android Studio and click Run.

## Install on phone

1. Transfer `app-debug.apk` to your phone
2. Allow "Install unknown apps" for your file manager
3. Tap APK, install, grant requested permissions
4. Pick a category → Scan → Select items → Recover Selected
5. Recovered files land in `Android/data/com.recovero.app/files/Recovered/<category>/`

## Honest scope

This app scans MediaStore, the SMS provider, and PackageManager for **existing** files that are hard to locate manually. **Truly deleted files cannot be recovered without root access** — Android's security model prevents apps from reading freed storage blocks. For actual deleted-file recovery on a rooted device, use `dd` + `photorec` from a TWRP recovery shell.

## Tech stack

- Java 17
- Android Gradle Plugin 8.2.2
- Gradle 8.5
- AndroidX AppCompat 1.6.1
- Material Components 1.11.0
- RecyclerView + ConstraintLayout
- minSdk 26 (Android 8.0), targetSdk 34 (Android 14)
