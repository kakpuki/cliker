# Dota Heroes Clicker (Android)

Android Studio project written in Kotlin + Jetpack Compose.

## Open and run
1. Install Android Studio (current stable).
2. Choose **Open** and select this `DotaHeroesClicker` folder.
3. Allow Gradle sync to finish.
4. Connect an Android phone with USB debugging enabled, or create an emulator.
5. Press Run.

## Game rules
- One hero roll every 100 taps.
- Level increases every 1,000 taps.
- New team slots at levels 1, 16, 31, 46 and 61 (maximum 5).
- Team click bonus: legendary +1 extra, arcana +4 extra; other rarities +0.
- Rarity weights are normalized: common 70, rare 40, mythic 10, legendary 1, arcana 0.5 (sum 121.5).
  Approximate final chances: common 57.61%, rare 32.92%, mythic 8.23%, legendary 0.82%, arcana 0.41%.
- Progress is saved locally using Android DataStore.
- Background music is an original generated chiptune loop; music toggle is in the top bar.

## Notes
This is a fan-made prototype. Character art is represented with emoji placeholders and names, not official Dota 2 artwork. Replace these with properly licensed/original cartoon illustrations before publishing.

## Build APK automatically with GitHub Actions
This repository includes `.github/workflows/android.yml`.
1. Create a GitHub repository and upload the contents of this project.
2. Open the repository's **Actions** tab.
3. Run **Build Android APK** (or push to `main`).
4. Open the completed workflow run and download the artifact named `DotaHeroesClicker-debug-apk`.
5. Extract `app-debug.apk` and install it on your Android phone. Android may ask you to allow installation from that source.


## Updated gameplay
- Stylized animated fantasy hero and monster models are drawn directly in Compose (no emoji placeholders for characters).
- Four paid locations: 5,000 / 10,000 / 25,000 / 50,000 coins, with monsters at 300 / 700 / 1,000 / 2,000 HP. A free training area is available at the start.
- Hero collection and party selection; extra party slots unlock at levels 16, 31, 46 and 61 and cost 5,000 coins each.
- Five upgrade levels per hero: Common/Rare/Epic grant +1 click power per level; Legendary grants +5; Arcana grants +10.
- Arcana drops have a pulsing special reveal animation.
- Custom Dota-inspired launcher icon.
