set -x
mkdir -p shots; adb install out/NekoUI.apk
adb shell settings put global hide_error_dialogs 1
adb shell wm size 1179x2556; adb shell wm density 480; adb shell cmd uimode night yes
adb shell settings put system accelerometer_rotation 0; adb shell settings put system user_rotation 0
for p in news:"--ei page 0" profiles:"--ei page 1" settings:"--ei page 2" sidebar:"--ei page 1 --ez side true" runtimes:"--ei page 2 --es open runtimes" gamedir:"--ei page 1 --es open gamedir" editor:"--ei page 1 --es open editor"; do adb shell am force-stop app.nekoui; adb shell am start -W -n app.nekoui/n.M ${p#*:}; sleep 8; adb exec-out screencap -p > shots/android-${p%%:*}.png; done
adb logcat -d -b crash > shots/crash.txt
