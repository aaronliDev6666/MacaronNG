# MacaronNG (v2rayNG Macaron custom build)

A custom build of [v2rayNG](https://github.com/2dust/v2rayNG) by **aaronli**.
Repository: https://github.com/aaronliDev6666/MacaronNG
Releases: https://github.com/aaronliDev6666/MacaronNG/releases
Author's GitHub: https://github.com/aaronliDev6666

This fork keeps all upstream features (Xray core / v2fly core, subscriptions,
custom configs) and only changes the look, the first-run flow, and the About
page. Upstream copyright and authorship stay with 2dust and the v2rayNG
contributors.

## What is different

- **Macaron theme colors**: 12 pastel seed colors, selectable under
  Settings -> UI settings. Picking one turns dynamic color off.
  - Mint green `#B8E0D2`, Cream yellow `#F6E7B4`, Sakura pink `#F2C6D4`,
    Sky blue `#BFD7EA`, Lavender purple `#D8C8E8`, Peach orange `#F6CCB5`,
    Cream white `#F7F3E8`, Haze blue `#AFC4D4`, Taro purple `#C5B8DC`,
    Matcha green `#C5D8AE`, Coral pink `#E8B4B8`, Light apricot `#EBD5BE`
- **Monet dynamic color**: the upstream Material You dynamic color stays
  available (Android 12+) and wins over the macaron colors while it is on.
- **Dark / light mode**: follow system, light, or dark (upstream setting).
- **First-run onboarding**: three pages on first launch only. The last page
  opens the subscription settings or imports a custom config file, so a new
  user can get connected right away.
- **Languages**: English, Simplified Chinese, Traditional Chinese for the
  new screens (the rest of the app keeps the upstream translations).
- **About page**: custom author entry and crypto sponsor addresses below.

## Sponsor (crypto)

Tap an address in the app (About page) to copy it, or copy from here:

- EVM: `0x6BAB9B196CB059529f14CfC18CA020DA02a680A5`
- Solana: `HaCuve6vZSRB8y3HWKDkhbU9d2zA3mfQYC8rfPRYYnoS`
- Tron: `TSncNxpFboWYXjCTS7yKWJpUbUMAeDDZhR`
- Litecoin: `ltc1qgn6h0xwzu0axuhk7487ux89u9z5a57k72rvgkh`
- XRP: `r3Y9XixefZ69PAGM7zevUEG2HJfaVntQxF` (no destination tag on file)
- Bitcoin: `bc1qaasdhmewn4t0qvre2kdnfr9yv0aw78rdmkejy9`

## Build and release

Releases are built by this repository's own GitHub Actions workflow
(`.github/workflows/macaron-release.yml`, manual dispatch) and published
on the Releases page above. The app name is MacaronNG and it has its
own applicationId, `com.aaronli.macaron`, so it installs alongside the
official v2rayNG as a separate app (no shared data; import
subscriptions again on first run).

## License

GPLv3, same as upstream. See `LICENSE`. Based on
[2dust/v2rayNG](https://github.com/2dust/v2rayNG); this custom build is not
affiliated with the upstream author.
