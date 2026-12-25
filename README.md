# MC3JS Android v1.0.1 - SDK Setup Fix

Native Kotlin WebView client for http://43.136.73.210/public/mc/. Android 8+, landscape and immersive fullscreen.

## Existing repository update
Extract this ZIP over the existing local repository (keep its .git directory). Open the repository in VS Code and run:

```sh
git add .github/workflows/build-apk.yml README.md
git commit -m "Fix Android SDK setup compatibility"
git push origin main
```

Repository: https://github.com/lokmail/mc3js
Open Actions > Build MC3JS APK > latest run > Artifacts > MC3JS_Android_v1.0.1_debug. Extract and install the APK. Manual builds are available via Run workflow.

## Changes
Removed android-actions/setup-android@v3 and its obsolete tools package installation. Use the runner's preinstalled sdkmanager directly. Install SDK 35 and build-tools 35.0.0. Build and upload debug APK before lint. Release signing and tag publication are temporarily disabled. Kotlin source and app version are unchanged.

## QA
Workflow YAML and ZIP integrity checked locally. GitHub build and device tests are pending. Debug signing keys may differ across builds; back up local worlds before changing signing keys. HTTP is unencrypted. WebView storage is separate from Chrome. No server code was changed.
