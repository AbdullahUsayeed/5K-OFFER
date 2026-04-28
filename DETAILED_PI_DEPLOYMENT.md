# 🚗 5K OFFER → Raspberry Pi 5: Complete Deployment Guide

## 📅 Timeline Overview

```
PHASE 1: Pi Setup (30 min)
├─ Download KonstaKANG image
├─ Flash to SD card
└─ Boot & enable USB Debugging

PHASE 2: Map Installation (10 min)
├─ Install OsmAnd (or Google Maps)
├─ Configure maps
└─ Download offline maps (optional)

PHASE 3: App Deployment (15 min)
├─ Build APK
├─ Connect via ADB
└─ Install & launch

PHASE 4: Testing & Lock (5 min)
├─ Test all features
├─ Set as default launcher
└─ Done ✓
```

---

## **PHASE 1: RASPBERRY PI 5 ANDROID SETUP**

### 1.1 Download KonstaKANG Image

**Where:** https://konstakang.com/devices/rpi5/

**What to download:**
- Look for: **Raspberry Pi 5** section
- Choose: **Android 14** (or 13 if unavailable)
- File type: `.img` (will be compressed as `.img.gz`)
- Size: ~2-3GB

**Steps:**
1. Visit the website
2. Scroll to Raspberry Pi 5
3. Check Android version (14 > 13)
4. Click **DOWNLOAD** button
5. Wait for download to complete (faster with Ethernet on Pi)

**Checksum verification** (optional but recommended):
- After download, verify file integrity:
```powershell
# On Windows PowerShell:
Get-FileHash "C:\Downloads\lineage-21-***-konstakang-rpi5.img" -Algorithm SHA256

# Compare with website's provided hash
```

---

### 1.2 Flash to SD Card (Windows)

#### Option A: Using Balena Etcher (Easiest)

**Install Etcher:**
```powershell
# With Chocolatey:
choco install balena-etcher-electron -y

# OR download:
# https://www.balena.io/etcher/
```

**Flash process:**
1. Insert MicroSD card (32GB+ recommended, 64GB ideal for maps)
2. Open **Balena Etcher**
3. Click **"Flash from file"**
4. Select: `lineage-21-***-konstakang-rpi5.img` 
5. Click **"Select target"** → Choose your SD card
6. Click **"Flash"** 
   - ⏱️ Takes 10-15 minutes
   - Progress bar shows percentage
7. Wait for verification (green checkmark)
8. Click **"Eject"** when done

**Progress Stages:**
```
Flashing: ▓▓▓▓▓▓▓▓░░ 80% (reading image)
Flashing: ▓▓▓▓▓▓▓▓▓▓ 100% (writing to card)
Validating: ▓▓▓▓▓▓▓▓▓▓ 100% ✓ Success!
```

#### Option B: Using Windows Disk Manager (Manual)

```powershell
# If compression is auto-extracted:
# Use: Disk Management (diskmgmt.msc)
# Right-click SD card → Format as FAT32
# Then use any Image Writer tool
```

**Eject safely:**
```powershell
# Don't just pull out the card!
# Windows system tray → USB icon → Eject
```

---

### 1.3 Physical Hardware Setup

#### Hardware Checklist:
- ✓ Raspberry Pi 5
- ✓ Flashed SD card
- ✓ HDMI cable (for monitor)
- ✓ USB keyboard + mouse
- ✓ Power supply (5V/5A for Pi 5)
- ✓ Monitor/TV with HDMI (temporary)
- ✓ Ethernet cable (OR WiFi)

#### Connection Setup:
```
HDMI → Monitor
USB ports → Keyboard + Mouse
Ethernet → Network (or skip for WiFi)
USB-C → Power supply
SD card slot → Flashed SD card
```

---

### 1.4 First Boot & Initial Setup

**Power sequence:**
1. Insert SD card into Pi 5 slot
2. Connect all USB peripherals
3. Connect Ethernet (optional but faster)
4. Connect HDMI
5. Plug in power → **Pi boots** (wait 2-3 min for first time)

**You'll see:**
- Lineage OS boot animation
- Android loading...
- Setup wizard appears

**Setup Wizard Steps:**

| Step | Action | Notes |
|------|--------|-------|
| Language | Select **English** | Skip other languages |
| Licensing | Accept | Required to continue |
| WiFi | Choose network | Better: Use Ethernet instead |
| Google Account | **Skip** | Not needed for launcher |
| Time Zone | Auto (from location) | Or set manually |
| Date/Time | Verify correct | Important for logging |

---

### 1.5 Enable USB Debugging (CRITICAL!)

**This step is mandatory for ADB connection:**

1. Open **Settings** app
2. Scroll down to **"About phone"**
3. Find **"Build number"** field
4. **Tap it 7 times rapidly** (tap-tap-tap-tap-tap-tap-tap)
5. Confirmation: "You are now a developer!" message
6. Go back to Settings
7. Look for new **"Developer options"** menu (should appear)
8. Tap to open **Developer options**

