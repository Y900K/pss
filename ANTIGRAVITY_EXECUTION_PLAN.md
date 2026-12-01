# Google Antigravity Master Execution Plan — PSU Pulse (`com.aistudio.psupulse.hrkmvx`)

> **How to use this file in Google Antigravity after downloading/extracting the `.zip` archive:**
> Open the extracted project folder in **Google Antigravity**, open the Agent chat, and prompt:
> **"Read `ANTIGRAVITY_EXECUTION_PLAN.md` and execute the pipeline to build the APK, push to GitHub, and install the APK onto my connected Android phone over USB."**
> Or run the slash workflow: **`/build-push-usb-apk`**

---

## 1. Project & Build Architecture Snapshot (For Antigravity Agent)

| Attribute | Value |
| :--- | :--- |
| **App Name** | `PSU Pulse` |
| **Application ID** | `com.aistudio.psupulse.hrkmvx` |
| **Namespace / Main Activity** | `com.example` / `com.example.MainActivity` |
| **Compile SDK / Min SDK / Target SDK** | `36.1` (Android 16.1) / `24` (Android 7.0+) / `36` |
| **Required JDK / Gradle** | **JDK 21** (Temurin/OpenJDK 21) / **Gradle 9.3.1** (AGP 9.1.0) |
| **Signing Config (`debugConfig`)** | Uses `${rootDir}/debug.keystore` decoded from tracked `debug.keystore.base64` (Password: `android`, Alias: `androiddebugkey`) |
| **Secrets Plugin Requirement** | `app/build.gradle.kts` uses `com.google.android.libraries.mapsplatform.secrets-gradle-plugin` reading `.env` (fallback `.env.example`) |
| **Firebase Config** | `app/google-services.json` is pre-bundled and matches the SHA-1/SHA-256 of `debug.keystore.base64` |
| **Output Universal APK Path** | `app/build/outputs/apk/debug/app-debug.apk` → copied to `./PSU-Pulse-Universal.apk` |

---

## 2. Automated Scripts Available in This Repo

To make execution fast and deterministic on any OS, two turn-key automation scripts are included in `/scripts/`:

- **Linux / macOS / Git Bash / WSL**:
  ```bash
  bash scripts/antigravity_pipeline.sh all
  ```
  *(Supports individual stages: `prep`, `apk`, `github`, `usb`, or `all`)*

- **Windows PowerShell**:
  ```powershell
  powershell -ExecutionPolicy Bypass -File .\scripts\antigravity_pipeline.ps1 -Action all
  ```
  *(Supports `-Action prep | apk | github | usb | all` and optional `-RepoUrl <url>`)*

---

## 3. Step-by-Step Execution Plan for Google Antigravity

### Phase 1: Workspace Bootstrap (Keystore, `.env`, and SDK Verification)

> **CRITICAL**: Because `.gitignore` excludes binary `debug.keystore` and `.env`, a freshly extracted `.zip` archive only contains `debug.keystore.base64` and `.env.example`. You **MUST** restore both files before running Gradle so that `signingConfigs.debugConfig` and the Secrets Gradle Plugin succeed and Google Sign-In/Firestore authentication continues to match Firebase.

1. **Restore `debug.keystore` from `debug.keystore.base64`**:
   - **Bash (Linux/macOS/Git Bash)**:
     ```bash
     base64 -d debug.keystore.base64 > debug.keystore 2>/dev/null || base64 --decode debug.keystore.base64 > debug.keystore
     ```
   - **PowerShell (Windows)**:
     ```powershell
     [IO.File]::WriteAllBytes("$PWD\debug.keystore", [Convert]::FromBase64String((Get-Content "$PWD\debug.keystore.base64" -Raw)))
     ```

2. **Ensure `.env` exists for Secrets Gradle Plugin**:
   - Copy `.env.example` to `.env` if `.env` does not exist:
     ```bash
     [ -f .env ] || cp .env.example .env
     ```
   - *(Optional)* If you have an NVIDIA NIM API key for Layer-2 AI fallback, set `NVIDIA_API_KEY=nvapi-...` inside `.env`. Primary Gemini AI (Firebase AI Logic) and Layer-3 deterministic offline engines work without any manual key.

3. **Verify Java 21 & Android SDK**:
   - Confirm `java -version` is **JDK 21**.
   - Ensure `ANDROID_HOME` or `ANDROID_SDK_ROOT` points to your local Android SDK installation (do **not** commit `local.properties` to Git).
   - If `gradlew` is not present locally and you want a wrapper alongside local `gradle`, generate it once with:
     ```bash
     gradle wrapper --gradle-version 9.3.1
     ```

---

### Phase 2: Build & Verify Single Universal `.apk` (`PSU-Pulse-Universal.apk`)

1. **Run Core Engine Unit Tests (Optional fast verification)**:
   ```bash
   gradle :app:testDebugUnitTest --tests com.example.PsuPulseCoreEnginesTest --no-daemon
   ```

