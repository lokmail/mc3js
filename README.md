# MC3JS Android v1.0.2 - Kotlin Build Fix

Native Kotlin WebView client for http://43.136.73.210/public/mc/. Android 8+, landscape and immersive fullscreen.

## Existing repository update
Extract this ZIP over the existing local repository (keep its .git directory). Open the repository in VS Code and run:

```sh
git add .github/workflows/build-apk.yml README.md app/build.gradle.kts app/src/main/java/com/mc3js/client/MainActivity.kt gradle.properties
git commit -m "Fix Kotlin error panel name collision"
git push origin main
```

Repository: https://github.com/lokmail/mc3js
Open Actions > Build MC3JS APK > latest run > Artifacts > MC3JS_Android_v1.0.2_debug. Extract and install the APK. Manual builds are available via Run workflow.

## Changes
Removed android-actions/setup-android@v3 and its obsolete tools package installation. Use the runner's preinstalled sdkmanager directly. Install SDK 35 and build-tools 35.0.0. Build and upload debug APK before lint. Release signing and tag publication are temporarily disabled. Kotlin error panel renamed to avoid Button.error shadowing; versionCode 3. In-process Kotlin compiler avoids daemon startup issues. Build log uploaded even on failure.

## QA
Workflow YAML and ZIP integrity checked locally. GitHub build and device tests are pending. Debug signing keys may differ across builds; back up local worlds before changing signing keys. HTTP is unencrypted. WebView storage is separate from Chrome. No server code was changed.