**Enable these two options:**
- ✅ **USB Debugging** → Toggle ON
- ✅ **Wireless Debugging** → Toggle ON (optional)

**When you plug in USB:**
- Popup appears: "Allow USB debugging from this computer?"
- Tap **"Always allow from this computer"**
- Tap **"Allow"**

---

## **PHASE 2: MAP INSTALLATION** ⬅️ DO THIS BEFORE APP INSTALL

### 2.1 Why Install Maps First?

- App calls OsmAnd/Maps on navigation
- Prevent app crashes if no map app exists
- Downloads happen while you wait for USB connection
- Offline maps stored on Pi (better performance)

### 2.2 Map Options

| App | Pros | Cons | Size |
|-----|------|------|------|
| **OsmAnd+** | Most maps, offline, navigation | Larger file | ~150MB |
| **Google Maps** | Familiar UI | Requires Google account | ~100MB |
| **Maps.me** | Lightweight, fast | Fewer features | ~80MB |

**Recommendation:** **OsmAnd+** (because you use it in your app)

---

### 2.3 Install OsmAnd+ via ADB

**From your Windows PC:**

```powershell
# OsmAnd+ from Play Store (easiest):
adb install-multiple \
  "com.osmand.plus-v4.5.0.apk"

# OR download APK directly and install:
adb install "C:\Downloads\OsmAnd+-v4.5.0.apk"

# Verify installation:
adb shell pm list packages | Select-String "osmand"
# Output: package:net.osmand.plus
```

**From Pi screen using Play Store:**

1. Open **Play Store** app
2. Search: **"OsmAnd+"**
3. Tap **Install**
4. Wait for download (5-10 minutes depending on WiFi)
5. Launch to verify

### 2.4 Download Offline Maps (Optional but Recommended)

**Why?** Navigation works without internet connection

**In OsmAnd+ app:**
1. Open OsmAnd
2. Menu → **Download** → **Regional maps**
3. Choose your region (e.g., USA > California)
4. Tap download button
5. Wait for completion (10-30 min per region)

**Now stored locally** ✓ Maps work anywhere

---

## **PHASE 3: APP BUILDING & DEPLOYMENT**

### 3.1 Install ADB on Windows

```powershell
# Install via Chocolatey (easiest):
choco install android-platform-tools -y

# Verify:
adb --version
# Output: Android Debug Bridge version X.X.X

# If not installed, download:
# https://developer.android.com/tools/releases/platform-tools
# Extract to: C:\android-platform-tools
# Add to PATH environment variable
```

---

### 3.2 Connect Pi to Windows via USB

**Physical connection:**
1. Get USB-C cable
2. Connect to Pi's **USB-C port** (next to power port)
3. Connect other end to Windows PC USB port
4. Wait 2-3 seconds

**On Pi screen:**
- Popup: "Allow USB debugging from 'DESKTOP-***'?"
- Tap **"Always allow from this computer"**
- Tap **"Allow"**

**Verify on Windows:**
```powershell
adb devices

# Output should show:
# List of attached devices:
# emulator-5554    device
#
# OR actual device ID like:
# 0123456789abcd   device
```

✓ If you see "device" (not "unauthorized") → Connected!

---

### 3.3 Build Your App APK

```powershell
# Navigate to project:
cd "E:\5k OFFER"

# Build:
.\gradlew assembleDebug --warning-mode none

# Wait ~5-10 minutes for compilation
# Output will show: BUILD SUCCESSFUL

# APK created at:
# E:\5k OFFER\app\build\outputs\apk\debug\app-debug.apk
```

**Build troubleshooting:**
```powershell
# Clean build (if compile errors):
.\gradlew clean
.\gradlew assembleDebug

# Check for syntax errors:
.\gradlew lintDebug
```

---

### 3.4 Install APK on Pi

```powershell
# Install:
adb install "E:\5k OFFER\app\build\outputs\apk\debug\app-debug.apk"

# Expected output:
# Performing Streamed Install
# Success ✓

# If already installed:
adb install -r "E:\5k OFFER\app\build\outputs\apk\debug\app-debug.apk"
# (-r flag = reinstall/replace)

# If installation fails:
adb uninstall com.example.myapplication
adb install "E:\5k OFFER\app\build\outputs\apk\debug\app-debug.apk"
```

---

### 3.5 Launch App

```powershell
# Start activity:
adb shell am start -n com.example.myapplication/.MainActivity

# Expected: App appears on Pi screen within 2 seconds
```

**App testing:**
- ✓ Bottom nav bar works (tap buttons)
- ✓ Map displays correctly
- ✓ Media panel shows (music controls)
- ✓ Vehicle stats shows (fuel/temp/battery)
- ✓ Settings screen works
- ✓ "Full Map" button appears (navigation mode)
- ✓ No crashes or freezes

