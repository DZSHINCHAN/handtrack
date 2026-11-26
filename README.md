# HANDVISION

Real-time AI hand tracking for Android. Native Kotlin app using Google MediaPipe
Hand Landmarker, CameraX and Jetpack Compose. All tracking runs on your phone.

- 2 hands, 21 landmarks each, left/right identification, glowing skeleton overlay
- 10 gestures: open palm, fist, peace, three fingers, four fingers, thumbs up,
  thumbs down, pointing, OK sign, pinch
- Live analysis: every finger state, palm position, rotation, pinch distance, confidence
- Screens: Home, Live Tracking, Gesture Recognition, Hand Analysis, Settings, About

## IMPORTANT: build status

The APK has NOT been built yet. The workspace this project was written in has no
Android SDK and blocks Google's download servers, so it could not be compiled there.
The gesture/analysis logic WAS compiled and tested (all 10 gestures, rotation and
smoothing passed on test hands). The Android/camera/UI code has not been run on a phone.
If the first build shows an error, copy the error text and send it back to be fixed.

## How to get the APK (pick ONE way)

### Way A. Build in the cloud with GitHub (no software to install)

1. Make a free account at https://github.com
2. Click the "+" (top right) > "New repository". Name it `handvision`. Click "Create repository".
3. Unzip HANDVISION.zip on your computer.
4. On the new repository page click "uploading an existing file".
   Open the unzipped folder, select EVERYTHING inside it (including the hidden
   `.github` folder if you can see it) and drag it into the browser. Click "Commit changes".
5. Click the "Actions" tab. If you see "Build HANDVISION APK", click it > "Run workflow".
   - If there is no workflow: click "Add file" > "Create new file", type the name
     `.github/workflows/build-apk.yml`, paste the contents of
     `github-workflow-build-apk.yml` (from the zip) and commit. Then run it.
6. Wait about 5-10 minutes for a green tick. Click the finished run, scroll to
   "Artifacts" and download `HANDVISION-apk`. Unzip it: inside is `app-debug.apk`.

### Way B. Build on your computer with Android Studio

1. Install Android Studio (free): https://developer.android.com/studio
2. Open Android Studio > "Open" > choose the HANDVISION folder. Wait for "Gradle sync"
   to finish (needs internet, several minutes the first time; it also downloads the
   hand-tracking model automatically).
3. Menu: Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Click "locate" in the popup. The file is at:
   `HANDVISION/app/build/outputs/apk/debug/app-debug.apk`

## Put the APK on your phone

Any of these works:
- USB cable: connect the phone, choose "File transfer", copy `app-debug.apk` to Downloads.
- Google Drive / email / WhatsApp / Telegram: send the file to yourself and download it on the phone.

## Install and use

1. On the phone open the file (Files app > Downloads > app-debug.apk).
2. Android will say installing unknown apps is blocked. Tap "Settings", turn on
   "Allow from this source" for the app you opened the file with, go back, tap "Install".
   (If Play Protect warns about an unknown app, choose "Install anyway": this is your own app.)
3. Open HANDVISION and tap "Start tracking" > "Allow camera".
4. Show your hand to the camera in good light. Use the camera-switch button to
   change between front and rear cameras. Settings has quality, display and vibration options.

## Tips and troubleshooting

- Bright, even light and an uncluttered background give the best tracking.
- "Could not start the hand-tracking model": the model file
  `app/src/main/assets/hand_landmarker.task` is missing. Build once with internet on and it downloads itself.
- Black camera / "Camera unavailable": close other apps using the camera, then reopen.
- Low FPS: Settings > Tracking quality > Fast.
- Gestures are heuristics and depend on hand angle; hold a gesture steady for about half a second.

## Project layout (for the curious)

    app/src/main/java/com/handvision/app/
      analysis/   finger states, gesture classifier, smoothing (pure Kotlin, unit-tested)
      tracking/   MediaPipe Hand Landmarker wrapper and result models
      camera/     CameraX preview/analysis and camera permission
      settings/   saved settings (DataStore)
      ui/         theme, glass components, skeleton overlay, the six screens
      nav/        navigation bar and routes
