# Contributing to GazeLock

Welcome to GazeLock! Thank you for your interest in contributing to this open-source project. This document provides guidelines and information for contributors.

## 🎯 Ways to Contribute

We welcome contributions in many forms:

- 🐛 **Bug Reports**: Report issues you encounter with the app
- ✨ **Feature Requests**: Suggest new features or improvements
- 📝 **Documentation**: Improve existing docs or add new ones
- 🧪 **Tests**: Add or improve test coverage
- 💬 **Community**: Help answer questions and provide feedback
- 🎨 **UI/UX**: Improve the user interface and experience
- 🔒 **Security**: Report security vulnerabilities
- 🌍 **Localization**: Translate the app to new languages
- 📦 **CI/CD**: Improve continuous integration and deployment

## 📋 Before You Get Started

### Code of Conduct

Please read and follow our [Code of Conduct](CODE_OF_CONDUCT.md). We strive to maintain a welcoming and inclusive environment.

### Issues

Before creating a new issue, please check if there's already an open issue for it. If not, you can create one with:

- **Bug Reports**: Include steps to reproduce, expected behavior, and actual behavior
- **Feature Requests**: Provide a clear description of the feature and why it's needed
- **Documentation Issues**: Link to the relevant documentation

### Pull Requests

Pull requests are how contributors submit code changes for review. Here's what to include:

- A clear and descriptive title
- A detailed description of the changes
- Any related issues (use "Fixes #issue-number" to close issues automatically)
- Screenshots or videos for UI changes
- Test coverage for new features

## 🚀 Development Setup

### Prerequisites

- Android Studio Hedgehog or later
- JDK 17 or later
- Android SDK with API level 34+
- Git

### Clone and Setup

```bash
# Clone the repository
git clone https://github.com/DrRoot85/GazeLock.git
cd Gazelock

# Open in Android Studio
# Or use command line build
./gradlew build
```

## 🛠️ Development Workflow

### Branching Strategy

We use a Git flow-inspired workflow:

```
main (production-ready)
  └── develop (feature development)
        └── feature/your-feature-name (your branch)
```

### Creating a Branch

```bash
# Create a new branch
git checkout -b feature/your-feature-name

# Make your changes
git add .
git commit -m "feat: add your feature description"
```

### Commit Messages

Follow [Conventional Commits](https://www.conventionalcommits.org/) specification:

- `feat:` New feature
- `fix:` Bug fix
- `docs:` Documentation changes
- `style:` Code style changes (formatting)
- `refactor:` Code refactoring
- `test:` Adding or updating tests
- `chore:` Maintenance tasks

Example: `feat: add eye-tracking calibration feature`

### Code Review

All pull requests must pass:

1. **CI/CD Checks**: All automated tests must pass
2. **Code Quality**: ktlint and detekt checks must pass
3. **Code Review**: At least one maintainer must approve
4. **Tests**: New features must have tests
5. **Documentation**: Update relevant documentation

## 📝 Guidelines

### Code Style

- Follow [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable and function names
- Keep functions short and focused
- Add comments for complex logic
- Use overloads when appropriate
- Follow existing code patterns in the project

### Testing

- Write unit tests for all new features
- Aim for at least 70% test coverage
- Include integration tests for critical paths
- Document test expectations

### Documentation

- Update README.md for significant changes
- Add Javadoc/comments for public APIs
- Update CHANGELOG.md for releases
- Maintain inline documentation

### Privacy & Security

- Respect user privacy in all features
- Follow security best practices
- Use encryption for sensitive data
- Document any data collection

## 🌐 Open Source Principles

### Why Open Source?

GazeLock is open-source to:

- ✅ Enable community innovation
- ✅ Build trust through transparency
- ✅ Foster collaboration
- ✅ Share knowledge and best practices
- ✅ Allow independent verification

### Our Values

- **Openness**: Share code and ideas freely
- **Collaboration**: Work together to improve the project
- **Transparency**: Be clear about decisions and changes
- **Inclusivity**: Welcome contributors from all backgrounds
- **Quality**: Maintain high standards for code and documentation

## 📦 Releasing

Releases are managed by project maintainers:

1. Create a new release branch
2. Update CHANGELOG.md
3. Update version numbers
4. Commit changes
5. Create GitHub release
6. Publish to Google Play Console (for Android apps)

## 🤝 Getting Help

- **Discussions**: Use GitHub Discussions for general questions
- **Issues**: Report bugs or request features
- **Email**: contact@gazelock.app
- **Office Hours**: Weekly community calls (TBD)

## 🎓 Learning Resources

- [Contributing to Open Source](https://opensource.guide/)
- [Android Developers Documentation](https://developer.android.com/)
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Clean Architecture](https://martinfowler.com/articles/microservices-clean-architecture.html)

## 💖 Thank You!

We appreciate your contributions to GazeLock. Every contribution, no matter how small, makes a difference!

---

**Questions?** Reach out to us on [GitHub Discussions](https://github.com/DrRoot85/GazeLock/discussions) or email us at [support@gazelock.app](mailto:support@gazelock.app).
