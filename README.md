# AI Fashion Studio — Android starter

Android app prototype built with Kotlin and Jetpack Compose.

Included: photo picker, pose presets, outfit presets, prompt field, Russian/English/Simplified Chinese UI.

Important: image generation / virtual try-on is not yet connected. The Generate button currently reports that an AI provider is required. Do not treat this prototype as a working AI image editor.

## Build APK
The GitHub Actions workflow `.github/workflows/build-apk.yml` builds a debug APK:
1. Upload this project to a GitHub repository.
2. Open Actions → Build Android APK → Run workflow.
3. Download the `AI-Fashion-Studio-debug-apk` artifact.

Alternatively, open in Android Studio and choose Build → Build APK(s).

Do not put AI provider secret keys in the APK. Add a secure HTTPS backend before connecting a cloud image-generation provider.
