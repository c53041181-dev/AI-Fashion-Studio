# AI Fashion Studio

Android application prototype built with Kotlin and Jetpack Compose.

## Current features (v0.2.0)
- Russian, English and Chinese interface labels
- Home dashboard and bottom navigation
- Photo selection from the device
- Manual clothing-item overlay represented by emoji icons; drag, scale and rotate controls
- Preference-based outfit suggestions (no AI service required)
- Clothing catalog, color palette page and session gallery

## Important limitations
This version is a free, offline-first manual prototype. Clothing icons are visual placeholders, not realistic garment cut-outs or AI virtual try-on. The gallery currently stores look descriptions for the current app session, not exported photos. Realistic garment segmentation, image rendering and persistent photo export are future development tasks.

## Build
Open `AI_Fashion_Studio` in Android Studio and run the `app` configuration, or use the GitHub Actions workflow in `.github/workflows/build-apk.yml`.
