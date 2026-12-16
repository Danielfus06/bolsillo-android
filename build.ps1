param([switch]$TestBuild, [switch]$Samsung)
if ($Samsung -and $TestBuild) { throw 'El servidor de pruebas solo corresponde a Xiaomi.' }
$ErrorActionPreference = 'Stop'
$sdk = 'C:\Users\danie\AppData\Local\Android\Sdk'
$bt = Join-Path $sdk 'build-tools\35.0.0'
$jdk = 'C:\Program Files\Android\Android Studio\jbr'
$android = Join-Path $sdk 'platforms\android-35\android.jar'
[xml]$manifest = Get-Content app/AndroidManifest.xml
$appVersion = $manifest.manifest.GetAttribute('versionName', 'http://schemas.android.com/apk/res/android')
$apkPath = "entrega/Bolsillo-$appVersion.apk"
function Check { if ($LASTEXITCODE -ne 0) { throw "Build failed: $LASTEXITCODE" } }
New-Item -ItemType Directory -Force build/classes,build/dex,entrega,.private | Out-Null
New-Item -ItemType Directory -Force build/generated | Out-Null
if ($Samsung) {
 $cloud = @{url='';publishable_key=''}
 $apkPath = "entrega/Bolsillo-Samsung-$appVersion.apk"
} else {
 $cloudFile = if ($TestBuild) { '.private/supabase-test-public.json' } else { '.private/supabase-public.json' }
 if (!(Test-Path $cloudFile)) { throw 'Falta la configuración pública de Supabase en .private. Consulta supabase/README.md.' }
 $cloud = Get-Content -Raw -Encoding UTF8 $cloudFile | ConvertFrom-Json
 if (!$TestBuild -and $cloud.url -notmatch '^https://[a-z0-9-]+\.supabase\.co$') { throw 'La entrega requiere una URL HTTPS de Supabase' }
 if ($cloud.publishable_key -notmatch '^sb_publishable_[A-Za-z0-9_-]+$') { throw 'Solo se permite una clave pública publishable' }
 if ($TestBuild -and $cloud.url -ne 'http://127.0.0.1:18765') { throw 'Las pruebas solo permiten el servidor local del emulador' }
}
$testLiteral = if ($TestBuild) { 'true' } else { 'false' }
$configDir = 'build/generated/es/bolsillo/app'
New-Item -ItemType Directory -Force $configDir | Out-Null
$configSource = 'package es.bolsillo.app; public final class CloudConfig { public static final String URL="' + $cloud.url + '"; public static final String KEY="' + $cloud.publishable_key + '"; public static final boolean TEST=' + $testLiteral + '; }'
[IO.File]::WriteAllText((Join-Path $PWD "$configDir/CloudConfig.java"), $configSource)
$buildManifest = 'app/AndroidManifest.xml'
if ($Samsung) {
 $localManifest = (Get-Content -Raw -Encoding UTF8 $buildManifest).Replace('<uses-permission android:name="android.permission.INTERNET" />','')
 if ($localManifest.Contains('android.permission.INTERNET')) { throw 'Samsung requiere un manifiesto local sin acceso a Internet.' }
 New-Item -ItemType Directory -Force build/samsung | Out-Null
 $buildManifest = 'build/samsung/AndroidManifest.xml'
 [IO.File]::WriteAllText((Join-Path $PWD $buildManifest), $localManifest)
}
if ($TestBuild) {
 $testManifest = (Get-Content -Raw -Encoding UTF8 $buildManifest).Replace('<application ', '<application android:usesCleartextTraffic="true" android:debuggable="true" ')
 New-Item -ItemType Directory -Force build/test-manifest | Out-Null
 $buildManifest = 'build/test-manifest/AndroidManifest.xml'
 [IO.File]::WriteAllText((Join-Path $PWD $buildManifest), $testManifest)
 $apkPath = 'build/Bolsillo-test.apk'
}
& "$bt/aapt.exe" package -f -m -J build/generated -M $buildManifest -S app/res -I $android -F build/resources.apk
Check
$sources = @(Get-ChildItem app/src,build/generated -Filter *.java -Recurse | ForEach-Object FullName)
& "$jdk/bin/javac.exe" -encoding UTF-8 -source 8 -target 8 -classpath $android -d build/classes @sources
Check
& "$jdk/bin/jar.exe" cf build/classes.jar -C build/classes .
Check
& "$jdk/bin/java.exe" -cp "$bt/lib/d8.jar" com.android.tools.r8.D8 --lib $android --min-api 26 --output build/dex build/classes.jar
Check
Copy-Item build/resources.apk build/unsigned.apk -Force
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = [IO.Compression.ZipFile]::Open((Join-Path $PWD 'build/unsigned.apk'),[IO.Compression.ZipArchiveMode]::Update)
try { [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive,(Join-Path $PWD 'build/dex/classes.dex'),'classes.dex') | Out-Null } finally { $archive.Dispose() }
& "$bt/zipalign.exe" -f -p 4 build/unsigned.apk build/aligned.apk
Check
if (!(Test-Path .private/release.jks)) {
 $randomBytes = New-Object byte[] 32
 [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($randomBytes)
 [Convert]::ToBase64String($randomBytes) | Set-Content .private/signing-password.txt -NoNewline
 & "$jdk/bin/keytool.exe" -genkeypair -keystore .private/release.jks -storepass:file .private/signing-password.txt -keypass:file .private/signing-password.txt -alias bolsillo -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=Bolsillo Personal'
 Check
}
& "$jdk/bin/java.exe" -jar "$bt/lib/apksigner.jar" sign --ks .private/release.jks --ks-pass file:.private/signing-password.txt --out $apkPath build/aligned.apk
Check
& "$jdk/bin/java.exe" -jar "$bt/lib/apksigner.jar" verify --verbose $apkPath
Check
Get-FileHash $apkPath -Algorithm SHA256
# The Samsung output already uses its own filename.
if (!$TestBuild -and !$Samsung) {
 Copy-Item $apkPath "entrega/Bolsillo-Xiaomi-$appVersion.apk" -Force
}
