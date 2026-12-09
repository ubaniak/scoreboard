# Scoreboard Android app

A small [Capacitor](https://capacitorjs.com) app for judges, announcers and score panel
displays. It doesn't contain the Scoreboard UI itself: it asks for the address of the
Scoreboard server running on the venue laptop, then loads the UI from that server. The app
always matches the server's version, and nothing changes in how the server works.

- **Connect screen** (`www/index.html`): type `192.168.1.20` or `192.168.1.20:8080`
  (port 8080 is assumed), or scan the QR code under **Devices → Android App** in the desktop
  app. The QR code holds `scoreboard://connect?server=http://…`, which opens the app straight
  from the phone's camera. The last server is remembered and reconnected on launch.
- If the server goes away, the app comes back to the connect screen (`www/error.html`).
- Screen stays on and the app runs fullscreen (`MainActivity.java`).
- Plain HTTP is allowed because the server runs on a local network without a certificate.

## Installing on a phone

Download `scoreboard.apk` from the [releases page](https://github.com/ubaniak/scoreboard/releases)
on the phone and open it. Android asks once to allow installs from your browser or file app.

## Building locally

Needs Node 24+, JDK 21 and the Android SDK (Android Studio installs it).

```bash
cd mobile
npm ci
npm run apk:debug     # app/build/outputs/apk/debug/app-debug.apk
npx cap open android  # or open the project in Android Studio
```

## Release signing

The release workflow (`.github/workflows/release.yml`, `android` job) builds
`scoreboard.apk` and attaches it to the release. Android only installs an update over an
existing app when both are signed with the same key, so set up a keystore once:

```bash
keytool -genkeypair -v -keystore scoreboard-release.jks -alias scoreboard \
  -keyalg RSA -keysize 4096 -validity 10000
base64 -w0 scoreboard-release.jks   # macOS: base64 -i scoreboard-release.jks
```

Add these repository secrets (Settings → Secrets and variables → Actions):

| Secret | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | the base64 output above |
| `ANDROID_KEYSTORE_PASSWORD` | keystore password |
| `ANDROID_KEY_ALIAS` | `scoreboard` |
| `ANDROID_KEY_PASSWORD` | key password (same as the keystore password unless you chose another) |

Keep the `.jks` file and passwords somewhere safe: losing them means every phone has to
uninstall the app before it can install a newer one. Without the secrets, the workflow signs
with a throwaway debug key and prints a warning.
