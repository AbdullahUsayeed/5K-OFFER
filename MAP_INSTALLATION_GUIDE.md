# 🗺️ Map Installation Guide for 5K OFFER

## **Two Ways to Install Maps**

---

## **METHOD 1: Via Play Store (Easiest - Recommended)**

### Prerequisites:
- Pi 5 booted with Android
- Connected to WiFi or Ethernet
- Already completed: Developer Options enabled

### Step-by-Step:

**1. Open Play Store on Pi**
```
On Pi screen:
- Tap "Play Store" (Google Play icon)
- Wait for it to load (~5 sec)
```

**2. Search for OsmAnd**
```
- Tap search icon (magnifying glass)
- Type: "OsmAnd+"
- Results appear
```

**3. Select OsmAnd+**
```
- Look for app with map pin icon
- Developer: "OsmAnd" (not OsmAnd Live)
- Tap the result
- App page opens
```

**4. Install**
```
- Tap "Install" button (blue)
- Asks for permissions
- Tap "Accept" or "Install"
- Download begins...
```

**5. Wait for Download**
```
Installation progress: ▓▓▓▓▓░░░░░ 50%
This takes: 5-10 minutes (depends on WiFi speed)

Expected size: ~150MB
```

**6. Verify Installation**
```
- Once done, "Install" button changes to "Open"
- Tap "Open" to test launch
- App should open (map view appears)
- Close it (back button)
```

**7. Done!** ✓
```
OsmAnd is now installed on your Pi
```

---

## **METHOD 2: Via ADB Command (Alternative)**

### If Play Store not working or too slow:

**Step 1: Download OsmAnd APK on Windows**
```powershell
# Visit: https://osmand.net/downloads
# OR get from Amazon AppStore

# Save to: C:\Downloads\OsmAnd-v4.5.0.apk
```

**Step 2: Connect Pi to Windows**
```powershell
# Plug in USB-C cable

# Verify connection:
adb devices

# Output should show:
# List of attached devices
# XXXXXXX    device
```

**Step 3: Install via ADB**
```powershell
# Run this command:
adb install "C:\Downloads\OsmAnd-v4.5.0.apk"

# Watch output:
# Performing Streamed Install
# Success ✓

# If already installed:
adb install -r "C:\Downloads\OsmAnd-v4.5.0.apk"
```

**Step 4: Verify**
```powershell
# Check if installed:
adb shell pm list packages | Select-String "osmand"

# Output: package:net.osmand.plus
```

**Step 5: Launch to Test**
```powershell
# Start OsmAnd:
adb shell am start net.osmand.plus/net.osmand.plus.activities.MapActivity

# App should appear on Pi screen
# Close it and continue
```

---

## **STEP 3: Download Offline Maps (Optional but Highly Recommended)**

### Why Download Offline Maps?

✓ Navigation works without internet
✓ Faster response time
✓ No data charges
✓ Works in tunnels/dead zones

### How to Download (via Pi Screen):

**1. Open OsmAnd app**
```
- Tap OsmAnd icon
- Wait for map view to load
```

**2. Open Menu**
```
- Tap the 3-line menu icon (top-left)
- Options list appears
```

**3. Select "Download"**
```
Menu options:
├─ Search
├─ Download ← TAP HERE
├─ Settings
└─ About
```

**4. Choose Map Region**
```
Options appear:
├─ Latest Maps
├─ Regional maps ← TAP HERE
└─ Countries

Tap "Regional maps"
```

**5. Select Your Region**

**For USA:**
```
Tap: "United States"
Subtree options:
├─ Alabama
├─ Alaska
├─ Arizona
├─ ...
├─ California ← (if in CA)
└─ ...
```

**For Other Regions:**
```
Choose continent:
├─ Europe
├─ Asia
├─ Africa
└─ South America

Then select country/state
```

**6. Download Map**
```
After selecting region:
- Tap the region name
- Download prompt appears
- Shows file size (varies: 50-500MB)
- Tap "Download"
```

**7. Monitor Download**
```
Progress bar appears:
Downloading: ▓▓▓▓▓▓░░░░ 65%
Estimated time: Depends on WiFi speed

Speed examples:
- 5 Mbps WiFi: 30 min for 150MB region
- 50 Mbps WiFi: 3 min for 150MB region
```

**8. Verify Downloaded**
```
Once complete:
✓ File appears in "Downloaded" section
✓ No longer shows "Download" button
✓ Status says "Up to date"
```

---

## **MAP CONFIGURATION FOR YOUR APP**

### After OsmAnd is Installed:

