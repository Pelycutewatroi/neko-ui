set -x
mkdir -p shots w && cd w
unzip -q ../ipa/*.ipa; APP=Payload/NekoLauncher.app
find $APP -type f -print0 | while IFS= read -r -d '' f; do
  file -b "$f" | grep -q Mach-O || continue
  lipo "$f" -thin arm64 -output "$f" 2>/dev/null
  vtool -arch arm64 -set-build-version 7 16.0 16.0 -replace -output "$f" "$f" >/dev/null 2>&1 || echo "retag fail $f"
  codesign -f -s - "$f" 2>/dev/null
done
find $APP -name '*.framework' -depth -exec codesign -f -s - {} \;
codesign -f -s - $APP
D=$(xcrun simctl list devices available | grep -m1 -E 'iPhone 1[4-7] Pro \(' | grep -oE '[0-9A-F-]{36}')
xcrun simctl boot $D; xcrun simctl bootstatus $D -b; xcrun simctl ui $D appearance dark
xcrun simctl install $D $APP
ID=$(/usr/libexec/PlistBuddy -c 'Print CFBundleIdentifier' $APP/Info.plist)
xcrun simctl launch --stdout=$PWD/../shots/app.log --stderr=$PWD/../shots/app.log $D $ID
sleep 1
xcrun --sdk iphonesimulator clang -target arm64-apple-ios16.0-simulator -dynamiclib -fobjc-arc -framework UIKit -framework Foundation ../scripts/nav.m -o nav.dylib; codesign -f -s - nav.dylib
for t in 0:news 2:settings -1:sidebar; do
  xcrun simctl terminate $D $ID; sleep 2
  SIMCTL_CHILD_NEKO_NAV=${t%:*} SIMCTL_CHILD_DYLD_INSERT_LIBRARIES=$PWD/nav.dylib xcrun simctl launch $D $ID
  sleep 16; xcrun simctl io $D screenshot ../shots/ios-${t#*:}.png
done
true
