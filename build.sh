set -ex
B=$(ls -d $ANDROID_HOME/build-tools/* | sort -V | tail -1); J=$(ls -d $ANDROID_HOME/platforms/android-3[45] | sort -V | tail -1)/android.jar
mkdir -p out/c; $B/aapt2 compile --dir res -o out/r.zip
$B/aapt2 link -o out/u.apk -I $J --manifest AndroidManifest.xml -A assets --min-sdk-version 26 --target-sdk-version 34 --version-code 1 --version-name 0.1 out/r.zip
javac -encoding utf8 -source 8 -target 8 -classpath $J -d out/c java/n/*.java
$B/d8 --lib $J --min-api 26 --output out $(find out/c -name '*.class')
(cd out && zip -q u.apk classes.dex); $B/zipalign -f 4 out/u.apk out/a.apk
keytool -genkeypair -keystore k.jks -storepass android -keypass android -alias a -keyalg RSA -validity 9999 -dname CN=nekoui
$B/apksigner sign --ks k.jks --ks-pass pass:android --out out/NekoUI.apk out/a.apk; $B/apksigner verify -v out/NekoUI.apk
