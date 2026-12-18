# GMS-JAVA.Android16

A minimal Android 16 hybrid app that loads a local JavaScript interface in a
`WebView` and reports Google Play services availability to the web layer.

## Features

- Android SDK 36 / target SDK 36
- Java 17 source compatibility
- Local `assets/index.html` WebView interface
- Java-to-JavaScript bridge named `AndroidBridge`
- Google Play services availability and update-error handling
- Safe-area-compatible viewport
- Optional cleartext disabled by default

## Project structure

```text
app/
  src/main/
    AndroidManifest.xml
    assets/index.html
    java/com/example/gmsweb/MainActivity.java
    res/values/
```

## Build

The project uses the Gradle wrapper. On a machine with an Android SDK installed:

```bash
./gradlew assembleDebug
```

Set `ANDROID_HOME` or `ANDROID_SDK_ROOT` and install Android SDK Platform 36 plus
Build Tools 36.0.0. Open `app/build/outputs/apk/debug/app-debug.apk` after a
successful build.

## GitHub Actions

Pushes and manual workflow runs build and test the app, then upload both debug
and release APK artifacts. The workflow uses Android SDK Platform 36 and
Build Tools 36.0.0.

To produce a signed release APK, add these repository secrets:

- `ANDROID_KEYSTORE_BASE64`: the release keystore encoded as a single Base64 string
- `ANDROID_KEYSTORE_PASSWORD`: the keystore password
- `ANDROID_KEY_ALIAS`: the signing key alias
- `ANDROID_KEY_PASSWORD`: the signing key password

Encode a keystore on Linux or macOS with:

```bash
base64 -w 0 release.keystore
```

Do not commit the keystore or secret values to the repository.
