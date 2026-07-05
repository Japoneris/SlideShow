# Local Compilation, Testing & Troubleshooting Guide

This guide explains how to compile, test, and troubleshoot the Android SlideShow prototype on your PC.

---

## 1. Verify Prerequisites
Before building the project, ensure you have the following installed on your PC:
- **Java Development Kit (JDK 17 or 21)**: You can check your version by running:
  ```bash
  java -version
  ```
- **Android SDK Command-Line Tools** (Optional for compilation check, but required for emulation and deployment):
  Ensure your `ANDROID_HOME` or `ANDROID_SDK_ROOT` environment variables point to your Android SDK installation.

---

## 2. Compilation Check (Verify there are no syntax/build errors)
You can verify the codebase compiles successfully without needing an emulator or a physical device.

1. **Initialize the Gradle Wrapper**:
   The project comes pre-configured with Gradle 8.7 in `gradle-wrapper.properties` to support Java 21. If you need to generate or update the wrapper using a local legacy `gradle` installation, you **must** specify the target version:
   ```bash
   gradle wrapper --gradle-version 8.7
   ```
   If the pre-configured script is already there but not executable, simply run:
   ```bash
   chmod +x gradlew
   ```
2. **Compile the App**:
   Run the standard debug compilation task:
   ```bash
   ./gradlew assembleDebug
   ```
   - **Success**: If it completes with `BUILD SUCCESSFUL`, there are no syntax, import, or configuration errors in the codebase.
   - **Artifact**: The generated APK will be available at `app/build/outputs/apk/debug/app-debug.apk`.

3. **Run Lint Checks**:
   Check for code quality, formatting, and structural issues:
   ```bash
   ./gradlew lintDebug
   ```

---

## 3. Emulate and Test on PC
To visually test the application interface and interactions on your PC, you can use the Android Emulator.

### Method A: Using Android Studio (Recommended)
1. Launch **Android Studio**.
2. Select **Open** and choose the `/home/japoneris/Code/Python/SlideShow` directory.
3. Android Studio will sync the Gradle configuration automatically.
4. Open the **Device Manager** (Tools -> Device Manager).
5. Create and launch a Virtual Device (Tablet definition is recommended, e.g., Pixel Tablet).
6. Click the **Run** button (green play icon) in the toolbar to compile and deploy the app directly into the running emulator.

### Method B: Running via Command Line
If you have the SDK tools configured in your PATH:
1. List available virtual devices (AVDs):
   ```bash
   emulator -list-avds
   ```
2. Start your emulator:
   ```bash
   emulator -avd <Your_AVD_Name>
   ```
3. Once the emulator boots, compile and install the app in one command:
   ```bash
   ./gradlew installDebug
   ```

---

## 4. Troubleshooting common build issues

### Issue 1: "SDK Location not found"
* **Symptom**: Build fails with: `SDK location not found. Define location with an ANDROID_HOMEs environment variable or by setting the sdk.dir path in your project's local.properties file.`
* **Solution**: Create a file named `local.properties` in the root directory of the project and specify the path to your Android SDK:
  ```properties
  # On Linux (default location):
  sdk.dir=/home/japoneris/Android/Sdk
  ```

### Issue 2: Java Version Mismatch
* **Symptom**: Build fails with unsupported class file version errors or compiler errors indicating JDK version mismatch.
* **Solution**: Ensure your shell environment is running JDK 17 or 21. You can force Gradle to use a specific JDK by configuring it in your `gradle.properties` file:
  ```properties
  org.gradle.java.home=/usr/lib/jvm/java-21-openjdk-amd64
  ```

### Issue 3: Permission Denied for `./gradlew`
* **Symptom**: `bash: ./gradlew: Permission denied`
* **Solution**: Make the Gradle wrapper wrapper script executable:
  ```bash
  chmod +x gradlew
  ```

### Issue 4: `adb` Command Not Found or Device Not Detected
* **Symptom**: `bash: adb: command not found` or `error: no devices/emulators found`
* **Solution**:
  1. Install Android platform tools:
     - Ubuntu/Debian: `sudo apt install adb`
  2. Verify your emulator or physical tablet is visible:
     ```bash
     adb devices
     ```
  3. If your physical tablet is not listed, make sure **USB Debugging** is toggled on inside the tablet's *Developer Options*.

### Issue 5: Android SDK Licenses Not Accepted
* **Symptom**: `Failed to install the following Android SDK packages as some licences have not been accepted.`
* **Solution**: You must accept the Android SDK license terms:
  1. If you have the standard Command-Line SDK manager installed, run:
     ```bash
     sdkmanager --licenses
     ```
     and accept all license agreements.
  2. Alternatively (which I have already done for you), you can write the license hashes directly into your SDK directory:
     ```bash
     mkdir -p /home/japoneris/Code/Android/licenses/
     echo "8933bad161ad562e1a3811a4c50f368a58a007ac" > /home/japoneris/Code/Android/licenses/android-sdk-license
     ```
