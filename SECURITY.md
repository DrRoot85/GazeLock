# Security Policy

## Supported Versions

Use this section to tell users about which versions of the project are currently being supported with security updates.

| Version | Supported          |
|---------| ------------------- |
| 1.1.x   | ✅ Latest           |
| < 1.1    | ❌ Deprecated       |

## Reporting a Vulnerability

We take the security of GazeLock seriously. If you believe you've found a security vulnerability, please report it to us as described below.

### How to Report

1. **Open a Security Advisory** on GitHub:
   - Go to: https://github.com/DrRoot85/gazelock/security/advisories/new
   - Fill in the vulnerability details
   - Submit for review

### What to Include

- **Title**: Brief summary of the vulnerability
- **Description**: Detailed description of the issue
- **Steps to Reproduce**: How to trigger the vulnerability
- **Impact**: What could be compromised or affected
- **Affected Version**: Which version is affected
- **Proof of Concept**: Any code or scripts that demonstrate the issue

### Response Time

- **Initial Response**: Within 48 hours
- **Acknowledgment**: Within 24 hours
- **Patch Release**: Within 30 days for critical vulnerabilities

### Security Best Practices

GazeLock follows these security best practices:

- **Local Processing**: Camera frames are processed on-device and not saved
- **Gaze Lock Storage**: Only a salted hash of the sequence, keyed by the Android Keystore
- **Backups Disabled**: App data is excluded from Android backup
- **Known Limits**: The sequence can be learned by watching, and changing the device clock can skip the retry delay

### Security Updates

Security updates are released as bug fixes. Check the [Releases](https://github.com/DrRoot85/gazelock/releases) page for the latest security updates.

---

Last updated: December 2026
