# F-Droid submission package

Status: prepared, not submitted. Submission requires the developer's GitLab account and an explicit request to publish.

## Chosen route

Official f-droid.org repository. A merge request will be opened in [fdroiddata](https://gitlab.com/fdroid/fdroiddata/-/merge_requests) after the v0.0.19 tag is pushed. An [RFP issue](https://gitlab.com/fdroid/rfp/issues) can be used first if maintainers request it.

## Prepared material

- Application ID: `io.github.japoneris.slideshow`
- Version: 0.0.19 / versionCode 19
- Tag: `v0.0.19` (pushed)
- Recipe: `metadata/io.github.japoneris.slideshow.yml` (copy into `metadata/` in an fdroiddata fork); exact category `Gallery`, version-independent `Changelog` pointing at `changelog/`
- Fastlane metadata: `fastlane/metadata/android/en-US/`
- Changelog: `changelog/app.0.0.19.md` and the `changelog/` directory
- Network disclosure and anti-feature decision: `docs/network-disclosure.md`
- Reproducibility: see `TODO/item-18-fdroid-reproducible-build.md`
- Screenshots: 14 real captures from a 12-inch tablet in `fastlane/metadata/android/en-US/images/tenInchScreenshots/`; a 7-inch bucket is not applicable (no smaller device available, and F-Droid requires at least one graphic).

## Notes for reviewers

- **Public development time.** The first commit (`a31936a`) is dated 2026-07-05, so the repository has been public for slightly under six months at the end of 2026. The inclusion policy asks for at least 6 months of active public development; no exception is claimed. The merge request can go through CI and review now, with publication after 2027-01-05.
- **Reproducible builds / signing.** Two clean `assembleRelease` builds produce byte-identical unsigned release APKs (see `TODO/item-18-fdroid-reproducible-build.md`), so the source build is reproducible. Upstream-signed reproducible builds are not enabled: `app/build.gradle.kts` defines no `signingConfig` for the release build type and the project publishes no upstream release signing key, so there is no `AllowedAPKSigningKeys` entry and F-Droid signs the APK with its own key. Enabling upstream signing later would require publishing a key and starting a new signing channel.

## Merge request title

    New App: io.github.japoneris.slideshow

## Merge request body

    Add SlideShow, a tablet photo slideshow with an always-visible clock,
    weather and calendar dashboard.

    - Source: https://github.com/Japoneris/SlideShow
    - License: MIT
    - Release: v0.0.19 (versionCode 19)
    - Metadata: Fastlane files are in the source repository
    - Network: optional Open-Meteo weather and opt-in BigDataCloud reverse geocoding,
      documented in docs/network-disclosure.md
    - AntiFeatures: none. The slideshow works offline and both network services
      are optional.
    - No analytics, advertising, GMS or Firebase dependencies.
    - Public development: first commit 2026-07-05; the 6-month inclusion policy
      threshold (2027-01-05) is not yet reached, no exception claimed.
    - Reproducible builds: unsigned release builds are byte-identical, but
      upstream-signed reproducible builds are off because the project has no
      upstream release signing key; F-Droid signs with its own key.

## Commands to validate in an fdroiddata fork

    fdroid rewritemeta io.github.japoneris.slideshow
    fdroid lint io.github.japoneris.slideshow
    fdroid build io.github.japoneris.slideshow:19

Then commit the recipe with the `New App` label, push the branch and open the merge request. Expected time from acceptance to publication is roughly 24-48 hours; monitor the [build pages](https://monitor.f-droid.org/builds/build) for failures.
