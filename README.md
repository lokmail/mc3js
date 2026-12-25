# MC3JS Android v1.0.1 - GitHub Ready

Native Kotlin WebView client for http://43.136.73.210/public/mc/. Android 8+, landscape and immersive fullscreen. Game remains on the existing server.

## First build (no Android SDK required locally)
Create a private, empty GitHub repository named MC3JS-Android. Extract the entire ZIP, including hidden files, and open the extracted directory in VS Code. In its terminal:

```sh
git init
git add .
git commit -m "MC3JS Android v1.0.1"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/MC3JS-Android.git
git push -u origin main
```

Open Actions > Build MC3JS APK > select the run > Artifacts > MC3JS_Android_v1.0.1_debug. Extract the artifact ZIP and install its APK. If needed, enable installation from the relevant file manager. Manual builds are available via Run workflow on main. Debug signing keys may differ between runs; do not uninstall an existing app without backing up its local worlds.

## Stable release signing (optional)
Create a long-lived private signing key using Android Studio or JDK keytool, outside the repository. Example: `keytool -genkeypair -keystore mc3js-release.p12 -storetype PKCS12 -alias mc3js -keyalg RSA -keysize 2048 -validity 10000`. For PKCS12 use the same key and store password. Back up the key securely. In PowerShell, obtain base64 with `[Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path ./mc3js-release.p12)))`. Never commit the key or encoded key.

In GitHub Settings > Secrets and variables > Actions, create repository secrets ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_PASSWORD, ANDROID_KEY_ALIAS. Then run `git tag v1.0.1` and `git push origin v1.0.1`. The tag triggers a release build and publishes the signed APK and SHA256SUMS.txt to GitHub Releases. Use the same signing key and increment versionCode for every upgrade. A release APK cannot overwrite an APK signed with a different debug key.

## Build environment
JDK 17, Gradle 8.9, AGP 8.7.3, Kotlin 2.0.21, SDK 35. The workflow provisions Gradle directly; no Gradle wrapper is needed for CI.

## QA and limitations
Source and workflow configuration only; not compiled or tested on a device in this environment. GitHub Actions execution is not yet verified. Lint runs before debug artifact upload. Verify immersive bars, touch, WebGL, audio, reconnect, login, save persistence, and game-time enforcement on actual devices. WebView storage is separate from Chrome. HTTP is unencrypted; use HTTPS before sensitive use. Top-level navigation is restricted to the configured host. No game code was changed.
