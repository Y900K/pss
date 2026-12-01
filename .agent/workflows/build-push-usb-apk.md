---
description: Restore signing keystore, build PSU-Pulse-Universal.apk, push project to GitHub, and install/launch the APK on a connected Android phone via USB (ADB)
---

# Workflow: Build APK, Push to GitHub & Install via USB (`/build-push-usb-apk`)

Follow these exact steps whenever the user asks to prepare the project, build the APK, push to GitHub, or send/install the APK to their mobile phone over USB.

## Step 1: Restore Signing Keystore & `.env` (Mandatory after `.zip` Extract)

1. Check if `debug.keystore` exists in the workspace root. If not, decode it from `debug.keystore.base64`:
   - Linux/macOS/Git Bash:
     ```bash
     base64 -d debug.keystore.base64 > debug.keystore 2>/dev/null || base64 --decode debug.keystore.base64 > debug.keystore
     ```
   - Windows PowerShell:
     ```powershell
     [IO.File]::WriteAllBytes("$PWD\debug.keystore", [Convert]::FromBase64String((Get-Content "$PWD\debug.keystore.base64" -Raw)))
     ```
2. Ensure `.env` exists in the workspace root by copying `.env.example` if `.env` is missing:
   - Linux/macOS/Git Bash: `[ -f .env ] || cp .env.example .env`
   - Windows PowerShell: `if (-not (Test-Path ".env")) { Copy-Item ".env.example" ".env" }`

## Step 2: Build Single Universal `.apk` (`PSU-Pulse-Universal.apk`)

1. Run the debug APK build using `gradle` (or `./gradlew` if wrapper exists):
   ```bash
   gradle :app:assembleDebug --no-daemon
   ```
2. Copy the compiled APK to the workspace root as `PSU-Pulse-Universal.apk`:
   ```bash
   cp app/build/outputs/apk/debug/app-debug.apk PSU-Pulse-Universal.apk
   ```
3. Confirm `PSU-Pulse-Universal.apk` exists and is non-empty.

## Step 3: Push Project to GitHub

1. If `.git` does not exist in the workspace root, initialize Git:
   ```bash
   git init -b main
   ```
2. Stage and commit files (verifying `.gitignore` keeps `.env` and `debug.keystore` untracked while tracking `debug.keystore.base64` and `.github/workflows/build-apk.yml`):
   ```bash
   git add .
   git commit -m "feat: PSU Pulse Android app with 8 AM AI study plan widget, CBT trend explorer & offline engines" || true
   ```
3. Push to GitHub:
   - If `gh` CLI is authenticated and no `origin` remote exists yet, ask the user for their preferred repo name (default `psu-pulse`) or run:
     ```bash
     gh repo create psu-pulse --private --source=. --remote=origin --push
     ```
   - If `origin` remote is already configured (or user provides a repo URL):
     ```bash
     git branch -M main
     git push -u origin main
     ```

## Step 4: Send & Install APK to Mobile Over USB (`adb`)

1. Verify a physical Android phone is connected over USB with USB Debugging enabled:
   ```bash
   adb start-server
   adb devices -l
   ```
2. If the device shows `unauthorized`, ask the user to unlock their phone screen and tap **"Allow"** on the USB debugging prompt.
3. Install the APK directly onto the phone (preserving existing app data with `-r`):
   ```bash
   adb install -r -t PSU-Pulse-Universal.apk
   ```
4. Push a standalone copy of `PSU-Pulse-Universal.apk` to the phone's `Downloads` folder so the user also has the `.apk` file on their device storage:
   ```bash
   adb push PSU-Pulse-Universal.apk /sdcard/Download/PSU-Pulse-Universal.apk
   ```
5. Grant notification permission and launch `PSU Pulse` on the phone:
   ```bash
   adb shell pm grant com.aistudio.psupulse.hrkmvx android.permission.POST_NOTIFICATIONS 2>/dev/null || true
   adb shell am start -n com.aistudio.psupulse.hrkmvx/com.example.MainActivity
   ```
