#!/usr/bin/env python3
"""Merge official Morphe Patches .mpp with the custom patches .mpp into one bundle."""

import argparse
import glob
import os
import shutil
import subprocess
import sys
import tempfile
import time
import zipfile


def find_d8(explicit_d8: str | None) -> str:
    if explicit_d8:
        if os.path.isfile(explicit_d8):
            return explicit_d8
        found = shutil.which(explicit_d8)
        if found:
            return found
        raise SystemExit(f"d8 not found at: {explicit_d8}")

    for name in ("d8.bat", "d8"):
        found = shutil.which(name)
        if found:
            return found

    for env_var in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        sdk = os.environ.get(env_var)
        if not sdk:
            continue
        for exe in ("d8.bat", "d8"):
            matches = sorted(glob.glob(os.path.join(sdk, "build-tools", "*", exe)))
            if matches:
                return matches[-1]

    raise SystemExit(
        "Could not locate d8. Pass --d8 /path/to/d8(.bat) or set ANDROID_HOME / ANDROID_SDK_ROOT."
    )


def merge_mpp(morphe_mpp: str, custom_mpp: str, out_mpp: str, d8_path: str, version: str, name: str) -> None:
    with tempfile.TemporaryDirectory(prefix="merge_mpp_") as work:
        morphe_dex = os.path.join(work, "morphe.dex")
        custom_dex = os.path.join(work, "custom.dex")
        merged_dir = os.path.join(work, "merged_dex")
        os.makedirs(merged_dir, exist_ok=True)

        with zipfile.ZipFile(morphe_mpp, "r") as zm:
            with open(morphe_dex, "wb") as f:
                f.write(zm.read("classes.dex"))
            morphe_patch_classes = zm.read("META-INF/morphe/patch-classes").decode("utf-8").splitlines()

        with zipfile.ZipFile(custom_mpp, "r") as zc:
            with open(custom_dex, "wb") as f:
                f.write(zc.read("classes.dex"))
            custom_patch_classes = zc.read("META-INF/morphe/patch-classes").decode("utf-8").splitlines()

        print(f"Running {d8_path} to merge classes.dex...")
        proc = subprocess.run(
            [d8_path, "--min-api", "26", "--output", merged_dir, morphe_dex, custom_dex],
            capture_output=True,
            text=True,
        )
        print("d8 exit:", proc.returncode)
        if proc.stdout:
            print(proc.stdout)
        if proc.stderr:
            print(proc.stderr, file=sys.stderr)
        if proc.returncode != 0:
            raise SystemExit(proc.returncode)

        dex_files = sorted(f for f in os.listdir(merged_dir) if f.endswith(".dex"))
        print("Merged dex files:", dex_files)
        if dex_files != ["classes.dex"]:
            print("WARNING: Multiple dex files emitted:", dex_files)

        headers = []
        entries = []
        seen = set()
        for line in morphe_patch_classes + custom_patch_classes:
            s = line.strip()
            if not s:
                continue
            if "=" in s:
                if s not in headers:
                    headers.append(s)
            elif s not in seen:
                seen.add(s)
                entries.append(s)

        merged_patch_classes = "\n".join(headers + entries) + "\n"
        print(f"Combined patch-classes: {len(headers)} headers + {len(entries)} patch classes")

        ts = int(time.time() * 1000)
        manifest = (
            "Manifest-Version: 1.0\r\n"
            f"Name: {name}\r\n"
            "Description: Official Morphe 2.6.0 patches bundled with Liquid glass navigation bar, "
            "Shorts seekbar position, and Shorts custom liked heart.\r\n"
            f"Version: {version}\r\n"
            f"Timestamp: {ts}\r\n"
            "Source: https://github.com/LoneFaizaan/youtube-morphe-liquidglass-patches\r\n"
            "Author: LoneFaizaan + MorpheApp\r\n"
            "Contact: na\r\n"
            "Website: https://github.com/LoneFaizaan/youtube-morphe-liquidglass-patches\r\n"
            "License: GPLv3\r\n"
            "Patcher-Version: 2.9.0\r\n"
            "\r\n"
        )

        skip_special = {
            "META-INF/MANIFEST.MF",
            "META-INF/morphe/patch-classes",
            "classes.dex",
        }

        written = set()
        out_abs = os.path.abspath(out_mpp)
        os.makedirs(os.path.dirname(out_abs) or ".", exist_ok=True)
        tmp_out = out_abs + ".tmp"

        with zipfile.ZipFile(tmp_out, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=6) as zout:
            with zipfile.ZipFile(morphe_mpp, "r") as zm:
                for info in zm.infolist():
                    if info.filename in skip_special:
                        continue
                    zout.writestr(info, zm.read(info.filename))
                    written.add(info.filename)

            with zipfile.ZipFile(custom_mpp, "r") as zc:
                for info in zc.infolist():
                    name = info.filename
                    if name in skip_special or name in written or name.startswith("util/"):
                        continue
                    zout.writestr(info, zc.read(name))
                    written.add(name)

            for df in dex_files:
                with open(os.path.join(merged_dir, df), "rb") as f:
                    zout.writestr(df, f.read())

            zout.writestr("META-INF/morphe/patch-classes", merged_patch_classes.encode("utf-8"))
            zout.writestr("META-INF/MANIFEST.MF", manifest.encode("utf-8"))

        shutil.move(tmp_out, out_abs)
        print("Saved:", out_abs, "size:", os.path.getsize(out_abs))


def main() -> None:
    parser = argparse.ArgumentParser(description="Merge two Morphe .mpp patch bundles using d8.")
    parser.add_argument("--morphe", required=True, help="Path to upstream Morphe patches .mpp (e.g. patches-2.6.0.mpp)")
    parser.add_argument("--custom", required=True, help="Path to custom patches .mpp")
    parser.add_argument("--out", required=True, help="Output path for the merged .mpp")
    parser.add_argument("--d8", default=None, help="Path to Android SDK d8 / d8.bat (auto-detected if omitted)")
    parser.add_argument("--version", default="2.6.0-custom.3", help="Manifest version string")
    parser.add_argument("--name", default="Liquid Glass", help="Manifest display name shown in Morphe Manager")
    args = parser.parse_args()

    d8_path = find_d8(args.d8)
    merge_mpp(args.morphe, args.custom, args.out, d8_path, args.version, args.name)


if __name__ == "__main__":
    main()
