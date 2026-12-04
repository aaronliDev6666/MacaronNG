# WORKLOG - macaron custom build

Branch: `macaron-custom` (local only, not pushed)
Fork: https://github.com/aaronliDev6666/v2rayNG
Upstream: https://github.com/2dust/v2rayNG (clone with --depth 1)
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
