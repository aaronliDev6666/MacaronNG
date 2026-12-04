# WORKLOG - macaron custom build

Branch: `macaron-custom` (local only, not pushed)
Fork: https://github.com/aaronliDev6666/v2rayNG
Upstream: https://github.com/2dust/v2rayNG (clone with --depth 1)
Update (round 2, 2026-12-04): the fork is being renamed to MacaronNG,
https://github.com/aaronliDev6666/MacaronNG (the rename itself happens
on GitHub, outside this worktree).
Authorized by Aaron on 2026-12-04 12:41 CST in the main chat: editing the
source in this directory and committing locally is approved.

## Recon findings (from the earlier read-only pass, re-checked while editing)

- Android project under `V2rayNG/`, app module `V2rayNG/app`,
  package `com.v2ray.ang`, versionName 2.4.4 / versionCode 764,
  minSdk 24, target/compileSdk 37, flavors fdroid / playstore.
  Kotlin + Jetpack Compose + Material 3, storage is MMKV.
- Application: `AngApplication.kt` (MMKV, locales, WorkManager,
  `SettingsManager.initApp()`, `ThemeManager.refresh()`).
- Theme colors live in code, not XML: `ui/mobile/compose/Theme.kt`
  (`LightColor` / `DarkColor`, `ThemeManager`, `AppTheme()`).
  `res/values/themes.xml` only has the DayNight window styles.
- Already present upstream, not reimplemented:
  - Dark / light / follow-system: `PREF_UI_MODE_NIGHT`, values "1" light,
    "2" dark, anything else (default "0") follows system.
  - Monet dynamic color: `PREF_DYNAMIC_COLOR` (default true), `AppTheme()`
    uses `dynamicLightColorScheme` / `dynamicDarkColorScheme` on SDK >= S.
    That is the Compose equivalent of DynamicColors; no View-based call added.
  - Languages: default `values` (en), `values-zh-rCN`, `values-zh-rTW` all
    exist and are in `androidResources.localeFilters`.
  - Subscription entry: `SubSettingActivity`. Config file import in
    `MainActivity` goes through `HelperBaseComponentActivity.launchFileChooser`
    and `MainAction.ImportBatchConfig` -> `AngConfigManager.importBatchConfig`.
  - Clipboard copy: `Utils.setClipboard`.
- Sponsor addresses re-checked against `~/workspace/user/payment-addresses.md`
  on 2026-12-04 before writing them into code; all six match.
- License is GPLv3; upstream (2dust) attribution kept in README_MACARON.md
  and in the About screen text.

## Changes

Commit 1 - macaron theme colors:
- `AppConfig.kt`: `PREF_MACARON_COLOR`, `PREF_ONBOARDING_DONE`, custom
  author constants and the six sponsor address constants.
- `ui/mobile/compose/Theme.kt`: `MacaronColor` enum with the 12 seeds,
  light scheme darkens the seed for `primary` (white text stays readable),
  dark scheme keeps the pastel seed as `primary` and darkens it for the
  container. `ThemeManager` gains a `macaronColor` StateFlow backed by MMKV.
  `AppTheme()`: dynamic color on and SDK >= S -> dynamic scheme, otherwise
  the macaron scheme. Side effect: with dynamic color off (or below
  Android 12) the old black/orange schemes are replaced by the macaron
  scheme; mint is the default.
- `SettingsActivity.kt`: macaron color list item in the UI settings group,
  right after the dynamic color switch. Selecting a color calls
  `ThemeManager.setMacaronColor` and turns dynamic color off.
- Strings/arrays: `title_pref_macaron_color`, `summary_pref_macaron_color`,
  `macaron_color` entries (12) and `macaron_color_value` (12, not
  translatable) in en / zh-rCN / zh-rTW. All new strings for every feature
  were added in the same files in this commit.

Commit 2 - onboarding and About:
- New `ui/mobile/OnboardingActivity.kt` (extends
  `HelperBaseComponentActivity`, Compose, 3 pages: welcome, theme, import).
  Registered in `AndroidManifest.xml` (exported=false).
- `MainActivity.onCreate`: starts onboarding when
  `PREF_ONBOARDING_DONE` is false. The flag is written (MMKV) on skip,
  on Get started, and before either import action, so it shows once.
