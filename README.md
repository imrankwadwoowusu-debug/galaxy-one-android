# Galaxy One

An experimental Android workspace and container launcher UI built with Kotlin and Jetpack Compose, styled with a dark OneOS-inspired card carousel and diagnostic snapshot tools.

## Features

- **OneOS-Style Dark Carousel:** Browse workspace space cards horizontally with flavor-based gradients (`LineageOS`, `PixelOS`, `ColorOS`, `Stock`), status pills, overflow menus, and quick **Set up** / **Enter** actions.
- **Space Creation & Management:** Add custom spaces with a name, OS flavor, and storage quota (MB), reset space usage counters, and switch between the host view and an active space.
- **Diagnostic Snapshots:** Copy a JSON diagnostic snapshot of the host or active space state directly to the clipboard from the status banner or card menu.
- **Automated APK Builds:** Uses GitHub Actions to compile debug APKs on push and upload `galaxy-one-debug-apk` as a build artifact.

## Project Structure

- `app/src/main/java/com/galaxyone/spaces/MainActivity.kt` — Jetpack Compose UI, space state management, and clipboard JSON snapshot logic.
- `.github/workflows/` — GitHub Actions workflow configuration for building the Android debug APK.

## Building & Installing

1. Push changes to the `main` branch on GitHub to trigger the **Build Android APK** workflow.
2. Open the completed run under the **Actions** tab and download the `galaxy-one-debug-apk` artifact.
3. Extract `app-debug.apk` and install it on your Android device (enable **Install unknown apps** for your browser or file manager if prompted).

## Root & Container Note

The current UI manages workspace cards, quotas, and diagnostic JSON snapshots in app memory. Real container or runtime switching on a rooted Android device requires root shell orchestration (`su`), a dedicated container backend/rootfs on storage, and careful testing to avoid data loss or boot issues.

## Disclaimer

Experimental software provided as-is. Always back up important data before testing root commands, filesystem mounts, or system-level tools.
