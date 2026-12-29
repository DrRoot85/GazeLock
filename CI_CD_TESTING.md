# 🧪 CI/CD Testing Guide

This guide documents the testing process for GazeLock's CI/CD pipelines.

## 📋 Table of Contents

- [Local Testing](#local-testing)
- [CI Pipeline Testing](#ci-pipeline-testing)
- [Release Pipeline Testing](#release-pipeline-testing)
- [Troubleshooting](#troubleshooting)

## 🔧 Local Testing

### Test CI Pipeline Locally

Run the CI pipeline locally to verify your setup before pushing to GitHub:

```bash
# Build and test
./gradlew build --no-daemon
```

### Test Release Build Locally

```bash
# Build release APK
./gradlew assembleRelease --no-daemon

# Verify release APK exists
ls -lh app/build/outputs/apk/release/app-release.apk
```

## 🔄 CI Pipeline Testing

### What Gets Tested

The CI pipeline (`CI.yml`) runs on every push to `main` branch:

1. **Build & Test**
   - Compiles the entire project
   - Runs all unit tests
   - Validates code quality

2. **Build Debug APK**
   - Creates a debug version for testing
   - Uploads to GitHub Actions artifacts

### Running CI Locally

```bash
# Simulate CI build
./gradlew build --no-daemon --stacktrace
```

## 🚀 Release Pipeline Testing

### What Gets Tested

The release pipeline (`Release.yml`) runs on every tag push:

1. **Verify Release Build**
   - Confirms release APK exists
   - Checks APK integrity

2. **Create GitHub Release**
   - Generates release notes from CHANGELOG.md
   - Uploads release APK
   - Creates GitHub release with tag

### Manual Testing

```bash
# Build release
./gradlew assembleRelease --no-daemon

# Verify
ls -lh app/build/outputs/apk/release/app-release.apk

# Upload manually to GitHub Releases
# Go to: https://github.com/DrRoot85/GazeLock/releases
# Click "Draft a new release"
# Name: Your tag (e.g., v1.0.0)
# Upload the APK file
```

## ✅ Verification Checklist

### Before Pushing to Main

- [ ] All tests pass: `./gradlew test`
- [ ] Code quality checks pass: `./gradlew ktlintCheck`
- [ ] Build succeeds: `./gradlew build`
- [ ] No errors in build output

### Before Creating a Release

- [ ] All tests pass
- [ ] CHANGELOG.md is updated
- [ ] Build release APK: `./gradlew assembleRelease`
- [ ] APK is valid: `apksigner verify app/build/outputs/apk/release/app-release.apk`
- [ ] Tag is formatted correctly: `v1.0.0` (starts with `v`)

## 🐛 Troubleshooting

### Build Fails

**Error:** `Java compilation failed`

**Solution:**
```bash
# Clean and rebuild
./gradlew clean build --no-daemon
```

**Error:** `SDK not found`

**Solution:**
```bash
# Set up Android SDK
./gradlew sdkmanager --install 'platform-tools'
./gradlew build --no-daemon
```

### Tests Fail

**Error:** `Test failed`

**Solution:**
```bash
# Run specific test
./gradlew connectedAndroidTest --no-daemon

# See full test report
./gradlew test --info --stacktrace
```

### Release Build Fails

**Error:** `Release APK not found`

**Solution:**
```bash
# Ensure release build config is active
./gradlew assembleRelease --no-daemon

# Check Gradle properties
cat app/gradle.properties

# Verify signing config exists
ls -la app/gradle/signing/
```

## 📝 Release Process

1. **Update CHANGELOG.md** with new changes
2. **Build release**: `./gradlew assembleRelease --no-daemon`
3. **Verify APK**: Check file exists and is valid
4. **Create tag**: `git tag v1.0.0`
5. **Push tag**: `git push origin v1.0.0`
6. **GitHub Actions** will automatically create release

## 🎯 Next Steps

1. Run local tests: `./gradlew build --no-daemon`
2. Push code to main branch
3. Monitor CI pipeline: https://github.com/DrRoot85/GazeLock/actions
4. Test release build on your device
5. Create first release when ready

---

**Happy testing! 🧪**
