# PSU Pulse — PSU HR & CWC Exam Prep Companion

Android Kotlin + Jetpack Compose study companion for **CONCOR HR Trainee**, **BHEL ET (HR)**, and **CWC Post-Grad (MT General)** featuring:
- **8:00 AM AI Study Plan & Home Screen Widget** (`StudyPlanAppWidgetProvider`, `DailyBriefingReceiver`, `BootRescheduleReceiver`)
- **Visualized Lessons & Flashcards** with adaptive difficulty (`AdaptiveDifficultyEngine`, `CoreHrFlashcardStudioScreen`)
- **CBT Mock Engine & Trend Explorer** with auto-pause lifecycle checkpointing (`PracticeScreen`, `CbtScoreTrendExplorerScreen`)
- **2026 Multi-Interval Forecast Studio & PSU HR Job Alerts** (`MultiIntervalForecastEngine`, `PsuJobAlertEngine`)
- **3-Layer AI & Offline Resilience**: Firebase AI Logic (Gemini) → NVIDIA NIM fallback (`NVIDIA_API_KEY`) → On-device deterministic offline engines
- **Room v6 Local Vault + Firebase Firestore Bi-Directional Cloud Sync**

---

## Repository & Releases

- **GitHub Repository**: https://github.com/Y900K/pss
- **Automated APK Builds**: Every push to `main` runs unit/Robolectric tests and publishes `PSU-Pulse-Universal.apk` to **GitHub Releases (`latest-apk`)** via [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml).

---

## Local Build & Deployment

Follow [`ANTIGRAVITY_EXECUTION_PLAN.md`](ANTIGRAVITY_EXECUTION_PLAN.md) or run the pipeline scripts:

1. **Prerequisites**:
   - **JDK 21** (Temurin / OpenJDK 21)
   - **Android SDK 36.1** (`ANDROID_HOME`) + Platform-Tools (`adb`)
   - **Gradle 9.3.1** (or `./gradlew`)
2. **Environment & Signing**:
   - Copy `.env.example` to `.env` (kept untracked by `.gitignore`) and optionally set `NVIDIA_API_KEY` for Layer-2 AI fallback.
   - Restore `debug.keystore` from `debug.keystore.base64` before running Gradle (`signingConfigs.debugConfig` in `app/build.gradle.kts` signs debug APKs). Do **not** change `applicationId = "com.aistudio.psupulse.hrkmvx"`.
3. **Run Pipeline**:
   - **Windows PowerShell**:
     ```powershell
     powershell -ExecutionPolicy Bypass -File .\scripts\antigravity_pipeline.ps1 -Action all
     ```
   - **Linux / macOS / Git Bash**:
     ```bash
     bash scripts/antigravity_pipeline.sh all
     ```
