# TuckPro Business Manager - Build Instructions

## Building Release APK in Android Studio (GUI Method)

Since command-line gradle isn't easily accessible, use Android Studio's GUI:

### Step 1: Open Project in Android Studio
1. Launch Android Studio
2. Click "Open" or "File > Open"
3. Navigate to: `C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER`
4. Select the folder and click "Open"
5. Wait for Gradle sync to complete (bottom right)

### Step 2: Generate Signed APK
1. Click on **"Build"** menu
2. Select **"Generate Signed Bundle / APK"**
3. Choose **"APK"** (not Bundle) and click "Next"
4. Create a new keystore:
   - Click "Create new..."
   - **Key store path**: `C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\tuckpro.jks`
   - **Password**: Create a strong password (e.g., `TuckPro@2026`)
   - **Confirm**: Re-enter password
   - **Key alias**: `tuckpro_key`
   - **Key password**: Same as keystore password
   - **Validity (years)**: `25`
   - Click "OK"
5. Click "Next"

### Step 3: Select Build Variant
1. **Build Variants**: Select "release"
2. **Signature versions**: Keep defaults
3. Click "Finish"

### Step 4: Wait for Build
- Android Studio will build the APK
- Progress shows at bottom right
- Takes 2-5 minutes depending on system

### Step 5: Locate APK
Once complete, the APK is at:
```
C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\app\build\outputs\apk\release\app-release.apk
```

**File size**: Usually 10-20MB
**Ready to**: Install on devices or upload to Google Play Store

---

## Alternative: Command Line Method (If Gradle Wrapper Works)

Once gradle wrapper is properly set up, use:

```powershell
cd "C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER"
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:USERPROFILE\AppData\Local\Android\Sdk"
.\gradlew.bat clean assemble release
```

Output: `app\build\outputs\apk\release\app-release.apk`

---

## Troubleshooting

### "Gradle sync failed"
- Wait a few minutes
- Click "Sync Now" button
- Or: File > Invalidate Caches > Invalidate and Restart

### "Build failed: SDK not installed"
- Open Android Studio
- SDK Manager (bottom right, Android icon)
- Install missing API levels
- Restart build

### "Cannot create keystore"
- Use different path without spaces
- Ensure folder exists
- Check write permissions

### APK Not Generated
- Check "Build" menu > "Make Project" first
- Then try "Generate Signed APK"
- Check build output for errors

---

## Installing Built APK on Device/Emulator

### Option 1: Drag and Drop (Emulator Only)
- Drag the APK file into the running emulator

### Option 2: ADB Command Line
```powershell
$env:ANDROID_HOME = "$env:USERPROFILE\AppData\Local\Android\Sdk"
& "$env:ANDROID_HOME\platform-tools\adb.exe" install "C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\app\build\outputs\apk\release\app-release.apk"
```

### Option 3: Android Studio
- Click "Run" > "Run 'app'"
- Select device/emulator
- Choose the release APK build

---

## Production Deployment

### For Google Play Store
1. Generate signed APK (done above)
2. Create Google Play Developer account ($25 one-time)
3. Create app listing in Google Play Console
4. Upload APK
5. Add screenshots, description, privacy policy
6. Submit for review (usually 2-24 hours)

### For Direct Distribution
- Share the APK file directly
- Users must enable "Install from unknown sources"
- Not recommended for production

---

## Build Configuration

**Current Settings** (from build.gradle.kts):
- Compile SDK: 34
- Min SDK: 26
- Target SDK: 34
- Kotlin: 1.9.x
- Compose: 1.5.4

**Expected APK Size**: 10-20MB (release build)
**Supported Devices**: Android 8.0+ (API 26+)
**Architecture**: arm64-v8a (64-bit)

---

## Next Steps After Building

1. **Test the APK**
   - Install on multiple devices
   - Test all Phase 8 features:
     - Owner Dashboard
     - Employee Dashboard
     - Reports (Sales & Inventory)
     - CSV Export
   - Verify offline operation
   - Check role-based access

2. **Monitor**
   - Crash reports
   - Performance metrics
   - User feedback

3. **Future Releases**
   - Bug fixes
   - Phase 9 features
   - Performance improvements

---

**Build Status**: Ready for release
**Phase**: 8/9 Complete (89%)
**Next Phase**: Phase 9 - Final Polish & Deployment
