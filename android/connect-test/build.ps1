# Build DCY-ConnectTest.apk: one APK (minSdk 2) that runs on Android 1.1 .. 4.4+
# Pure SDK tools, no Gradle. Usage:
#   powershell -NoProfile -ExecutionPolicy Bypass -File android\connect-test\build.ps1
$ErrorActionPreference = "Stop"

$Here = Split-Path -Parent $MyInvocation.MyCommand.Path
$AndroidRoot = Split-Path -Parent $Here

$JdkHome = if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\javac.exe"))) { $env:JAVA_HOME } else { "D:\Android\jdk17" }
$BuildTools = "D:\Android\sdk\build-tools\35.0.0"
$Aapt1 = "D:\Android\thirdparty_2x\old-build-tools\aapt.exe"
$PlatformJar = "D:\Android\thirdparty_2x\sdk\platforms\android-2\android.jar"
# aapt resolves manifest attributes (targetSdkVersion was added in API 4) against the -I jar;
# javac still compiles against android-2 so the code cannot use newer APIs.
$AaptPlatformJar = "D:\Android\thirdparty_2x\sdk\platforms\android-6\android.jar"
$ProvJar = Join-Path $AndroidRoot "libs\prov-1.58.0.0.jar"
$CoreJar = Join-Path $AndroidRoot "libs\core-1.58.0.0.jar"
$Javac = Join-Path $JdkHome "bin\javac.exe"
$Jar = Join-Path $JdkHome "bin\jar.exe"
$Keytool = Join-Path $JdkHome "bin\keytool.exe"
$D8 = Join-Path $BuildTools "d8.bat"
$ZipAlign = Join-Path $BuildTools "zipalign.exe"
$ApkSigner = Join-Path $BuildTools "apksigner.bat"
$Aapt2 = Join-Path $BuildTools "aapt2.exe"

foreach ($t in @($Javac, $Jar, $Keytool, $Aapt1, $PlatformJar, $ProvJar, $CoreJar, $D8, $ZipAlign, $ApkSigner)) {
    if (-not (Test-Path $t)) { throw "missing tool: $t" }
}

$env:JAVA_HOME = $JdkHome
$env:PATH = (Join-Path $JdkHome "bin") + ";" + $env:PATH

$Build = Join-Path $Here "build"
$Dist = Join-Path $Here "dist"
$KeystoreDir = Join-Path $Here "keystore"
if (Test-Path $Build) { Remove-Item -Recurse -Force $Build }
New-Item -ItemType Directory -Path (Join-Path $Build "gen"), (Join-Path $Build "classes"), (Join-Path $Build "dexout") -Force | Out-Null
if (-not (Test-Path $Dist)) { New-Item -ItemType Directory -Path $Dist -Force | Out-Null }
if (-not (Test-Path $KeystoreDir)) { New-Item -ItemType Directory -Path $KeystoreDir -Force | Out-Null }

function Invoke-Native {
    param([string]$Exe, [string[]]$Arguments)
    & $Exe @Arguments
    if ($LASTEXITCODE -ne 0) { throw "command failed ($LASTEXITCODE): $Exe $($Arguments -join ' ')" }
}

Push-Location $Here
try {
    Write-Host "[1/6] aapt1 package (utf16, minSdk 2, targetSdk 27)"
    Invoke-Native $Aapt1 @(
        "package", "-f", "-m",
        "-J", "build\gen",
        "-M", "AndroidManifest.xml",
        "-S", "res",
        "-I", $AaptPlatformJar,
        "--min-sdk-version", "2",
        "--target-sdk-version", "27",
        "--utf16",
        "--auto-add-overlay",
        "-F", "build\base-unsigned.apk"
    )

    Write-Host "[2/6] javac"
    $sources = @()
    $sources += Get-ChildItem (Join-Path $Here "src") -Recurse -Filter *.java | ForEach-Object { $_.FullName.Substring($Here.Length + 1) }
    $sources += Get-ChildItem (Join-Path $Build "gen") -Recurse -Filter *.java | ForEach-Object { $_.FullName.Substring($Here.Length + 1) }
    Set-Content -Path (Join-Path $Build "sources.txt") -Value $sources -Encoding Ascii
    Invoke-Native $Javac @(
        "-encoding", "UTF-8",
        "-source", "1.7", "-target", "1.7",
        "-bootclasspath", $PlatformJar,
        "-classpath", "$ProvJar;$CoreJar",
        "-d", "build\classes",
        "@build\sources.txt"
    )

    Write-Host "[3/6] classes.jar"
    Invoke-Native $Jar @("cf", "build\classes.jar", "-C", "build\classes", ".")

    Write-Host "[4/6] d8 (min-api 2)"
    Invoke-Native $D8 @(
        "--release", "--min-api", "2",
        "--lib", $PlatformJar,
        "--output", "build\dexout",
        "build\classes.jar", $ProvJar, $CoreJar
    )

    Write-Host "[5/6] package + zipalign + sign"
    Invoke-Native $Jar @("uf", "build\base-unsigned.apk", "-C", "build\dexout", "classes.dex")
    Invoke-Native $ZipAlign @("-f", "4", "build\base-unsigned.apk", "build\aligned.apk")

    $Keystore = Join-Path $KeystoreDir "dcy-debug.keystore"
    if (-not (Test-Path $Keystore)) {
        Invoke-Native $Keytool @(
            "-genkeypair", "-keystore", $Keystore,
            "-alias", "dcy", "-keyalg", "RSA", "-keysize", "2048",
            "-validity", "10000",
            "-storepass", "android", "-keypass", "android",
            "-dname", "CN=DCY Test,O=SkipTopic,C=CN"
        )
    }
    $OutApk = Join-Path $Dist "DCY-ConnectTest.apk"
    Invoke-Native $ApkSigner @(
        "sign",
        "--ks", $Keystore,
        "--ks-pass", "pass:android",
        "--key-pass", "pass:android",
        "--v1-signing-enabled", "true",
        "--v2-signing-enabled", "true",
        "--v3-signing-enabled", "false",
        "--min-sdk-version", "2",
        "--out", $OutApk,
        "build\aligned.apk"
    )

    Write-Host "[6/6] verify"
    Invoke-Native $ApkSigner @("verify", "--verbose", $OutApk)
    & $Aapt2 "dump" "badging" $OutApk | Select-String -Pattern "package:|sdkVersion:|application-label:" | ForEach-Object { Write-Host "    $($_.Line)" }
    $fi = Get-Item $OutApk
    Write-Host "OK: $OutApk ($($fi.Length) bytes)"
}
finally {
    Pop-Location
}
