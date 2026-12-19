#!/system/bin/sh
# TransitionPlayer client wrapper (hardened for on-device ADB/Shizuku).
APK_PATH="/data/local/tmp/TransitionPlayer.apk"
CLASSPATH=$(pm path top.canyie.transitionplayer 2>/dev/null | cut -c9-)
if [ -z "$CLASSPATH" ] && [ -s "$APK_PATH" ]; then
    CLASSPATH="$APK_PATH"
fi

if [ -z "$CLASSPATH" ] || [ ! -s "$CLASSPATH" ]; then
    echo "ERROR: TransitionPlayer.apk missing or empty" >&2
    exit 1
fi

exec app_process -Djava.class.path="$CLASSPATH" /system/bin top.canyie.transitionplayer.Main client "$@" </dev/null