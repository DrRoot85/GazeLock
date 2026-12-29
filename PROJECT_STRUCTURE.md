# Build configuration for Gazelock

This file is used by Android Studio for build configuration.

## Available Commands

```bash
# Sync project
./gradlew sync

# Build debug version
./gradlew assembleDebug

# Build release version
./gradlew assembleRelease

# Run tests
./gradlew test

# Run integration tests
./gradlew connectedAndroidTest

# Clean build
./gradlew clean

# Build with lint
./gradlew lint

# Build with checkstyle
./gradlew checkstyleMain

# Install on device
./gradlew installDebug

# Uninstall from all devices
./gradlew uninstallAll
```

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/gazelock/
│   │   │   ├── ui/        # UI components
│   │   │   ├── domain/    # Domain logic
│   │   │   └── data/      # Data sources
│   │   ├── res/           # Resources (layouts, drawables, etc.)
│   │   └── AndroidManifest.xml
│   └── test/              # Unit tests
└── build.gradle.kts
```

## Key Dependencies

- **Jetpack Compose**: Modern declarative UI
- **ML Kit Vision**: Eye tracking functionality
- **Retrofit**: HTTP networking
- **Room**: Local database
- **DataStore**: Preferences storage
- **Kotlinx Coroutines**: Asynchronous operations

## Build Variants

- **debug**: Debug build with logging enabled
- **release**: Production build with optimizations
- **unstripped**: Build with debug symbols for profiling
