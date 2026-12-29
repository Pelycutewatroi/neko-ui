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
sleep 25; xcrun simctl io $D screenshot ../shots/ios-start.png
brew tap facebook/fb && brew install idb-companion; python3 -m venv v && v/bin/pip -q install fb-idb
v/bin/idb connect $D; v/bin/idb ui describe-all --udid $D > ../shots/ios-tree.json
for n in News Settings Profiles; do
  xy=$(python3 -c 'import json,sys
for e in json.load(open("../shots/ios-tree.json")):
    if e.get("AXLabel")==sys.argv[1]:
        f=e["frame"]; print(int(f["x"]+f["width"]/2),int(f["y"]+f["height"]/2)); break' $n)
  [ -n "$xy" ] && v/bin/idb ui tap $xy --udid $D && sleep 4 && xcrun simctl io $D screenshot ../shots/ios-$n.png
done
cp ~/Library/Logs/DiagnosticReports/Neko* ../shots/ 2>/dev/null; true