---

## **PHASE 4: LOCK APP & FINAL SETUP**

### 4.1 Set as Default Launcher

Make app auto-launch on boot:

```powershell
# Set home app (default launcher):
adb shell cmd package set-home-app com.example.myapplication/.MainActivity

# Verify:
adb shell cmd package get-home-app
# Output: com.example.myapplication
```

### 4.2 Disable System Keys (Optional)

```powershell
# Disable back gesture:
adb shell settings put secure system_gesture_edit_mode 0

# Disable recent apps:
adb shell settings put secure gesture_navigation_enabled 0
```

### 4.3 Reboot & Verify

```powershell
# Reboot:
adb reboot

# Wait 30-60 seconds... app should auto-launch!
# ✓ App appears without user interaction
# ✓ You can't get to home screen
# ✓ Only your app is visible
```

---

## **🧪 TESTING CHECKLIST**

| Feature | Test | Expected | Status |
|---------|------|----------|--------|
| Boot | Power on Pi | App auto-launches | ☐ |
| Navigation Map | Tap "Full Map" | Map fills screen | ☐ |
| Nav Exit | Tap "Exit Nav" | Returns to dashboard | ☐ |
| OsmAnd Integration | Tap nav button | OsmAnd launches (or locked msg) | ☐ |
| Bottom Buttons | Tap each button | Screens switch | ☐ |
| Settings | Open settings | Display/audio toggles work | ☐ |
| Back Button | Press back | Nothing happens (locked) | ☐ |
| Home Button | Press home | Nothing happens (locked) | ☐ |
| System UI | Long press home | No system menu | ☐ |

---

## **📋 QUICK REFERENCE: Complete Command Sequence**

```powershell
# 1. Install ADB
choco install android-platform-tools -y

# 2. Plug in Pi (USB-C to PC)

# 3. Verify connection
adb devices

# 4. (Optional: Install OsmAnd)
adb install "C:\Downloads\OsmAnd-v4.5.0.apk"

# 5. Build app
cd "E:\5k OFFER"
.\gradlew assembleDebug

# 6. Install app
adb install "E:\5k OFFER\app\build\outputs\apk\debug\app-debug.apk"

# 7. Launch app
adb shell am start -n com.example.myapplication/.MainActivity

# 8. Set as launcher
adb shell cmd package set-home-app com.example.myapplication/.MainActivity

# 9. Reboot
adb reboot

# 10. Done! ✓
```

---

## **🔧 TROUBLESHOOTING**

### ADB not recognizing Pi
```powershell
# Reset ADB:
adb kill-server
adb start-server

# Try again:
adb devices

# If still "unauthorized":
# On Pi: Unplug USB and cancel the popup
# Plug back in and tap "Always allow"
```

### App crashes on launch
```powershell
# View crash logs:
adb logcat | Select-String "AndroidRuntime\|Exception\|myapplication"

# Kill app and logs will show error details
adb shell am force-stop com.example.myapplication
```

### Communication timeout
```powershell
# Pi connection dropped, reset:
adb disconnect
adb devices  # Lists nothing
adb devices  # Pi should reappear
```

### Maps not working
```powershell
# Verify OsmAnd installed:
adb shell pm list packages | Select-String "osmand"
# Should show: package:net.osmand.plus

# If not installed:
adb install "C:\Downloads\OsmAnd-v4.5.0.apk"
```

---

## **📆 Complete Timeline**

| Phase | Task | Time | Done |
|-------|------|------|------|
| 1 | Download Android image | 10 min | ☐ |
| 1 | Flash to SD card | 15 min | ☐ |
| 1 | Boot & setup | 10 min | ☐ |
| 1 | Enable USB Debugging | 2 min | ☐ |
| 2 | Install OsmAnd | 5 min | ☐ |
| 2 | Download offline maps | 10 min | ☐ |
| 3 | Connect Pi via ADB | 2 min | ☐ |
| 3 | Build APK | 10 min | ☐ |
| 3 | Install & launch app | 5 min | ☐ |
| 4 | Set as launcher | 2 min | ☐ |
| 4 | Reboot & test | 5 min | ☐ |
| **Total** | | **~75 min** | |

---

## **✅ Success Criteria**

- ✓ Pi boots to your app automatically
- ✓ Navigation mode works (Full Map button)
- ✓ OsmAnd available for navigation
- ✓ Cannot exit app (back button disabled)
- ✓ Cannot access home screen
- ✓ All UI elements respond

**You're ready for:**
- Dash cam integration
- OBD data streaming
- In-car testing
- UI polish based on real driving

---

## **Next Steps**

1. **Order Pi 5** (if you don't have one)
2. **Download KonstaKANG image** (link above)
3. **Follow this guide step-by-step**
4. **Report back when stuck** (I'll help debug)
5. **Once live in car**: Capture feedback for Phase 2 improvements

🚗 **Your custom car launcher is coming to life!**
