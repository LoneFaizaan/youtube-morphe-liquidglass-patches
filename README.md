# YouTube Morphe Patches — All-in-One (Liquid Glass + Shorts)

One single `.mpp` patch bundle combining **Morphe Patches (`2.8.0-dev.2`)** with upgraded Apple Liquid Glass, free Y-axis Shorts seekbar positioning, and Shorts liked-heart photo support from PR [`#6768`](https://github.com/MorpheApp/morphe-patches/pull/6768).

> No YouTube APKs or signing keys are included in this repo. Bring your own clean YouTube APK.

## Add Directly in Morphe Manager (Recommended)

Tap below or paste the repo link — Morphe Manager downloads and updates the bundle automatically (no manual `.mpp` download needed):

- **One-click add:** [Add to Morphe Manager](https://morphe.software/add-source?github=LoneFaizaan/youtube-morphe-liquidglass-patches)
- **GitHub repo link** (paste in **Morphe Manager → Sources → + → Remote**):
  ```text
  https://github.com/LoneFaizaan/youtube-morphe-liquidglass-patches
  ```
- **Direct metadata JSON URL** (alternative):
  ```text
  https://raw.githubusercontent.com/LoneFaizaan/youtube-morphe-liquidglass-patches/main/patches-bundle.json
  ```

> Disable the separate stock **Morphe Patches** source while patching YouTube with this all-in-one source so patches don't duplicate.

## Direct Download (Manual)

**[Download `liquid-glass-2.8.0-custom.1.mpp`](https://github.com/LoneFaizaan/youtube-morphe-liquidglass-patches/releases/latest/download/liquid-glass-2.8.0-custom.1.mpp)**

All versions are listed on the [Releases page](https://github.com/LoneFaizaan/youtube-morphe-liquidglass-patches/releases).

## What's Inside

- **Morphe Patches `2.8.0-dev.2`** (all YouTube patches & extensions, recommending YouTube `21.50.522`)
- **Liquid glass (`Enabled` by default)**
  - Real thick-glass AGSL shader (Android 13+) using Snell's Law refraction, 5-tap Cauchy IOR dispersion, and Schlick Fresnel specular/caustic physics across the navbar, Search orb, idle tab bubble, miniplayer, menus/bottom sheets/popups, and thumbnail badges
  - Smooth live Shorts video sync behind open glass menus
  - Apple-style detached circular **Search** button next to the navbar capsule with zero gap grain
  - **Hold & slide** across tabs with an elastic dual-spring optical droplet lens that snaps onto the selected tab
  - Tuned locked optical defaults with a live preview Studio and **Tint (`0–60%`)** slider for legibility over bright content
- **Shorts seekbar position (`Enabled` by default)**
  - Uses the native default YouTube seekbar while preserving native Shorts framing
  - Drag anywhere along the **Y-axis (`0%` bottom to `100%` top)** with configurable side corner margin
- **Shorts icon style & custom liked heart (`Enabled` by default)**
  - Pick any **PNG or photo** (uses Android's system picker, no storage permission needed)
  - Fills both the **side Like heart** and the **big double-tap center heart** on Shorts
  - Choose **Heart fill** or **Original PNG**, adjust size, and optional thin white rim

> Tested on YouTube `v21.50.522` (Android 17, API 37). Liquid Glass refraction shader requires Android 13+; older versions use a clean translucent fallback.

---

## How to Install on Android (Morphe Manager)

1. Download **`liquid-glass-2.8.0-custom.1.mpp`** from the link above.
2. Open **Morphe Manager** on your phone.
3. Go to **Settings → Patches** (or **Patch sources**) and import the downloaded `.mpp` file (disable the separate stock Morphe source while using this all-in-one bundle so patches don't duplicate).
4. Pick your clean YouTube APK (e.g. `21.50.522` from APKMirror — matching your phone's CPU, usually `arm64-v8a`), select your patches, and tap **Patch**.
5. Install the patched APK.

> If updating from a differently signed YouTube Morphe build, uninstall the old build once first (or sign with the same keystore).

---

## How to Patch on PC (Morphe Desktop)

1. Download **`liquid-glass-2.8.0-custom.1.mpp`** and place it next to `morphe-desktop-2.7.0-all.jar` and your clean `youtube-21.50.522.apk`.
2. Run:

```bash
java -jar morphe-desktop-2.7.0-all.jar patch -f \
  -p liquid-glass-2.8.0-custom.1.mpp \
  -e "Disable Play Store updates" \
  -o youtube-morphe-patched.apk \
  youtube-21.50.522.apk
```

3. On Windows PowerShell, put the whole command on one line (or use backtick `` ` `` instead of `\`).
4. Install onto your phone via ADB:

```bash
adb install -r youtube-morphe-patched.apk
```

---

## Where to Customize Inside YouTube

Open **YouTube → You → Settings (gear) → Morphe**:

- **Navigation → Navigation bar → Liquid glass** (right below *Glass navigation bar size*) — live preview studio with surface toggles, **Tint (`0–60%`)** slider, detached Search button, and hold-and-slide tabs
- **Shorts → Shorts player → Shorts seekbar** (right below *Show Download button*) — drag the seekbar freely from bottom (`0%`) to top (`100%`) and tweak side space
- **Shorts → Shorts player → Shorts icon style / Shorts liked heart** — change Shorts action icons or pick any PNG/photo, switch between **Heart fill** and **Original PNG**, resize, or toggle **Fill big heart too**

All three preview dialogs follow Morphe's in-app light, dark, and AMOLED theme (`ThemeUtils` / `CustomDialog` styling).

---

## Source Code & Building

All custom patch source code is included in this repository:

- [`shorts-seekbar-patch/`](shorts-seekbar-patch/) — Gradle project containing the Kotlin patches (`patches/src/main/kotlin/app/custom/patches/`) and Java Android extensions (`extensions/extension/src/main/java/app/custom/shortsseekbar/extension/`) for Liquid Glass, Shorts seekbar Y-axis positioning, and Shorts custom liked-heart photo.
- [`scripts/merge_mpp.py`](scripts/merge_mpp.py) — merges the compiled custom `.mpp` with upstream [MorpheApp/morphe-patches](https://github.com/MorpheApp/morphe-patches) (`v2.6.0`) into one `.mpp` using Android SDK `d8`.

To build from source (requires JDK 17+ and Android SDK build-tools with `d8`):

```bash
cd shorts-seekbar-patch
./gradlew buildAndroid
cd ..

python scripts/merge_mpp.py \
  --morphe path/to/patches-2.6.0.mpp \
  --custom shorts-seekbar-patch/patches/build/libs/patches-1.0.0.mpp \
  --out morphe-patches-all-in-one-2.6.0.mpp
```

> On Windows PowerShell, use `.\gradlew.bat buildAndroid` and put the `python` command on one line (or use backtick `` ` ``).

Upstream Morphe Patches source code is maintained at **[MorpheApp/morphe-patches](https://github.com/MorpheApp/morphe-patches)** (integrated features in PR [`#6768`](https://github.com/MorpheApp/morphe-patches/pull/6768)).

---

## Credits & License

- Built on top of **[MorpheApp/morphe-patches](https://github.com/MorpheApp/morphe-patches)** (`Patcher-Version: 2.9.0`).
- Licensed under the **GNU General Public License v3.0** with GPLv3 Section 7 additional terms — see [`LICENSE`](LICENSE) and [`NOTICE`](NOTICE).
