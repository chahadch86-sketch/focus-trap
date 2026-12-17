# Focus Trap Android project

## Build APK on GitHub Actions (no Android Studio required)
1. Create a GitHub account and a new repository named `FocusTrap`.
2. Upload the **contents** of this folder to the repository root (the `app` folder, Gradle files, and `.github` folder must be at the root).
3. Open the repository's **Actions** tab. If prompted, enable GitHub Actions.
4. Select **Build Focus Trap APK** and click **Run workflow** (or wait for the first push build).
5. When the workflow finishes successfully, open that run and download the `FocusTrap-debug-apk` artifact.
6. Extract the downloaded artifact ZIP. It contains `app-debug.apk`; transfer it to the Android phone and install it.

The project is a starter app. Android may delay exact two-minute reminders due to battery restrictions. It cannot prevent force-stop, uninstall, or access to system settings.
