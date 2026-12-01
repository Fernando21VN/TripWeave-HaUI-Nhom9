# Module 1 - Chay thu man hinh Ho so tren may ao Android.
# Cach dung (PowerShell, tai thu muc goc du an):
#   powershell -ExecutionPolicy Bypass -File scripts\run-profile.ps1
#   powershell -ExecutionPolicy Bypass -File scripts\run-profile.ps1 -NoBuild      # chi mo lai app
#   powershell -ExecutionPolicy Bypass -File scripts\run-profile.ps1 -Avd Ten_May_Ao
param(
    [string]$Avd = "",
    [switch]$NoBuild
)
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

# ---- 1. Android SDK (doc tu local.properties) ----
$sdk = $null
if (Test-Path "local.properties") {
    $line = Get-Content "local.properties" | Where-Object { $_ -match '^sdk\.dir=' } | Select-Object -First 1
    if ($line) { $sdk = ($line -replace '^sdk\.dir=', '') -replace '\\:', ':' -replace '\\\\', '\' }
}
if (-not $sdk) { $sdk = "$env:LOCALAPPDATA\Android\Sdk" }
$adb = Join-Path $sdk "platform-tools\adb.exe"
$emulator = Join-Path $sdk "emulator\emulator.exe"
if (-not (Test-Path $adb)) { throw "Khong tim thay adb tai $adb. Cai 'Android SDK Platform-Tools' trong Android Studio > SDK Manager." }

# ---- 2. JDK 21 (gradle/gradle-daemon-jvm.properties yeu cau Java 21) ----
function Find-Jdk21 {
    $candidates = @()
    if ($env:JAVA21_HOME) { $candidates += $env:JAVA21_HOME }
    foreach ($base in "C:\Program Files\Microsoft", "C:\Program Files\Eclipse Adoptium", "C:\Program Files\Java",
                      "C:\Program Files\Zulu", "$env:USERPROFILE\.jdks", "$env:USERPROFILE\.gradle\jdks") {
        if (Test-Path $base) {
            $candidates += Get-ChildItem $base -Directory | Where-Object { $_.Name -match '21' } | ForEach-Object FullName
        }
    }
    foreach ($c in $candidates) { if (Test-Path (Join-Path $c "bin\java.exe")) { return $c } }
    return $null
}

# ---- 3. May ao ----
function Get-RunningDevice {
    $lines = & $adb devices | Select-Object -Skip 1 | Where-Object { $_ -match '\tdevice$' }
    if ($lines) { return ($lines | Select-Object -First 1).Split("`t")[0] }
    return $null
}

$device = Get-RunningDevice
if (-not $device) {
    if (-not $Avd) {
        $Avd = & $emulator -list-avds | Where-Object { $_ -and $_ -notmatch '^INFO' } | Select-Object -First 1
        if (-not $Avd) { throw "Chua co may ao. Tao trong Android Studio > Device Manager > Create Virtual Device." }
    }
    Write-Host "Dang bat may ao $Avd ..."
    Start-Process -FilePath $emulator -ArgumentList "-avd", $Avd, "-netdelay", "none", "-netspeed", "full" | Out-Null
    & $adb wait-for-device
    Write-Host "Cho may ao khoi dong xong (co the mat 1-3 phut lan dau) ..."
    $deadline = (Get-Date).AddMinutes(5)
    do {
        Start-Sleep -Seconds 3
        $booted = (& $adb shell getprop sys.boot_completed 2>$null | Out-String).Trim()
    } while ($booted -ne "1" -and (Get-Date) -lt $deadline)
    if ($booted -ne "1") { throw "May ao khoi dong qua lau. Thu chay lai script." }
    $device = Get-RunningDevice
}
Write-Host "Dung thiet bi: $device"

# ---- 4. Build + cai app ban debug ----
if (-not $NoBuild) {
    $jdk = Find-Jdk21
    if (-not $jdk) {
        throw ("Chua co JDK 21. Cai bang lenh:`n  winget install --id Microsoft.OpenJDK.21 -e`n" +
               "roi mo PowerShell moi va chay lai script. (Hoac dat bien JAVA21_HOME tro toi thu muc JDK 21.)")
    }
    Write-Host "Build va cai app bang JDK: $jdk"
    $env:JAVA_HOME = $jdk
    & .\gradlew.bat ":app:installDebug" "-Dorg.gradle.java.installations.paths=$jdk" --console=plain
    if ($LASTEXITCODE -ne 0) { throw "Gradle build that bai (xem loi phia tren)." }
}

# ---- 5. Mo thang man hinh Ho so (Module 1) ----
Write-Host "Mo ProfileActivity ..."
& $adb -s $device shell am start -S -n "com.haui.tripweave/.ui.profile.ProfileActivity"
if ($LASTEXITCODE -ne 0) { throw "Khong mo duoc ProfileActivity. App da duoc cai chua?" }
Write-Host "Xong. Xem log loi: `"$adb`" logcat -s AndroidRuntime"
