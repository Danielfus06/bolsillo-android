$ErrorActionPreference='Stop'
$sdk='C:\Users\danie\AppData\Local\Android\Sdk'
$bt="$sdk/build-tools/35.0.0"
$jdk='C:\Program Files\Android\Android Studio\jbr'
$android="$sdk/platforms/android-35/android.jar"
New-Item -ItemType Directory -Force build/instrumentation/classes,build/instrumentation/dex | Out-Null
function Check {if($LASTEXITCODE -ne 0){throw 'Instrumentation build failed'}}
$manifest='<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="es.bolsillo.tests"><uses-sdk android:minSdkVersion="26" android:targetSdkVersion="35"/><application android:label="Bolsillo tests"/><instrumentation android:name="es.bolsillo.tests.SyncInstrumentation" android:targetPackage="es.bolsillo.app"/></manifest>'
[IO.File]::WriteAllText((Join-Path $PWD 'build/instrumentation/AndroidManifest.xml'),$manifest)
& "$bt/aapt.exe" package -f -M build/instrumentation/AndroidManifest.xml -I $android -F build/instrumentation/resources.apk
Check
& "$jdk/bin/javac.exe" -encoding UTF-8 -source 8 -target 8 -classpath "$android;build/classes" -d build/instrumentation/classes tests/SyncInstrumentation.java
Check
& "$jdk/bin/jar.exe" cf build/instrumentation/classes.jar -C build/instrumentation/classes .
Check
& "$jdk/bin/java.exe" -cp "$bt/lib/d8.jar" com.android.tools.r8.D8 --lib $android --classpath build/classes.jar --min-api 26 --output build/instrumentation/dex build/instrumentation/classes.jar
Check
Copy-Item build/instrumentation/resources.apk build/instrumentation/unsigned.apk -Force
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive=[IO.Compression.ZipFile]::Open((Join-Path $PWD 'build/instrumentation/unsigned.apk'),[IO.Compression.ZipArchiveMode]::Update)
try{[IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive,(Join-Path $PWD 'build/instrumentation/dex/classes.dex'),'classes.dex') | Out-Null}finally{$archive.Dispose()}
& "$bt/zipalign.exe" -f -p 4 build/instrumentation/unsigned.apk build/instrumentation/aligned.apk
Check
& "$jdk/bin/java.exe" -jar "$bt/lib/apksigner.jar" sign --ks .private/release.jks --ks-pass file:.private/signing-password.txt --out build/instrumentation/tests.apk build/instrumentation/aligned.apk
Check
