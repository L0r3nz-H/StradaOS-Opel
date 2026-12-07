# Opel lint audit — 2026-12-03

The 2.44.0 report contained 100 warnings plus the existing informational Play
policy notice. This change addresses every reported category. Final counts must
be confirmed by hosted lint XML, not inferred from a successful Gradle task.
Candidate warnings are now errors, so new warning regressions block CI.

## Code fixes

- DrawAllocation (9): reusable RectF objects; bitmap shader caches keyed by the
  thumbnail bitmap; chart threshold scratch array, cached gradient keyed by bounds
  and color, and per-chart Date/SimpleDateFormat objects. Rendering still uses
  API16-compatible canvas overloads and updates when size/color/data changes.
- ClickableViewAccessibility (21): real native click paths for phone/OBD edge
  handles, Carbono's overlay toggle and Cards' player tab, welcome dismissal, map exploration, pager and
  chart/seek touch completion. Cancellation does not dispatch clicks. Existing
  swipe-only media surfaces deliberately return taps to native click/long-click
  handlers; only those methods/listeners carry documented exceptions. This does
  not claim complete TalkBack support for every custom-drawn map/chart control.
- WifiManagerPotentialLeak (1): explicit application-context service lookup.
- StaticFieldLeak (1): OBD's application-only reference is typed as Application;
  its initializer still takes getApplicationContext(), never an Activity/Service.
- UnspecifiedImmutableFlag (1): USB permission PendingIntent uses FLAG_MUTABLE on
  API31+, with an app-scoped intent, because Android supplies device/granted extras.
  Older Android retains its original behavior.
- TrulyRandom (1): new fallback license IDs, Link identifiers and authentication challenges
  read their randomness from kernel /dev/urandom,
  avoiding old Android's OpenSSL PRNG defect. Existing IDs/seeds/licenses do not
  change. Entropy failure is explicit; no weak fallback. Persistent writes are
  checked instead of silently reporting success when commit() fails.
- IconColors (5): dedicated white notification silhouette using density-specific white PNGs, generated reproducibly from geometric
  source without Android tooling; the colored launcher icons remain launcher icons.
- ObsoleteSdkInt (1): use Notification.Builder.build(), available at minSdk16.
- SetTextI18n (7): resource placeholders for punctuation, numbers, filenames and
  already translated messages. The existing asset-based I18n translation system
  and its number locale remain authoritative; filenames are not translated.
- RtlHardcoded (12): text alignment follows language on API17+ with an API16
  fallback. Physical driver/passenger sides and pixel-positioned panel elements
  use an explicitly documented helper so RTL does not swap vehicle controls.
- UnusedAttribute (1): mark the Android12-only Bluetooth permission flag with
  tools:targetApi, keeping its actual permission semantics.
- DiscouragedApi (1): remove redundant screenOrientation="unspecified" (the default).

## Intentional compatibility exceptions

- ViewConstructor (33): annotated individual programmatic view classes. Their
  host/sensor/scale parameters are mandatory; adding dummy XML constructors would
  create invalid objects. No layout XML inflates these classes.
- PrivateApi (3): scoped to FYT property lookup and HCN backend startup. These
  optional manufacturer APIs have no public replacements; failures are already
  caught and disable that backend rather than crashing the launcher.
- HardwareIds (1): existing signed licenses depend on the stable device ID. It
  cannot be replaced without invalidating existing licenses. Existing invalid-ID
  detection and persisted-random fallback remain.
- ApplySharedPref (2): a single checked synchronous persistence helper remains
  intentional for stable license identity and successful-license confirmation.
  apply() cannot report durable-write failure. This does not claim synchronous
  I/O is free of UI latency; a threaded licensing redesign is outside this audit.
- ExpiredTargetSdkVersion: preserve the existing informational notice. targetSdk28
  is an explicit head-unit compatibility requirement; raising it to satisfy Play
  submission policy would change app behavior. No global lint category is disabled.

## Hosted verification

The existing builds/unit tests, baseline/candidate lint XML comparison, signing,
certificate/metadata checks and both complete eight-API emulator matrices remain.
New debug-only real-framework checks run on APIs16/19/21/23/24/28/30/34: native click,
tap/swipe/cancel on both physical edge handles; Carbono click dispatch; physical
RTL placement and API16 fallback; kernel entropy/stable license identity; and
nonempty monochrome notification rendering. Existing gallery, themes, controls,
video and OBD gates remain. No Android builds/tools run on the VPS.