- Last page actions:
  - Import subscription link -> opens `SubSettingActivity`, onboarding
    finishes; Back from subscriptions lands on MainActivity.
  - Import custom config file -> the base-class file chooser, the file is
    read off the main thread and imported for real through
    `AngConfigManager.importBatchConfig(text, DEFAULT_SUBSCRIPTION_ID, true)`
    (same call MainViewModel uses), a toast shows the imported count or the
    existing failure string, then MainActivity is started with
    `EXTRA_REFRESH_AFTER_IMPORT` (it is singleTask, so this goes through
    `onNewIntent` and refreshes the group list).
- `AboutActivity.kt` / `vm/AboutViewModel.kt`: custom author item and
  author GitHub item (opens https://github.com/aaronliDev6666), then a
  sponsor section with the six addresses from the ViewModel; tapping one
  copies it via `Utils.setClipboard` and shows a copied toast. The XRP row
  notes that no destination tag is on file.

Commit 3 - this file and `README_MACARON.md`.

## Validation

- `git diff --check`: passed before each commit.
- XML well-formedness of the manifest and the four edited resource files:
  parsed with a standard XML parser, OK. New string keys are present in all
  three locales; the macaron entry/value arrays both have 12 items and the
  value order matches the `MacaronColor` enum order.
- Not run: every Gradle check. This machine has no Java
  (`java: command not found`), no Android SDK and `ANDROID_HOME` is empty,
  so `:app:compilePlaystoreDebugKotlin`, `:app:testPlaystoreDebugUnitTest`,
  `:app:assemblePlaystoreDebug` and lint were not run and no behavior is
  claimed verified. The root AGENTS.md in this repo asks for those checks;
  they are blocked by the missing toolchain, not skipped by choice.

## Risks / unverified

- Nothing is compile-verified. Kotlin/Compose mistakes (imports, resource
  linking) can only be caught by the first real Gradle build.
- Contrast: the light-scheme darkening factors (0.38 / 0.22 by seed
  luminance) are heuristic. Very light seeds (cream white #F7F3E8, cream
  yellow #F6E7B4) and the dark-scheme derived containers need an on-device
  look; `onPrimary` switches to near-black only if the derived primary is
  still very light.
- Onboarding import: the refresh path relies on MainActivity being
  singleTask and on `onNewIntent` handling `EXTRA_REFRESH_AFTER_IMPORT`
  (both read from source, not run). A subscription URL inside an imported
  file triggers `updateConfigViaSubAll()` inside `importBatchConfig`, which
  does network work; it runs on Dispatchers.IO here.
- TV entry (`TvMainActivity`) does not show onboarding; TV also uses the
  shared theme state, so macaron colors apply there without a picker check.
- Other locales in `localeFilters` (vi, ru, fa, ar, az, bn, bqi-rIR, pt-rBR)
  fall back to the English strings for the new keys; only en / zh-rCN /
  zh-rTW were in scope for this task.
- Upstream `AGENTS.md` files were read as project house rules. Their
  instruction-file sync rules were not triggered: no AGENTS.md / CLAUDE.md /
  GEMINI.md file is staged or committed in this branch (checked with
  `git diff --cached --name-only` before each commit), and staging was done
  with explicit paths only.

## Round 2 (2026-12-04) - product rename to MacaronNG, own releases

Why: the fork itself had zero releases. The official releases Aaron saw
came from links that still pointed upstream: the README download link
and the in-app update check (`AppConfig.APP_URL` / `APP_API_URL` were
`2dust/v2rayNG`). This round repoints everything at his own repository
and adds a release pipeline of his own.

Commit 4 - rebrand, app links, release workflow:
- `AppConfig.kt`:
  - `APP_URL` -> `https://github.com/aaronliDev6666/MacaronNG`, so the
    About page source link and `APP_ISSUES_URL` (derived from `APP_URL`)
    now go to his repository.
  - `APP_API_URL` -> `https://api.github.com/repos/aaronliDev6666/MacaronNG/releases`,
    so the update checker (`UpdateCheckerManager`) checks his releases
    instead of upstream's.
  - `APP_WIKI_MODE` -> pinned explicitly to the upstream wiki
    (`https://github.com/2dust/v2rayNG/wiki/Mode`); his repository has
    no wiki, so it must not follow `APP_URL`.
  - `CUSTOM_FORK_URL` -> the MacaronNG address.
  - Other upstream constants (Telegram etc.) left unchanged.
- `app_name`: `v2rayNG` -> `MacaronNG` in `values`, `values-zh-rCN` and
  `values-zh-rTW` as tasked. The same key is `translatable="false"` and
  identical in the other locale folders, and the repo guide requires a
  changed key to be updated in every locale in
  `androidResources.localeFilters`, so the remaining eight locale files
  (ar, az, bn, bqi-rIR, fa, pt-rBR, ru, vi) got the same one-word change.
- New `.github/workflows/macaron-release.yml` (upstream `build.yml` is
  not touched):
  - Manual dispatch only, required input `release_tag` (default
    `v1.0.0`), `permissions: contents: write`.
  - Build steps copied from the upstream build job: recursive submodule
    checkout with fetch-depth 0, setup-android with the same packages,
    NDK install with the same `ndkVersion` sed into
    `V2rayNG/app/build.gradle.kts`, libhevtun cache / build / copy,
    AndroidLibXrayLite tag lookup, `libv2ray.aar` download, Temurin 21.
  - Signing: instead of upstream's keystore secrets, the workflow
    generates a keystore on the spot with keytool (alias `macaron`,
    RSA 2048, validity 10000 days, dname `CN=aaronli, OU=MacaronNG,
    O=aaronli`). The password is resolved in exactly one step: the
    `MACARON_KEYSTORE_PASSWORD` secret if set, otherwise the literal
    fallback `macaron-ng-2026`; that single env value feeds both
    keytool and the Gradle injected signing parameters.
  - `./gradlew assembleRelease` runs with the same injected signing
    parameters as upstream, pointing at the generated keystore.
  - All APKs under `app/build/outputs/apk` are copied to
    `release-files/` renamed to `MacaronNG-<tag>-<original base>.apk`.
  - The generated keystore is uploaded as the artifact
    `macaron-signing-key` (retention 90 days). This file is critical:
    Aaron must download and keep it after the first release run. Every
    later version has to be signed with the same keystore, otherwise
    Android refuses to install it as an update over the previous one.
  - The release is published with `softprops/action-gh-release@v2`:
    tag and name from the input, APKs attached, `make_latest: true`.
    The release body covers the macaron features, install notes
    (arm64-v8a for most phones), the signing note above, the author
    credit and the six sponsor addresses (same values as the AppConfig
    constants, which were verified against
    `~/workspace/user/payment-addresses.md` in round 1).

Commit 5 - product README:
- Root `README.md` rewritten as the MacaronNG product page (English
  main text plus a Simplified Chinese section, plain wording, no
  emoji): name and one-line intro, download badge and links pointing
  at his Releases, feature list with all 12 macaron hex values, Monet
  dynamic color, light / dark / follow-system, Material 3, onboarding
  import, the three languages, a three-step getting-started section,
  author credit, the six sponsor addresses, upstream thanks (2dust,
  Xray / v2fly cores, wiki link stays upstream), GPLv3, unofficial
  fork disclaimer.
- `README_MACARON.md`: repository link updated to MacaronNG, plus a
  short build/release note.

Package name: NOT changed in this round. The applicationId / namespace
stay `com.v2ray.ang`. A new package name (Aaron will pick the last
segment himself) is still undecided; changing it is a separate round
once he decides. The README files only note that the package name is
pending, they do not promise a specific new one.

Validation (round 2):
- `git diff --check`: passed before each commit.
- The new workflow file parses as YAML locally; the step list matches
  the upstream build job plus the signing / collect / release steps.
- All `strings.xml` files parse with a standard XML parser after the
  `app_name` change.
- Not run: every Gradle check, same blocker as round 1 (no Java, no
  Android SDK on this machine). The first real build is the first
  Macaron Release workflow run on GitHub Actions, and it may still
  surface Kotlin or resource errors from rounds 1-2 that no local
  check could catch.

Risks (round 2):
- Signing: the fallback keystore password is written in the workflow
  file in plain text, so anyone with the keystore file and repo access
  can use it. The keystore file itself must be kept private. Setting
  the `MACARON_KEYSTORE_PASSWORD` secret before the first run avoids
  the fallback entirely, but whichever password the first run uses is
  the one that has to be reused with that keystore forever.
- Each workflow run generates a NEW keystore. If a later release is
  published from a run whose keystore differs from the one users
  installed, that release will not install as an update. Reusing the
  saved keystore in later runs needs a workflow change (load it from a
  secret instead of generating one); that is follow-up work once v1
  is out.
- Update checker: `APP_API_URL` now points at his releases, whose tags
  (e.g. `v1.0.0`) do not follow upstream's versioning. How
  `UpdateCheckerManager` compares those tags against the app's
  versionName (still upstream's `2.4.4` for now) was read from source
  only in round 1 terms; the exact prompt behavior on device is
  unverified.
- The rename to MacaronNG happens on GitHub outside this worktree.
  Until it is done, the new links 404; GitHub redirects the old fork
  URL after a rename, but the in-app links only work once the rename
  has actually happened.
- `licenseFdroidReleaseReport` runs as part of `assembleRelease`
  prep, copied from upstream; the release APKs produced are the
  playstore flavor outputs (upstream's own flow does the same).

## Round 3 (2026-12-04) - own package name com.aaronli.macaron

Aaron let Muse pick the last segment; it is `macaron`. The
applicationId is now `com.aaronli.macaron`. Only the applicationId
changed: `namespace` in `V2rayNG/app/build.gradle.kts` and every Kotlin
`package` / `import` (`com.v2ray.ang.*`) stay as they are. Android
allows an applicationId that differs from the code package, and
renaming the code packages would be a large refactor for no user
visible gain.

MacaronNG now installs alongside the official v2rayNG as a separate
app. The flip side: a new applicationId means a brand new app as far
as Android is concerned - no data carries over from the official
build (or from any earlier MacaronNG build that still used the old
id), so subscriptions and configs have to be imported again. The
round 1 first-run onboarding covers exactly that flow.

### Full-repo sweep for hardcoded "com.v2ray.ang"

Every occurrence outside `package` / `import` lines and KDoc
references was checked one by one:

- `V2rayNG/app/build.gradle.kts`: `applicationId` changed to
  `com.aaronli.macaron`. `namespace` unchanged (code package, not the
  app id). The fdroid flavor only adds `applicationIdSuffix =
  ".fdroid"`, so the fdroid build becomes
  `com.aaronli.macaron.fdroid` automatically; no other flavor or
  gradle file overrides the applicationId (checked all
  `*.kts` / `*.gradle` / `*.properties` under `V2rayNG/`).
- `V2rayNG/app/src/main/AndroidManifest.xml`: nothing to change. The
  widget intent actions, the `androidx-startup` provider authority and
  the cache FileProvider authority are all written as
  `${applicationId}.*` placeholders, so they follow the new id at
  build time. There is no custom `<permission>` element and no
  hardcoded provider authority in the manifest.
- `res/xml/shortcuts.xml` (main) and `src/fdroid/res/xml/shortcuts.xml`:
  shortcut XML is a plain resource, manifest placeholders do not work
  there, so `android:targetPackage` was hardcoded and is changed to
  `com.aaronli.macaron` (main, 4 shortcuts) and
  `com.aaronli.macaron.fdroid` (fdroid, 4 shortcuts).
  `android:targetClass` in the same files is NOT changed: it names the
  activity class `com.v2ray.ang.ui.shortcut.*`, which lives in the
  unchanged code package.
- `util/Utils.kt` `isXray()`: this was the dangerous one. Upstream
  told the Xray build apart from the v2fly build (same codebase) by
  `BuildConfig.APPLICATION_ID.startsWith("com.v2ray.ang")`. With the
  new id that check would silently flip to false, which changes real
  behavior (an extra HTTP inbound in `CoreConfigManager`, and
  `SettingsManager.getHttpPort()` returning socks port + 1).
  MacaronNG only ever ships the Xray core, so `isXray()` now returns
  `true` with a comment explaining why; the behavior of the Xray build
  is preserved exactly. The now unused `BuildConfig` import in that
  file was removed (it was the only use).
- `ui/mobile/server/ProfileEditorResult.kt`: the three intent extra
  keys were hardcoded as `com.v2ray.ang.extra.*`. They are internal
  only - writer and readers all go through these constants - so they
  were renamed to `com.aaronli.macaron.extra.*`. Renaming an extra key
  has no persisted-data impact (extras live only inside a single
  activity-result round trip).
- Everything else that reads the id at runtime already goes through
  `BuildConfig.APPLICATION_ID` or `context.packageName` and adapts on
  its own, no change needed: `AppConfig.ANG_PACKAGE` / `AppConfig.TAG`,
  `CoreVpnService` self package name, `BackupActivity` building the
  `.cache` provider authority (matches the manifest placeholder),
  `AboutViewModel.appIdText` (About page now shows the new id), and
  `UpdateCheckerManager` picking the fdroid asset via
  `APPLICATION_ID.contains("fdroid")` (the new fdroid id still
  contains it).
- `compile-hevtun.sh`: `-DPKGNAME=com/v2ray/ang/service` is NOT
  changed. It tracks the code package of `TProxyService`
  (`com.v2ray.ang.service`), not the applicationId - proof: upstream
  uses the same value for the fdroid flavor whose applicationId
  differs. The code package did not move, so the macro stays.
- Docs/metadata that embed the id as data, updated to the new id:
  `.github/ISSUE_TEMPLATE/bug_cn.md` (the logcat filter uses
  `AppConfig.TAG`, which equals the applicationId),
  `fastlane/metadata/android/en-US/full_description.txt` (the
  `Android/data/<id>/files/assets` path), the release notes text in
  `.github/workflows/macaron-release.yml`, `README.md` (EN + zh) and
  `README_MACARON.md`.

### Risks (round 3)

- Authorities and system registrations follow the id: the
  FileProvider authority becomes `com.aaronli.macaron.cache`, the
  widget actions `${applicationId}.action.*` likewise. Anything
  external that hardcoded the old values stops working - that
  includes pinned launcher shortcuts / widget instances from the
  official build, Tasker integrations that target the old package,
  and per-app proxy selections in other tools. Inside this app
  nothing references the old strings anymore (sweep above).
- Because the id changed, Android treats MacaronNG and v2rayNG as
  two unrelated apps: both can be installed at once, neither sees the
  other's MMKV data, VPN permission is granted per app, and an
  "update" from a build with the old id to one with the new id is
  impossible - it is an uninstall/reinstall situation for anyone who
  sideloaded a pre-rename build.
- `Utils.isXray()` is now a constant. If anyone ever builds a v2fly
  core variant from this fork, that variant would wrongly take the
  Xray paths; the comment in the code says why the constant is there.
- Not run: `:app:assemblePlaystoreDebug` (the check the repo guide
  requires for gradle / manifest / resource changes) and every other
  Gradle task - no Java and no Android SDK on this machine. The
  shortcuts XML and the Kotlin edits are only source-checked
  (`git diff --check`, XML parse). The first Macaron Release workflow
  run is the first real build of rounds 1-3 combined.

## Round 4 - Grouped card lists in the style of the Lawnchair settings screenshot

Design source: a screenshot Aaron sent of the Lawnchair launcher's
Settings page (dark pink Material 3 grouped lists), plus the Material 3
grouped-list pattern in general. The takeaways implemented here: one
rounded card (24dp) per settings group, thin dividers between rows
inside the card, a leading icon tinted with the primary color, a
medium-weight title with a weaker onSurfaceVariant subtitle, roomy
rows, and a large page title. No color is hardcoded from the
screenshot: everything goes through colorScheme roles (surface,
surfaceContainer, primary, onSurfaceVariant, outlineVariant), so the
style holds in light and dark mode, under all 12 macaron seed colors
and under Monet dynamic color.

### Changed components (compose/SettingsItem.kt, compose/Components.kt)

- New `SettingsGroupCard`: a Card with RoundedCornerShape(24.dp),
  containerColor surfaceContainer, no elevation, 16dp horizontal page
  margin. New `SettingsGroupDivider`: a HorizontalDivider in
  outlineVariant, indented to align with the row text (20dp, or 60dp
  when the rows carry a leading icon).
- `SettingsItemRow` (the row behind SettingsSwitchItem /
  SettingsListItem / SettingsEditItem / SettingsMenuItem): leading
  icon tint now primary (was onSurface), row padding 20dp horizontal /
  14dp vertical, title in bodyLarge with medium weight. Subtitle was
  already bodySmall in onSurfaceVariant and is unchanged. Because
  these components are shared, other list screens that use them
  (subscription settings, backup, routing, server editors) pick up
  the same row styling; their layouts and behavior are untouched.
- `SettingsSwitchItem`: switch colors moved from secondary to the
  Material 3 primary pairing (checked track primary, thumb onPrimary).
- `CollapsiblePreferenceGroupHeader` (only used by the settings
  screen): title and expand icon now primary (was secondary), with
  spacing matching a section header above a card (top 24dp, bottom
  10dp, aligned with the card edge).
- `AppTopBar` gained an opt-in `largeTitle` flag that swaps the small
  TopAppBar for a LargeTopAppBar (same back button, actions and
  loading indicator). Default is off, so every other screen keeps the
  small bar; search mode also falls back to the small bar.

### Settings screen (SettingsActivity.kt)

- All 8 collapsible groups (UI, VPN, core, mux, fragment,
  observatory, advanced, mode) now render their items inside a
  SettingsGroupCard with SettingsGroupDivider between items. The
  transformation only wrapped and re-indented the existing item
  calls: no item was added, removed or reordered, and every switch /
  list / edit behavior, MMKV key and navigation target is unchanged.
- The one conditional row (system VPN settings, advanced group) has
  its divider inside its visibility block, so hiding the row never
  leaves a double divider behind.
- The screen opts into the large title.

### About screen (AboutActivity.kt)

- Large title on. The six general rows (source code, OSS license,
  translators, feedback, Telegram, privacy) form one card with
  icon-aligned dividers; the two custom-author rows form a second
  card; the sponsor section keeps its header and summary text
  (restyled as a primary section header with an onSurfaceVariant
  summary) and its six copy-on-tap address rows move into a third
  card, dividers inserted between rows. VersionInfoBlock and the OSS
  license dialog are unchanged.

### Onboarding (OnboardingActivity.kt)

- The page title and body (and, on the last page, the two import
  buttons) now sit inside a 24dp rounded surfaceContainer card with
  24dp inner padding; body text uses onSurfaceVariant, the page
  counter uses primary. Page count, texts, skip/next/start flow and
  both import paths are unchanged.

### Not changed, and why

- Main screen server list: not touched. Its list rows are entangled
  with selection, running-state and swipe/reorder logic, so even a
  "light" corner/spacing pass there is not light; the grouped-card
  treatment lands on the three list-style screens first and the main
  screen can follow once this round is verified on a real build.
- No tonal banner card was added to the settings screen: in the
  screenshot the banners are launcher-specific notices, and this
  screen has no notice content to put in one. The tonal surface role
  itself (surfaceContainer) is what the group cards and the
  onboarding card use.
- No new user-visible strings, so no locale updates were needed. The
  task brief pointed at a ui/ scoped AGENTS.md; that file does not
  exist in this checkout (only the root guide and the service guide
  are present), so the root guide was followed.

### Validation

- Done locally: `git diff --check` clean; brace/paren balance of all
  five touched Kotlin files verified after stripping strings and
  comments; group wrapping inspected group by group (8 cards, 53
  divider call sites in the settings screen).
- Not run: `:app:compilePlaystoreDebugKotlin`,
  `:app:testPlaystoreDebugUnitTest` and `:app:assemblePlaystoreDebug`
  (the checks the repo guide requires for Kotlin production code) -
  no Java and no Android SDK on this machine. There is no unit test
  to add: this round changes only Compose layout/appearance, no
  deterministic logic. The first real build of this round is the
  next Macaron Release workflow run on GitHub Actions (v1.0.0 in
  round 3 proved the pipeline itself builds this codebase).
- Runtime appearance (divider alignment in the About card, large
  title behavior on scroll, card contrast of the lightest macaron
  seeds in light mode) is not verified on a device or emulator.
