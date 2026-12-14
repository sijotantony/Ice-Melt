# Ice Melt

Open Assets/Scenes/IceMelt.unity in Unity 6000.7.0f1. Press Play and hold touch, mouse or Space to freeze. Release to slide. Blue crystals add 18 ice up to 100. A hot vent costs 35 once per crossing. Green is safe, amber warns of a flare. Freezing slows melting but cannot protect you inside a flame. After melting, hold to restart.

Builds/Android/IceMelt-debug.apk is the native Android debug version. Its Canvas renderer and the Unity renderer share the simulation and drawing commands from Assets/Scripts/IceWorld.cs. Preview images are desktop renders of these commands.

To rebuild the native version, run python Sync.py then Build.ps1 inside Builds/Android/NativeSource. The build uses JDK 17 and E:\AndroidSDK with API 36. Keep out/debug.keystore locally for debug updates. Distribute only the APK.

For a Unity build install matching Android Build Support and its dependencies, switch to Android in Build Profiles, then choose Ice Melt > Build Android Debug APK. Unity may sign with a different debug key, which prevents installing over the native version.
