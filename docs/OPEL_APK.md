# Installable Opel edition

## Current design selection

Use **Settings → Personalization → Landscape → Opel Style** (the first card).
Select another standard/premium card in the same gallery to leave Opel Style.
Personalization stays available in Opel Style; Appearance no longer offers the
design selector. Earlier selection menus described below are historical.

## Published preview — 2026-11-17

[StradaOS Opel 2.23.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.23.0-preview.1)
is a prerelease from commit `5b9159be770f8bfaa23ce319857860bcdef808f9`, based on
upstream `v2.23.0` / `42ecf12c4a42b7d43024f8adfc9e720f99322d20`.
Version `2.23.0-opel`, versionCode 56; stable Latest remains 2.22.0.

- GitHub-hosted `assembleDebug assembleOpel lintOpel` passed. Actual lint XML
  comparison found no additional Error/Fatal findings: baseline 72 errors,
  1 fatal, 82 warnings; preview 72 errors, 1 fatal, 91 warnings.
- Opel package/name/version, minSdk 16, targetSdk 28, non-debuggable flag and
  increasing versionCode were checked. zipalign and v1/v2/v3 signature verification
  with minimum SDK 16 passed. The certificate matches published Opel 2.22.0.
- Signed APK installation and three cold starts passed on Android 11/API 30,
  1024 × 600, with no Opel crash entry. This does not cover API 17, detailed
  settings interactions or vehicle/head-unit hardware.
- Release APK SHA-256:
  `8f10942411516a551360664cdae9bc396d040dc68d66e8d7f69aeb88b48a15ff`.
  Both uploaded asset digests were verified. Re-running publication skipped the
  existing identical release without changing its tag or assets.
