# AniRepo Torrent Extensions

The five torrent-named extensions are published as part of the main AniRepo catalog.

## Included sources

- Torrentio
- Torrentio Anime
- PTorrent (NSFW)
- Nyaa (Torrent)
- Hentai Torrent (NSFW)

## Add to Animiru

Use the **main AniRepo URL**, which includes PinoyMoviePedia and all five torrent extensions:

`https://raw.githubusercontent.com/geojoshuaaquino-source/AniRepo/main/index.min.json`

Do not add this folder's index or a ZIP artifact as a repository. The build workflow copies the individual APKs into the root `apk/` directory and merges their entries into the root catalog, matching the layout already used by the working PinoyMoviePedia extension.

All five torrent modules are built against Extensions-lib v16. The workflow verifies their APK signing fingerprint against AniRepo's configured signing certificate before publishing.

Source attribution: [Yūzōnō anime-extensions](https://github.com/yuzono/anime-extensions), Apache-2.0. The source websites and torrent contents are operated by third parties; availability and distribution rights are not verified by this repository.
