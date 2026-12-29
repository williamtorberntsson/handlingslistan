# Handlingslistan

A simple Android shopping list app (Kotlin + Jetpack Compose + Room).

## Install on your phone

The app isn't on Google Play, but you can install it directly from the releases page.
Requires Android 8.0 or newer.

1. On your phone, open the **[latest release](https://github.com/williamtorberntsson/handlingslistan/releases/latest)**
   and tap the `.apk` file under **Assets** to download it.
2. Open the downloaded file (from the notification or the *Files*/*Downloads* app) and tap **Install**.
3. If Android says your browser or file app isn't allowed to install apps, tap **Settings**,
   turn on **Allow from this source**, go back and tap **Install** again.
4. If Google Play Protect warns that it doesn't recognise the app, tap **More details → Install anyway**.
   This is shown for all apps that aren't from Google Play.

The app then shows up as **Shopping List** in your app drawer.

**Updating:** download the newer `.apk` from the releases page and install it the same way.
Your lists are kept.

## Features

- Several shopping lists; the start page shows each list's progress (e.g. `2/7`).
- Add items by typing and pressing Enter. The text is kept as typed, only the amount is split off:
  - `400g yoghurt` → *yoghurt*, weight **400 g**
  - `400 ml yoghurt` → *yoghurt*, volume **400 ml**
  - `400 yoghurt` → *yoghurt*, amount **400**
  - also `yoghurt 400g`, `2x milk`, `1,5 kg potatis`, `½ dl grädde`, `2 st äpplen` …
- Suggestions while typing, in Swedish (your previously added items first, then about 580 common
  Swedish grocery items). Works without å/ä/ö too: `mjol` suggests *mjöl*. With an empty field
  you get your frequently bought items.
- Each item gets a type icon (meat, vegetables, dairy, jars, …), guessed from the name in
  Swedish (English names are recognised too). Change the type when editing an item and the app remembers it.
- Tap an item to edit name, amount/unit and type.
- Tick an item to move it, grayed out, to the collapsible *Checked* section. Untick to move it back.
- Delete all checked items (with confirmation).
- ⋮ menu: *Sort by type* (tap again to restore added order), *Sort alphabetically*,
  *Restore added order*. Sorting happens once; new items are added at the bottom.
- Resumes where you left off. On a fresh start the app opens your last used list directly,
  so if you mostly use one list you go straight to it.
- Swedish item names and units (`st`, `förp`, `hg` …); the rest of the UI is in English.

## Building

Requires JDK 17+ and the Android SDK (set `sdk.dir` in `local.properties` or `ANDROID_HOME`).

```sh
./gradlew testDebugUnitTest   # unit tests (parser, categorizer, suggestions)
./gradlew assembleDebug       # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease     # minified release APK (see signing below)
./gradlew installDebug        # install on a connected phone (USB debugging on)
```

Or open the project in Android Studio and press Run.

### Release signing

Release builds are signed with a key configured outside the repository, in
`~/.gradle/gradle.properties`:

```properties
HANDLA_STORE_FILE=/path/to/release.jks
HANDLA_STORE_PASSWORD=...
HANDLA_KEY_ALIAS=handlingslistan
HANDLA_KEY_PASSWORD=...
```

Without these, release builds fall back to the debug key. Published updates must be signed with
the same key as earlier releases, otherwise Android refuses to install them over the old version.
