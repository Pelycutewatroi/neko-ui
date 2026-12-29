set -x
mkdir -p shots; adb install out/NekoUI.apk
adb shell wm size 1179x2556; adb shell wm density 480; adb shell cmd uimode night yes
adb shell settings put system accelerometer_rotation 0; adb shell settings put system user_rotation 1
adb shell settings put global policy_control immersive.full='*'
for p in 0:news 1:profiles 2:settings; do adb shell am force-stop app.nekoui; adb shell am start -W -n app.nekoui/n.M --ei page ${p%:*}; sleep 8; adb exec-out screencap -p > shots/android-${p#*:}.png; done
adb logcat -d -b crash > shots/crash.txt
