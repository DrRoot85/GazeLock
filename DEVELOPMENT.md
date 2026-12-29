# Gazelock Development Setup

## Prerequisites

- **Android Studio**: Hedgehog (2023.1.1) or later
- **JDK**: OpenJDK 17 or later
- **Android SDK**:
  - API level 34 (target)
  - API level 26 (minimum)
  - Build tools 34.0.0
  - Platform Tools (adb)

## Quick Setup

### 1. Install Dependencies

```bash
# Sync project dependencies
./gradlew dependencies --configuration runtimeClasspath

# Build to verify setup
./gradlew assembleDebug
```

### 2. Configure SDK

Ensure your SDK is properly configured:

```bash
# List available SDK packages
./gradlew sdkmanager --list

# Install required SDK components
./gradlew sdkmanager --install \
    platforms;android-34 \
    build-tools;34.0.0
```

### 3. Create New Device (Optional)

```bash
# Create a virtual device
adb devices

# Create AVD if needed
avdmanager create avd -n gazelock -n Gazelock -d pixel_6api34 -k system-images;pixel_6;android-34
```

## Development Workflow

### Building

```bash
# Clean build
./gradlew clean

# Build with warnings
./gradlew assembleDebug -x lint

# Build with full check
./gradlew assembleDebug -x lint -x checkstyleMain
```

### Testing

```bash
# Unit tests
./gradlew test

# Integration tests
./gradlew connectedAndroidTest

# Debug tests
./gradlew testDebug
```

### Running on Device

```bash
# Connect device
adb devices

# Install app
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Run tests on device
adb shell am start -n com.gazelock/.MainActivity
```

## Common Issues

### Issue: Build fails due to missing SDK components

**Solution:**
```bash
./gradlew sdkmanager --install \
    platforms;android-34 \
    build-tools;34.0.0 \
    android;m2repository
```

### Issue: Compose compilation errors

**Solution:**
Ensure `compose-bom` version matches in all build files:
```kotlin
implementation(platform("androidx.compose:compose-bom:2023.10.01"))
```

### Issue: Gradle sync fails

**Solution:**
```bash
# Clean Gradle cache
rm -rf ~/.gradle/caches

# Rebuild project
./gradlew clean build
```

## Troubleshooting

### Memory Issues

If you encounter memory issues, increase JVM heap:

```bash
export GRADLE_OPTS="-Xmx8G -XX:MaxMetaspaceSize=1G"
./gradlew assembleDebug
```

### Dependency Conflicts

Check for conflicts:

```bash
./gradlew dependencies --configuration runtimeClasspath | grep -A 20 "WARNING"
```

## Useful Links

- [Gradle Documentation](https://docs.gradle.org)
- [Jetpack Compose Guide](https://developer.android.com/jetpack/compose)
- [ML Kit Vision](https://developers.google.com/ml-kit/vision)
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
