# AniRepo

Animiru/Anikku extension repository containing PinoyMoviePedia and a separate torrent-extension catalog.

## Add to Animiru

Add the PinoyMoviePedia catalog:

`https://raw.githubusercontent.com/geojoshuaaquino-source/AniRepo/main/index.min.json`

Add the torrent-extension catalog separately:

`https://raw.githubusercontent.com/geojoshuaaquino-source/AniRepo/main/torrent/index.min.json`

The torrent catalog contains five individually published APKs. Do not use the GitHub Actions artifact ZIP as a repository URL.

Repository metadata for the PinoyMoviePedia catalog: `https://raw.githubusercontent.com/geojoshuaaquino-source/AniRepo/main/repo.json`

## Package identity

The PinoyMoviePedia extension uses:

`eu.kanade.tachiyomi.animeextension.en.pinoymoviepedia2`

## Source and build

- `extension/PinoyMoviePedia/` contains the maintained PinoyMoviePedia module.
- `torrent/` contains the torrent-extension catalog, its APKs, icons, and index-generation script.
- GitHub Actions builds and publishes the extensions.

## Signing

Release publishing uses the GitHub Actions secrets `SIGNING_KEY`, `ALIAS`, `KEY_STORE_PASSWORD`, and `KEY_PASSWORD`. Never commit the keystore or passwords.
