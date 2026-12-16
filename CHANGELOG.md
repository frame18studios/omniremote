# Changelog

All notable changes to OmniRemote. Releases are cut in batches when a group of changes is
worth shipping, not for every commit.

## Unreleased

Planned for the next release (IR accuracy pass):

- Complete protocol set (RC6, JVC, Thomson, Samsung36, Sharp, Pioneer, Denon, RCMM, …)
- Proper repeat frames for hold-to-repeat (NEC repeat burst, RC5/RC6 toggle)
- Freeze-on-touch in the auto-sweeper so the saved code is the one that reacted
- Two-phone emitter check
- Per-device verified key map (mark keys working/dead)
- Volume punch-through and combined TV + set-top-box screen
- Full searchable Flipper-IRDB index

## 1.2.0 — 2026-12-16

- **Find my remote:** *Auto-test all packs* cycles every bundled pack and its test keys by
  itself; tap **IT WORKED** to lock the reacting pack in.
- **Discover a code:** *Auto-test every preset* sweeps all command bytes of every built-in
  preset unattended; sweep position is remembered.

## 1.1.0 — 2026-12-16

- **Find my remote** wizard (manual test flow).
- **Hold-to-repeat** on remote keys.
- Fuzzer presets for Konka `0109`, `011B`, `0101`; resume support.
- Adaptive launcher icon.

## 1.0.1 — 2026-12-16

- In-app updater wired to GitHub Releases.
- Adaptive launcher icon; settings snackbars on the shared host.
- CI release pipeline validated end-to-end with signed APK.

## 1.0.0 — 2026-12-16

- First release: IR remote with bundled code packs, code fuzzer, discovered-button storage,
  and GitHub self-updates.
