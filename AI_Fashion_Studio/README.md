# AI Fashion Studio 0.3.0

Android prototype built with Kotlin and Jetpack Compose.

## Included
- Russian, English and Chinese language selector (some catalog/style copy is currently Russian-first).
- Photo selection from the device.
- Manual try-on canvas with a movable clothing placeholder and size/rotation controls.
- Stylist page that displays the selected photo as the fitting reference.
- Five outfit ideas generated from the selected style, occasion and fit preference; no paid API or cloud AI is used.
- Clothing catalog, color palette page and session-only look list.

## Current limitations
This is still a manual prototype, not realistic AI virtual try-on. Clothing pieces are represented by icons/placeholders rather than transparent garment cut-outs. The stylist uses simple local rules and does not analyze body shape, face, skin tone or the pixels in the photo. The gallery stores descriptions in app memory for the current session, not rendered photos in the phone gallery.

## Build
Use the GitHub Actions workflow at `.github/workflows/build-apk.yml`. It installs Gradle 8.9 and runs `gradle assembleDebug` from `AI_Fashion_Studio`. The APK is uploaded as the `AI-Fashion-Studio-APK` artifact.
