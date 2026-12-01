# Build and download the installable APK

This project includes a GitHub Actions workflow that builds the Android APK in the cloud.

1. Create a GitHub repository and upload the contents of this folder (the `SimpleTaskApp` project folder itself, not its parent folder).
2. Open the repository's **Actions** tab.
3. Select **Build Android APK** and click **Run workflow** (or push to `main`/`master`).
4. When the run finishes successfully, open that workflow run and download the **SimpleTasks-debug-apk** artifact.
5. Extract the downloaded artifact ZIP. It contains `app-debug.apk`.
6. Transfer `app-debug.apk` to your Android phone and tap it to install. If Android asks, allow your file manager to install unknown apps.

The APK is a debug-signed installable build. It does not require Android Studio or a development environment on the phone.
