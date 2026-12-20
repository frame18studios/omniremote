# OmniRemote

<img src="docs/icon.svg" width="96" align="right" alt="OmniRemote icon" />

[![Release](https://img.shields.io/github/v/release/frame18studios/omniremote)](https://github.com/frame18studios/omniremote/releases/latest)
[![Build](https://github.com/frame18studios/omniremote/actions/workflows/build.yml/badge.svg)](https://github.com/frame18studios/omniremote/actions/workflows/build.yml)

An open-source **IR + Wi-Fi** remote for Android. No ads, no accounts, no cloud — it fires
your phone's built-in IR blaster directly through Android's `ConsumerIrManager`, updates
itself straight from this repository's GitHub Releases, and is built to grow into Wi-Fi
control for the same devices.

Built first to control a **BPL 55U-A4310 Android TV (Konka board)** and a
**Videocon d2h set-top box**, and designed to grow into a full IR + Wi-Fi remote.

The app icon is a white remote with a round button, emitting one warm IR arc and two blue
wireless arcs on a navy tile (adaptive, legacy and Android 13 themed-icon layers).

## Screenshots

| Home | TV remote | Cable box | Setup & tools |
| --- | --- | --- | --- |
| <img src="docs/shots/home.png" width="180" /> | <img src="docs/shots/remote.png" width="180" /> | <img src="docs/shots/remote2.png" width="180" /> | <img src="docs/shots/tools.png" width="180" /> |

## What works

- **Two remotes, side by side** — one screen for the **BPL 55U-A4310 Android TV** and one for
  the **Videocon d2h box**. Open either, switch between them from the top bar, and each keeps
  its own locked code pack.
- **Code packs** bundled from [Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB):
  BPL (RC5), Konka `KK-Y199` / `KK-Y250A` (NECext `0x0119`), Android TV (NEC `0x01`),
  Videocon TV and Videocon SAT (raw; their unnamed D-pad keys were named up/left/right/down by
  matching the decoded command bytes). Every button is tappable.
- **Remote screen** — a near-black remote face with a round D-pad (▲ ◀ OK ▶ ▼), tall VOL and CH
  rockers at the sides, and a six-button cluster underneath: Back, Home, 123 (type digits),
  Mute, Menu and HDMI. Tap a direction, hold it to repeat, or swipe across the pad to send a
  direction. Tap to transmit, hold to repeat using the protocol's real repeat frame (NEC short
  burst, Samsung repeat, RC5/RC6 toggle bit kept stable while held). In landscape the pad and
  the buttons sit side by side. The screen stays awake while a remote is open.
- **Home and Setup & tools** — Home shows the TV and d2h cards with their status and saved
  scenes; Setup & tools is a two-column grid of tiles for finding codes, checking the IR
  blaster, importing/exporting codes, the online database and every bundled pack.
- **Volume punch-through** on the d2h remote: VOL/MUTE can be routed to the TV instead of
  the box.
- **Find my remote wizard** per device — *Auto-test packs* sends POWER plus VOL+ (TV) or
  CH+/OK (d2h) for every matching pack, every 2 seconds. The **IT WORKED** button freezes the
  sweep on touch-down, so you lock exactly the code that was just sent.
- **Code fuzzer / signal finder** — sweep the command byte for a chosen protocol + address
  (with presets for Konka `0119` / `0109` / `011B` / `0101`, Android TV `01`, BPL RC5 `18`),
  or hit *Auto-test every preset* to sweep all of them unattended. Preset and command
  position are remembered, so a sweep resumes where it stopped; a *Reset sweep position*
  button rewinds it to the start.
- **IR emitter check** — a camera-based check: sends pulses while you watch the blaster
  through a second phone's camera (IR shows as a purple/white flicker).
- **Verify buttons** — walk every key of a pack, send it, mark it *Works* or *Dead*. Dead
  keys are dimmed on the remote grid, and the map is persisted per pack.
- **Get more buttons** — a searchable index of 478 TV and set-top-box remotes from
  [Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB) is bundled in the app. Search a brand
  or model, and the remote file is downloaded on demand, cached on the phone and opened as a
  full remote.
- **Scenes** — record a sequence of presses from any remote (gaps included), name it, and
  replay it with one tap from Home.
- **Wi-Fi TV remote** — pair with the Android TV over your network: enter the TV's IP, type
  the code it shows, and the ATV keys (Home, D-pad, media, numbers…) go over Wi-Fi instead of
  IR. Falls back to IR whenever Wi-Fi isn't connected.
- **Wake-on-LAN** — save the TV's MAC address and wake it from the TV remote menu.
- **Home-screen widget + Quick Settings tile** — one-tap Power for the TV or the d2h box
  without opening the app.
- **Paste / share codes** — import Flipper `.ir`, Pronto Hex, LIRC `raw_codes` or plain raw
  microsecond lists, test them, save them to *My Discovered Buttons*, and export/share `.ir`
  files.
- **Persistence** — discovered buttons, locked packs, sweep position and dead-key maps are
  stored locally.
- **In-app updates** — the app asks the GitHub API for the latest Release and installs the
  new APK itself. No store, no browser, no manual sideloading after the first install.

## Supported protocols

NEC, NECext, NEC42, NEC42ext, Samsung32/36, Sony SIRC 12/15/20, RC5, RC5X, RC6/RC6A, RCMM,
Konka, Panasonic (Kaseikyo), JVC, Thomson, Sharp, Denon, Pioneer, Sanyo, Mitsubishi, RCA and
raw microsecond patterns. Encoders follow the Flipper Zero firmware timings (the reference
Flipper `.ir` files were written against) and IRremoteESP8266 constants for the remaining
protocols.

## Install

Grab `OmniRemote.apk` from the [latest release](https://github.com/frame18studios/omniremote/releases/latest) and open it on the
phone. Allow *Install unknown apps* for your file manager if Android asks.

Requires Android 6.0 (API 23) or newer and a phone with an IR emitter.

## Build

Requirements: JDK 17 or newer, Android SDK (platform 34 + build-tools 34.0.0). The Gradle
wrapper is included and provisions the rest, so nothing else is needed.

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

## Testing

```bash
./gradlew :app:testDebugUnitTest
```

The unit tests cover IR encoding and repeat frames, code import/export (Flipper `.ir`,
Pronto hex, LIRC) and every bundled code pack (`PackIntegrityTest`), so a broken or
mis-named pack fails the build instead of the remote.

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
  data/      asset library loader, storage, device profiles, code import/export, scenes, Wake-on-LAN
  wifi/      Android TV Remote v2 client, pairing and protobuf messages
  update/    GitHub release checker, APK downloader/installer
  ui/        Compose screens (home, remote, wizard, verify, fuzzer, import/export, settings)
  widget/    home-screen widget and Quick Settings tile
  model/     IrKey / IrDevice
app/src/main/assets/packs/   bundled Flipper .ir code packs
app/src/test/               JVM unit tests
```

## Roadmap

- Bundle the full Flipper-IRDB / irdb databases via a build script.
- Custom button layout editor and more saved devices.
- Finish Wi-Fi pairing on real Android TVs: voice search and text input.
- Desktop capture tool (Arduino / USB IR receiver) to harvest unknown remotes.
- iOS is out of scope for IR: iPhones have no IR emitter.

## Troubleshooting

- **"The installed OmniRemote is signed with a different key"** — the copy on the phone is
  a debug build or was signed with another keystore. Uninstall it once, install the official
  APK, and later in-app updates will install normally.
- **"App not installed" from the system installer** — usually the same cause, or installs
  from unknown sources are blocked for OmniRemote in the phone's settings.
- **"This phone can't send infrared"** — the phone has no IR emitter. Wi-Fi control still
  works on Android TV.
- **No update found right after a release** — GitHub's "latest release" endpoint can lag a
  few minutes; the app checks again on the next launch.

## License

MIT for the code (see `LICENSE`). Bundled IR data keeps its upstream licenses.
