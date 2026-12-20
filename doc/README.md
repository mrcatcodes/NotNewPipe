# NotNewPipe

**Glass edition for Android** · [Source](https://github.com/mrcatcodes/NotNewPipe/tree/glass) · [Changes from dev](https://github.com/mrcatcodes/NotNewPipe/compare/dev...glass) · [GPL-3.0-or-later](../LICENSE)

NotNewPipe is an independent fork of [NewPipe](https://github.com/TeamNewPipe/NewPipe) for watching, listening and revisiting specific parts of a video. It keeps NewPipe’s multi-service playback, subscriptions, downloads, playlists, background audio and pop-up player. The Android changes live on the **glass** branch.

## Search from Home

Enter a query once, then tap a service. Go back to Home to try the same text on another service. The search button uses your selected service. Choosing another row leaves the default unchanged. History, downloads and saved moments are one tap away.

Home is the first tab on a fresh installation. The next tab opens the selected service’s usual discovery feed. Existing saved tabs keep their order. To add, move or remove Home, edit the main page tabs in settings.

## Try the new controls

Open a video and start playback. The new controls sit below the video on phones and in the detail pane on larger screens.

| Control | How to use it |
| --- | --- |
| **Moments** | Tap when you hear something worth revisiting. Choose **Save at…**, add an optional note and save. The timestamp comes from the first tap. Tap a saved entry to jump, rename or delete it. |
| **Saved moments** | Use the bookmark icon on the main toolbar or its overflow menu. The newest saves appear first. Opening a different video can replace the current queue, subject to your playback settings. |
| **A–B loop** | Tap once at the start, then tap **Set B** at least one second later. Tap **Stop loop** or hold the button to clear it. A track change clears the loop. |
| **Sleep timer** | Pick 5, 15, 30, 45, 60, 90 or 120 minutes. Tap the countdown to replace or cancel it. It pauses playback and lasts only while the playback service is running. |

Timestamps and loops require seekable media with a known duration. Live streams are excluded. Notes, video titles and URLs stay in private app storage and work independently of watch history. They are separate from the standard NewPipe backup. Clearing app data or uninstalling removes them.

## Appearance

The toolbar, search bar, video cards, playback controls and tab dock use translucent surfaces in light, dark and black themes. Move the dock in **Settings → Appearance**. On supported Android 12+ devices, **Ambient glass** blurs the existing thumbnail behind the controls. Turn it off in Appearance, or disable thumbnails. Older devices and devices marked low RAM use the gradient background.

## Reliability changes

- Failed network and timeout retries for a queue entry back off for 1, 2, 4 and 8 seconds. Stable playback restores the retry budget. Pausing or closing the player cancels the pending reload.
- Sharing a local playlist reads one snapshot. Large lists use a temporary UTF-8 text file with a read grant to keep the Android share intent small. Old exports are cleaned up on a later file export.
- Expanding the player dismisses the search keyboard. A delayed progress update safely handles a missing queue.
- The error screen lets you review and copy or share a report yourself. Check links and comments for private information first.

This is a development build. Playback still depends on each service and [NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor). Service changes, unavailable content and network restrictions can still cause errors. The new controls currently use English labels.

## Build and install

Use JDK 21 and the Android SDK with platform 37.0, build tools and platform tools installed. Set `ANDROID_HOME` or configure `sdk.dir` in your local `local.properties`. The first build needs network access for dependencies.

```sh
git clone --branch glass https://github.com/mrcatcodes/NotNewPipe.git
cd NotNewPipe
./gradlew :app:assembleDebug :app:testDebugUnitTest -DskipFormatKtlint
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The debug variant includes developer tools. To build the smaller, minified test variant with a local debug signature, run `./gradlew :app:assembleContinuous`. Its output is in `app/build/outputs/apk/continuous/`. For distribution, use a release build and keep your signing key private.

| Variant | Application ID |
| --- | --- |
| Debug | `io.github.mrcatcodes.notnewpipe.debug` |
| Continuous | `io.github.mrcatcodes.notnewpipe.continuous` |
| Release | `io.github.mrcatcodes.notnewpipe` |

The fork installs alongside official NewPipe with separate data. Back up your library before importing data or switching builds. Updates are manual and require the same application ID and signing key. Test builds signed on different machines may require a fresh install.

## Credits and license

Modified on 20 December 2026 from [TeamNewPipe/NewPipe at d7c5036](https://github.com/TeamNewPipe/NewPipe/tree/d7c503642a919a7c1575d0d981384d32ab1bc750). Thanks to the original authors and contributors. NewPipe and its branding belong to their respective owners. This independent project has no affiliation with Team NewPipe. The inherited translation documents and store metadata describe the upstream project. See the [upstream README](https://github.com/TeamNewPipe/NewPipe/blob/d7c503642a919a7c1575d0d981384d32ab1bc750/doc/README.md) and [trademark policy](https://newpipe-ev.de/policy/trademark/).

The application and these changes are free software under the [GNU General Public License, version 3 or any later version](../LICENSE). Keep copyright notices, the license and corresponding source available when redistributing the app. Third-party components retain their own licenses.
