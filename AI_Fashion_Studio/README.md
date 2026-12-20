# AI Fashion Studio 0.4.0

Android prototype built with Kotlin and Jetpack Compose.

## Included
- Russian, English and Chinese language selector.
- Photo selection from the device.
- Two manual fitting modes: one item or a multi-item outfit.
- Separate clothing layers that can be selected and removed.
- Touch gestures on each layer: drag to move, pinch to scale, and rotate with two fingers.
- Per-item reset and clear-all controls.
- Local stylist suggestions, clothing catalog and color palettes.
- No paid API or cloud AI dependency.

## Current limitations
This is still a manual prototype, not realistic AI virtual try-on. Clothing pieces are represented by emoji placeholders, not transparent garment images. The stylist uses simple local rules and does not analyze the photo or body shape. The gallery currently stores look descriptions in app memory for the current session; persistent gallery storage and saving rendered images to the phone are not implemented yet.

## Build
Use the GitHub Actions workflow at `.github/workflows/build-apk.yml`. It installs Gradle 8.9 and runs `gradle assembleDebug` from `AI_Fashion_Studio`. The APK is uploaded as the `AI-Fashion-Studio-APK` artifact.
