# Ice Melt 2.0

Hold anywhere in a run to freeze and release to slide. In Unity use the mouse or Space. The Shop and Daily buttons are available between runs. Crystals add 18 ice and one unit of spending money. Best distance, best points, skins and the wallet are saved locally. The five daily goals reset at local midnight and each awards 10 crystals automatically.

## Timing and routes

Brake on the cyan mark before a dangerous or warning crossing to earn Perfect, up to 10 ice, and double points for 3 seconds. The green approach mark earns Great and up to 5 ice. Only one rating is available per crossing. Green vent lights signal a safe crossing. Five consecutive Perfect ratings or a full Frost meter turn the course icy for 5 seconds, stop melting, and award triple points. Distance always measures actual travel.

The route repeats every 1,000 m. Desert starts at 0, Volcano at 100, Factory at 250, Hot City at 400, Inferno at 600, and Frozen Peak at 800. Watch for geysers, falling rocks, steam and moving flames. Keep moving over bridges. Heat waves accelerate melting, wind speeds you up and shade restores ice when stopped. Brake early on slippery ice.

Power-ups rotate automatically. Blizzard freezes hazards for 5 seconds. Armor absorbs one hit. Magnet draws crystals for 8 seconds. Mega Ice raises capacity to 200 for 8 seconds. Frost Dash takes over for 2.25 seconds. Rain restores ice for 6 seconds.

## Building

Open Assets/Scenes/IceMelt.unity with Unity 6000.7.0f1. The previews use desktop renders of the shared game code.
Builds/Android/IceMelt-debug.apk is the native Android debug version. Its Canvas renderer and the Unity renderer share the simulation and drawing commands from Assets/Scripts/IceWorld.cs. Preview images are desktop renders of these commands.

To rebuild the native version, run python Sync.py then Build.ps1 inside Builds/Android/NativeSource. The build uses JDK 17 and E:\AndroidSDK with API 36. Keep out/debug.keystore locally for debug updates.

For a Unity build install matching Android Build Support and its dependencies, switch to Android in Build Profiles, then choose Ice Melt > Build Android Debug APK. Unity may sign with a different debug key, which prevents installing over the native version.

## License

The original game code, build scripts, artwork, and audio in this project are licensed under the [GNU General Public License, version 3 only](LICENSE) (`GPL-3.0-only`). This includes the Unity game scripts and the native Android port.

Unity, its packages, and other third-party components retain their own licenses.

The game comes without warranty, to the extent permitted by law. When sharing a build, include the license and make the corresponding source available under section 6 of the GPL. Keep private signing keys out of source distributions.
