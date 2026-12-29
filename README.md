# Gazelock 🦊

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![GitHub Stars](https://img.shields.io/github/stars/DrRoot85/GazeLock?style=social)](https://github.com/DrRoot85/GazeLock/stargazers)
[![GitHub Forks](https://img.shields.io/github/forks/DrRoot85/GazeLock?style=social)](https://github.com/DrRoot85/GazeLock/network)
[![GitHub Issues](https://img.shields.io/github/issues/DrRoot85/GazeLock?style=social)](https://github.com/DrRoot85/GazeLock/issues)

Gazelock is an innovative Android application that uses eye-tracking technology to enable hands-free interaction and automation. Built as an open-source project, it demonstrates cutting-edge mobile technology while maintaining a clean, modern user interface and prioritizing user privacy.

![Gazelock Screenshot](assets/screenshot.png)

## 🌟 Key Features

- 👁️ **Eye-Tracking Interface**: Control the app using natural eye movements with high accuracy
- 🤖 **Smart Automation**: Automate repetitive tasks with voice commands and gestures
- 🎨 **Modern UI**: Beautiful, intuitive interface built with Jetpack Compose
- 🔒 **Privacy-First**: Your eye-tracking data is processed locally on-device
- 🌐 **Open Source**: Built on open-source principles, available on [GitHub](https://github.com/DrRoot85/GazeLock)
- 🎯 **Accessibility**: Enhances accessibility for users with motor impairments
- 🔋 **Power Efficient**: Optimized for battery life with intelligent resource management

## 📦 Available Modules

```
gazellock/
├── app/                    # Main application module
├── domain/                 # Domain layer with use cases and repositories
├── data/                   # Data layer with repositories and data sources
├── ui/                     # UI layer with Jetpack Compose components
└── shared/                 # Shared code and utilities
```

## 🏗️ Architecture

Gazelock follows **Clean Architecture** principles:

```
┌─────────────────┐     ┌──────────────┐
│      UI Layer   │────▶│  Domain Layer│
└─────────────────┘     └──────────────┘
                              │
┌─────────────────┐     ┌──────────────┐
│   Data Layer    │◀────│   Domain     │
└─────────────────┘     └──────────────┘
                              │
                        ┌────▼────┐
                        │ External│
                        │ Services│
                        └─────────┘
```

### Architecture Principles

- **Separation of Concerns**: Clear boundaries between layers
- **Testability**: Business logic is decoupled from UI and data
- **Flexibility**: Easy to swap implementations without affecting other layers
- **Maintainability**: Modular design makes code easier to understand and maintain

## 📁 Project Structure

```
gazellock/
├── app/                          # Main application module
│   ├── src/main/
│   │   ├── java/com/gazelock/
│   │   │   ├── ui/              # UI components and screens
│   │   │   │   ├── screens/     # Application screens
│   │   │   │   ├── components/  # Reusable UI components
│   │   │   │   └── themes/      # Theme and styling
│   │   │   ├── domain/          # Domain logic and use cases
│   │   │   │   ├── usecases/    # Business logic
│   │   │   │   └── models/      # Domain models
│   │   │   └── data/            # Data sources and repositories
│   │   │       ├── repositories/ # Data repositories
│   │   │       └── datasources/ # External data sources
│   │   └── res/                 # Resources (layouts, drawables, etc.)
│   ├── build.gradle.kts         # Module-level build configuration
│   ├── GradleFile               # Application Gradle file
│   ├── proguard-rules.pro       # ProGuard rules for optimization
│   └── AndroidManifest.xml      # Application manifest
├── domain/                       # Domain layer (shared)
├── data/                         # Data layer (shared)
├── ui/                           # UI components (shared)
├── shared/                       # Shared code and utilities
│   ├── core/                     # Core utilities and extensions
│   ├── utilities/                # Helper functions and classes
│   └── models/                   # Shared data models
├── gradle/                       # Gradle configuration
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── build.gradle.kts              # Root build configuration
├── settings.gradle.kts           # Project settings
├── build.gradle                  # Legacy build configuration
├── settings.gradle               # Legacy settings
├── README.md                     # Project documentation
├── DEVELOPMENT.md                # Development setup guide
├── PROJECT_STRUCTURE.md          # Detailed project structure
├── CONTRIBUTING.md               # Contribution guidelines
├── CODE_OF_CONDUCT.md           # Community standards
├── SECURITY.md                   # Security policy
├── CHANGELOG.md                  # Change log
├── TODO.md                       # Pending tasks
├── LICENSE                       # MIT License
├── CI_CD_TESTING.md              # CI/CD testing documentation
└── local.properties.example      # Example local properties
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
   cd Gazelock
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
# Sync project
./gradlew sync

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

- **High Precision**: Sub-degree accuracy using ML Kit Eye Tracking API
- **Multi-Point Tracking**: Track multiple gaze points simultaneously
- **Auto-Calibration**: Automatic calibration for better accuracy
- **Motion Compensation**: Compensates for head movements

### Automation

- **Voice Commands**: Natural language processing for voice control
- **Gesture Recognition**: Recognize hand gestures for automation
- **Task Scheduling**: Schedule automated tasks at specific times
- **Smart Reminders**: Intelligent reminders based on context

### Privacy

- **On-Device Processing**: All eye-tracking data processed locally
- **No Cloud Storage**: Data never leaves your device
- **Encrypted Storage**: Sensitive data encrypted at rest
- **User Consent**: Transparent privacy settings and consent management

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

# Check code quality
./gradlew ktlintCheck
./gradlew detektCheck
```

### Code Quality Tools

- **ktlint**: Code style checking
- **Detekt**: Static code analysis
- **Spotless**: Code formatting and cleaning

## 🤝 Contributing

We welcome contributions from the community! Here's how you can help:

### Getting Started

1. **Fork the Repository**
   ```bash
   git clone https://github.com/yourusername/gazelock.git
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
- [Android ML Kit](https://developers.google.com/ml-kit)
- [Clean Architecture](https://martinfowler.com/articles/microservices-clean-architecture.html)
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Android Best Practices](https://developer.android.com/training/best-practices)

## 🙏 Acknowledgments

- Built with ❤️ by DrRoot85
- Powered by [Android ML Kit](https://developers.google.com/ml-kit)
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

```', 

## 📦 Available Modules

- **app**: Main application module
- **domain**: Domain layer with use cases and repositories
- **data**: Data layer with repositories and data sources
- **ui**: UI layer with Jetpack Compose components

## 🏗️ Architecture

The app follows a clean architecture pattern:

```
┌─────────────────┐     ┌──────────────┐
│      UI Layer   │────▶│  Domain Layer│
└─────────────────┘     └──────────────┘
                              │
┌─────────────────┐     ┌──────────────┐
│   Data Layer    │◀────│   Domain     │
└─────────────────┘     └──────────────┘
                              │
                        ┌────▼────┐
                        │ External│
                        │ Services│
                        └─────────┘
```

## 📁 Project Structure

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
├── build.gradle           # Root build configuration
├── settings.gradle        # Project settings
├── settings.gradle.kts    # Kotlin settings
├── README.md              # Project documentation
├── DEVELOPMENT.md         # Development setup guide
├── PROJECT_STRUCTURE.md   # Detailed project structure
├── LICENSE                # MIT License
├── CONTRIBUTING.md        # Contribution guidelines
├── CODE_OF_CONDUCT.md    # Community standards
└── gradle.properties      # Gradle properties
```

## 🚀 Quick Start

### Prerequisites

- Android Studio Hedgehog or later
- JDK 17 or later
- Android SDK with API level 34

### Build & Run

```bash
# Sync project
./gradlew sync

# Build debug version
./gradlew assembleDebug

# Run tests
./gradlew test
```

## 🌟 Features

- **Eye-tracking Interface**: Control the app using natural eye movements
- **Smart Automation**: Automate repetitive tasks with voice commands
- **Modern UI**: Beautiful, intuitive interface built with Jetpack Compose
- **Privacy-First**: Your eye-tracking data is processed locally
- **Open Source**: Built on open-source principles and available on [GitHub](https://github.com/DrRoot85/GazeLock)

## 🤝 Contributing

We welcome contributions! Please read our [CONTRIBUTING.md](CONTRIBUTING.md) guidelines before submitting changes.

All contributions are welcome, whether you're fixing bugs, adding features, or improving documentation.

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

- **Issues**: [GitHub Issues](https://github.com/DrRoot85/GazeLock/issues)
- **Documentation**: [Wiki](https://github.com/DrRoot85/GazeLock/wiki)
- **Email**: support@gazelock.app

---

Made with ❤️ by DrRoot85
