# Cube Launcher (Android, Java)
Pojav-style launcher UI: offline + Microsoft accounts, skins, custom on-screen controls, Modrinth browser (mods/resourcepacks/shaders).

## Build
1. Push to GitHub. 2. Actions -> "Build APK" -> download artifact (debug/release APK).

## Microsoft login
Create an Azure app (personal accounts, public client / device code enabled), copy its Client ID into the Accounts tab.
Minecraft services require the app to be approved by Mojang.

## Not included
GameBridge.java is the hook for the native layer (JRE for Android, LWJGL/GLFW bridge, OpenGL translation, libraries/assets download).
This is what PojavLauncher does in C/JNI; plug it in there.
