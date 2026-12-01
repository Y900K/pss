# Workspace Instructions for Google Antigravity Agent (`GEMINI.md`)

When opening this project in **Google Antigravity** (via **Export to Antigravity** or after extracting **Download as .zip file**):

1. **Primary Runbook**: Always read `/ANTIGRAVITY_EXECUTION_PLAN.md` and `/.agent/workflows/build-push-usb-apk.md` first when the user asks to:
   - Build or export the `.apk` (`PSU-Pulse-Universal.apk`)
   - Push or sync the repository to GitHub
   - Send, install, or launch the `.apk` on their physical Android phone via USB (`adb`)
   - Run the remaining post-export tasks ("do rest of things as per plan")

2. **Mandatory Pre-Build Step After `.zip` Extraction**:
   - `app/build.gradle.kts` signs debug builds with `${rootDir}/debug.keystore` (`signingConfigs.debugConfig`) and reads `.env` via the Secrets Gradle Plugin.
   - Because `.gitignore` excludes `debug.keystore` and `.env`, always ensure:
     1. `debug.keystore` is decoded from `debug.keystore.base64` before running any Gradle task.
     2. `.env` is copied from `.env.example` if `.env` does not exist.
   - Never modify `applicationId = "com.aistudio.psupulse.hrkmvx"` or replace `debug.keystore.base64`, because `app/google-services.json` is bound to this package name and SHA-1/SHA-256 certificate for Firebase AI Logic, App Check, Google Sign-In, and Firestore sync.

3. **Automation Scripts**:
   - On Linux / macOS / Git Bash / WSL: `bash scripts/antigravity_pipeline.sh all`
   - On Windows PowerShell: `powershell -ExecutionPolicy Bypass -File .\scripts\antigravity_pipeline.ps1 -Action all`
