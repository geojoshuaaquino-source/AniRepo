# AniRepo

Animiru/Anikku extension repository containing PinoyMoviePedia and five torrent extensions.

## Add to Animiru

Add this single repository URL:

`https://raw.githubusercontent.com/geojoshuaaquino-source/AniRepo/main/index.min.json`

The catalog contains PinoyMoviePedia, Torrentio, Torrentio Anime, PTorrent, Nyaa, and Hentai Torrent. The torrent APKs are published individually under the repository's `apk/` directory, alongside their icons under `icon/`.

Do not add a ZIP file or a nested torrent feed URL.

## Package identity

The PinoyMoviePedia extension uses:

`eu.kanade.tachiyomi.animeextension.en.pinoymoviepedia2`

## Source and build

- `extension/PinoyMoviePedia/` contains the maintained PinoyMoviePedia module.
- `torrent/` contains the torrent-extension source catalog and build scripts.
- GitHub Actions builds and publishes the extensions into the shared Animiru catalog.

## Signing

Release publishing uses the GitHub Actions secrets `SIGNING_KEY`, `ALIAS`, `KEY_STORE_PASSWORD`, and `KEY_PASSWORD`. Never commit the keystore or passwords.
