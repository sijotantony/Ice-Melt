# Ice Melt 2.0

Ice Melt is a one-touch survival game. Guide a melting ice cube across six landscapes, collect crystals to grow, and time your stops to dodge hazards. **Hold to freeze. Release to slide.**

[Download the Android debug APK](Builds/Android/IceMelt-debug.apk) · [Open the Unity scene](Assets/Scenes/IceMelt.unity)

![Ice Melt title screen showing the ice cube, a crystal, and a fire vent in the desert](menu.png)

## Play

- **Android** — Install the native debug APK on Android 6.0 (API 23) or later. Play in landscape and hold anywhere on the playfield to start.
- **Unity** — Open the project in Unity **6000.7.0f1**, open the Ice Melt scene, select a landscape Game view, and press **Play**. Hold the left mouse button or Space to freeze.

Freezing slows melting, but you still lose ice while waiting. Stop in shade to recover. Each blue crystal restores up to 18 ice and adds one crystal to your wallet. An unprotected hit costs 35 ice. When the cube melts, hold again to retry.

## Time your stops

Watch the **marks on the ground** as you approach an active hazard or a warning. Brake on green for **Great** and up to 5 ice. Wait until cyan for **Perfect**, up to 10 ice, and double points for 3 seconds. You can earn one rating per crossing.

The **lights on the vent** tell you when to move. Green means clear, amber warns of a flare, and red means the hazard is active.

Collect crystals and make Perfect stops to fill the Frost meter. A full meter or five consecutive Perfect stops triggers **Frost Mode**. For 5 seconds, hazards freeze, melting stops, and you slide faster while earning triple points. Multipliers affect points only. Distance tracks how far you travel.

| Perfect stop | Frost Mode |
| --- | --- |
| ![Cube stopped on the cyan mark before a flame](hold.png) | ![Icy course with a five-second Frost timer and triple points](frost.png) |

## Route

The course repeats every 1,000 metres. Heat waves accelerate melting, and hot wind pushes you forward unless you brake.

| Starts at | Region | What to watch for |
| ---: | --- | --- |
| 0 m | Desert | Learn the fire vent cycle. |
| 100 m | Volcano | Watch for geysers and falling rocks. |
| 250 m | Factory | Wait for steam to clear and keep moving over collapsing bridges. |
| 400 m | Hot City | Look ahead for moving flames and rockfalls. |
| 600 m | Inferno | Ice melts faster here. Plan stops around shade. |
| 800 m | Frozen Peak | Brake early. The cube slides a little farther on ice. |

## Power-ups

Power-ups activate automatically when collected.

| Pickup | Effect |
| --- | --- |
| Blizzard | Freezes hazards for 5 seconds. |
| Ice Armor | Absorbs one hit. |
| Magnet | Draws in nearby crystals for 8 seconds. |
| Mega Ice | Adds 100 ice and doubles capacity to 200 for 8 seconds. |
| Frost Dash | Carries you safely through hazards for 2.25 seconds. |
| Rain Cloud | Restores ice continuously for 6 seconds. |

## Shop and daily challenges

Open **Shop** between runs to spend crystals and equip one of eight characters. Your wallet, unlocked characters, selection, best distance, and best score are saved locally.

Open **Daily** to check progress. Each completed challenge awards 10 crystals automatically. The five challenges reset at local midnight.

- Reach 500 m in one run.
- Make 10 Perfect stops.
- Collect 30 crystals.
- Travel 100 m without taking damage.
- Stay below 10% ice for 5 seconds.

| Character shop | Daily progress |
| --- | --- |
| ![Eight selectable ice cube characters and their crystal prices](shop.png) | ![Five daily goals with progress bars and a completed reward](daily.png) |

All previews are desktop renders of the shared game code.

## Build for Android

### Unity development build

1. In Unity Hub, install **Android Build Support** for the editor, including the SDK, NDK, and OpenJDK.
2. In **File → Build Profiles**, select Android and switch platforms.
3. Choose **Ice Melt → Build Android Debug APK**.

The [Unity build script](Assets/Editor/IceAndroidBuild.cs) builds for ARM64 and ARMv7 and writes `Builds/Android/IceMelt-Unity-debug.apk`.

### Native Android debug build

The APK linked above uses Android Canvas. To rebuild it on Windows, install Python 3, JDK 17, Android SDK Platform 36, and Build Tools 36.0.0. Check the JDK and SDK paths in [Build.ps1](Builds/Android/NativeSource/Build.ps1) before running these commands in PowerShell from the project root.

```powershell
Set-Location .\Builds\Android\NativeSource
python .\Sync.py
.\Build.ps1
```

[Sync.py](Builds/Android/NativeSource/Sync.py) regenerates `IceWorld.java` from the shared C# code and copies the WAV files. Make gameplay changes in [IceWorld.cs](Assets/Scripts/IceWorld.cs) so the next sync preserves them.

The build script signs and verifies `NativeSource/IceMelt-debug.apk`. Copy it to `Builds/Android/` to update the APK linked above. Keep `out/debug.keystore` private and retain it for future updates.

Both builds use the package ID `com.sijot.icemelt`. Android requires matching signatures for an in-place update. Switching builds may require uninstalling the previous app, which clears local progress.

## Customize the game

| File | What to change |
| --- | --- |
| [IceWorld.cs](Assets/Scripts/IceWorld.cs) | Shared gameplay, drawing commands, routes, power-ups, shop, and challenges |
| [IceMelt.cs](Assets/Scripts/IceMelt.cs) | Unity input, rendering, audio, and local saves |
| [Game.java](Builds/Android/NativeSource/Game.java) | Native Android touch input, Canvas rendering, audio, and local saves |
| [IceAudio](Assets/Resources/IceAudio) | Music and sound effects |

## License

The original game code, build scripts, artwork, and audio in this project are licensed under the [GNU General Public License, version 3 only](LICENSE) (`GPL-3.0-only`). This includes the Unity game scripts and the native Android port.

Unity, its packages, and other third-party components retain their own licenses.

The game comes without warranty, to the extent permitted by law. When sharing a build, include the license and make the corresponding source available under section 6 of the GPL. Keep private signing keys out of source distributions.
