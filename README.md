# Saves

Share a link once, and the video is saved. An Android app for downloading video and audio from Instagram, YouTube, Facebook, LinkedIn, X and [many other sites](https://github.com/yt-dlp/yt-dlp/blob/master/supportedsites.md).

Saves is a fork of [Seal](https://github.com/JunkFood02/Seal) 1.13.1 by JunkFood02 and its contributors. The design and nearly all of the code are theirs. Saves is not made or supported by them.

## Install

Download the APK from [Releases](https://github.com/ershadulkhan/saves/releases/latest). It needs Android 8.0 or newer on a 64-bit ARM phone (`arm64-v8a`).

It installs next to Seal and does not touch it. To bring your history along, use *Downloads → ⋮ → Export* in Seal, then *Import* in Saves.

Versions before 1.1.0 had a different app ID, so 1.1.0 installs next to them as well. Move your history the same way, then uninstall the old one.

## What is different from Seal

**One share is enough**
- The page is read once. Seal reads it again for the download, so each video has two chances to fail.
- If something fails in passing, such as a rate limit or a lost connection, Saves tries up to four times, with longer pauses in between.
- Sharing while the app is closed waits for yt-dlp to finish starting.
- If YouTube takes your internet connection for a bot, Saves switches to IPv6 where the network has it.
- If a post needs a login, the notification opens that site's login page. Once you are logged in, the download starts by itself.
- A notification shows from the first second, and a failed link gets a *Redownload* button.
- yt-dlp is checked for updates daily, also if you only ever share, and right after a failure. It is never replaced in the middle of a download.

**Downloads page**
- Every item shows the day, month, year and time it was downloaded, and the site it came from.
- Thumbnails are kept after the site's link to them expires.
- The notification opens the video you just downloaded, also if an older one has the same title.

## Build

You need JDK 17 or newer and the Android SDK.

```bash
./gradlew :app:assembleDebug
```

For a signed release, put a `keystore.properties` with `storeFile`, `storePassword`, `keyAlias` and `keyPassword` in the project folder and run `./gradlew :app:assembleRelease`.

yt-dlp itself is in `app/src/main/res/raw/ytdlp`, an unchanged copy of the official [nightly 2026.12.18.232715](https://github.com/yt-dlp/yt-dlp-nightly-builds/releases/tag/2026.12.18.232715).

## Good to know

Private posts need your own login: press *Log in* in the notification, or use *Settings → Network → Cookies*. Download only what you have the right to keep.

## License

[GPL-3.0](LICENSE), the same as Seal. Built on [yt-dlp](https://github.com/yt-dlp/yt-dlp), [youtubedl-android](https://github.com/yausername/youtubedl-android), FFmpeg and aria2.
