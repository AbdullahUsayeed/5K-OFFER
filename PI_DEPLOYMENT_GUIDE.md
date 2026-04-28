# 🚗 5K OFFER → Raspberry Pi 5 Deployment Guide

## ✅ Ultra-Simple 4-Step Setup

---

## **STEP 1: Download KonstaKANG Android Image**

### Where to get it:
👉 https://konstakang.com/devices/rpi5/

### What to download:
- **Raspberry Pi 5** section
- **Android 14** (or Android 13 if 14 not available)
- Download the `.img` file (~2-3GB)

**Expected file:** `lineage-21-***-konstakang-rpi5.img` (or similar)

Save to: `C:\Downloads\` (or wherever)

---

## **STEP 2: Flash to SD Card (Windows)**

### Install Balena Etcher:
1. Open PowerShell as admin
2. Run:
```powershell
# Using Chocolatey (if installed)
choco install balena-etcher-electron -y

# OR download manually:
# https://www.balena.io/etcher/
```

### Flash the image:
1. Insert MicroSD card (32GB+ recommended)
2. Open **Balena Etcher**
3. Click **"Flash from file"** → Select the `.img` file
4. Click **"Select target"** → Choose your SD card
5. Click **"Flash"** (⏱️ takes 10-15 minutes)
6. Wait for checksum verification ✓
7. Safe eject

---

## **STEP 3: Boot Raspberry Pi 5**

### Physical setup:
1. Insert flashed SD card into Pi 5
2. Connect:
   - HDMI monitor (for initial setup)
   - USB keyboard + mouse
   - Ethernet cable (recommended) OR WiFi
3. **Power on**
4. Wait 2-3 minutes (first boot is slow)

### First-time Android setup:
1. Language → English
2. Accept terms
3. WiFi connection (or Ethernet detected auto)
4. Google Account → Skip
5. Time & Date → Auto
6. Finish

### Enable USB Debugging (CRITICAL):
1. Open **Settings**
2. Scroll to **"About phone"** 
3. Tap **"Build number"** 7x rapidly
4. Go back to Settings → **"Developer options"** (new menu!)
5. Enable:
   - ✅ **USB Debugging**
   - ✅ **Wireless Debugging** (optional)
6. Confirm the popup: "Allow USB debugging?"

---

## **STEP 4: Install Your App via ADB**

### Install ADB on Windows:
```powershell
# Download platform tools
# https://developer.android.com/tools/releases/platform-tools

# Or via Chocolatey:
choco install android-platform-tools -y

# Verify:
adb --version
```

### Connect Pi to Windows:
```powershell
# Connect via USB cable to Pi's USB-C port
# OR connect via network (same WiFi)

# List devices:
adb devices

# Output should show:
# List of attached devices:
# XXXXX  device

# If nothing appears, troubleshoot:
# - Try unplugging/replugging USB
# - Run: adb kill-server
# - Run: adb start-server
# - Run: adb devices (again)
```

### Build your app:
Before building, add your Google Maps key (required for the new OSM <-> Google map switch button):

```powershell
cd "E:\5k OFFER"
Add-Content .\local.properties "`nMAPS_API_KEY=YOUR_GOOGLE_MAPS_ANDROID_API_KEY"
```

Then build:

```powershell
cd "E:\5k OFFER"
.\gradlew assembleDebug
```

APK location: `E:\5k OFFER\app\build\outputs\apk\debug\app-debug.apk`

### Install APK on Pi:
```powershell
adb install "E:\5k OFFER\app\build\outputs\apk\debug\app-debug.apk"

# Output: Success ✓
```

### Launch the app:
```powershell
adb shell am start -n com.example.myapplication/.MainActivity

# App appears on Pi screen instantly
```

---

## **BONUS: Set as Default Launcher (Permanent)**

Run this to lock the app as the launcher:

```powershell
# Set as home app (default launcher)
adb shell cmd package set-home-app com.example.myapplication/.MainActivity

# Reboot to apply
adb reboot
```

Now on reboot: **App auto-launches** ✓

---

## **🔧 Troubleshooting**

### ADB devices shows nothing:
```powershell
adb kill-server
adb start-server
adb devices
```

### "device unauthorized":
- On Pi screen, confirm popup: "Allow USB debugging from this computer?"

### App won't install:
```powershell
# Uninstall first:
adb uninstall com.example.myapplication

# Then reinstall:
adb install "E:\5k OFFER\app\build\outputs\apk\debug\app-debug.apk"
```

### App crashes on launch:
```powershell
# Check logs:
adb logcat | Select-String "Exception\|Error\|myapplication"

# Restart adb:
adb kill-server && adb start-server
```

---

## **📋 Quickref Command Sheet**

```powershell
# Device connection
adb devices
adb connect <IP>:5555

# Install/uninstall
adb install app-debug.apk
adb uninstall com.example.myapplication

# Launch
adb shell am start -n com.example.myapplication/.MainActivity

# Set as launcher
adb shell cmd package set-home-app com.example.myapplication/.MainActivity

# Logs
adb logcat

# Reboot
adb reboot

# File transfer
adb push C:\local\file /sdcard/file
adb pull /sdcard/file C:\local\file
```

---

## **🎯 Done! Your car launcher is live on Pi 5**

✅ Android OS running
✅ App installed
✅ Navigation mode enabled
✅ Ready to test

Next: Mount in car, integrate OBD data, customize UI.

