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
xcrun --sdk iphonesimulator clang -target arm64-apple-ios16.0-simulator -dynamiclib -fobjc-arc -framework UIKit -framework Foundation -framework CoreGraphics ../scripts/nav.m -o nav.dylib || exit 1; codesign -f -s - nav.dylib || exit 1
S=$PWD/../shots
while IFS='|' read -r name nav; do
  xcrun simctl terminate $D $ID 2>/dev/null; sleep 1
  SIMCTL_CHILD_NEKO_NAV="$nav" SIMCTL_CHILD_NEKO_DUMP=$S/ios-$name.txt SIMCTL_CHILD_DYLD_INSERT_LIBRARIES=$PWD/nav.dylib xcrun simctl launch --stdout=$S/log-$name.txt --stderr=$S/log-$name.txt $D $ID
  n=$(echo "$nav" | tr ';' '\n' | wc -l)
  sleep $((11 + 2*n))
  xcrun simctl io $D screenshot $S/ios-$name.png
done < ../scripts/states.txt
ls $S/ios-*.txt >/dev/null || exit 1   # không có view dump = nav.dylib không chạy
