# LyricFlow

LyricFlow is an Android Auto lyric companion for music playing on the phone.

## Target experience

- Detect the active Android media session (including Spotify and YouTube Music when they expose metadata).
- Find timestamped lyrics from LRCLIB.
- Show the current lyric line and its Simplified Chinese translation on Android Auto.
- Provide a phone companion screen for setup and lyric preview.

## Development status

This repository has been created and the first build pipeline is being established. The initial CI job builds the upstream open-source Android Auto lyrics baseline from [GitUpGitUp/auto-lyrics](https://github.com/GitUpGitUp/auto-lyrics) so we can verify the Android Auto toolchain before bringing the implementation into this repository and adding bilingual translation.

**The first CI artifact is a baseline test build, not yet the finished LyricFlow app.** It does not yet include the requested two-line original + Chinese translation feature.

## First-time Android Auto testing

For sideloaded development builds, Android Auto may require Developer mode and the "Unknown sources" developer setting. The app must be tested while parked. Android Auto imposes driver-distraction and app-category restrictions; Play Store distribution requires separate review.

## Upstream

The initial technical baseline is based on the MIT-licensed [Auto Lyrics](https://github.com/GitUpGitUp/auto-lyrics) project. Its license and notices must be retained when source files are incorporated.

## Planned milestones

1. Verify baseline Android Auto APK build.
2. Import and maintain the Android source in this repository.
3. Add original lyric + Simplified Chinese translation as a two-line display.
4. Add Thai, Korean and English translation support with on-device/free-first translation.
5. Test Spotify and YouTube Music media-session compatibility on a Samsung device and a real Android Auto head unit.
