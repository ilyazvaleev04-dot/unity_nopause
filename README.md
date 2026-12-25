# NoUnityPause

LSPosed module: keeps target apps "visible" for themselves when minimized
to ColorOS bubble / floating window, so games and video do not pause.

## Edit target apps
Open app/src/main/java/com/example/nounitypause/MainHook.java,
edit the TARGETS array, commit -> GitHub Actions builds a new APK
(Actions tab -> latest run -> Artifacts -> nounitypause-apk).

## Install
1. Install app-debug.apk
2. LSPosed -> enable module, scope = the packages from TARGETS
3. Reboot, force-stop and relaunch the target app.
