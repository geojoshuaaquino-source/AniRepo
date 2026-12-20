#!/usr/bin/env python3
"""Generate AniRepo's v1 and v2 torrent extension indexes after APK builds."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OWNER = "geojoshuaaquino-source/AniRepo"
BASE = f"https://raw.githubusercontent.com/{OWNER}/main/torrent"
SIGNING_KEY = "8c7243d02be2ed14234e1eaa6d806bde2512ad9c7863d6baf3c28577a022e383"

EXTENSIONS = [
    {
        "name": "Torrentio (Torrent / Debrid)",
        "module": "torrentio",
        "package": "eu.kanade.tachiyomi.animeextension.all.torrentio",
        "version_code": 14,
        "version_name": "16.14",
        "warning": "SAFE",
        "sources": [
            {"id": 3688044905832724625, "name": "Torrentio (Torrent / Debrid)", "lang": "all", "url": "https://torrentio.strem.fun"}
        ],
    },
    {
        "name": "Torrentio Anime (Torrent / Debrid)",
        "module": "torrentioanime",
        "package": "eu.kanade.tachiyomi.animeextension.all.torrentioanime",
        "version_code": 26,
        "version_name": "16.26",
        "warning": "SAFE",
        "sources": [
            {"id": 7490206640756700883, "name": "Torrentio Anime (Torrent / Debrid)", "lang": "all", "url": "https://torrentio.strem.fun"}
        ],
    },
    {
        "name": "PTorrent (Torrent)",
        "module": "ptorrent",
        "package": "eu.kanade.tachiyomi.animeextension.all.ptorrent",
        "version_code": 7,
        "version_name": "16.7",
        "warning": "NSFW",
        "sources": [
            {"id": 2514899426758091629, "name": "PTorrent (Torrent)", "lang": "all", "url": "https://www.ptorrents.com"}
        ],
    },
    {
        "name": "Nyaa (Torrent)",
        "module": "nyaatorrent",
        "package": "eu.kanade.tachiyomi.animeextension.all.nyaatorrent",
        "version_code": 8,
        "version_name": "16.8",
        "warning": "MIXED",
        "sources": [
            {"id": 5310001068353260432, "name": "Nyaa (Torrent)", "lang": "all", "url": "https://nyaa.si"},
            {"id": 9136480360798112194, "name": "Nyaa Sukebei (Torrent)", "lang": "all", "url": "https://sukebei.nyaa.si"},
        ],
    },
    {
        "name": "Hentai Torrent (Torrent)",
        "module": "hentaitorrent",
        "package": "eu.kanade.tachiyomi.animeextension.all.hentaitorrent",
        "version_code": 7,
        "version_name": "16.7",
        "warning": "NSFW",
        "sources": [
            {"id": 5093529078954574163, "name": "Hentai Torrent (Torrent)", "lang": "all", "url": "https://www.hentaitorrents.com"}
        ],
    },
]

v2 = []
v1 = []
for item in EXTENSIONS:
    module = item["module"]
    version = item["version_name"]
    apk_name = f"aniyomi-all.{module}-v{version}.apk"
    icon_name = f"{item['package']}.png"
    apk_path = ROOT / "apk" / apk_name
    icon_path = ROOT / "icon" / icon_name
    if not apk_path.is_file():
        raise SystemExit(f"Missing built APK: {apk_path}")
    if not icon_path.is_file():
        raise SystemExit(f"Missing extension icon: {icon_path}")

    sources_v2 = [
        {
            "id": source["id"],
            "name": source["name"],
            "language": source["lang"],
            "homeUrl": source["url"],
            "mirrorUrls": [],
            "message": None,
        }
        for source in item["sources"]
    ]
    sources_v1 = [
        {
            "name": source["name"],
            "lang": source["lang"],
            "id": str(source["id"]),
            "baseUrl": source["url"],
        }
        for source in item["sources"]
    ]
    v2.append({
        "name": item["name"],
        "packageName": item["package"],
        "resources": {
            "apkUrl": f"{BASE}/apk/{apk_name}",
            "iconUrl": f"{BASE}/icon/{icon_name}",
        },
        "extensionLib": "16",
        "versionCode": item["version_code"],
        "versionName": version,
        "contentWarning": item["warning"],
        "isTorrent": True,
        "sources": sources_v2,
    })
    v1.append({
        "name": item["name"],
        "pkg": item["package"],
        "apk": apk_name,
        "lang": "all",
        "code": item["version_code"],
        "version": version,
        "nsfw": 1 if item["warning"] == "NSFW" else 0,
        "torrent": 1,
        "sources": sources_v1,
    })

metadata = {
    "name": "AniRepo Torrent Extensions",
    "badgeLabel": "ART",
    "signingKey": SIGNING_KEY,
    "contact": {"website": f"https://github.com/{OWNER}"},
    "iconUrl": None,
    "extensionList": {"extensions": v2},
}
(ROOT / "index.v2.json").write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")
(ROOT / "index.json").write_text(json.dumps(v1, indent=2) + "\n", encoding="utf-8")
(ROOT / "index.min.json").write_text(json.dumps(v1, separators=(",", ":")), encoding="utf-8")
print(f"Generated indexes for {len(v2)} torrent extensions.")
