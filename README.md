# MacaronNG

A V2Ray client for Android with a macaron color theme, based on v2rayNG.
It supports the Xray core and the v2fly core, like upstream.

MacaronNG 是一个基于 v2rayNG 的 Android 客户端，换上了马卡龙配色和一套
首次启动引导，其余功能与上游保持一致。

[![GitHub Releases](https://img.shields.io/github/downloads/aaronliDev6666/MacaronNG/latest/total?logo=github)](https://github.com/aaronliDev6666/MacaronNG/releases)

---

## Download

Get the APK from this repository's Releases page:

[https://github.com/aaronliDev6666/MacaronNG/releases](https://github.com/aaronliDev6666/MacaronNG/releases)

Most phones should use the `arm64-v8a` build. The `armeabi-v7a` build is
for older 32-bit devices, `x86` is for emulators, and `universal` contains
all ABIs.

Note: MacaronNG has its own applicationId, `com.aaronli.macaron`, so it
can be installed alongside the official v2rayNG. It is a separate app:
data from the official build does not carry over, so import your
subscriptions or config files again after installing (the first-run
onboarding walks you through it).

---

## Features

- **12 macaron theme colors**, selectable under Settings -> UI settings.
  Picking one turns dynamic color off:
  - Mint green `#B8E0D2`
  - Cream yellow `#F6E7B4`
  - Sakura pink `#F2C6D4`
  - Sky blue `#BFD7EA`
  - Lavender purple `#D8C8E8`
  - Peach orange `#F6CCB5`
  - Cream white `#F7F3E8`
  - Haze blue `#AFC4D4`
  - Taro purple `#C5B8DC`
  - Matcha green `#C5D8AE`
  - Coral pink `#E8B4B8`
  - Light apricot `#EBD5BE`
- **Monet dynamic color** on Android 12 and above: the app can follow your
  wallpaper colors instead of a preset.
- **Light, dark, or follow-system** appearance.
- **Material 3** UI, same layout and animations as upstream.
- **First-run onboarding**: three short pages on first launch. The last
  page lets you import a subscription link or a custom config file right
  away, so a new install can connect without digging through menus.
- **Languages**: English, Simplified Chinese, Traditional Chinese (the
  rest of the app keeps the upstream translations).
- Everything else from upstream v2rayNG: subscriptions, custom configs,
  routing, per-app proxy, and so on.

---

## Getting started

1. Install the APK from the Releases page above.
2. Open the app and go through the first-run pages. On the last page,
   import your subscription link, or pick a custom config file.
3. Pick a server from the list and tap connect.

---

## 简介（简体中文）

MacaronNG 是基于 v2rayNG 的定制版，作者 aaronli。主要改动：

- 12 个马卡龙主题色，可在「设置 -> 界面设置」里切换
- 支持莫奈动态取色（Android 12 以上）、浅色 / 深色 / 跟随系统
- 首次启动有新手引导，最后一页可以直接导入订阅链接或自定义配置文件
- 界面语言：简体中文、繁体中文、英语

使用方法：从本仓库的 Releases 页面下载 APK 安装，打开后按引导导入
订阅或配置，选一个节点连接即可。

包名是自己的 `com.aaronli.macaron`，可以和官方 v2rayNG 同时装。两个是独立的 App，官方版的数据不会带过来，装好后按新手引导重新导入订阅或配置文件即可。

---

## Author

- aaronli
- GitHub: https://github.com/aaronliDev6666
- This repository: https://github.com/aaronliDev6666/MacaronNG

## Sponsor (crypto)

If this build is useful to you, you can support the author with crypto.
In the app, open the About page and tap an address to copy it.

- EVM: `0x6BAB9B196CB059529f14CfC18CA020DA02a680A5`
- Solana: `HaCuve6vZSRB8y3HWKDkhbU9d2zA3mfQYC8rfPRYYnoS`
- Tron: `TSncNxpFboWYXjCTS7yKWJpUbUMAeDDZhR`
- Litecoin: `ltc1qgn6h0xwzu0axuhk7487ux89u9z5a57k72rvgkh`
- XRP: `r3Y9XixefZ69PAGM7zevUEG2HJfaVntQxF` (no destination tag on file)
- Bitcoin: `bc1qaasdhmewn4t0qvre2kdnfr9yv0aw78rdmkejy9`

## Upstream

MacaronNG is based on [2dust/v2rayNG](https://github.com/2dust/v2rayNG),
which uses the [Xray core](https://github.com/XTLS/Xray-core) and the
[v2fly core](https://github.com/v2fly/v2ray-core). All upstream features
and fixes come from that project and its contributors.

For detailed usage docs, see the upstream wiki:
https://github.com/2dust/v2rayNG/wiki

## License

GPLv3, same as upstream. See `LICENSE`.

This is an unofficial fork. It is not affiliated with or endorsed by the
upstream author.
