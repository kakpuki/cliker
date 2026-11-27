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