- Verification run: [Opel preview 44118771959](https://github.com/L0r3nz-H/StradaOS-Opel/actions/runs/44118771959).
  The same signed artifact was published from the VPS after fast-forwarding main
  to the exact tested commit; no Android build or key export occurred on the VPS.

## Published releases — 2026-11-16

1. [StradaOS Opel 2.16.0](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/v2.16.0)
   was published first, from historical Opel commit `48d2993`, versionCode 46.
2. [StradaOS Opel 2.22.0](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/v2.22.0)
   followed 15 seconds later, from `b7da6ce`, versionCode 55, and is **Latest**.

Each release includes a signed `StradaOS-Opel-<version>.apk` and its `.apk.sha256`
checksum. Both use the existing Opel key, matching previously distributed Opel
APKs. v1/v2/v3 signatures were verified at minimum SDK 16, along with package,
app label, version, SDK levels, APK alignment, and uploaded asset sizes/digests.
2.22.0 installed over the previous Opel version and launched on Android 11/API 30;
no crash entry occurred. No new runtime test was performed for historical 2.16.0.
The earlier build records below remain historical rather than claims about a
new target-device test. API 17 and manufacturer-specific functions still need
hardware validation.

- App name: **StradaOS Opel**
- Package: `com.stradaos.launcher.opel`, installed alongside StradaOS and StradaOS Prueba
- Latest version: `2.22.0-opel`, versionCode 55
- Android: minSdk 16, targetSdk 28; screen resolution remains unchanged
- Build type: `opel`, based on `release`, not debuggable

On first installation, this edition selects **Opel Style**, the compact vehicle
view, and the name **Astra J**. The setup wizard remains available. Later user
settings are preserved across launches. Dark, Light, Automatic, and System modes
remain selectable, with a separate Opel preference. Opel Style uses a fixed red
accent and hides the custom accent selector, including during setup.

The Opel edition does not offer ordinary StradaOS updates. Compatible updates
must use the same package name and Opel signing key.

## Installation file — 2026-11-16

The locally signed installation file is:

`app/build/outputs/install/StradaOS-Opel-2.22.0.apk`

Its SHA-256 checksum is in `StradaOS-Opel-2.22.0.apk.sha256` beside it. Copy the
APK to the Android head unit and open it with its file manager. Allow installation
from that source if requested. The different package does not replace an existing
standard StradaOS installation or automatically import its settings.

## Build and signing

Branch `feature/opel-latest-2.21.2` is based directly on upstream 2.21.2, commit
`b2f327dcfae5e8341cb7851c525dc893545b3ee2` dated 2026-11-15. The previous Opel
branch is retained. This port preserves the Opel package and update separation
while reusing upstream maintenance, backup, portrait layout, system/scheduled
themes, and speed correction.

```sh
./gradlew assembleDebug assembleOpel lintOpel
```

This produces the **unsigned** intermediate APK at
`app/build/outputs/apk/opel/StradaOS-2.22.0-opel.apk`. Align it with `zipalign`
before signing with `apksigner`. The distributed file has v1, v2, and v3 signatures;
v1 is included for Android 4.2, and verification uses `--min-sdk-version 16`.

The local key is stored outside the repository at
`~/.config/stradaos/opel-signing/stradaos-opel.jks`, alias `stradaos-opel`.
Its password file is in the same protected directory. Keep that directory for
future compatible updates. This key is independent of official StradaOS releases.

## Validation history

### 2.15.0-opel

- `assembleOpel` succeeded. `aapt` confirmed the app name, package, SDK levels,
  and absence of the debuggable flag.
- `apksigner verify --verbose --min-sdk-version 16` passed with v1/v2/v3.
- Installed and launched on an Android 11 emulator: permission prompts showed
  StradaOS Opel, followed by the compact photo view and Astra J. No crash entry.
- Lint reported 60 errors, 1 fatal issue, and 62 warnings. Because
  `abortOnError false` is configured, task success does not mean a clean report.
- API 17 and manufacturer-specific radio, Bluetooth, and CarPlay functions
  still require testing on the target device.

### 2.16.0-opel — 2026-11-11

- `assembleOpel lintOpel` succeeded with JDK 17 and Android SDK 35.
- Metadata: package `com.stradaos.launcher.opel`, version `2.16.0-opel`,
  versionCode 46, minSdk 16, targetSdk 28.
- All 33 Java files also compiled with Java 8 as the target language level.
- The inherited desktop harness rendered a real Monaco mapsforge map in both
  light and dark modes.
- Lint reported 60 errors, 1 fatal issue, and 60 warnings, with no increase in
  severe findings. The build APK was unsigned; no new installation APK or
  emulator/target-device test was produced for that revision.

### 2.21.2-opel — 2026-11-16

- `assembleDebug assembleOpel lintOpel` succeeded with JDK 17, Gradle 8.11.1,
  and Android SDK 35. minSdk 16 and targetSdk 28 remain unchanged.
- The installation APK uses the existing Opel key. Signature verification with
  minimum SDK 16 passed for v1/v2/v3; the certificate matches the distributed
  2.15.0 APK. Metadata: StradaOS Opel, `com.stradaos.launcher.opel`,
  `2.21.2-opel`, versionCode 54.
- The initial port reported 72 lint errors, 1 fatal issue, and 81 warnings.
  Opel Java lines changed relative to upstream had no errors/fatal findings and
  one RTL warning. The full report remains unclean.
- A native ARM64 Android 11/API 30 test environment was subsequently installed
  at 1024 × 600 and 160 dpi. The signed APK installs as an update and launches.
  Appearance was checked in both styles: the single design selector switches
  directly to compact Opel, the accent section is absent there, and switching
  back restores the chosen standard accent and Dark mode. Opel Light persisted
  independently across a restart.
- Six debug-package startup cases passed: old Opel/standard, StradaOS/compact,
  canonical Opel/compact, canonical StradaOS/standard, missing values, and unknown
  values. Both design-switch directions wrote the matching layout while
  preserving accent, per-style modes, car name, and dock assignment.
- No lint finding is on the Java lines changed for this menu refinement. The
  full lint totals remain 72 errors, 1 fatal issue, and 81 warnings. The crash
  log was empty during the emulator checks.
- Device-specific functions and Android 4.2/API 17 runtime compatibility remain
  outside this emulator's coverage.

## Previous simplified style selection

Appearance previously offered **StradaOS** and **Opel Style** through one selector.
Opel Style always activates the 7-inch compact layout. Switching to StradaOS
restores its standard layout, stored accent, and separate light/dark preference.
Legacy installations with either the old Opel design or the compact layout are
normalized to Opel Style. Compact vehicle/map, four-shortcut, and optional GPS
speed settings remain available. See [the compact layout specification](COMPACT_7_INCH_PLAN.md).

## Upstream sync validation — 2.22.0-opel

- `assembleDebug assembleOpel lintOpel` passed after merging upstream `0a7736f`.
- Lint totals: 72 errors, 1 fatal issue, 82 warnings; task success does not mean
  a clean report. minSdk 16 and targetSdk 28 are unchanged.
- Debug APK checked on Android 11/API 30, 1024 × 600: Opel compact home,
  new idle screen with simulated GPS speed 62 km/h, wake touch, style selector,
  sunrise/sunset settings, and Chinese labels. API 17 and hardware tests remain.
- This sync produced unsigned Opel and debug build outputs. The older signed
  2.21.2 installation APK described above remains a separate historical artifact.

## GitHub-hosted verification and prereleases

GitHub Pages is not required by this fork. The inherited `pages.yml` deployment
workflow was intentionally removed; keep it removed during future upstream syncs.
The `site/` source remains in the repository. APK builds, verification, signing
and GitHub Releases operate independently of website hosting.

The VPS performs Git operations only. Android builds, signing and emulator tests
run on GitHub-hosted runners through `Opel preview`. Both upstream debug UI tests
and signed Opel installation/three cold starts cover APIs 16, 19, 21, 23, 24, 28,
30 and 34, matching the original emulator matrix. Screenshots and logs are saved
as per-API workflow artifacts. Emulator failures block publication.
Repository Actions secrets are `OPEL_KEYSTORE_BASE64`, `OPEL_KEYSTORE_PASSWORD`,
`OPEL_KEY_ALIAS` and `OPEL_KEY_PASSWORD`. The existing Opel keystore stays backed
up on the original machine; it is not copied to the VPS.

A sync records its stable upstream release ID, tag, resolved commit, previous Opel
`main` commit and unique preview tag in `.github/upstream-sync.json`.
Pull requests build debug/Opel, compare actual lint XML findings against that
baseline, validate APK metadata and run the full upstream debug UI emulator
matrix without accessing signing secrets.
Dispatch `opel-preview.yml` on a sync branch with `publish=false` to additionally
verify signing against the published Opel 2.22.0 certificate and run the signed
Opel startup matrix in addition to the upstream debug UI tests. Only after these checks pass may the sync be
merged/pushed to `main`. Dispatch on that exact `main` commit with `publish=true`
to repeat verification and publish the APK plus checksum as a prerelease.

Tags use `opel-<upstream-version>-preview.<n>` and never move. Existing identical
releases are skipped; inconsistent tags/assets block publication. A retry after
pushing `main` can dispatch the pending marker again. Stable Latest and official
update metadata are unchanged. The inherited official release and debug-release
publication jobs are restricted to the original upstream repository.

Existing lint findings remain visible; any additional Error/Fatal finding blocks
the workflow. Emulator coverage does not establish API 17, detailed Opel settings
interaction or head-unit hardware compatibility. The separate inherited
`pruebas.yml` uses the same reusable emulator workflow, retains its screenshot
branch, and explicitly depends on both build and emulator results when publishing
that report. The preview release depends on both emulator matrices succeeding.


## Published upstream 2.24.0 preview (historical candidate notes)

The stable upstream tag resolves to `858e2a5c4e958076ee47c489caff9752d8f57af2`.
The candidate uses version `2.24.0-opel`, versionCode 57, and compares against
Opel main `20ccfb869964b82e4f656b339c2d583793faa370`.
Personalization/Aurora/Cobalto apply only in the standard layout. Opel Style keeps
its fixed dashboard, red accent, per-style theme settings, Astra fallback and
projection shortcuts. Standard themes remain stored while Opel Style is active.
The official update metadata and removed Pages workflow remain unchanged.
This candidate is not a published release until the hosted build, signature and
both eight-version emulator matrices succeed and publication completes.


## Published upstream 2.24.1 preview (historical candidate notes)

Stable upstream `v2.24.1` resolves to `0644024d9a73f27dc055170820e6d290915b7977`.
The candidate uses version `2.24.1-opel`, versionCode 58, against Opel main
`5592bd25f826da227a15ffe3fbb86611ff2429a1`. It preserves the Opel layout,
projection controls, update isolation and stored standard themes. The new
brightness observer reads the active style's theme setting, preserving independent
standard and Opel modes. An API 30 check verifies actual Opel background colors
when system brightness changes, with the standard mode fixed to Light.
Both full emulator matrices, lint/signature/metadata gates and this additional
check must pass before integration. The already integrated 2.24.0 publication must
finish before main can advance to this candidate.


## Completed 2.24 publications and pending 2.25.0 sync

[Opel 2.24.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.24.0-preview.1)
was published from `5592bd25f826da227a15ffe3fbb86611ff2429a1` by successful
workflow run `44345847474`.
[Opel 2.24.1 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.24.1-preview.1)
was published from `69688ad59854c071c294f635b8ca1dcf95082f6b` by successful
workflow run `44351427891`. Both completed signing and both eight-version
emulator matrices. The historical candidate notes above describe their preparation.
Stable Latest remains 2.22.0; existing release assets/tags are unchanged.

The next stable upstream tag is `v2.25.0`, release ID 451430222, resolved commit
`6d092e6830d19a30c36e2ffe030536a809be727b`. The candidate is `2.25.0-opel`,
versionCode 59, based on Opel main `cdc6b13aa351789c404820d22695a6099137134b`.
It preserves the integrated Opel Personalization gallery, its controls and tests,
strict lint/test gates, certificate-trust fixes, update separation and removed Pages.
The new media/notif hints retain null-safe Opel widget updates and the conditional
Android Auto settings. Existing MediaWatcher resource cleanup is retained alongside
new HCN cleanup. Build/signing/lint and both emulator matrices remain pending.


## Completed 2.25.0 and pending 2.25.2 sync — 2026-11-19

[Opel 2.25.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.25.0-preview.1)
was published from `b76afbdcad7de81ec7d59c3364b272fedd9c978a` by successful
[workflow 44571516199](https://github.com/L0r3nz-H/StradaOS-Opel/actions/runs/44571516199).
Builds, unit tests, strict lint, metadata/signature/certificate checks and both
complete eight-API emulator matrices passed. Lint had no Error/Fatal findings
(baseline: one information; preview: 17 warnings and one information).
The signed APK SHA-256 is
`b6ae897e900580fcb2ebace2065962ea5f04b2b1fbad582bc03579704b7cd654`.
Stable Latest remains Opel 2.22.0.

The new candidate merges only published upstream `v2.25.2`, release ID 451869164,
commit `5ed05a3537c575d58da440f0c68a29b034d9b0f2`, against that Opel baseline.
Version `2.25.2-opel`, versionCode 61, includes the released 2.25.1 FYT support
and Hungarian translation. The Opel palette, independent style modes and layout
controls remain; FYT light observation reads the active style, and the delayed
color cache/persisted state is isolated between standard and Opel styles.
API 30 debug checks additionally exercise FYT light changes and delayed colors.
FYT defaults to Generic and needs explicit selection; proprietary hardware data
and API 17 remain untested. Signing, lint and both full emulator matrices must
pass on GitHub runners before main integration/publication. No local Android
builds or signing are used. Pages and official release/update guards remain.


## Completed 2.25.2 and pending 2.26.0 sync — 2026-11-20

[Opel 2.25.2 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.25.2-preview.1)
was published from `4aee951932ec761f2badae31b94e22f1e270b427` after successful
hosted workflow `44636762941`, including signing and both full emulator matrices.

The new candidate merges only stable upstream `v2.26.0`, release ID 452770406,
commit `1d21e7eaef74bd3bde4a767de4a81809f7ad1593`, against that Opel main baseline.
Version `2.26.0-opel`, versionCode 62, adds the upstream opt-in OBD-II scanner,
vehicle overlay, fault-code information and offline guide. Opel palette setup
still runs before building the home view; the new overlay attaches afterward.
Settings retain Opel category labels and defensive bounds checks, alongside OBD
subpages and listener cleanup. Backup excludes both per-style delayed theme state
and the optional AI key. The Opel gallery, Astra fallback, projection controls,
migrations, package identity, official-update isolation and Pages removal remain.

Hosted build/unit/lint/signature checks and both complete eight-API emulator
matrices are required before integration and publication. No Android tools run
on the VPS. API 17 and vehicle hardware, including real OBD-II adapters, remain
untested; normal startup coverage does not establish full OBD or vehicle UI behavior.


### 2.26.0 Bluetooth permission correction

Hosted lint initially blocked the candidate on 16 missing Bluetooth scan/connect
permission findings in the upstream OBD code. The candidate now declares nearby
device permissions, checks them before Bluetooth connection/discovery on API 31+,
and requests them only for Bluetooth actions (Wi-Fi/demo remain independent).
The engine refuses a Bluetooth connection if permission is absent. Legacy Bluetooth
permissions and minSdk 16 / targetSdk 28 remain, and all strict lint gates remain
active. Real adapter pairing/connection still requires vehicle hardware validation.


## Completed 2.26.0 and pending 2.29.0 sync — 2026-11-21

[Opel 2.26.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.26.0-preview.1)
was published from `54bf53c67568f05c48c9a776665d10a43df583c9` by successful
workflow `44778632417`, including signing and all 16 emulator jobs. APK SHA-256:
`181a11d5e832e1c38644a502cef62aef1233628f2e7c19039b10ff465d2872d5`.

The next candidate merges only stable upstream `v2.29.0`, release ID 453465498,
commit `8ac82bec96c7c09cdf9b18d4e6b26bcc2dc0b971`, against that Opel main baseline.
Version `2.29.0-opel`, versionCode 66, includes the released Polish translation,
Hungarian corrections, premium-license support and fresh OBD speed with GPS fallback.
The optional Opel speed field uses fresh OBD samples, identifies them visibly,
and applies speed correction only to GPS. Opel null-safe widgets, gallery,
independent theme modes, Astra fallback, projection and migration settings remain.
A targeted hosted API 30 check exercises the actual demo engine, source selection,
opt-out and stopped-scanner fallback in Opel Style. API17 and real head-unit/OBD
hardware, detailed UI behavior and license redemption remain test limitations.

The inherited license-issuing workflow is restricted to the original repository;
its upstream verifier/key and upstream license download sources are retained.
Pages remains removed, official APK publishers remain restricted, and update.json
is unchanged. Both full emulator matrices, build/unit/lint metadata checks and
existing-key signature/certificate verification remain prerequisites for integration
and publication. No SDK/JDK/Gradle/emulator is used on the VPS.


## Completed 2.29.0 and pending 2.32.0 sync — 2026-11-22

[Opel 2.29.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.29.0-preview.1)
was published from `8a3c7c32a1ab4b59de5426609f9e0b2670c13b3d` by successful
workflow `44927053289`, including signing and all 16 emulator jobs plus Opel OBD
source-selection assertions. APK SHA-256:
`1546d0df1b95bab12ce2d68e560e6e70aa196bbb4a42c47163af53aecc021226`.

The candidate merges only stable `v2.32.0`, release ID 454228338, resolved commit
`f99f63878972d921bfc2dc8ddcaaeb8962a523f5`, against that Opel main baseline.
Version `2.32.0-opel`, versionCode 69, includes published weather caching,
projection notification handling, optional USB OBD and translation improvements.
Opel current-temperature freshness remains separate from cached forecasts; the
full weather view retains upstream offline forecasts. Projection notifications
retain the API21 media-session guard and API18 listener boundary. USB product
naming is called only on API21+. Existing Bluetooth permission/cleanup fixes,
Opel speed-source selection, gallery, modes, Astra fallback, settings migrations,
package/update separation, Pages removal and official publisher/license restrictions
remain. No prior release or tag is replaced.

The full hosted build/unit/lint/signature and eight debug/eight signed Opel
emulator gates remain required before integration/publication; the new inherited
translation check also runs on the PR. No Android tools or builds on the VPS.
API17, real USB/Bluetooth OBD adapters, vehicle projection hardware, license
redemption and exhaustive weather/UI behavior remain outside these gates.


## Completed 2.32.0 and pending 2.33.0 sync — 2026-11-23

[Opel 2.32.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.32.0-preview.1)
was published from `6de80c1c585ca1b842ec0664241f92c21dd53328` by successful
workflow `45046503404`, with signing and both complete emulator matrices.
APK SHA-256: `fd7bfb5a556a98216b9509c0a960fee6d7dd514baa196441fb32acfec446c8ff`.

The new candidate merges only stable `v2.33.0`, release ID 454789074, resolved
commit `2bb92d40b5b9099f4836161c2258ab3ef3f35426`, against that Opel main baseline.
Version `2.33.0-opel`, versionCode 70, adds upstream premium Carbono in the
standard gallery. Opel keeps its independent compact dashboard and palette.
The new Carbono maintenance-widget reference is cleared before either layout
builds, retaining Opel null-safe callbacks and the existing standard build steps.
The hosted API30 theme test now covers Carbono → Opel → restart → Carbono,
including the actual Carbono vehicle view and preserved theme/projection settings.

Pages removal, official release/debug/license workflow restrictions, both full
emulator matrices, translation checks including English, strict lint, metadata
checks, existing signing key/certificate and update-channel separation remain.
All builds and runtime tests run on GitHub-hosted runners; none run on the VPS.
API17, head-unit/OBD/projection hardware, license redemption and exhaustive
Carbono/Opel UI interactions remain outside the required checks.


## Pending 2.33.0 publication and 2.34.0 candidate — 2026-11-24

Main remains `fdefd15b34d3c4522db3714f22fc59d83d6a2d1b` while the 2.33.0
publication is completed. Run `45269362135` initially failed installing the
Android Emulator package on the signed API23 runner, before app tests; all other
required jobs passed. Its failed job/dependent publisher were requested again on
the same commit. No tag/assets are overwritten and no new main commit may be
integrated until this publication finishes successfully.

The new candidate merges only stable `v2.34.0`, release ID 456288152, resolved
commit `9ae1398840e8629cb0845cfda213f62a19fca771`, against that main baseline.
Version `2.34.0-opel`, versionCode 71, includes released grouped CAN OBD queries
with fallback, OBD-derived distance/odometer readings and optional RPM gauges.
Opel retains its compact dashboard, settings visibility, Astra fallback, projection
controls and migrations. New Carbono RPM references are reset before either layout
builds; the standard RPM setting stays inside standard-layout controls. Gauge
shader caches are retained alongside the new tachometer. Previous Bluetooth,
weather freshness, API guards and translation fixes remain.

Pages removal, official release/debug/license restrictions, update.json, strict
lint, both complete emulator matrices, Opel gallery/theme/OBD assertions and
existing-key signature/certificate checks remain gates. The signed branch preflight
runs entirely on hosted GitHub runners. No Android tools/builds run on the VPS.
API17, physical adapters/vehicle hardware, exhaustive RPM/maintenance UI interactions
and the separate full ELM simulator regression matrix remain test limitations.

## Completed 2.34.0 and pending 2.35.0 sync — 2026-11-25

[Opel 2.34.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.34.0-preview.1)
was published from `86f67a94f9b17f7fec87b3d6b530c045d0d7b307` by successful
hosted workflow `45442546623`. Both complete eight-API emulator matrices,
builds, unit tests, metadata and existing-key signature/certificate checks passed.
Actual Opel lint XML: baseline 53 warnings/one information; current 48 warnings/
one information, no Error/Fatal findings. APK SHA-256:
`7102f6d01e8cc82d213441715e6d7dea1f3ddaab3778e68ccf0604415e6157f0`.
The immutable tag, signed artifact commit and published asset digests match.
Stable Latest remains 2.22.0.

The new candidate merges only stable `v2.35.0`, release ID 457560840, resolved
commit `7b052650bc439d0994ca9ec157d0899e3a48e591`, against that Opel main baseline.
Version `2.35.0-opel`, versionCode 72, includes the upstream standard-layout
map/video carousel, explorable map, video diagnostics and ELM327 grouped-query
timeout fallback. The compact Opel dashboard keeps its photo/map panel and
existing controls. Standard video settings are preserved but hidden in Opel
Style because that layout has no carousel. Opel's map retains tap-to-cycle zoom.
Video resources are released before
either layout rebuilds and when the activity is destroyed. New video API helpers
have explicit API-level annotations; their callers retain runtime SDK guards.

The hosted API30 debug gate additionally plays the upstream sample video, checks
its first rendered frame, switches to Opel's map panel, checks hidden standard
video controls and stored choices across restart, then restores the standard
carousel. Pages removal, official release/debug/license restrictions, update
separation, strict lint, both full emulator matrices, gallery/theme/OBD checks and
existing-key signing/certificate checks remain required. All candidate build,
lint, signing and emulator results are pending; no Android tools run on the VPS.
API17, physical OBD/projection hardware, real head-unit decoders, exhaustive video
UI/format testing and the separate full ELM simulator regression remain limits.

## Completed 2.35.0 and pending 2.38.0 sync — 2026-11-27

[Opel 2.35.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.35.0-preview.1)
was published from `6da95b24aa6672a8f07dc884aeabdff84180535e` by successful
hosted workflow `45659657852`. All eight debug UI and eight signed Opel startup
jobs passed, including the API30 video/style-transition check. Lint XML had
65 warnings and one information, no Error/Fatal findings (baseline: 48 warnings
and one information). Signature/certificate and metadata gates passed.
APK SHA-256: `3b1287bb36b3f0051f8c5ac629e2cc47b3034cf0c3b6adf1a2f4ece29fc3714f`.
The immutable tag matches the tested main commit; published APK/checksum digests
match the preflight assets. Stable Latest remains 2.22.0.

The new candidate merges only stable `v2.38.0`, release ID 459921937, resolved
commit `128769aec85629bdd73f8be8d8b55324b02d4ecd`, against that Opel main baseline.
Version `2.38.0-opel`, versionCode 75, also contains released 2.36/2.37 changes:
optional online cover lookup, larger standard dock icons, Russian translation,
map/navigation refinements, optional boot welcome/voice and manual Bluetooth-app
diagnostic export. Cover lookup remains opt-in; the English privacy document
describes its providers and the legacy HTTP fallback.

Merge resolutions retain Opel defaults/migrations, Astra fallback, null-safe media
callbacks, independent layout/theme/projection settings, video cleanup and compact
map tap-to-cycle zoom. Welcome cleanup is combined with the existing video cleanup.
The debug snapshot hook remains intact. Live-map controls stay hidden for Opel's
vehicle panel or disabled live map; the new navigation-position setting stays
standard-only. The official update metadata is unchanged.
Pages stays removed; official stable/debug/license jobs, strict lint, both full
emulator matrices and all existing Opel API30 gates retain their restrictions and
dependencies. All candidate build/lint/signature/emulator results are pending and
must pass on GitHub-hosted runners before main integration/publication.
API17, vehicle/OBD/projection hardware, real decoder/TTS behavior, exhaustive new
map/welcome/export interactions and external cover-provider behavior remain limits.
No Android tools or signing keys are installed/exported on the VPS.

## Completed 2.38.0 and pending 2.39.0 sync — 2026-11-28

[Opel 2.38.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.38.0-preview.1)
was published from `ceb97792ff4e334b9f39c934044c6d5a4a1194c9` by successful
hosted workflow `46013615407`. Both complete emulator matrices and all
build/lint/signature/metadata gates passed. Actual Opel lint XML had 67 warnings
and one information, no Error/Fatal findings (baseline 65 warnings and one
information). APK SHA-256:
`3df7be3f8aa606105cf0aa96365c8f208b0c4096313b17f80e729ff9c4c29970`.
The immutable tag and published asset digests match the tested preflight commit
and APK/checksum. Stable Latest remains 2.22.0.

The new candidate merges only stable `v2.39.0`, release ID 460716618, resolved
commit `ddd08e450a0ec8d9b2fb73366ba6a6d9f48a33bd`, against that Opel main baseline.
Version `2.39.0-opel`, versionCode 76, adds upstream Premium Cards in the standard
theme gallery. Opel retains its compact dashboard, fixed palette, independent
theme/projection settings, Astra fallback, migrations and official-update isolation.
The merge preserves both standard/Opel build branches and the compact clock return.
New Cards widget references, map-shift lists and animations are cleared before
either layout builds, preserving null-safe asynchronous media/weather callbacks.

The hosted API30 theme gate now also exercises Premium Cards → Opel → restart →
Premium Cards, checking actual Cards speaker views and preserved style/projection
preferences. Both full eight-API emulator matrices and existing gallery, controls,
OBD and video checks remain release gates. Pages stays removed, official
stable/debug/license restrictions remain and official update.json is unchanged.
Builds, strict lint XML comparison, existing-key signing/certificate/metadata and
runtime checks are pending on GitHub-hosted runners before main integration.
API17, vehicle hardware, real media/projection devices, premium-code redemption,
exhaustive Cards layouts/interactions and the separate screenshot regression
workflow remain outside the required checks. No Android builds/tools or key
exports occur on the VPS.

## Completed 2.39.0 and pending 2.40.0 sync — 2026-11-29

[Opel 2.39.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.39.0-preview.1)
was published from `df505e3471d212fe0a60f32e5ca75f0344a83df2` by successful
hosted workflow `46153486013`. Build/unit/lint/signature/certificate/metadata checks
and both full eight-API emulator matrices passed. Actual Opel lint XML had
74 warnings and one information, no Error/Fatal findings (baseline 67 warnings
and one information). APK SHA-256:
`5069b4776b2c6fc76017d26c18b5c6fd3ea774ce07a49961c4908bd60a6baeb5`.
The immutable tag and published APK/checksum digests match the tested commit and
preflight assets. Stable Latest remains 2.22.0.

The new candidate merges only stable `v2.40.0`, release ID 461707125, resolved
commit `c9a21ed5669ecb6df9528498cb1a45b5fe2f1506`, against that Opel main baseline.
Version `2.40.0-opel`, versionCode 77, adds upstream Sport Cockpit and its
Cabin/Map/Video transitions. Opel retains its compact layout, fixed palette,
independent themes/projection choices, Astra fallback, migrations, package/name
and official-update isolation. New Cockpit references/animations and old map hole
focus are cleared before either layout builds. The compact clock return and
standard-only settings wrapper remain; Cockpit's player-side and RPM controls
are integrated inside the standard controls without duplicating its player choice.

The hosted API30 theme gate additionally checks Sport Cockpit → Opel → restart →
Sport Cockpit, including the actual Cockpit gauge and preserved settings. Cards,
gallery, controls, OBD and video regressions remain. Both complete debug UI and
signed Opel startup matrices, strict lint XML comparison, existing-key signing,
certificate/metadata gates and publication dependencies remain required. Pages
stays removed, official release/debug/license jobs remain original-repo-only,
and official update.json is unchanged. The license workflow only gains upstream's
updated input description. All candidate hosted validation is pending; no Android
builds/tools or signing-key exports occur on the VPS. API17, vehicle hardware,
real projection/decoder behavior, premium redemption, exhaustive Cockpit gestures
and the separate screenshot regression workflow remain test limits.

## Completed 2.40.0 and pending 2.41.0 sync — 2026-11-30

[Opel 2.40.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.40.0-preview.1)
was published from `629562a4c7a710c5b804974f38b22c1015c11c70` by successful
hosted workflow `46271914236`. All build/unit/lint/signature/certificate/metadata
checks and both complete eight-API emulator matrices passed. Actual Opel lint XML
had 81 warnings and one information, no Error/Fatal findings (baseline 74 warnings
and one information). APK SHA-256:
`b090243868d33dd195c72f21641d5f8506d90f6014a5d7ccba3908adbb8633e7`.
The immutable tag and published APK/checksum digests match the tested commit and
preflight assets. Stable Latest remains 2.22.0.

The new candidate merges only stable `v2.41.0`, release ID 462614273, resolved
commit `da108819e21c964b26a1bf0ce01175e3a8f3b4e3`, against that Opel main baseline.
Version `2.41.0-opel`, versionCode 78, includes custom app icons and their backups,
separate map mode, independent maintenance units, optional playback after boot-app
launch and fixes to returning home/OBD stack size/offline-map attribution.
The existing Opel defaults, compact dashboard, migrations, Astra photo fallback,
projection choice, package/name and null-safe callbacks remain.

Theme observers now consider the active style's UI mode plus the new map mode;
MAP_LIGHT is computed before the Opel palette return. Per-style delayed UI theme
state remains isolated. The API30 theme gate additionally checks that switching
map mode leaves the visible Opel UI palette unchanged. The new About download
entry points Opel installs to this fork's releases, preserving official-channel
separation; no Pages deployment is added. Original release/debug/license guards,
strict lint, both full matrices and all gallery/theme/controls/OBD/video gates remain.
Official update.json is unchanged. Candidate hosted build/lint/signing/runtime
results are pending before main integration/publication. No Android tools/builds
or signing-key exports occur on the VPS. API17, physical vehicle/projection/OBD
hardware, exhaustive icon editing/backup restoration, map rendering, new boot
playback behavior and separate screenshot regressions remain test limits.

## Completed 2.41.0 and pending 2.43.0 sync — 2026-12-01

[Opel 2.41.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.41.0-preview.1)
was published from `7c31e943b8fa73a20a33495d4c3970dcf8f6075b` by successful
hosted workflow `46437079038`. Both full emulator matrices, build/unit/lint,
existing-key signature/certificate and metadata checks passed. Actual Opel lint
XML had 81 warnings/one information, no Error/Fatal findings, unchanged from the
baseline. APK SHA-256:
`bde789ecd614b5041aecf94844fab7899c988a3cbb00025f370c953c0529231e`.
The immutable tag and published asset digests match the tested commit/preflight
assets. Stable Latest remains 2.22.0.

The new candidate merges only stable `v2.43.0`, release ID 464170191, resolved
commit `f95019b835efa2443008d5f317ea1c483d5c0f52`, against that Opel main baseline.
Version `2.43.0-opel`, versionCode 80, includes released 2.42 grouped settings,
free/premium gallery tabs, theme-aware controls and right-side Carbono/Cards
options, plus tilted maps and road labels. Opel remains the first free landscape
gallery entry. Its compact layout, independent modes/projection, fixed shortcuts,
migrations, Astra fallback, package/name and official-update separation remain.

Merge resolutions retain Opel-only visibility rules around home/maintenance/dock
and map controls. New live-map options appear only for an available live Opel map.
The prior incomplete temporary checkout is untouched; preparation uses a fresh
isolated worktree. Existing API30 gallery/control assertions now select the actual
free/premium tabs; no assertions or emulator APIs are removed. All five theme
transitions, palette/FYT/delay, OBD and video gates remain alongside both complete
eight-API matrices, strict lint XML comparison, signing/certificate and metadata.
Pages stays removed, original-repo stable/debug/license guards and all publisher
dependencies remain; official update.json is unchanged. Candidate checks are
pending on GitHub runners before main integration/publication. No Android builds,
tools or keys are installed/exported on the VPS. API17, vehicle hardware, road-name
provider availability, detailed tilted-map rendering, exhaustive reorganized
settings interactions and separate screenshot regressions remain test limits.

## Completed 2.43.0 and pending 2.44.0 sync — 2026-12-03

[Opel 2.43.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.43.0-preview.1)
was published from `5d4437b24b886c692462d0158a1c5e01dca9181d` by successful
hosted workflow `46670809317`. Both full eight-API emulator matrices, build/unit/
lint, existing-key signature/certificate and metadata checks passed. Actual Opel
lint XML contained 81 warnings/one information and no Error/Fatal findings,
unchanged from baseline. APK SHA-256:
`08e10917cc792afdea2f62f247c076128ec5eff3e9e7da739b551678ba2c5808`.
The immutable tag and release asset digests match preflight. Stable Latest is 2.22.0.

The new candidate merges only stable `v2.44.0`, release ID 467423930, resolved
commit `6bb396b01436298bbfad983e67704cf601b274d3`, onto that Opel main baseline.
Version `2.44.0-opel`, versionCode 81, adds the optional upstream Wi-Fi phone-screen
panel (StradaOS Link), disabled by default. Opel compact speed/temperature updates
and null-safe gauge refresh remain alongside phone-panel refresh. Connection
settings preserve Opel CarPlay/Android Auto selection and conditional app/help
rows while adding the optional Link controls. Package/name, independent themes,
Astra fallback and layout/settings migrations remain. Privacy documentation adds
the optional local-network receiver without removing Opel update isolation.

The original release job's new companion-APK checks remain original-repo-only;
no companion APK is published as an Opel asset. Pages stays removed; inherited
debug/license publication guards, all existing UI checks, strict lint XML comparison,
signing/certificate/metadata checks and both complete emulator matrices remain.
Official update.json is unchanged. All candidate hosted results are pending before
main integration/publication. No Android builds/tools or key export on the VPS.
API17, physical phone/head-unit networking, actual H.264 decoding/phone projection,
Bluetooth audio handoff, exhaustive settings interactions and the separate screenshot
regression workflow remain test limits.

## Lint corrections for pending 2.44.0 — 2026-12-03

The original main publication run `47154566940` was cancelled before its final
required debug emulator completed; no 2.44 preview tag/release exists. The user
requested all 100 warnings be audited before completing that preview. See
[the category-by-category audit](OPEL_LINT.md) for fixes, intentional compatibility
exceptions and new real-framework checks on all eight emulator APIs. The original
pending release marker remains unchanged: baseline is the published 2.43.0 commit,
versionCode 81 increases over baseline 80, and the unused preview tag is unchanged.
The corrective candidate must pass all build/signing/lint and both full emulator
matrices before replacing main and dispatching publication again.


## Completed 2.44.0 and pending 2.47.0 sync — 2026-12-07

[Opel 2.44.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.44.0-preview.1)
was published from `bdc68ee870ec1b9a0850740918b27659691d8c32` by successful hosted
workflow `47212685408`. Build/unit/lint/signature/certificate/metadata checks and
both full eight-API emulator matrices passed. Debug/Opel/release lint XML had
zero Error/Fatal/Warning findings and the retained targetSdk policy information.
The immutable tag and release asset digests match the tested preflight. APK SHA256:
`0c27d0a29dac5a648a1c43177c22a38fbcc44adc69a4414422a874c0163d5b65`.
Stable Latest remains 2.22.0.

The candidate merges only published stable `v2.47.0`, release ID 471853132,
resolved commit `a7926b14fdcc2804a7a2ace457f5c4c40643b92d`, onto that Opel main
baseline. Version `2.47.0-opel`, versionCode 84, includes released 2.45 phone
interaction/rotation, 2.46 Mirage Glass and 2.47 Topway Bluetooth integration,
optional startup/Home return and OBD language/voice improvements.

Conflicts retain safe location access, Opel compact media release and weather,
clock/map/settings visibility, independent modes, CarPlay/Android Auto selection,
Astra fallback, package/name and official-update separation. Upstream phone-panel
navigation layout changes retain physical vehicle sides and the checked USB
permission PendingIntent remains mutable only on API31+. Kernel entropy, prior
lint corrections and all runtime gates remain. Programmatic Mirage/Link views
have the same documented constructor exceptions as other runtime-only themes.

The default GitHub build stays minSdk16/targetSdk28. An explicit guard prevents
building Opel tasks with upstream's optional -Pplay mode. The inherited Play
publisher is original-repo-only, as are stable/debug/license publishers; no Pages
deployment is added. Both complete matrices, strict warning-as-error lint XML
comparison and all publisher dependencies remain. The API30 theme gate adds
Mirage → Opel → restart → Mirage using actual Mirage Card views and preserved
preferences. Official update.json remains unchanged. Candidate checks are pending
on GitHub runners; no Android tooling/builds or key exports occur on the VPS.

API17, physical phone touch/rotation/decoding, Topway/manufacturer Bluetooth,
factory-launcher interception, overlay permissions, real billing, exhaustive
Mirage interaction and separate screenshot/Play regressions remain test limits.

## Opel 2.49.0 candidate — 2026-12-12

The sync merges published upstream v2.49.0 (bc07c5e3, release 478658321)
into Opel preview 2.47.0 (ef422312). Version code 87 retains the Opel
package, signing workflow and separate update channel. The map adds
speed-dependent zoom and cross-street labels. Speed alerts run even when
the compact dashboard has no standard speed text view.

Satellite diagnostics stop when location permission is lost. The FYT
service accepts vendor metadata without a shared permission and uses a
foreground notification only on API 26+. RoadInfo stores the application
context. The upstream Play key export and package registration jobs are
restricted to the original repository. Hosted emulator and signing checks
are still required for publication.

## Completed 2.49.0 and pending 2.51.0 sync — 2026-12-14

Opel 2.49.0 is already published at `780054b38e03fe423c2677b5c8d1c8108d43f3f9`.
Hosted preflight `48978374111` passed verification/signing and all eight debug
and eight signed Opel emulator jobs. The published APK SHA256 is
`8db1363beb2a50be6e1fa06c07e2017a9082cb6b9909c62d4bcc04c16ebdbfc6`,
matching the signed preflight artifact; actual Opel lint XML has zero findings.
Its merge into main
`7924432a4476df023123214824456d661930c9a5` has the same tree. No duplicate
publication is attempted. The existing Latest now points to Opel 2.47.0
(classified as stable externally); this sync does not change it.

The candidate merges only published stable upstream `v2.51.0`, release ID
480850912, resolved commit `b20a93153688831b6a6b4f79dc16aac33920e1ab`,
onto main `7924432a4476df023123214824456d661930c9a5`. Version
`2.51.0-opel`, code 89, increases over code 87. Released 2.50 changes include
day/night map styles, upright offline labels, speed alert dismissal, Cobalto
accent and voice greeting routing. Opel's compact dashboard, palette, independent
settings/projection, Astra fallback, migrations and update isolation remain.
Map style selection occurs before the Opel palette return; map focus/block
cleanup is combined with existing compact widget cleanup.

Upstream 2.51 adds optional theme trials via its website/Cloudflare service.
Opel has no official trial key and does not fetch trial configuration; its
signing secrets are never used for that service. Debug trial nonces use the
existing kernel entropy helper for Android 4.1–4.3 compatibility. The inherited
Cloudflare deployment is original-repo-only, alongside stable/debug/license/Play
publishers and key export/registration. Pages stays deleted. Useful CI remains.

All existing release gates remain, including both complete eight-API matrices,
strict lint XML, unit tests, original debug UI tests, existing Opel signature/
certificate and metadata checks. The API30 theme test additionally checks live
day/night map style state across restart without changing Opel's palette.
Candidate build/signing/runtime checks are pending on GitHub runners before main
integration and publication; no Android tooling or keys run/export on the VPS.
API17, physical vehicle/OBD/projection/decoder/TTS behavior, ad service redemption,
exhaustive map rendering/label placement and separate screenshot/Play regressions
remain test limits.

### 2.51.0 preflight correction

The initial candidate `e485ceca` compiled and its unit tests passed, but hosted
strict lint blocked both build/verify jobs on two ApplySharedPref findings in
upstream Trial.start/end. Neither caller uses a commit result or requires a
synchronous disk write: both immediately update the same in-process preferences
and rebuild the UI. They now use apply(), preserving immediate in-memory state
and background persistence without blocking the UI. No lint suppression or gate
change is added. Build, actual XML comparison, signing and both complete emulator
matrices must pass again on the corrected commit before main/publication.

### 2.51.0 GNSS teardown correction

PR checks passed on `b508480c`, but API34 debug in the separate signed preflight
`49262104378` hit the same system GNSS deadlock on its retry. Main/publication
therefore remained blocked. The watchdog trace shows native GNSS stop delivering
status while waiting on the listener multiplexer lock; StradaOS was concurrently
unregistering its status callback during Activity recreation.

GPS teardown now unregisters satellite status first, before removing location
requests that can stop GNSS. This reverses registration order and avoids
overlapping callback removal with the stop-triggered status notification. Satellite
diagnostics, location requests, pause delay and all UI checks remain enabled. The
emulator wrapper also rejects any recorded Android system watchdog restart even
if the UI test later recovers. No retry loop or weaker release gate is added.
Both complete matrices/build/signing/lint checks must pass on the corrected commit
before integration; physical GNSS/head-unit firmware remains a test limitation.

## Completed 2.51.0 and pending 2.52.0 sync — 2026-12-15

[Opel 2.51.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.51.0-preview.1)
was published from `3ae5f6dea6484950edfd21edd2e4e1e99b932a4b` by successful hosted
workflow `49278467979`. All eight debug UI and eight signed Opel startup jobs,
build/unit/strict-lint/signature/certificate/metadata checks passed. Actual
debug/Opel/release lint XML had zero findings. The immutable tag and APK/checksum
asset digests match the signed preflight and final-run artifacts. APK SHA256:
`99f04225b013cbb7a1a7db5eab12c4a6d69edea9a97a845c150221fa5e671f43`.
The externally classified stable Latest (Opel 2.47.0) is unchanged.

The candidate merges only published stable `v2.52.0`, release ID 482578983,
resolved commit `c07f16b07c3d4bbad5c0b380a0fc85b6fc5045b3`, onto that Opel
main baseline. Version `2.52.0-opel`, code 90, adds upstream engine readings in
standard theme headers, trip consumption, imperial scanner units and Wi-Fi
scanner network/reconnect fixes. Opel retains its compact header/dashboard,
speed-source controls, palette/settings/migrations, projection choice, Astra
fallback, package/name and official-update isolation.

Chart conflicts retain cached thresholds/date formatting while applying converted
values/units. New OBD bar clicks use performClick with cancelled/dragged taps
excluded; its runtime-only constructor has the same narrow documented exception
as existing views. Icon color filters are created when colors change, outside
drawing. Physical header placement uses the existing API16/RTL-safe helper.
Hosted runtime checks add native OBD-bar click/tap/cancel/drag and US/UK/metric
conversion checks on all eight APIs. API30 also checks the actual standard OBD
header with US units, then returns to Opel without losing its OBD speed source.
Existing full matrices and Opel API30
layout/projection/OBD/gallery/theme/video gates remain.

The new Wi-Fi helper is API21-gated and retains only the selected scanner network;
Android 4.x keeps its existing socket fallback. The new screenshot/ELM regression
workflow remains useful but separate. Pages stays removed; stable/debug/license/
Play/key-export/registration/Cloudflare guards and publication dependencies remain.
The GNSS callback-first teardown and watchdog failure gate from 2.51 are preserved.
No Android tooling/builds or key exports occur on the VPS. All candidate hosted
results are pending before main integration/publication. API17, physical Wi-Fi
scanner/vehicle/projection/GNSS firmware, exhaustive header layouts/graphs/trip
accounting and the separate screenshot/ELM/Play matrices remain test limits.

### 2.52.0 accessibility correction

The initial `3134d945` candidate compiled and reached strict lint, which reported
one GetContentDescriptionOverride error in upstream ObdBar (baseline XML empty).
The bar now uses the framework setContentDescription property at reload and when
its measurements/units change, rather than overriding its getter. Native
accessibility nodes therefore receive the current readings. Hosted checks on all
eight APIs inspect a real AccessibilityNodeInfo and verify that unit changes and
reload refresh the description. No suppression or release gate is weakened; all
build/lint/signing/emulator checks must pass on the corrected commit.

### 2.52.0 legacy accessibility test setup

Build/lint passed on `1f56c76b`; the new debug accessibility check failed on old
APIs because its temporary ObdBar was not attached to a window. API19/21 require
View.AttachInfo during node initialization; API23 returned an empty node for the
unattached view. The harness now attaches the test view to the real Activity
content before requesting createAccessibilityNodeInfo(), asserts attachment and
removes the view/listener/timer in finally while restoring unit settings. The
production view/property fix and all accessibility assertions remain; no API or
release gate is skipped. All hosted checks must pass on the corrected commit.

## Completed 2.52.0 and pending 2.55.1 sync — 2026-12-21

[Opel 2.52.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.52.0-preview.1)
was published from `6ddf9bc849481bae254bf64f65aba562c1f11714` by successful hosted
workflow `49534332309`. Build/unit/lint/signature/certificate/metadata and both
complete eight-API emulator matrices passed. Actual Opel lint XML had zero
findings. The immutable tag and published APK/checksum digests match the signed
final-run artifacts. APK SHA256:
`570bdc42048c4f458fb06acfb8d9584a8ffbded3be09c372ec8dd564d8d9fa1f`.
Existing stable Latest remains Opel 2.47.0. No old publication is restarted.

The candidate merges only published stable `v2.55.1`, release ID 491445821,
resolved commit `a24ce8e624dce42a93ad1e7051afea09c1fa5811`, onto that Opel
main baseline. Version `2.55.1-opel`, code 95, includes released 2.53–2.55.1
changes: Cristal and free Arco standard themes, optional Cristal free-form app
window, app-drawer caching/size controls, NWD/Z-Link media handling, OBD reconnect/
sensor fixes and navigation rendering/rerouting improvements.

Merge resolutions retain Opel compact layout/settings/migrations, fixed palette,
Astra fallback, projection selection, package/name and update isolation. Standard
player-side controls include Cristal's own setting while remaining hidden in Opel.
Drawer automatic defaults remain four columns/72-unit icons/large text in Opel;
standard defaults and deliberately chosen new drawer settings remain available.
Video and new window cleanup are combined, as are receiver/brightness cleanup.
Icon-pack lookup retains its scoped external-resource exception plus upstream
synchronization. OBD keeps its context-aware Wi-Fi socket path and adds the new
connection-generation check. The GNSS callback-first teardown/watchdog gate and
native OBD accessibility property/test corrections remain.

New Arco/Cristal views use the established narrow runtime-constructor exception
(no XML inflation); Cristal's swipe surface retains a native click path. The
API30 transition gate adds actual Arco Gauge/Cristal Stage views → Opel → restart
→ original theme, including independent theme/projection settings. All prior
themes, gallery/control/OBD/video checks, both complete emulator matrices and
strict lint/unit/signing/certificate/metadata gates remain.

Pages stays deleted. Inherited stable/debug/license/Play/key-export/registration/
Cloudflare publication guards and all release dependencies remain. New upstream
screenshot/support workflows remain separate and do not run on this main sync.
No Android tooling/builds or key exports occur on the VPS. Candidate hosted
checks are pending before main integration/publication. API17, actual NWD/vehicle/
projection/OBD hardware, exhaustive new theme gestures/old-device rendering,
external free-form app focus/firmware, real map rerouting/offline file failures,
app-drawer stress and separate screenshot/ELM/Play regressions remain test limits.

### 2.55.1 translation merge correction

The hosted translation check found an identical duplicate `Anterior` key in
German, English and Chinese after the sync. The duplicate entries are removed
while retaining the existing translations. Translation validation remains enabled;
build/lint/signing and both complete emulator matrices still gate integration.

### 2.55.1 lint/API/rendering corrections

Hosted strict Opel lint on `e4690d6c` reported 21 findings: newer window APIs
without explicit SDK guards, a direct onDraw call for the glass snapshot, two
draw-time allocations and new touch handlers without native clicks. Window
helpers now reject unsupported Android versions before newer calls; Settings.Global
has an API17 guard, geometry/tasks/options require API28 and animation updates
have an API19 guard. Real-framework checks exercise these fallbacks on legacy
APIs without launching an external app or creating a task.

Live-map view drawing and glass snapshots share a renderer without calling
onDraw directly. Cristal cover shaders are reused per bitmap; gallery bitmap/
canvas/shader setup runs on size changes. Map-toggle and Arco-mini taps invoke
performClick, with native click listeners preserving their actions and existing
drag/hold/cancel paths. No lint category is disabled or baseline added. All
build/lint/signing and complete emulator gates must pass on the corrected commit;
real external-window interaction remains a documented test limit.

### 2.55.1 window-button click type

Hosted lint on `b52c1adc` cleared 20 of the 21 findings. One remained because
the window-button touch listener's shared variable was typed as FrameLayout.
Cristal.Glass and the plain fallback now share ClickFrameLayout as their explicit
base/type, exposing the existing native performClick path to both Android and
static analysis. Tap/drag/hold behavior stays the same; strict lint and all hosted
release gates must pass on the corrected commit.

## Completed 2.55.1 and pending 2.58.0 sync — 2026-12-27

[Opel 2.55.1 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.55.1-preview.1)
was published from `89b29d4c81c17429452be5e05fec89f077c31a2b` by successful hosted
workflow `50878156235`. Build/unit/lint/signature/certificate/metadata checks and
both complete eight-API emulator matrices passed. Actual Opel lint XML had zero
findings. The immutable tag and published APK/checksum digests match the signed
final-run artifacts. APK SHA256:
`dd63f7737c46abb96e40b287b10933fb0442695e53abbf213f45c32917d475c4`.
Existing stable Latest remains Opel 2.47.0. No old publication is restarted.

The candidate merges only published stable `v2.58.0`, release ID 499264280,
resolved commit `067f12ccf5969c9ea7e4f76d4a0daad1c04bec6a`, onto that Opel main
baseline. Version `2.58.0-opel`, code 98, includes released 2.56–2.58 changes:
custom shortcuts and Android 8+ pinned shortcuts, the paid Halo multitasking
theme, Japanese translation (14th language), Microntek/nFore/Goodocom/NWD USB
and FYT TS18 factory Bluetooth/audio-source support, hotter-weather OBD intake
alerts, Cristal navigation-button toggle, offline weather retry backoff and
"Not Provided" title filtering.

Merge resolutions retain Opel compact layout/settings/migrations, fixed palette,
Astra fallback, projection selection, package/name and official-update isolation.
Offline weather backoff keeps separate Opel current-temperature freshness.
Map/video settings keep Opel visibility rules while adopting upstream video
permission and Halo video-card checks. Receiver registration retains explicit
API 33+ exported flags for both NowPlaying and FactoryBt alongside legacy
Android compatibility; Halo window bounds keep an API 28 guard, Halo custom
views keep runtime-constructor annotations, cached draw shaders/thumbnails,
API 17 mipmap guard and native click paths, and Accesos removes an obsolete
API 16 guard.

The API30 transition gate adds actual Halo Face views → Opel → restart → Halo,
including preserved independent theme/projection settings. All prior themes,
gallery/control/OBD/video checks, both complete emulator matrices and strict
lint/unit/signing/certificate/metadata gates remain. Pages stays removed;
inherited stable/debug/license/Play/key-export/registration/Cloudflare/cleanup
and the new Link release-update workflow are restricted to the original
repository. Official `update.json` is unchanged. No Android tooling/builds or
key exports occur on the VPS. Candidate hosted checks are pending before main
integration and publication. API17, physical vehicle/head-unit/OBD/projection
hardware, manufacturer Bluetooth/FYT audio restoration, pinned third-party
shortcuts, Halo/Cristal external window focus/firmware, exhaustive UI/theme
gestures and separate screenshot/ELM/Play regressions remain test limits.

### 2.58.0 strict lint corrections

Hosted strict lint on `6c688c1c` reported four findings in newly merged upstream
code: two raw URI-grant flag literals (`0x40`/`0x80`) and one external-package
`getIdentifier` lookup in `Accesos`, plus `Halo.Wheel#onTouchEvent` not invoking
`performClick()` on direct scrollbar jumps. `Accesos` now clears the named API
19/21 URI-grant constants behind explicit SDK guards and carries the same scoped
external-package resource annotation as `IconPack`/`NotifArt`, and `Halo.Wheel`
routes scrollbar jump taps through `performClick()` without double-advancing.
All strict lint, build, signing and full emulator gates remain unchanged.

## Completed 2.58.0 and pending 2.61.0 sync — 2026-12-31

[Opel 2.58.0 Preview](https://github.com/L0r3nz-H/StradaOS-Opel/releases/tag/opel-2.58.0-preview.1)
was published from `a4a6deff62f7e9f3ce154cef832a16302a5ed195` by successful hosted
workflow `52186827333`. Build/unit/lint/signature/certificate/metadata checks and
both complete eight-API emulator matrices passed (including Halo → Opel → restart
→ Halo). Actual Opel lint XML had zero findings. The immutable tag and published
APK/checksum digests match the signed final-run artifacts. APK SHA256:
`4466c4434e5677f06cad8c779c7a03c4274a4dfe3f24cbaa003af4ea027d943a`.
Existing stable Latest remains Opel 2.47.0. No old publication is restarted.

The candidate merges only published stable `v2.61.0`, release ID 503532182,
resolved commit `f934c2f1123672c6b2d9ea6fee891251803c1d69`, onto that Opel main
baseline. Version `2.61.0-opel`, code 101, includes released 2.59–2.61 changes:
offline 20-minute free paid-theme trials (no ad service or trial key needed),
custom read-only OBD-II PIDs with Torque Pro CSV import and alerts, selectable
player source app (API 21+), backup license merging and mismatched-ID reporting,
optional circle-filling dock icons in Classic theme, Halo GPS fallback and data
toggle, Arabic OBD bar visibility, async app-label loading, safer GPS teardown
and Topway blank-track filtering.

Merge resolutions retain Opel compact layout/settings/migrations, fixed palette,
Astra fallback, projection selection, package/name and official-update isolation.
Backup exclusions preserve `opel_theme_last_dark` alongside upstream per-device
keys. Setup combines the one-time phone tip with the Opel projection selector.
Dock icon and circle-fill controls stay hidden when fixed Opel shortcuts are
active. GPS startup/teardown adopts upstream's delayed satellite registration and
callback-first stop while retaining the `SecurityException` handler. Newly added
`SharedPreferences` edits in `Main`, `Trial` and `AppCache` use `apply()` to keep
strict lint clean without blocking the UI thread.

All existing release gates remain: strict lint XML comparison, unit tests,
original debug UI tests (including all nine standard/premium themes + Opel
transitions/OBD/video/gallery/controls) and signed Opel installation/three cold
starts across APIs 16, 19, 21, 23, 24, 28, 30 and 34. Pages stays removed;
inherited stable/debug/license/Play/key-export/registration/Cloudflare/cleanup/
Link workflows remain original-repo-only. Official `update.json` is unchanged.
No Android tooling/builds or key exports occur on the VPS. Candidate hosted
checks are pending before main integration and publication. API17, physical
vehicle/head-unit/OBD/projection hardware, custom PIDs/Torque CSVs on real ECUs,
manufacturer Bluetooth/FYT audio restoration, pinned shortcuts, external window
focus/firmware and separate screenshot/ELM/Play regressions remain test limits.