2. **Assemble Signed Universal APK**:
   ```bash
   gradle :app:assembleDebug --no-daemon
   ```
   *(If using the Gradle wrapper on Windows/macOS/Linux: `./gradlew :app:assembleDebug --no-daemon` or `.\gradlew.bat :app:assembleDebug --no-daemon`)*

3. **Copy APK to Root as `PSU-Pulse-Universal.apk`**:
   ```bash
   cp app/build/outputs/apk/debug/app-debug.apk PSU-Pulse-Universal.apk
   ```
   - Verify file size (`~15–25 MB`) and signature:
     - Package ID: `com.aistudio.psupulse.hrkmvx`
     - Works on all 32-bit and 64-bit ARM/x86 Android 7.0+ (API 24+) phones including Realme UI 4.0 / Android 13+.

---

### Phase 3: Push Project to GitHub & Trigger Cloud APK Release

This project already includes `/.github/workflows/build-apk.yml`, which automatically builds `PSU-Pulse-Universal.apk` in GitHub Actions and publishes it to **GitHub Releases (`latest-apk`)** on every push to `main`.

1. **Initialize Git Repository (if not already initialized from `.zip`)**:
   ```bash
   git init -b main
   git add .
   git status
   ```
   - **Security Check**: Confirm `.env` and `debug.keystore` are **not** staged (they are listed in `.gitignore`), while `debug.keystore.base64` and `.github/workflows/build-apk.yml` **are** tracked.

2. **Commit All Project Files**:
   ```bash
   git commit -m "feat: PSU Pulse HR & CBT exam prep app with offline AI, widget, trend graph & cloud sync"
   ```

3. **Create or Link GitHub Remote & Push**:
   - **Option A — Using GitHub CLI (`gh`) in Antigravity Terminal (1 command)**:
     ```bash
     gh repo create psu-pulse --private --source=. --remote=origin --push
     ```
   - **Option B — Using an Existing GitHub Repository URL**:
     ```bash
     git remote remove origin 2>/dev/null || true
     git remote add origin https://github.com/<YOUR_GITHUB_USERNAME>/psu-pulse.git
     git branch -M main
     git push -u origin main
     ```

---

### Phase 4: Install & Launch APK on Mobile via USB (`adb`)

1. **Prepare Your Android Phone (One-Time Setup)**:
   - Open **Settings → About Phone → Version** and tap **Build Number** 7 times to enable **Developer Options**.
   - Open **Settings → Additional Settings → Developer Options**:
     - Turn **ON** **USB Debugging**.
     - *(Realme / OPPO / OnePlus / Xiaomi users)* Scroll down in Developer Options and turn **ON** **"Disable permission monitoring"** (or **"Install via USB"**) so `adb install` is not blocked by ColorOS/Realme UI.
   - Connect your phone via USB cable, select **File Transfer (MTP)** mode, and tap **"Allow"** on the **"Allow USB debugging?"** popup (check *"Always allow from this computer"*).

2. **Verify USB Connection**:
   ```bash
   adb start-server
   adb devices -l
   ```
   - Confirm your device serial is listed with status `device` (not `unauthorized` or `offline`).

3. **Install / Upgrade APK Over USB (Preserving All Local Room Data)**:
   ```bash
   adb install -r -t PSU-Pulse-Universal.apk
   ```
   - The `-r` flag replaces any existing installation while keeping your saved syllabus progress, mock history, and login state intact.

4. **Save a Backup Copy of the `.apk` Directly into Your Phone's `Downloads` Folder**:
   ```bash
   adb push PSU-Pulse-Universal.apk /sdcard/Download/PSU-Pulse-Universal.apk
   ```
   - This puts `PSU-Pulse-Universal.apk` inside your phone's **Files / Downloads** folder so you can reinstall or share it anytime without a computer.

5. **Pre-Grant Notification Permission & Launch PSU Pulse on Your Phone Screen**:
   ```bash
   adb shell pm grant com.aistudio.psupulse.hrkmvx android.permission.POST_NOTIFICATIONS 2>/dev/null || true
   adb shell am start -n com.aistudio.psupulse.hrkmvx/com.example.MainActivity
   ```

---

## 4. Quick Troubleshooting Reference for Antigravity Agent

- **`Keystore file '.../debug.keystore' not found for signing config 'debugConfig'`**:
  Run Phase 1 Step 1 (`base64 -d debug.keystore.base64 > debug.keystore`) in the project root directory.
- **`INSTALL_FAILED_USER_RESTRICTED` during `adb install` on Realme / ColorOS / MIUI**:
  In the phone's **Developer Options**, enable **"Disable permission monitoring"** and/or **"Install via USB"**, or install directly from the phone's **Files → Downloads → `PSU-Pulse-Universal.apk`** (pushed via `adb push` in Phase 4 Step 4).
- **`INSTALL_FAILED_UPDATE_INCOMPATIBLE`**:
  Happens only if a previous build on the phone was signed with a different keystore. Always decode `debug.keystore.base64` before building, or uninstall the mismatched version once via `adb uninstall com.aistudio.psupulse.hrkmvx` and re-run `adb install -r PSU-Pulse-Universal.apk`.
