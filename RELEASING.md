<!--
SPDX-FileCopyrightText: 2026 UltimateTunes contributors
SPDX-License-Identifier: GPL-3.0-or-later
-->

# Releasing

One version for the server, the app and the iPod helper.

## Versions

- The version lives in one place: the root `VERSION` file, as plain SemVer: `1.2.3`. There are no release candidates.
- The Android version code is derived from it, never set by hand: `(MAJOR*10000 + MINOR*100 + PATCH) * 100 + 99`. So `1.0.0` is `1000099` (`tools/version-code.sh`). The 99 keeps every version above the release candidates there were until December 2026.
- Never move or delete a pushed tag. If a release is wrong, fix it and tag the next version.

## Signing (one time)

Releases are signed with the project's own key.

1. Create the key, and keep the file and passwords somewhere safe and **backed up**: if the key is lost, users would have to uninstall to update.
   ```sh
   keytool -genkeypair -v -keystore ultimatetunes-release.jks -alias ultimatetunes \
     -keyalg RSA -keysize 4096 -validity 10000
   ```
2. Add these secrets to the repository (Settings → Actions → Secrets). Only the job that signs sees them, and nothing of the project runs there:
   - `UT_KEYSTORE_BASE64`: `base64 -w0 ultimatetunes-release.jks`
   - `UT_KEYSTORE_PASSWORD`, `UT_KEY_ALIAS` (`ultimatetunes`), `UT_KEY_PASSWORD`

`./gradlew assembleRelease` (in `android/`) always builds an unsigned APK.

### The key of the server repository

`SERVER_REPO_DEPLOY_KEY` is the private half of a deploy key of [ultimatetunes-server](https://github.com/alforjadigital/ultimatetunes-server) with write access. It opens nothing else. If it is lost, make another one:

```sh
ssh-keygen -t ed25519 -N '' -C 'UltimateTunes release' -f server-repo
gh repo deploy-key add server-repo.pub -R alforjadigital/ultimatetunes-server --allow-write --title 'UltimateTunes release'
```

## Making a release

1. Move the `[Unreleased]` notes in `CHANGELOG.md` under `## [X.Y.Z] - YYYY-MM-DD`.
2. Write the version in `VERSION`: the app, the server and the iPod helper read it.
3. Write a short summary for the stores in `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` and `es-ES/changelogs/<versionCode>.txt` (at most 500 characters). `tools/check-store-texts.sh --release` checks them.
4. Commit (`chore: release X.Y.Z`), merge to `master` when the CI is green, then tag and push the tag:
   ```sh
   git tag vX.Y.Z && git push origin vX.Y.Z
   ```
5. The **Release** workflow checks that the tag matches `VERSION`, runs `./gradlew check`, builds, signs and publishes a release with the APK, its SHA-256 and the notes of that version. Run by hand, it is a dry run that publishes nothing.
6. The same workflow sends the version to internal testing in Google Play: see [docs/google-play.md](docs/google-play.md).
7. It also sends the source of the server and of the iPod helper, with the tag, to the public repository ([tools/release/publish_server.sh](tools/release/publish_server.sh) lists the files). There, GitHub scans the server (OWASP ZAP on the test stack, Trivy), builds the image for amd64 and arm64, signs where it came from, publishes it as `ghcr.io/alforjadigital/ultimatetunes-server:X.Y.Z` and `latest`, publishes the wheel of the helper and then points `.env.example` to the version. If a scan fails, nothing comes out: fix it in the next version.

The release tools have plain bash tests: `tools/tests/run.sh`.

## Store assets

`fastlane/…/images/` come from a UI test with invented artists and covers, never real data.
