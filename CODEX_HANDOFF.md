# Prompt Arrange Handoff

Last updated: 2026-06-01

## Current Status

- Android Compose app builds successfully.
- Guest Mode works and keeps offline behavior.
- Firebase Android app is registered with package `com.aistudio.promptarranger.xqpdzl`.
- `app/google-services.json` exists and matches the app package.
- Firebase SDK setup is added:
  - Google Services Gradle plugin `4.4.4`
  - Firebase BoM `34.14.0`
  - Firebase Analytics
  - Firebase Auth
  - Firebase Firestore
- Blue-white app background and readable theme colors are applied.
- Dashboard category chip marquee/shimmer is restored safely.
- Demo prompts still show only when there are zero real prompts.
- 2-column Home prompt grid is preserved.
- Copy/share/favorite logic is preserved.
- Login/Auth logic was not changed except logo branding.

## Logo Work Done

- Source logo path:
  - `app/src/logo_for_prompt_arranger.png`
- App resource added:
  - `app/src/main/res/drawable-nodpi/logo_for_prompt_arranger.png`
- Login screen uses the new logo.
- Splash screen uses the new logo.
- Android launcher icon replaced with generated PNG assets in:
  - `app/src/main/res/mipmap-mdpi`
  - `app/src/main/res/mipmap-hdpi`
  - `app/src/main/res/mipmap-xhdpi`
  - `app/src/main/res/mipmap-xxhdpi`
  - `app/src/main/res/mipmap-xxxhdpi`
- Adaptive icon XML updated:
  - `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`
  - `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`

## Useful Commands

Build debug APK:

```powershell
.\gradlew.bat assembleDebug --no-daemon --console=plain
```

APK path:

```text
D:\promptarrange\app\build\outputs\apk\debug\app-debug.apk
```

Install on connected phone:

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Debug signing SHA-1 for Firebase Google sign-in:

```powershell
.\gradlew.bat signingReport
```

## Next Suggested Work

- Enable Firebase Authentication > Google sign-in in Firebase Console.
- Create Firestore Database in Firebase Console.
- Then wire real Firebase Auth/Firestore sync into repository/viewmodel carefully.
- Keep Room schema/entities unchanged unless explicitly planned.

