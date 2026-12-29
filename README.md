# Gazelock - Open Source Android Eye Tracking App

Gazelock is an innovative Android application that uses eye-tracking technology to enable hands-free interaction and automation. This open-source project demonstrates cutting-edge mobile technology while maintaining a clean, modern user interface.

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
