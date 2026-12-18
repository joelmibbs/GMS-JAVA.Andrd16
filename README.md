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

The project uses the Gradle wrapper and requires JDK 17 plus Android SDK
Platform 36 and Build Tools 36.0.0. The GitHub Actions workflow installs these
versions automatically. To build locally, install them with Android Studio's
SDK Manager (or the Android command-line tools), then set `ANDROID_HOME` or
`ANDROID_SDK_ROOT` to your SDK directory.

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions

Pushes and manual workflow runs build and test the app, then upload both debug
and release APK artifacts. The workflow uses Android SDK Platform 36 and
Build Tools 36.0.0.

To produce the signed release APK, create one upload keystore. Keep it
somewhere safe outside the repository; losing it can prevent updates to an
app already published with that key.

With JDK 17 installed, run this command and choose secure passwords when
prompted:

```bash
keytool -genkeypair -v \
  -keystore release.keystore \
  -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000
```

Add the following four **repository Actions secrets** under **Settings →
Secrets and variables → Actions → New repository secret**. Do not share the
password values or commit the keystore.

| Secret name | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64 encoding of `release.keystore` |
| `ANDROID_KEYSTORE_PASSWORD` | Password entered for the keystore |
| `ANDROID_KEY_ALIAS` | `upload` (or the alias you chose) |
| `ANDROID_KEY_PASSWORD` | Password for that key entry |

Encode the keystore on Linux or macOS and paste the resulting single line as
the `ANDROID_KEYSTORE_BASE64` value:

```bash
base64 < release.keystore | tr -d '\n'
```

On Windows PowerShell, use:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("release.keystore"))
```

The workflow decodes the keystore into the runner's temporary directory,
builds the signed release APK, and verifies its signature. All four secrets
must be configured before a workflow run; the build will stop and identify
which secret names are missing.
