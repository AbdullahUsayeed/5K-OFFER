# 5K OFFER ADB Deployment Script
# Quick command wrapper for Pi deployment

# Colors for output
$Green = "`e[32m"
$Red = "`e[31m"
$Yellow = "`e[33m"
$Reset = "`e[0m"

function Show-Menu {
    Write-Host "`n$Yellow=== 5K OFFER Pi Deployment ===$Reset"
    Write-Host "1. Check ADB devices"
    Write-Host "2. Build APK"
    Write-Host "3. Install APK on Pi"
    Write-Host "4. Launch app"
    Write-Host "5. Set as default launcher"
    Write-Host "6. View logs"
    Write-Host "7. Reboot Pi"
    Write-Host "8. All-in-one (Build + Install + Launch)"
    Write-Host "0. Exit"
    Write-Host ""
}

function Check-Devices {
    Write-Host "`n$Yellow[*] Checking connected devices...$Reset"
    adb devices
}

function Build-APK {
    Write-Host "`n$Yellow[*] Building APK...$Reset"
    cd "E:\5k OFFER"
    .\gradlew assembleDebug --warning-mode none
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "$Green✓ Build successful$Reset"
        Write-Host "APK: E:\5k OFFER\app\build\outputs\apk\debug\app-debug.apk"
    } else {
        Write-Host "$Red✗ Build failed$Reset"
    }
}

function Install-APK {
    Write-Host "`n$Yellow[*] Installing APK on Pi...$Reset"
    $apkPath = "E:\5k OFFER\app\build\outputs\apk\debug\app-debug.apk"
    
    if (-not (Test-Path $apkPath)) {
        Write-Host "$Red✗ APK not found. Build first!$Reset"
        return
    }
    
    adb install $apkPath
    Write-Host "$Green✓ Installation complete$Reset"
}

function Launch-App {
    Write-Host "`n$Yellow[*] Launching app on Pi...$Reset"
    adb shell am start -n com.example.myapplication/.MainActivity
    Write-Host "$Green✓ App launched$Reset"
}

function Set-DefaultLauncher {
    Write-Host "`n$Yellow[*] Setting as default launcher...$Reset"
    adb shell cmd package set-home-app com.example.myapplication/.MainActivity
    Write-Host "$Green✓ Default launcher set (reboot to apply)$Reset"
    
    $reboot = Read-Host "Reboot Pi now? (y/n)"
    if ($reboot -eq "y") {
        adb reboot
        Write-Host "$Green✓ Rebooting...$Reset"
    }
}

function View-Logs {
    Write-Host "`n$Yellow[*] Streaming logs (Ctrl+C to stop)...$Reset"
    adb logcat | Select-String "Exception|Error|myapplication|AndroidRuntime"
}

function Reboot-Pi {
    Write-Host "`n$Yellow[*] Rebooting Pi...$Reset"
    adb reboot
    Write-Host "$Green✓ Reboot initiated$Reset"
}

function All-In-One {
    Write-Host "`n$Yellow[*] Building, installing, and launching...$Reset"
    Build-APK
    if ($LASTEXITCODE -eq 0) {
        Install-APK
        Launch-App
        Write-Host "`n$Green✓ Complete! App is running on Pi.$Reset"
    }
}

# Main loop
do {
    Show-Menu
    $choice = Read-Host "Choose option"
    
    switch ($choice) {
        "1" { Check-Devices }
        "2" { Build-APK }
        "3" { Install-APK }
        "4" { Launch-App }
        "5" { Set-DefaultLauncher }
        "6" { View-Logs }
        "7" { Reboot-Pi }
        "8" { All-In-One }
        "0" { Write-Host "$Yellow[*] Exiting...$Reset"; break }
        default { Write-Host "$Red[!] Invalid option$Reset" }
    }
} while ($true)
