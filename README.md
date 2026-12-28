# NEXORA

Minimal Android client for organizing VPN subscription links and server profiles.

## Current starter features
- Minimal dark/green interface inspired by the supplied reference.
- Light, dark, and system theme selection.
- Add and save subscription URLs or pasted server links.
- Recognizes common share-link prefixes (VLESS, VMess, Trojan, Shadowsocks, Hysteria2, SOCKS5, WireGuard) as profile entries.
- Source labels for Happ and Incy imports.
- GitHub Actions workflow builds a debug APK on pushes and manual runs.

## Important
This starter manages subscription/profile data. It does **not** yet contain a VPN tunnel engine, and importing an app-specific URI does not guarantee compatibility with that app's private export format. A real connection requires integrating and testing a suitable, licensed Android VPN core and implementing Android's VPN permission flow.

## Build
Open the project in Android Studio, or run:
`./gradlew assembleDebug`

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions uploads the APK as an artifact.
