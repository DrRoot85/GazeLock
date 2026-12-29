# 🚀 GazeLock Setup Guide

This guide will help you get GazeLock up and running on your development machine.

## 📋 Prerequisites

### Required Software

- **Android Studio** Hedgehog or later
- **JDK 17** or later
- **Android SDK** with API level 34
- **Git** for version control

### Verification

```bash
# Check Java version
java -version

# Check Android Studio (check Settings > About)
# Check Git
git --version
```

## 🏗️ Installation Steps

### 1. Clone the Repository

```bash
git clone https://github.com/DrRoot85/GazeLock.git
cd gazelock
```

### 2. Set Up Gradle Wrapper

```bash
# On macOS/Linux
chmod +x gradlew

# On Windows
gradlew.bat
```

### 3. Sync Project

```bash
# Sync Gradle files
./gradlew sync

# Or sync in Android Studio
# File > Sync Project with Gradle Files
```

### 4. Build the Project

```bash
# Build debug version
./gradlew assembleDebug

# Build release version
./gradlew assembleRelease
```

### 5. Run Tests

```bash
# Run unit tests
./gradlew test

# Run integration tests
./gradlew connectedAndroidTest

# Run all tests
./gradlew test
```

## 🔧 Development Workflow

### Running the App

```bash
# Install on emulator/device
./gradlew installDebug

# Uninstall before running
./gradlew uninstallAll
```

### Common Tasks

| Task | Command |
|------|---------|
| Clean build | `./gradlew clean` |
| Build debug APK | `./gradlew assembleDebug` |
| Build release APK | `./gradlew assembleRelease` |
| Run tests | `./gradlew test` |
| Check code quality | `./gradlew ktlintCheck` |
| Format code | `./gradlew ktlintFormat` |
| Sync project | `./gradlew sync` |

## 📦 Project Structure

```
gazelock/
├── app/                    # Main application module
│   ├── src/main/
│   │   ├── java/com/gazelock/
│   │   │   ├── ui/        # UI components
│   │   │   ├── domain/    # Domain logic
│   │   │   └── data/      # Data sources
│   │   └── res/           # Resources
│   ├── build.gradle.kts
│   ├── gradle.properties
│   └── proguard-rules.pro
├── gradle/                # Gradle configuration
├── build.gradle.kts       # Root build configuration
├── settings.gradle.kts    # Project settings
├── README.md              # Project documentation
├── SETUP.md               # This file
├── DEVELOPMENT.md         # Development setup guide
├── PROJECT_STRUCTURE.md   # Detailed project structure
├── LICENSE                # MIT License
├── CONTRIBUTING.md        # Contribution guidelines
├── CODE_OF_CONDUCT.md    # Community standards
└── .github/               # GitHub automation
    ├── workflows/         # CI/CD pipelines
    └── ISSUE_TEMPLATE/    # Issue templates
```

## 🌐 Open Source Setup

### GitHub Setup

1. Create a GitHub repository (already done at https://github.com/DrRoot85/GazeLock)
2. Push your code:

```bash
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/DrRoot85/GazeLock.git
git push -u origin main
```

### Enable Open Source Features

1. Enable GitHub Pages (optional):
   - Go to Settings > Pages
   - Select main branch or master branch
   - Click Save

2. Add to Open Source Index:
   - Visit [Open Source Index](https://opensource.org)
   - Submit GazeLock for inclusion
   - Add to relevant open source directories

### Filing Issues

Use the issue templates when reporting bugs or requesting features.

### Making Contributions

See [CONTRIBUTING.md](CONTRIBUTING.md) for contribution guidelines.

## 📚 Documentation

- [README.md](README.md) - Project overview
- [CONTRIBUTING.md](CONTRIBUTING.md) - Contribution guidelines
- [DEVELOPMENT.md](DEVELOPMENT.md) - Development environment setup
- [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md) - Detailed architecture
- [SECURITY.md](SECURITY.md) - Security policies

## 🆘 Getting Help

- Open an issue on GitHub
- Check existing documentation
- Review [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines

---

**Happy coding! 🦊**
