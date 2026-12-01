#!/usr/bin/env bash
# ==============================================================================
# PSU Pulse — Google Antigravity Post-ZIP Automation Pipeline (Bash)
# Usage:
#   bash scripts/antigravity_pipeline.sh prep            # Decode keystore & create .env
#   bash scripts/antigravity_pipeline.sh test            # Run unit & Robolectric tests
#   bash scripts/antigravity_pipeline.sh apk             # Build PSU-Pulse-Universal.apk
#   bash scripts/antigravity_pipeline.sh github [URL]    # Init git & push to GitHub
#   bash scripts/antigravity_pipeline.sh usb             # Install & launch APK on phone via USB
#   bash scripts/antigravity_pipeline.sh all [URL]       # Run full pipeline end-to-end
# ==============================================================================

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

APP_ID="com.aistudio.psupulse.hrkmvx"
MAIN_ACTIVITY="com.aistudio.psupulse.hrkmvx/com.example.MainActivity"
APK_SOURCE="app/build/outputs/apk/debug/app-debug.apk"
APK_OUTPUT="PSU-Pulse-Universal.apk"
DEFAULT_REPO_URL="https://github.com/Y900K/pss.git"

ACTION="${1:-all}"
REPO_URL="${2:-}"

log_step() {
  echo ""
  echo "=================================================================="
  echo "▶ $1"
  echo "=================================================================="
}

resolve_gradle() {
  if [ -x "./gradlew" ]; then
    echo "./gradlew"
  elif command -v gradle >/dev/null 2>&1; then
    echo "gradle"
  else
    echo "ERROR: Neither ./gradlew nor 'gradle' was found in PATH." >&2
    exit 1
  fi
}

run_prep() {
  log_step "PHASE 1: Restoring Signing Keystore & Environment (.env)"

  if [ ! -f "debug.keystore" ]; then
    if [ -f "debug.keystore.base64" ]; then
      echo "Decoding debug.keystore from debug.keystore.base64..."
      base64 -d debug.keystore.base64 > debug.keystore 2>/dev/null || base64 --decode debug.keystore.base64 > debug.keystore
      echo "✓ debug.keystore restored."
    else
      echo "Generating debug.keystore via keytool..."
      keytool -genkeypair -v -keystore debug.keystore \
        -storepass android -alias androiddebugkey -keypass android \
        -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Android Debug,O=Android,C=US"
    fi
  else
    echo "✓ debug.keystore already present."
  fi

  if [ ! -f ".env" ]; then
    cp .env.example .env
    echo "✓ Created .env from .env.example."
  else
    echo "✓ .env already present."
  fi
}

run_test() {
  run_prep
  log_step "PHASE 2A: Running Unit & Robolectric Tests"
  local GRADLE_BIN
  GRADLE_BIN="$(resolve_gradle)"
  "$GRADLE_BIN" :app:testDebugUnitTest --no-daemon
  echo "✓ All debug unit tests passed."
}

run_apk() {
  run_prep
  log_step "PHASE 2B: Building Single Universal APK ($APK_OUTPUT)"
  local GRADLE_BIN
  GRADLE_BIN="$(resolve_gradle)"
  "$GRADLE_BIN" :app:assembleDebug --no-daemon

  if [ -f "$APK_SOURCE" ]; then
    cp "$APK_SOURCE" "$APK_OUTPUT"
    ls -lh "$APK_OUTPUT"
    echo "✓ Universal APK ready at: $ROOT_DIR/$APK_OUTPUT"
  else
    echo "ERROR: Expected APK not found at $APK_SOURCE"
    exit 1
  fi
}

run_github() {
  run_prep
  log_step "PHASE 3: Pushing Project to GitHub"

  if [ ! -d ".git" ]; then
    git init -b main
    echo "✓ Initialized Git repository on branch 'main'."
  fi

  git add .
  if ! git diff --cached --quiet; then
    git commit -m "feat: PSU Pulse HR exam companion with 8 AM widget, CBT score trend & offline AI"
    echo "✓ Committed project files."
  else
    echo "✓ Working tree clean (no new changes to commit)."
  fi

  local TARGET_URL="${REPO_URL:-$DEFAULT_REPO_URL}"
  if [ -n "$REPO_URL" ] || ! git remote get-url origin >/dev/null 2>&1; then
    git remote remove origin 2>/dev/null || true
    git remote add origin "$TARGET_URL"
  fi

  echo "Pushing to remote origin ($(git remote get-url origin))..."
  git branch -M main
  git push -u origin main
  echo "✓ Pushed to GitHub! GitHub Actions (.github/workflows/build-apk.yml) will also publish $APK_OUTPUT to Releases."
}

run_usb() {
  if [ ! -f "$APK_OUTPUT" ]; then
    run_apk
  fi

  log_step "PHASE 4: Sending & Installing $APK_OUTPUT to Mobile via USB (ADB)"

  if ! command -v adb >/dev/null 2>&1; then
    echo "ERROR: 'adb' (Android Platform Tools) not found in PATH."
    echo "Install Android SDK Platform-Tools or add <ANDROID_SDK>/platform-tools to PATH."
    exit 1
  fi

  adb start-server
  echo "Connected ADB devices:"
  adb devices -l

  DEVICE_COUNT="$(adb devices | awk 'NR>1 && $2=="device" {count++} END {print count+0}')"
  if [ "$DEVICE_COUNT" -eq 0 ]; then
    echo "ERROR: No authorized Android phone detected over USB."
    echo "1. Plug in your phone via USB in File Transfer (MTP) mode."
    echo "2. Enable Settings -> Developer Options -> USB Debugging."
    echo "3. Tap 'Allow' on the phone screen popup and re-run: bash scripts/antigravity_pipeline.sh usb"
    exit 1
  fi

  echo "Installing $APK_OUTPUT onto phone (preserving user data)..."
  adb install -r -t "$APK_OUTPUT"

  echo "Copying standalone $APK_OUTPUT into phone's /sdcard/Download/ folder..."
  adb push "$APK_OUTPUT" "/sdcard/Download/$APK_OUTPUT" || true

  echo "Granting POST_NOTIFICATIONS permission & launching PSU Pulse..."
  adb shell pm grant "$APP_ID" android.permission.POST_NOTIFICATIONS 2>/dev/null || true

  local APPCHECK_TOKEN=""
  if [ -f ".env" ]; then
    APPCHECK_TOKEN="$(grep -E '^\s*FIREBASE_APPCHECK_DEBUG_TOKEN=' .env | head -n1 | cut -d'=' -f2- | tr -d '"\r' | xargs || true)"
  fi
  if [ -n "$APPCHECK_TOKEN" ]; then
    adb shell am start -n "$MAIN_ACTIVITY" --es FIREBASE_APPCHECK_DEBUG_TOKEN "$APPCHECK_TOKEN"
  else
    adb shell am start -n "$MAIN_ACTIVITY"
  fi

  echo "✓ PSU Pulse is installed, backed up to phone Downloads, and launched on your phone!"
}

case "$ACTION" in
  prep)
    run_prep
    ;;
  test)
    run_test
    ;;
  apk)
    run_apk
    ;;
  github)
    run_github
    ;;
  usb)
    run_usb
    ;;
  all)
    run_test
    run_apk
    run_github
    run_usb
    ;;
  *)
    echo "Unknown action: $ACTION"
    echo "Usage: bash scripts/antigravity_pipeline.sh [prep|test|apk|github|usb|all] [OPTIONAL_GITHUB_REPO_URL]"
    exit 1
    ;;
esac
