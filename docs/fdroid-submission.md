# F-Droid submission package

Status: prepared, not submitted. Submission requires the developer's GitLab account and an explicit request to publish.

## Chosen route

Official f-droid.org repository. A merge request will be opened in [fdroiddata](https://gitlab.com/fdroid/fdroiddata/-/merge_requests) after the v0.0.18 tag is pushed. An [RFP issue](https://gitlab.com/fdroid/rfp/issues) can be used first if maintainers request it.

## Prepared material

- Application ID: `io.github.japoneris.slideshow`
- Version: 0.0.18 / versionCode 18
- Tag: `v0.0.18`
- Recipe: `metadata/io.github.japoneris.slideshow.yml` (copy into `metadata/` in an fdroiddata fork)
- Fastlane metadata: `fastlane/metadata/android/en-US/`
- Changelog: `changelog/app.0.0.18.md`
- Network disclosure and anti-feature decision: `docs/network-disclosure.md`
- Reproducibility: see `TODO/item-18-fdroid-reproducible-build.md`
- Screenshots: 14 real captures from a 12-inch tablet in `fastlane/metadata/android/en-US/images/tenInchScreenshots/`; a 7-inch bucket is not applicable (no smaller device available, and F-Droid requires at least one graphic). v0.0.18 was re-tagged locally; push the tag before submission.

## Merge request title

    New App: io.github.japoneris.slideshow

## Merge request body

    Add SlideShow, a tablet photo slideshow with an always-visible clock,
    weather and calendar dashboard.

    - Source: https://github.com/Japoneris/SlideShow
    - License: MIT
    - Release: v0.0.18 (versionCode 18)
    - Metadata: Fastlane files are in the source repository
    - Network: optional Open-Meteo weather and opt-in BigDataCloud reverse geocoding,
      documented in docs/network-disclosure.md
    - AntiFeatures: none. The slideshow works offline and both network services
      are optional.
    - No analytics, advertising, GMS or Firebase dependencies.

## Commands to validate in an fdroiddata fork

    fdroid rewritemeta io.github.japoneris.slideshow
    fdroid lint io.github.japoneris.slideshow
    fdroid build io.github.japoneris.slideshow:18

Then commit the recipe with the `New App` label, push the branch and open the merge request. Expected time from acceptance to publication is roughly 24-48 hours; monitor the [build pages](https://monitor.f-droid.org/builds/build) for failures.
