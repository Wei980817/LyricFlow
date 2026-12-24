# LyricFlow

LyricFlow is an Android companion app for showing synchronized lyrics on a phone and Android Auto.

## Current foundation

This repository incorporates the Android Auto lyrics foundation from [GitUpGitUp/auto-lyrics](https://github.com/GitUpGitUp/auto-lyrics), which detects active media sessions (including Spotify and YouTube Music), looks up timed lyrics, and provides a phone companion screen.

LyricFlow's translation target is Simplified Chinese. The translation implementation uses Google's on-device ML Kit Translation models; the first translation for a language downloads its model and requires an internet connection. After the model is installed, translation can run on-device.

## Build

The GitHub Actions workflow builds a debug APK on pushes to `main` and via manual dispatch. Download the `LyricFlow-debug` artifact from the workflow run.

## Setup on Android

1. Install the debug APK.
2. Open LyricFlow and grant Notification Access when prompted.
3. Start playback in Spotify or YouTube Music.
4. Connect Android Auto. If the app is sideloaded and does not appear, enable Android Auto developer mode and the Unknown sources option.

## Notes

- Timed lyric availability depends on the upstream lyric providers and the track metadata.
- Machine translation quality varies by language and lyric phrasing.
- Android Auto controls which templates third-party apps may display; the app cannot draw arbitrary overlays over the car interface.
- This project is an independent adaptation. The upstream project's source is MIT-licensed; see NOTICE for attribution. No upstream signing keystore is included.
