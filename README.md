# ES Calculator — Emergency Security Calculator

A user-triggered emergency personal safety recorder for Android, camouflaged as a fully functional calculator.

**Developed by: [Syad Mehedi Hasan Alvi](https://github.com/alvi164)**
**Location: Dhaka, Bangladesh**
**Email: edu.quantumcuriosity@gmail.com**

> ⚠️ **Change the default PIN immediately after first unlock** (Settings →
> Calculator Unlock PIN). The first-unlock PIN is public knowledge — it is
> printed below so new users are not locked out — so anyone who knows this
> app can open the dashboard until you replace it. Settings shows a warning
> while the default is still in use.

---

## 🛡️ User Guide

### 1. Initial Setup
- **App Name**: The app appears on your device as **ES Calculator**.
- **First-unlock PIN**: `1234`. This is a well-known default, not a secret.
  Change it as soon as you reach the dashboard.

### 2. Accessing the Dashboard (Unlock)
1. Open **ES Calculator**.
2. Enter your PIN (the default above, until you change it).
3. Press the **multiplication (×)** button.
4. Enter **0**.
5. Press the **equals (=)** button.
   - *Example: `1234 × 0 =`*
6. The main dashboard will open. A wrong PIN simply behaves like an ordinary
   calculator calculation.

The PIN is stored only as a salted PBKDF2 hash, never in plaintext. A short
numeric PIN is still guessable by someone with physical access to an unlocked
device, so prefer a longer PIN (4–8 digits) and keep your phone locked.

### 3. Emergency Recording
- **Trigger**: If you triple-shake your phone, the app starts recording evidence.
- **Recording Mode**: **Dual-Camera** capture. Both the **Front Camera** and **Back Camera** capture video and audio simultaneously.
- **Discreet View**: During recording, the app shows the Calculator interface (or a Black Screen, depending on settings).
- **Notification**: A discreet notification titled **Calculating** appears in the status bar while recording.

### 4. Security & Privacy
- **Auto-Lock**: The dashboard locks itself if you switch apps, go to the home screen, or lock your phone. You must re-enter your PIN to return.
- **Local by default**: Recordings, the evidence index and preferences stay in
  the app's private storage. Android backup and device-to-device transfer are
  disabled for this app (`allowBackup=false` plus backup/data-extraction
  rules), so evidence is not copied to cloud backup.
- **Cloud upload is currently disabled**: uploads require a signed-in Firebase
  user (see [Firebase setup](#-firebase-setup-optional-cloud-upload)). Until
  sign-in is wired up, upload attempts fail with an explanatory message and
  evidence remains on the device. Nothing is uploaded silently.

### 5. Settings
Inside the dashboard, you can:
- **Change PIN**: Replace the default code with your own 4–8 digit PIN.
- **Sensitivity**: Adjust the triple-shake detection threshold.
- **Camouflage**: Choose between the Calculator or a Stealth Black Screen.

---

## 🔐 Permissions and why they are needed

| Permission | Why |
|---|---|
| Camera | Front/back evidence video when recording is triggered |
| Microphone (`RECORD_AUDIO`) | Audio track of the evidence recording |
| Fine/coarse location | GPS context attached to an evidence session |
| Foreground service (camera/microphone/special-use) | Keeps shake detection and recording running reliably in the background |
| Post notifications | The discreet recording/status notification Android requires for a foreground service |
| Wake lock, vibrate, high-sampling-rate sensors | Reliable accelerometer shake detection and haptic feedback |
| Internet, network state | Optional Firebase cloud upload (disabled until sign-in exists) |

Denying camera/microphone/location limits or disables the corresponding part
of a recording; the app asks with an in-app rationale before requesting.

---

## ⚖️ Legal Disclaimer
This application is for personal safety use only. Recording other people may
be restricted or illegal where you live, including one-party/two-party consent
rules for audio. Users are responsible for complying with local laws
regarding audio and video recording.

---

## 📦 Installation

There is currently **no signed release build and no app-store listing**.
Do not install APKs of this app from unknown sources: a modified build of a
safety recorder could record or exfiltrate exactly what it claims to protect.

To try it, build it yourself from source (below) and install that build on
your own device. A debug build is for development only — it is signed with a
public debug key and should not be distributed to other people as if it were
a release.

---

## 🔥 Firebase setup (optional cloud upload)

Cloud upload is **off** until all of the following are done; the app fails
uploads honestly in the meantime and keeps evidence on-device.

1. Create a Firebase project and register the Android app
   (`com.aistudio.emergencyrecorder.svzk`). Place `google-services.json` in
   `app/` (it is not in this repo).
2. **Enable Firebase Authentication** (Authentication → Sign-in method) and
   wire a sign-in flow into the app. The security rules only allow access
   under `users/{authUid}/**`; the app's local `user_xxxxxxxx` id is not an
   Auth uid and will be denied.
3. **Deploy the deny-by-default rules** in this repo:
   `firebase deploy --only firestore:rules,storage`
   (`firestore.rules` and `storage.rules`, referenced from `firebase.json`).
   Do not use Firebase's default "test mode" rules, which allow anyone to
   read/write.
4. **Enable App Check** (Play Integrity on release builds; debug provider
   only for local development) and enforce it for Firestore and Storage, so
   only genuine app installs can reach the backend.
5. Only then enable auto-upload for users, and tell them plainly what leaves
   the device (video, audio, GPS, device model, timestamps).

Note: metadata written by older builds to the top-level Firestore `evidence`
collection is denied by the new rules; new uploads go to
`users/{authUid}/evidence/{sessionId}`.

---

## 👨‍💻 About the Developer
**Syad Mehedi Hasan Alvi** is a computer science student and developer focused on software, AI, and IoT projects based in **Dhaka, Bangladesh**.

More of his work is available at:
- **GitHub**: [github.com/alvi164](https://github.com/alvi164)
- **Devpost**: [devpost.com/salvi222164](https://devpost.com/salvi222164)
- **Email**: edu.quantumcuriosity@gmail.com

---

## 🚀 Build Instructions
- **Minimum SDK**: 31 (Android 12)
- **Target/compile SDK**: 36
- **JDK**: 17
- The Gradle version is pinned in `gradle/wrapper/gradle-wrapper.properties`
  (9.3.1), but the wrapper script/jar are not committed yet, so use a local
  Gradle 9.3.1 (or Android Studio) until `gradle wrapper` output is committed:

```sh
gradle testDebugUnitTest lintDebug assembleDebug
```

CI should run the same tasks on every push to `master` and every pull
request (a ready-made GitHub Actions workflow is included in the pull request
that introduced this section; it needs to be added as
`.github/workflows/android.yml` by someone with workflow permissions).
Release builds enable R8 minification and
resource shrinking; signing requires your own keystore via the
`KEYSTORE_PATH` / `STORE_PASSWORD` / `KEY_PASSWORD` environment variables —
never commit a keystore.
