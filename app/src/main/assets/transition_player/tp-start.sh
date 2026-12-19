#!/system/bin/sh
# Start the TransitionPlayer server as a fully detached background daemon.
APK_PATH="/data/local/tmp/TransitionPlayer.apk"
[ -f "$APK_PATH" ] && chmod 644 "$APK_PATH"
[ -f "/data/local/tmp/tp.sh" ] && chmod 755 "/data/local/tmp/tp.sh"

# Terminate any stale TransitionPlayer server daemons before launching
pkill -f "top.canyie.transitionplayer.Main server" >/dev/null 2>&1
pkill -f "CLASSPATH=$APK_PATH" >/dev/null 2>&1
sleep 0.2

CLASSPATH=$(pm path top.canyie.transitionplayer 2>/dev/null | cut -c9-)
if [ -z "$CLASSPATH" ] && [ -s "$APK_PATH" ]; then
    CLASSPATH="$APK_PATH"
fi

if [ -z "$CLASSPATH" ] || [ ! -s "$CLASSPATH" ]; then
    echo "ERROR: TransitionPlayer.apk missing or empty" >&2
    exit 1
fi

export CLASSPATH="$APK_PATH"
if command -v setsid >/dev/null 2>&1; then
    setsid nohup app_process -Djava.class.path="$CLASSPATH" /system/bin top.canyie.transitionplayer.Main server </dev/null >/dev/null 2>&1 &
else
    nohup app_process -Djava.class.path="$CLASSPATH" /system/bin top.canyie.transitionplayer.Main server </dev/null >/dev/null 2>&1 &
fi

echo "TP_STARTED"
exit 0