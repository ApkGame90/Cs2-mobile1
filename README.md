# CS2 MOBILE — Dust II Prototype v0.3.0

A Kotlin + LibGDX Android FPS prototype. This is a source project for continued development, not a finished commercial game or a verified APK.

## Included in v0.3
- Landscape first-person 3D gameplay prototype.
- Dust II-inspired greybox map with T spawn, mid, A long/short, A site and B tunnels/site.
- Touch movement joystick, right-side camera swipe, fire, reload and bomb interaction.
- Expanded selectable weapon catalogue: 35 firearms/special weapons.
- Weapon categories, magazine/reserve ammo, fire cooldown, reload timer and prototype damage values.
- Tap the weapon/ammo label at the top-right to cycle through the catalogue.
- Mouse wheel / keyboard shortcuts for desktop testing.
- Basic hitscan target-practice dummies.
- Basic bomb-site interaction prototype and round/bomb timers.
- UDP LAN transport foundation with host and manual-IP join methods.
- GitHub Actions workflow for Android debug APK builds.

## Weapon catalogue
**Pistols:** Glock-18, USP-S, P2000, Dual Berettas, P250, Five-SeveN, Tec-9, CZ75-Auto, Desert Eagle, R8 Revolver.

**SMGs:** MAC-10, MP9, MP7, MP5-SD, UMP-45, P90, PP-Bizon.

**Rifles:** Galil AR, FAMAS, AK-47, M4A4, M4A1-S, AUG, SG 553.

**Snipers:** SSG 08, AWP, G3SG1, SCAR-20.

**Shotguns:** Nova, XM1014, MAG-7, Sawed-Off.

**Machine guns:** M249, Negev.

**Special:** Zeus x27.

Weapon values are prototype balancing values and may differ from official CS2 values. The catalogue currently provides selectable weapon state and ammo handling; it does not mean every weapon has a finished 3D model, unique animation, sound, recoil pattern or complete CS2 behavior.

## Not yet implemented / not verified
- Finished, accurate Dust II map, final character models, weapon viewmodels, animations, materials and sound.
- Complete weapon-specific recoil, spread, pellet simulation, scopes, burst modes and team/loadout restrictions.
- Full 10-player multiplayer replication, authoritative host/server simulation, hit validation, voice chat and matchmaking.
- Ranked, global leaderboard, inventory ownership, skins, tournaments, replay/spectator, full bots and production anti-cheat.
- Final dynamic smoke/fire, destruction system and Ultra graphics pipeline.
- Device build and runtime testing have not been performed in this environment.

## Build
Requires JDK 17 and Gradle 8.9 or compatible:
```bash
gradle :android:assembleDebug --no-daemon
```
Expected output:
`android/build/outputs/apk/debug/android-debug.apk`

GitHub Actions workflow:
`.github/workflows/build-apk.yml`

## Mobile controls
- Left side: movement joystick.
- Right side: swipe to look.
- Fire circle: hold to fire.
- R circle: reload.
- PLANT circle: interact at A/B site or defuse the prototype bomb.
- Tap the weapon name/ammo area in the top-right HUD to cycle through all weapons.