**1. Test Navigation (via your app)**
```
In your 5K OFFER launcher:
- Tap Navigation card
- Enter destination
- Tap "Open In OsmAnd"
- OsmAnd should launch with route
```

**2. Configure OsmAnd Settings (Optional)**
```
In OsmAnd app:
- Menu → Settings
- Appearance → Choose map style
- Navigation → Select voice guidance
- Routing → Choose routing type
- Profiles → Select "Car" profile
```

**3. Enable Voice Guidance (Optional)**
```
Settings → Navigation → Voice guidance
- Select language
- Download voice data
- Test with sample navigation
```

---

## **VERIFY EVERYTHING WORKS**

### Full Test Sequence:

```
1. Pi booted ✓
2. OsmAnd installed ✓
3. Offline maps downloaded ✓
4. Your app installed ✓
5. Test navigation:
   - Open your app
   - Tap "Nav Destination" card
   - Type: "Main Street"
   - Tap "Open In OsmAnd"
   - OsmAnd launches showing route ✓
```

---

## **TROUBLESHOOTING MAP INSTALLATION**

### OsmAnd won't install from Play Store
```powershell
# Use ADB method instead:
adb install "C:\Downloads\OsmAnd-v4.5.0.apk"
```

### Play Store shows "Not available in your country"
```
Solution:
- Use ADB installation (METHOD 2)
- Download APK directly from osmand.net
```

### Maps download very slow
```
Troubleshooting:
- Check WiFi signal strength
- Move Pi closer to router
- Use Ethernet cable instead (much faster)
- Download during off-peak hours
```

### Downloaded maps not showing
```powershell
# Restart OsmAnd:
adb shell am force-stop net.osmand.plus
adb shell am start net.osmand.plus/net.osmand.plus.activities.MapActivity

# Should now see offline map data
```

### App can't launch OsmAnd
```
Check if OsmAnd is actually installed:
adb shell pm list packages | Select-String "osmand"

If nothing appears:
- Reinstall: adb install -r "C:\Downloads\OsmAnd-v4.5.0.apk"
```

---

## **QUICK COMMAND REFERENCE**

```powershell
# Check if OsmAnd installed:
adb shell pm list packages | Select-String "osmand"

# Install from APK:
adb install "C:\Downloads\OsmAnd-v4.5.0.apk"

# Reinstall (replace):
adb install -r "C:\Downloads\OsmAnd-v4.5.0.apk"

# Uninstall:
adb uninstall net.osmand.plus

# Launch OsmAnd:
adb shell am start net.osmand.plus/net.osmand.plus.activities.MapActivity

# Restart OsmAnd:
adb shell am force-stop net.osmand.plus
adb shell am start net.osmand.plus/net.osmand.plus.activities.MapActivity
```

---

## **📋 MAP INSTALLATION CHECKLIST**

| Step | Task | Method | Status |
|------|------|--------|--------|
| 1 | Install OsmAnd | Play Store or ADB | ☐ |
| 2 | Test OsmAnd launch | Tap icon on Pi | ☐ |
| 3 | Download offline maps | In-app menu | ☐ |
| 4 | Verify map data | Check "Downloaded" section | ☐ |
| 5 | Configure settings | Set navigation preferences | ☐ |
| 6 | Test from app | Launch OsmAnd from 5K OFFER | ☐ |

---

## **NEXT: Continue with App Installation**

Once maps are installed, continue with:

```
PHASE 3: App Building & Deployment
├─ Build APK
├─ Connect Pi via ADB
├─ Install app
└─ Launch app
```

See: `DETAILED_PI_DEPLOYMENT.md` for next steps

---

## **Common Questions**

### Q: Do I need Google Play account?
**A:** No, but recommended. You can install OsmAnd via ADB without account.

### Q: How much storage needed for maps?
**A:** 
- USA (all states): ~2GB
- Single state: ~200MB
- Consider SD card size (32GB+ recommended)

### Q: Can I use Google Maps instead?
**A:** Yes, but your app specifically expects OsmAnd. For Google Maps:
```powershell
adb install "C:\Downloads\GoogleMaps.apk"
# Then modify app to call com.google.android.apps.maps
```

### Q: Offline maps automatic updates?
**A:** No. You manually update:
- OsmAnd menu → Download → Re-select region → Update

### Q: Maps work without WiFi?
**A:** Yes! Once downloaded offline, maps work anywhere (no internet needed).

---

**Ready?** Install OsmAnd using METHOD 1 (Play Store) or METHOD 2 (ADB), download your region's maps, then proceed to app installation! 🗺️
