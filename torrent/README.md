# AniRepo Torrent Extensions

A separate Animiru-compatible feed for the torrent-named sources recreated from the Yūzōnō anime extension source project.

## Included sources

- Torrentio
- Torrentio Anime
- PTorrent (NSFW)
- Nyaa (Torrent)
- Hentai Torrent (NSFW)

All five are built against Extensions-lib v16. The CI workflow installs Android SDK packages using space-separated package names. The feed marks torrent providers with `isTorrent: true`; Animiru must support torrent extensions and have its torrent handling enabled.

## Add to Animiru

Add this repository metadata URL:

`https://raw.githubusercontent.com/geojoshuaaquino-source/AniRepo/main/torrent/repo.json`

## Build and signing

The workflow clones `yuzono/anime-extensions`, builds only the five selected modules, verifies every APK against the signing fingerprint declared in this feed, downloads the corresponding upstream icons, generates the v1 and v2 indexes, and publishes the results to this directory.

Release publishing uses the same signing secrets already configured for the AniRepo PinoyMoviePedia extension. The signing key must be Base64-encoded correctly; the workflow validates and decodes it before building.

- `SIGNING_KEY`
- `ALIAS`
- `KEY_STORE_PASSWORD`
- `KEY_PASSWORD`

The APKs use the same package IDs as the upstream extensions. If an upstream-signed copy is already installed, Android may require uninstalling it before installing this differently signed build.

Source attribution: [Yūzōnō anime-extensions](https://github.com/yuzono/anime-extensions), Apache-2.0. The source websites and torrent contents are operated by third parties; availability and distribution rights are not verified by this repository.
