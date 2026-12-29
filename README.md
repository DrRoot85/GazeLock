# Gazelock 🦊

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![GitHub Stars](https://img.shields.io/github/stars/DrRoot85/GazeLock?style=social)](https://github.com/DrRoot85/GazeLock/stargazers)
[![GitHub Forks](https://img.shields.io/github/forks/DrRoot85/GazeLock?style=social)](https://github.com/DrRoot85/GazeLock/network)
[![GitHub Issues](https://img.shields.io/github/issues/DrRoot85/GazeLock?style=social)](https://github.com/DrRoot85/GazeLock/issues)

Gazelock is an innovative Android application that uses eye-tracking technology to enable hands-free interaction. Built as an open-source project, it demonstrates cutting-edge mobile technology while maintaining a clean, modern user interface and prioritizing user privacy.

## 🌟 Key Features

- 👁️ **Eye-Tracking Interface**: Look left or right to move, close your eyes for about a second to select
- 🔑 **Gaze Lock**: Optional 6-move sequence, with fingerprint or screen lock as fallback
- 🎨 **Modern UI**: Built with Jetpack Compose, with light and dark mode
- 🔒 **Privacy-First**: Camera frames are processed on-device
- 🌐 **Open Source**: Available on [GitHub](https://github.com/DrRoot85/GazeLock)

The gaze lock does not identify you. Someone watching your eyes could copy the sequence.

## 📦 Available Modules

- **app**: The whole application

## 🏗️ Architecture

A single module. `MainActivity.kt` handles the camera, gestures and screens. `GazeSecret.kt` stores and checks the gaze sequence.

## 📁 Project Structure

```
gazelock/
├── app/
│   ├── src/main/
│   │   ├── java/com/gazelock/   # MainActivity.kt, GazeSecret.kt
│   │   ├── assets/              # face_landmarker.task
│   │   └── res/
│   └── build.gradle.kts
├── build.gradle.kts
└── settings.gradle.kts
```

## 🚀 Quick Start

### Prerequisites

- Android Studio Hedgehog or later (or IntelliJ IDEA Ultimate)
- JDK 17 or later (Temurin recommended)
- Android SDK with API level 34+
- Android SDK Build-Tools 34.0.0+
- Git (for cloning the repository)

### Installation

1. **Clone the repository**

   ```bash
   git clone https://github.com/DrRoot85/GazeLock.git
   cd GazeLock
   ```

2. **Open in Android Studio**

   - Open Android Studio
   - Select `File` → `Open` and navigate to the project root
   - Wait for Gradle sync to complete

3. **Run the Application**

   - Connect an Android device with USB debugging enabled
   - Or select an emulator from the toolbar
   - Click the run button (▶️) or press `Shift + F10`

### Build & Run

```bash
# Build debug version
./gradlew assembleDebug

# Build release version
./gradlew assembleRelease

# Run tests
./gradlew test

# Run all tests (unit + integration)
./gradlew connectedAndroidTest

# Install debug APK
./gradlew installDebug

# Install release APK
./gradlew installRelease
```

## 🎯 Features in Detail

### Eye Tracking

- **Direction and blink detection** using MediaPipe Face Landmarker
- **Adjustable sensitivity** and haptic feedback
- Calibration and on-screen gaze point tracking are planned

### Privacy

- **On-Device Processing**: Camera frames are not saved by the app
- **Gaze Lock Storage**: Only a salted hash, keyed by the Android Keystore

## 🌟 Development

### Code Style

- Follow [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable and function names
- Keep functions short and focused
- Add comments for complex logic

### Testing

```bash
# Unit tests
./gradlew test

# Integration tests
./gradlew connectedAndroidTest

# Build without tests
./gradlew assembleDebug
```

## 🤝 Contributing

We welcome contributions from the community! Here's how you can help:

### Getting Started

1. **Fork the Repository**
   ```bash
   git clone https://github.com/DrRoot85/gazelock.git
   cd gazelock
   ```

2. **Create a Branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **Make Your Changes**
   - Follow the code style guidelines
   - Write tests for new features
   - Update documentation as needed

4. **Submit a Pull Request**
   - Ensure all CI/CD checks pass
   - Fill out the PR template
   - Link to relevant issues

See [CONTRIBUTING.md](CONTRIBUTING.md) for detailed contribution guidelines.

### Ways to Contribute

- 🐛 **Bug Reports**: Report issues you encounter
- ✨ **Feature Requests**: Suggest new features
- 📝 **Documentation**: Improve existing docs or add new ones
- 🧪 **Tests**: Add or improve test coverage
- 💬 **Community**: Help answer questions and provide feedback

## 📄 License

This project is licensed under the [MIT License](LICENSE) - see the [LICENSE](LICENSE) file for details.

```
MIT License

Copyright (c) 2024 Gazelock Team

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF TORT, CONTRACT, OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## 📞 Support

- **Issues**: [GitHub Issues](https://github.com/DrRoot85/GazeLock/issues)
- **Documentation**: [Wiki](https://github.com/DrRoot85/GazeLock/wiki)
- **Email**: support@gazelock.app
- **Discord**: Join our community on [Discord](https://discord.gg/gazelock)

## 📚 Resources

- [Jetpack Compose Guide](https://developer.android.com/jetpack/compose)
- [MediaPipe](https://ai.google.dev/edge/mediapipe)
- [Clean Architecture](https://martinfowler.com/articles/microservices-clean-architecture.html)
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Android Best Practices](https://developer.android.com/training/best-practices)

## 🙏 Acknowledgments

- Built with ❤️ by DrRoot85
- Powered by [MediaPipe](https://ai.google.dev/edge/mediapipe)
- Inspired by [Microsoft HoloLens](https://hololens.microsoft.com/)
- Design by [Figma Community](https://www.figma.com/community)

## 📮 Stay Updated

- ⭐ Star this repo to show support
- 🐛 Report bugs on GitHub
- 🔔 Enable notifications for new releases
- 📢 Follow us on [Twitter](https://twitter.com/gazelock_app)

---

**Made with ❤️ by DrRoot85**

[![Twitter](https://img.shields.io/badge/Twitter-@gazelock_app-1DA1F2?style=flat&logo=twitter)](https://twitter.com/gazelock_app)
[![GitHub](https://img.shields.io/badge/GitHub-DrRoot85-181717?style=flat&logo=github)](https://github.com/DrRoot85)
[![MIT License](https://img.shields.io/badge/License-MIT-blue.svg?style=flat)](LICENSE)

<div align="center">
  <sub>© 2024 Gazelock. Built for the future of human-computer interaction.</sub>
</div>