API17, physical USB permission dialogs, manufacturer services, actual phone video
and full accessibility interaction remain hardware/manual testing limits.

2.44.0's original main publication run 47154566940 was cancelled with one debug
emulator job incomplete. It created no release/tag. This corrective branch must
pass all hosted gates before integration and completion of that pending preview.

The first corrective hosted lint run compiled and passed unit tests but found two
remaining errors: notification PNG compatibility and a newly surfaced LinkServer
TrulyRandom finding. Both are corrected without suppressing their checks: six
density-specific PNG assets and a shared fail-closed kernel entropy reader. Final
XML counts and runtime/signing gates must be confirmed on the updated commit.

Hosted commit `68a06c8` produced actual debug/Opel/release lint XML with zero
Error/Fatal/Warning findings and the single retained targetSdk policy information.
Build, unit tests and signed verification passed. API34's original debug UI smoke
completed without crashes, but the added lint runtime hook did not produce its
report within the script's fixed four seconds (on both PR and signed preflight).
The cause was not observable: reflection errors were caught by Main and no
post-hook diagnostics were uploaded. The follow-up records assertion failures
and partial results atomically, captures failure logs and waits up to 30 seconds
for completion. Every runtime assertion and all required emulator APIs remain;
no retry of failed assertions or implicit success on missing reports is allowed.

The next run exposed a legacy adb protocol issue on APIs16/19/21/23: remote
`test -s` returned host status 0 even while the file was absent, so the script
continued before the delayed hook ran. Readiness now requires parsed JSON with
an explicit boolean success field. A complete failure report is returned
immediately and blocks; missing/malformed reports time out. Hosted Python tests
cover legacy error output, delayed completion, failed assertions, timeout and
missing gates. This replaces the unreliable remote-status check, without
removing any emulator/runtime assertion.

On `d96e716`, the API34 report isolated the remaining failure to its notification
rendering assertion: alpha27 / RGB246 (`0x1bf6f6f6`) at an antialiased edge. The
encoded PNG pixels are white; one premultiplied 8-bit rounding step becomes nine
RGB levels after unpremultiplication at that alpha. The debug test now checks
exactly monochrome channels, strictly white opaque pixels and at most one
premultiplied step of edge error. It still rejects colored, opaque gray, black
and greater-error pixels. Debug unit tests include the observed API34 value and
negative examples, including two-step edge error. All other runtime assertions
passed in that API34 report. Full matrices remain required on the corrected head.


## Released upstream 2.47.0 additions — 2026-12-07

The first 2.47 candidate compiled and passed unit tests but strict lint reported
45 new findings. These are addressed without lowering warning/error severity:

- DocFile tree operations now explicitly return before API21; Store URI grants
  return before API19, tree queries before API21, and old single-file selection
  uses ACTION_GET_CONTENT without persistent flags. Document query column names
  are wire-format strings, safe to load even before DocumentsContract exists.
- NowPlaying registers an explicitly exported receiver on API33+ for legitimate
  external stereo/player broadcasts, using the named platform flag. Old Android
  retains its existing registration path.
- Mirage/Store hold Application objects, not generic Activity-capable Contexts.
- Mirage caches bitmap and gradient shaders per view and invalidates by bitmap,
  bounds and colors. Phone navigation glyphs reuse Path/RectF objects.
- Phone navigation rows retain their physical side through PanelGravity.
- Two coordinate-video surfaces have documented, listener-scoped accessibility
  exceptions: they forward real DOWN/MOVE/UP coordinates to the remote phone;
  a second local performClick would not expose remote app semantics. Their Back,
  Home, Recents and rotation buttons remain native click controls. Full remote
  accessibility remains a stated hardware/manual limit.

The debug runtime gate now probes document-picker fallbacks and early tree/grant
returns on API16/19, alongside the existing checks on all eight emulator APIs.
The report validator requires this additional result, so missing coverage blocks.
Updated hosted lint XML, builds, signing and both matrices remain pending.


The follow-up 2.47 hosted lint report reduced the remaining findings to one
UnspecifiedRegisterReceiverFlag on the API<33 legacy branch. Registration on
API33+ already uses the named RECEIVER_EXPORTED flag for external metadata.
The legacy overload is isolated in one method with a runtime rejection of API33+
and a documented, method-scoped lint exception. This preserves old Android's
registration behavior without suppressing checks on modern registration or the
rest of the player. Original/signed emulator matrices remain required.
