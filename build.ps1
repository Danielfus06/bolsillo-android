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
& "$bt/aapt.exe" package -f -m -J build/generated -M app/AndroidManifest.xml -S app/res -I $android -F build/resources.apk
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
# Two explicit downloads share the same tested app and signing identity.
Copy-Item $apkPath "entrega/Bolsillo-Samsung-$appVersion.apk" -Force
Copy-Item $apkPath "entrega/Bolsillo-Xiaomi-$appVersion.apk" -Force
