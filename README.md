<p align="center">
  <img src="docs/logo.svg" width="120" alt="Dev Tile logo">
</p>

<h1 align="center">Dev Tile</h1>

An Android Quick Settings tile that turns **Developer options** and **USB debugging** on or off together, with one tap.

It's handy if you switch them often, for example because an app refuses to run while they're on. No root, no ads, no internet access.

## What it does

- **Tap** turns both settings on or off. Turning off also stops wireless debugging, and turning on again brings it back if it was on.
- **Long-press** opens Developer options.
- **On a locked phone**, turning it on asks you to unlock first. Turning it off doesn't.

## Install

You need Android 10 or newer, and a computer with [adb](https://developer.android.com/tools/adb) for the one-time setup.

1. Download the APK from [Releases](https://github.com/HasanAlqaisi/dev-tile/releases).
2. Turn on USB debugging, connect your phone to the computer, and install the APK:

   ```
   adb install DevTile.apk
   ```

3. Allow the app to change developer settings:

   ```
   adb shell pm grant io.github.hasanalqaisi.devtile android.permission.WRITE_SECURE_SETTINGS
   ```

4. Close Dev Tile if it's open, then open it again and tap **Add tile to Quick Settings**. On Android 12 or older, edit Quick Settings and drag in **Dev mode**.

The permission survives reboots and app updates. If you uninstall the app, you need to grant it again.

**If the grant command is refused:** on Xiaomi phones, turn on "USB debugging (Security settings)" in Developer options and try again.

## About the permission

Android doesn't let apps change these settings on their own, so you grant `WRITE_SECURE_SETTINGS` yourself. It's a powerful permission that covers many system settings. Dev Tile only changes these three:

- `development_settings_enabled`
- `adb_enabled`
- `adb_wifi_enabled` (turned off with the others, and back on if it was on before)

The code that does this is in [SystemDevSettings.kt](app/src/main/java/io/github/hasanalqaisi/devtile/data/SystemDevSettings.kt).

To take the permission back:

```
adb shell pm revoke io.github.hasanalqaisi.devtile android.permission.WRITE_SECURE_SETTINGS
```

## Uninstall

Uninstalling removes the tile and the permission. Developer options and USB debugging stay as you last left them.

## Build

You need JDK 17 and the Android SDK.

```
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`. Release builds are unsigned unless you have the project's signing key.

## License

[MIT](LICENSE)
