# OmniRemote

[![Release](https://img.shields.io/github/v/release/frame18studios/omniremote)](https://github.com/frame18studios/omniremote/releases/latest)
[![Build](https://github.com/frame18studios/omniremote/actions/workflows/build.yml/badge.svg)](https://github.com/frame18studios/omniremote/actions/workflows/build.yml)

An open-source **IR + Wi-Fi** remote for Android. No ads, no accounts, no cloud — it fires
your phone's built-in IR blaster directly through Android's `ConsumerIrManager`, updates
itself straight from this repository's GitHub Releases, and is built to grow into Wi-Fi
control for the same devices.

Built first to control a **BPL 55U-A4310 Android TV (Konka board)** and a
**Videocon d2h set-top box**, and designed to grow into a full IR + Wi-Fi remote.

## What works

- **Code packs** bundled from [Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB):
  BPL (RC5), Konka `KK-Y199` / `KK-Y250A` (NECext `0x0119`), Android TV (NEC `0x01`),
  Videocon TV and Videocon SAT (raw). Every button is tappable.
- **Full remote grid** — tap any button to transmit, hold a button to repeat it
  (needed for volume and channel on most TVs).
- **Find my remote wizard** — *Auto-test all packs* sends POWER/VOL+ for every bundled pack in
  likelihood order (Konka first) by itself, every 2 seconds, and moves on automatically.
  Tap the big **IT WORKED** button the instant the TV reacts and that pack becomes your active
  pack. Manual single-key testing is still there underneath.
- **Code fuzzer / signal finder** — sweep the command byte for a chosen protocol + address
  (with presets for Konka `0119` / `0109` / `011B` / `0101`, Android TV `01`, BPL RC5 `18`),
  or hit *Auto-test every preset* to sweep all of them unattended; tap *It worked* the moment
  the device reacts and save the button to *My Discovered Buttons*. The sweep position is
  remembered so you can pick up where you stopped.
- **Persistence** — discovered buttons are stored locally and shown as a device.
- **In-app updates** — the app asks the GitHub API for the latest Release and installs the
  new APK itself. No store, no browser, no manual sideloading after the first install.

## Supported protocols

NEC, NECext, Samsung32, Sony SIRC 12/15/20, RC5, Konka, Panasonic (Kaseikyo), and raw
microsecond patterns.

## Install

Grab `OmniRemote.apk` from the [latest release](https://github.com/frame18studios/omniremote/releases/latest) and open it on the
phone. Allow *Install unknown apps* for your file manager if Android asks.

Requires Android 6.0 (API 23) or newer and a phone with an IR emitter.

## Build

Requirements: JDK 17, Android SDK (platform 34 + build-tools 34.0.0). The Gradle wrapper is
included, so nothing else is needed.

```bash
./gradlew :app:assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`

Release builds are signed when `keystore.properties` exists at the repo root:

```properties
storeFile=keystore/release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

Without it the build still works and produces an unsigned APK.

## In-app update source

The app resolves the repository in this order:

1. `github.owner` / `github.repo` from `gradle.properties` (baked into `BuildConfig`).
2. Values entered on the in-app **Settings** screen (persisted on the device).

Set `github.owner` to your GitHub username before shipping, so the app auto-checks on launch:

```properties
github.owner=frame18studios
github.repo=omniremote
```

The updater reads `GET /repos/{owner}/{repo}/releases/latest`, compares the tag against the
installed `versionName`, downloads the first `.apk` asset through `DownloadManager`, and opens
the system installer.

## Publishing an update

Bump the version and push a tag:

```bash
git tag v1.0.1
git push origin v1.0.1
```

`.github/workflows/release.yml` builds the signed APK, attaches it to a GitHub Release, and
every installed copy then offers the update. You can also trigger the workflow manually with
a version number, or run `.\publish.ps1 1.0.1` locally to do the same thing from this machine.

To enable release signing in CI, add these repository secrets
(*Settings → Secrets and variables → Actions*):

| Secret | Contents |
|---|---|
| `KEYSTORE_BASE64` | `base64 -w0 keystore/release.jks` |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | key alias |
| `KEY_PASSWORD` | key password |

Without them CI still publishes an **unsigned** APK (fine for local testing, not installable
over an existing signed install).

## Add more code packs

Drop any Flipper `.ir` file into `app/src/main/assets/packs/`. It is parsed at startup.
Growing to the full IR database is a matter of bundling more files.

## Project layout

```
app/src/main/java/com/omniremote/app/
  ir/        protocol encoders, .ir parser, ConsumerIrManager wrapper
  data/      asset library loader, discovered-button storage
  update/    GitHub release checker, APK downloader/installer
  ui/        Compose screens (home, remote, fuzzer, settings)
  model/     IrKey / IrDevice
```

## Roadmap

- Bundle the full Flipper-IRDB / irdb databases via a build script.
- Custom button layout editor and multi-device screens.
- Wi-Fi / Android TV remote (Google TV protocol) alongside IR.
- Desktop capture tool (Arduino / USB IR receiver) to harvest unknown remotes.
- iOS is out of scope for IR: iPhones have no IR emitter.

## License

MIT for the code (see `LICENSE`). Bundled IR data keeps its upstream licenses.
