# Security Policy

## Reporting a Vulnerability

Please report suspected security vulnerabilities privately rather than through public issues, discussions, or pull requests. Use GitHub's private vulnerability reporting feature for this repository when available, or contact the maintainers at [CONTACT](mailto:anonymous.matrixtm26.dev@gmail.com).

Include the affected version or commit, relevant environment details, potential impact, and a concise description sufficient to assess the report. Do not include access tokens, real credentials, private data, or details about systems you are not authorized to access.

## GitHub OAuth Tokens

GitPulse stores the OAuth access token in Android `SharedPreferences` on the device. Treat the token as sensitive. Do not include it in bug reports, screenshots, or logs. If a device is lost or a token may have been exposed, revoke the GitPulse OAuth authorization through GitHub settings.

## Response

The maintainers will review reports and coordinate any investigation, fix, and disclosure with the reporter as practical. Response and remediation timing depends on severity, reproducibility, and project capacity. Please allow time for a fix before sharing vulnerability details publicly.

<p align="center">Copyright &copy; 2023-2026 MatrixTM26</p>
