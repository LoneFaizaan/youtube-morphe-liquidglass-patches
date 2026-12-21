# Changelog

## v2.7.0-custom.1 (2026-12-21)

- **Recommended YouTube updated to `21.50.522`**: rebuilt on Morphe `2.7.0-dev.8` with `21.50.522` marked non-experimental (so Morphe Manager recommends `21.50.522` instead of `21.35.448`)
- **Clean native PR `#6768` integration (`7b64d07`)**: includes all review fixes (lifecycle/memory leak cleanups, vertical scroll & release touch guards, seekbar margin restore & eager tracking, atomic photo saves with EXIF orientation & race lock, and big-heart single-fade alpha)
- **All three custom patches enabled by default**: `Liquid glass`, `Shorts seekbar position`, and `Shorts custom liked heart`

## v2.6.0-custom.3 (2026-12-21)

- Renamed bundle display name in Morphe Manager from `Morphe Patches All-in-One` to **`Liquid Glass`**
- Updated manifest `Source`, `Author`, and `Website` to point to this repository

## v2.6.0-custom.2 (2026-12-20)

- **Native settings placement**:
  - **Liquid glass** moved inside **Navigation → Navigation bar** right below *Glass navigation bar size*
  - **Shorts seekbar** and **Shorts liked heart** moved inside **Shorts → Shorts player** right below *Show Download button*
- **In-app Morphe dialog theme**: all three live preview dialogs now follow YouTube/Morphe's light, dark, and AMOLED theme (`28dp` corners, `90%` portrait width, pill buttons, subtle tonal cards, and high-contrast native blue switch toggles)
- Added `patches-bundle.json` and `CHANGELOG.md` so users can add this repository directly as a source in Morphe Manager

## v2.6.0-custom.1 (2026-12-19)

- Initial all-in-one bundle combining official Morphe Patches `2.6.0` with:
  - **Liquid glass navigation bar** (curved AGSL glass across navbar, miniplayer, menus, and thumbnail badges + detached Search + hold-and-drag magnifying lens)
  - **Shorts seekbar position** (native default YouTube seekbar draggable along the full Y-axis `0%`–`100%`)
  - **Shorts custom liked heart** (custom PNG/photo for both the side Like heart and big double-tap center heart on Shorts)
