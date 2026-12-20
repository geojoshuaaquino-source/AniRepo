#!/usr/bin/env python3
import json
import os
import re
import subprocess
from pathlib import Path
from zipfile import ZipFile

APK_DIR = Path("apk")
ICON_DIR = Path("icon")
APK_DIR.mkdir(exist_ok=True)
ICON_DIR.mkdir(exist_ok=True)

with open("output.json", encoding="utf-8") as file:
    inspector_data = json.load(file)

build_tools = sorted(
    (Path(os.environ["ANDROID_HOME"]) / "build-tools").iterdir(),
    key=lambda path: tuple(int(part) for part in path.name.split(".")),
)
aapt = build_tools[-1] / "aapt"

patterns = {
    "package": re.compile(r"package: name='([^']+)'"),
    "code": re.compile(r"versionCode='([^']+)'"),
    "version": re.compile(r"versionName='([^']+)'"),
    "nsfw": re.compile(r"'tachiyomi.animeextension.nsfw' value='([^']+)'"),
    "label": re.compile(r"^application-label:'([^']+)'", re.MULTILINE),
    "icon": re.compile(r"^application-icon-320:'([^']+)'", re.MULTILINE),
}

entries = []
for apk in sorted(APK_DIR.glob("*.apk")):
    badging = subprocess.check_output(
        [str(aapt), "dump", "--include-meta-data", "badging", str(apk)],
        text=True,
    )
    info = {}
    for key, pattern in patterns.items():
        match = pattern.search(badging)
        if not match:
            raise SystemExit(f"Missing APK metadata: {key}")
        info[key] = match.group(1)

    package = info["package"]
    sources = inspector_data.get(package)
    if not sources:
        raise SystemExit(f"Inspector returned no source metadata for {package}")

    icon_path = info["icon"]
    with ZipFile(apk) as archive:
        (ICON_DIR / f"{package}.png").write_bytes(archive.read(icon_path))

    language_match = re.search(r"aniyomi-([^.]+)", apk.name)
    if not language_match:
        raise SystemExit(f"Cannot determine language from APK filename: {apk.name}")
    language = language_match.group(1)
    if len(sources) == 1 and sources[0]["lang"] not in {"all", "other"}:
        language = sources[0]["lang"]

    entries.append({
        "name": info["label"],
        "pkg": package,
        "apk": apk.name,
        "lang": language,
        "code": int(info["code"]),
        "version": info["version"],
        "nsfw": int(info["nsfw"]),
        "torrent": 0,
        "sources": [
            {
                "name": source["name"],
                "lang": source["lang"],
                "id": str(source["id"]),
                "baseUrl": source["baseUrl"],
            }
            for source in sources
        ],
    })

Path("index.min.json").write_text(
    json.dumps(entries, ensure_ascii=False, separators=(",", ":")),
    encoding="utf-8",
)
Path("index.json").write_text(
    json.dumps(entries, ensure_ascii=False, indent=2) + "\n",
    encoding="utf-8",
)
print(f"Indexed {len(entries)} extension(s).")
