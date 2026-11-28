# TV Player - Video & Music player for Android TV

Plays local videos and music (MediaStore) using Media3 ExoPlayer, with D-pad / remote navigation.

## Get the APK from GitHub
1. Create a new GitHub repository and upload everything in this folder (keep the `.github` folder).
2. Open the **Actions** tab -> **Build APK** -> wait for the green tick (or press **Run workflow**).
3. Open the finished run and download the artifact **tv-player-debug-apk**. Unzip it to get `app-debug.apk`.

## Install on Android TV
- Copy the APK to a USB drive and open it with a file manager app on the TV, or
- Enable Developer options -> USB/Network debugging, then: `adb connect <tv-ip>` and `adb install app-debug.apk`.

Allow the storage/media permission on first launch.

## Build locally
Open the folder in Android Studio (Hedgehog or newer) and run the `app` configuration.
