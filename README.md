# Sleep Never

A tiny Control Center tile that switches your screen timeout to **Never** with one tap, and back again with another.

**Made specially for the Redmi 15 4G and HyperOS.**

## Features

- One tap sets screen timeout to Never
- Tap again to restore your previous timeout (30 seconds if none was saved)
- Tile stays in sync when you change the value in Settings
- Clean dark interface
- No background loop, no internet permission, no ads
- Lightweight, plain Java with no third-party libraries

## Requirements

- Android 14 or later
- HyperOS (designed for it)

**Tested on:** Redmi 15 4G, Android 16

## Install

1. Download the latest `SleepNever-<version>.apk` from [Releases](https://github.com/The-Arafatul-Islam/Sleep-Never/releases/latest).
2. Install it and open **Sleep Never**.
3. Tap **Allow permission** and enable *Modify system settings*.
4. Tap **Add tile to Control Center**, or add it from the Control Center edit screen.

## One-time setup

1. In Settings, set Sleep to **Never**.
2. Open the app and tap **Save current value as Never**.

## How it works

The app reads and writes the system screen timeout value. It checks the value only while the tile or app is visible, using Android's `TileService` and `ContentObserver`.

## Permission and privacy

`WRITE_SETTINGS` (*Modify system settings*) is needed to change the screen timeout. The app changes nothing else, collects no data and has no internet access.

> Keeping the screen on uses more battery. Switch back when you are done.

## Build it yourself

1. Fork this repository.
2. Add the Actions secrets `KEYSTORE_BASE64` and `KEY_PASSWORD` (PKCS12 keystore, same password for store and key).
3. Run the **Build APK** workflow manually from the Actions tab.

## Credits

- **App idea and vibe coding:** [Arafatul Islam](https://github.com/The-Arafatul-Islam)
- **Code:** Claude (Anthropic)

## License

[MIT](LICENSE)
