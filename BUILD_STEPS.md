# Build Steps for MikroTik Controller Android App

## Prerequisites

1. **Java 17+** installed
2. **Gradle 8.4+** installed
3. **Android SDK** installed at `~/Library/Android/sdk` (or configured in `local.properties`)
4. **Android Build Tools** for API 34

## Verify Prerequisites

```bash
# Check Java version (should be 17+)
java -version

# Check Gradle version (should be 8.4+)
gradle --version

# Check Android SDK location
cat local.properties
```

## Build Steps

### Step 1: Sync Gradle Dependencies
This downloads all required dependencies (Retrofit, Compose, Coroutines, etc.)

```bash
gradle syncDebug
```

Or using the gradle wrapper:
```bash
./gradlew syncDebug
```

Expected output: Dependencies are downloaded and cached.

### Step 2: Build Debug APK
Creates an unsigned debug APK for testing

```bash
gradle assembleDebug
```

Expected output:
```
BUILD SUCCESSFUL in Xs
```

Output file: `app/build/outputs/apk/debug/app-debug.apk`

### Step 3: Install on Connected Device
Requires Android device connected via USB with USB debugging enabled

```bash
gradle installDebug
```

Or:
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Step 4: Run the App
Launches the app on the connected device

```bash
gradle assemble Debug && adb shell am start -n com.mikrotik.controller/.ui.MainActivity
```

## All-in-One Commands

### Build only (no install)
```bash
gradle build
```

### Build and install on device
```bash
gradle installDebug
```

### Build, install and run
```bash
gradle run
```

### Clean build (if you encounter issues)
```bash
gradle clean build
```

## Troubleshooting

### Issue: Build fails with "Could not find method implementation()"
**Solution**: Ensure you're using Gradle 8.4+ or update gradle:
```bash
brew upgrade gradle
```

### Issue: Android SDK not found
**Solution**: Update `local.properties` with the correct SDK path:
```bash
echo "sdk.dir=/Users/$(whoami)/Library/Android/sdk" > local.properties
```

Or set via environment variable:
```bash
export ANDROID_HOME=/Users/$(whoami)/Library/Android/sdk
```

### Issue: "Failed to install APK"
**Solution**:
1. Check device is connected: `adb devices`
2. Enable USB debugging on device
3. Accept RSA fingerprint prompt on device
4. Try again: `gradle installDebug`

### Issue: Gradle hangs
**Solution**: Stop the daemon and restart:
```bash
gradle --stop
gradle clean build
```

## Build Variants

### Debug Build (default)
```bash
gradle assemble Debug
```

### Release Build (requires signing)
First, configure signing in `app/build.gradle.kts`, then:
```bash
gradle assemble Release
```

## IDE Integration (Android Studio)

Instead of using the command line, you can use Android Studio:

1. **File** → **Open** → Select project root
2. **Build** → **Rebuild Project**
3. **Run** → **Run 'app'** (with device connected)

Or use the Run/Build buttons in the toolbar.

## Output Locations

| Type | Path |
|------|------|
| Debug APK | `app/build/outputs/apk/debug/app-debug.apk` |
| Release APK | `app/build/outputs/apk/release/app-release.apk` |
| Build Logs | `app/build/outputs/logs/` |
| Lint Reports | `app/build/reports/lint-results.html` |

## Configuration Files

- **Project config**: `build.gradle.kts` (root)
- **App config**: `app/build.gradle.kts`
- **Settings**: `settings.gradle.kts`
- **Dependencies**: `gradle/libs.versions.toml`
- **Local setup**: `local.properties` (git-ignored)
- **Gradle wrapper**: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.properties`

## Next Steps After Building

1. Device must be running Android 8.0+ (API 26+)
2. App requires network access to MikroTik router at https://192.168.88.1
3. Update credentials in `app/build.gradle.kts` lines 22-24 before building
4. Accept self-signed SSL certificate warning on first run
