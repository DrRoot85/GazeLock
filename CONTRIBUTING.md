# Contributing to Gazelock

Thank you for your interest in contributing to Gazelock! This document provides guidelines and processes for contributing to this open-source project.

## 🌟 Ways to Contribute

### Bug Reports

When filing a bug report, please include:

- A clear and descriptive title
- Steps to reproduce the issue
- Expected behavior vs actual behavior
- Device information (model, Android version)
- Screenshots or logs if applicable

### Feature Requests

We welcome feature suggestions! Please provide:

- A clear description of the proposed feature
- Use case or problem it solves
- Any relevant examples or references
- Potential implementation ideas (optional)

### Code Contributions

#### Before You Start

1. Fork the repository
2. Clone your fork:
   ```bash
   git clone https://github.com/yourusername/gazelock.git
   cd gazelock
   ```
3. Create a branch for your changes:
   ```bash
   git checkout -b feature/your-feature-name
   ```

#### Development Guidelines

- Follow existing code style and patterns
- Write clear, descriptive commit messages
- Test your changes thoroughly
- Update documentation if needed

#### Commit Message Convention

Use the following format:

```
<type>(<scope>): <subject>

<body>

<footer>
```

Types:
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting, etc.)
- `refactor`: Code refactoring
- `test`: Adding or updating tests
- `chore`: Maintenance tasks

Example:
```
feat(ui): add eye tracking calibration feature

This feature allows users to calibrate their eye tracking system
for better accuracy and responsiveness.

Closes #123
```

## 📋 Pull Request Process

1. **Create a Pull Request** from your feature branch
2. **Fill out the PR template** with detailed information
3. **Link to relevant issues** using keywords like `Closes #123`
4. **Ensure all CI/CD checks pass**
5. **Be ready to respond** to feedback and make requested changes

### PR Checklist

- [ ] Code follows project style guidelines
- [ ] Self-tests included and passing
- [ ] Documentation updated if needed
- [ ] Changes are focused and minimal
- [ ] No unnecessary code changes
- [ ] Commit messages are clear and descriptive

## 🧪 Testing

### Running Tests

```bash
# Unit tests
./gradlew test

# Integration tests
./gradlew connectedAndroidTest

# Build without tests
./gradlew assembleDebug
```

### Testing Guidelines

- Write tests for all new features
- Update existing tests when behavior changes
- Aim for good coverage in critical paths
- Include edge case testing

## 📝 Code Style

### Kotlin Style Guide

- Follow [Kotlin style guide](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable and function names
- Keep functions short and focused
- Add comments for complex logic

### Git Guidelines

- Use descriptive branch names
- Write clear commit messages
- Rebase before creating PRs (if using interactive mode)
- Don't force push to shared branches

## 🏭 Build & Development

### Prerequisites

- Android Studio Hedgehog or later
- JDK 17 or later
- Android SDK with API 34

### Quick Start

```bash
# Sync project
./gradlew sync

# Build debug version
./gradlew assembleDebug

# Run tests
./gradlew test
```

## 🤝 Code Review

All PRs undergo code review by maintainers. During review, we'll:

- Check code quality and style
- Verify tests are adequate
- Ensure documentation is complete
- Assess impact on existing features

### What to Expect

- Review time: 1-3 business days
- Detailed feedback on changes
- Suggestions for improvements
- Clear indication of approval/rejection

## 📚 Resources

- [Gazelock Issues](https://github.com/yourusername/gazelock/issues)
- [Gazelock Wiki](https://github.com/yourusername/gazelock/wiki)
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Jetpack Compose Guide](https://developer.android.com/jetpack/compose)
- [Google ML Kit Documentation](https://developers.google.com/ml-kit)

## 🎯 First-Time Contribution

Looking for your first contribution? Check out:

- [Good First Issues](https://github.com/yourusername/gazelock/issues?q=label:%22good+first+issue%22)
- [Help Wanted Issues](https://github.com/yourusername/gazelock/issues?q=label:%22help+wanted%22)

## 📧 Contact

Have questions? Reach out to:

- Open a discussion on GitHub
- Email: contributors@gazelock.app
- Join our community chat

---

Thank you for contributing to Gazelock! 🦊
