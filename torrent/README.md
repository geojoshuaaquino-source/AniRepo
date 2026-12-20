# AniRepo Torrent Extensions

A separate Animiru-compatible feed for the torrent-named sources recreated from the Yūzōnō anime extension source project.

## Included sources

- Torrentio
- Torrentio Anime
- PTorrent (NSFW)
- Nyaa (Torrent)
- Hentai Torrent (NSFW)

All five are built against Extensions-lib v16. The feed marks torrent providers with `isTorrent: true`; Animiru must support torrent extensions and have its torrent handling enabled.

## Add to Animiru

**Add this exact index URL as a repository in Animiru:**

`https://raw.githubusercontent.com/geojoshuaaquino-source/AniRepo/main/torrent/index.min.json`

Do not add `torrent/repo.json` or download the GitHub Actions artifact ZIP as the repository. The index URL above points to the repository catalog; its entries resolve to the individual APK files under `torrent/apk/`.

## Direct APK files

The individual APKs are published in [torrent/apk](./apk/). The GitHub Actions artifact is only a ZIP convenience bundle and is not the repository feed.

## Build and signing

The workflow clones `yuzono/anime-extensions`, builds only the five selected modules, verifies every APK against the signing fingerprint declared in this feed, downloads the corresponding upstream icons, generates the v1 and v2 indexes, and publishes the results to this directory.

Release publishing uses the same signing secrets already configured for the AniRepo PinoyMoviePedia extension.

The APKs use the same package IDs as the upstream extensions. If an upstream-signed copy is already installed, Android may require uninstalling it before installing this differently signed build.

Source attribution: [Yūzōnō anime-extensions](https://github.com/yuzono/anime-extensions), Apache-2.0. The source websites and torrent contents are operated by third parties; availability and distribution rights are not verified by this repository.
