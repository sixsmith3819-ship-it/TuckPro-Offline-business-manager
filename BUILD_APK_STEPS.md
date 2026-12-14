# Build Release APK - Step by Step (With Android Studio Screenshots Guide)

## Step 2: Generate Signed Bundle / APK

### 2.1: Access Build Menu
1. In Android Studio, click **"Build"** menu (at the top)
2. You should see a dropdown menu
3. Click on **"Generate Signed Bundle / APK"**

**Expected**: A dialog window opens titled "Generate Signed Bundle or APK"

---

### 2.2: Select APK Format
In the dialog you see two options:
- ☐ Android App Bundle (AAB)
- ☑ APK (THIS ONE - click it to select)

Click **"Next"**

---

### 2.3: Keystore Configuration Dialog
Now you see "Select keystore path" dialog

**Important**: This is the first time, so we need to create a new keystore

Look for: **"Create new..."** button (usually on the right side)

Click **"Create new..."**

---

## Step 3: Create New Keystore

### 3.1: Keystore Creation Form
A new dialog appears: "New Key Store"

Fill in these fields (copy-paste exact values):

```
Key store path:
C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\tuckpro.jks

Password:
Tp123456!

Confirm password:
Tp123456!

Key alias:
tuckpro_key

Key password:
Tp123456!

Validity (years):
25

Certificate:
├─ First and Last Name: TuckPro Admin
├─ Organizational Unit: Development
├─ Organization: TuckPro
├─ City or Locality: Your City
├─ State or Province: Your State
└─ Country Code: US
```

**Important Fields**:
- ✅ Key store path: **EXACT path shown above**
- ✅ Password: **Tp123456!**
- ✅ Key alias: **tuckpro_key**
- ✅ Validity: **25** (years)

---

### 3.2: Complete Keystore Creation
Click **"OK"** button

The dialog closes and you return to the signing configuration dialog.

---

## Step 4: Configure Signing

### 4.1: Verify Keystore is Selected
Back in "Generate Signed Bundle or APK" dialog:

You should see:
- ✓ Key store path: `...tuckpro.jks`
- ✓ Key alias: `tuckpro_key`
- ✓ Key store password: (filled)
- ✓ Key password: (filled)

If all fields show values, proceed to next step.

Click **"Next"**

---

### 4.2: Signing Configuration Complete
Dialog now shows:
- Module: app (selected)
- **Build Variants**: Select the dropdown
  - Look for: **"release"** option
  - Click to select it
  - You should see checkmark next to "release"

---

## Step 5: Build the APK

### 5.1: Start Build
Once "release" variant is selected:

Click **"Finish"** button

The build dialog closes and build starts.

---

### 5.2: Wait for Build to Complete
Watch the **bottom right** of Android Studio:

You should see:
```
Gradle build running...
Building...
Processing resources...
Assembling...
Signing APK...
```

This takes **2-7 minutes** depending on your computer.

**When complete**, you see:
```
Build completed successfully
APK created at: app/build/outputs/apk/release/app-release.apk
```

Or in the status bar at bottom: **"BUILD SUCCESSFUL"** (green text)

---

### 5.3: Verify Build Success
Look for:
- ✅ Green checkmark or "BUILD SUCCESSFUL" message
- ✅ No red error messages
- ✅ No "BUILD FAILED" text

If you see errors:
- Wait a moment (sometimes takes time to process)
- Check the "Build" tab at bottom
- Look for red error text

---

## Step 6: Locate Your APK

### 6.1: Find the APK File
Once build completes successfully:

The APK file is at:
```
C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\app\build\outputs\apk\release\app-release.apk
```

### 6.2: Verify File Exists
1. Open File Explorer
2. Navigate to: `C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\app\build\outputs\apk\release\`
3. You should see: **app-release.apk**
4. Right-click → Properties
5. File size should be: **10-20 MB** (usually around 15 MB)

If file exists and is 10+ MB: ✅ **SUCCESS!**

---

### 6.3: Optional: Quick Link
Right-click **app-release.apk** → "Copy as path"

This copies the full path:
```
C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\app\build\outputs\apk\release\app-release.apk
```

You can paste this anywhere for reference.

---

## Troubleshooting During Build

### "Build Failed" / Red Error Text
**Solution**:
1. File → Invalidate Caches → Invalidate and Restart
2. Wait for Android Studio to restart
3. Try Build again: **Build → Clean Project**
4. Then: **Build → Generate Signed Bundle / APK** again

### "Cannot find app-release.apk"
**Check**:
1. Did build actually complete? (look for "Build completed successfully")
2. Navigate to folder: `C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\app\build\outputs\apk\release\`
3. If folder doesn't exist, build didn't run. Try again.

### "Build stuck / taking too long"
**Wait**:
- First build can take 5-10 minutes
- Watch the "Build" tab at bottom for progress
- If truly stuck (no progress for 10+ min):
  - Click: Build → Stop (stop button)
  - File → Invalidate Caches → Restart
  - Try again

### Password Issues
**Re-create keystore**:
1. Build → Generate Signed Bundle / APK
2. Select APK → Next
3. Click "Create new..." again (use different path)
4. Example: `tuckpro_v2.jks`
5. Fill form with same password: `Tp123456!`

---

## Summary of What Happens

| Step | What You Do | What Happens | Time |
|------|-----------|-------------|------|
| 1 | Click Build menu | Menu appears | - |
| 2 | Generate Signed Bundle/APK | Dialog opens | - |
| 3 | Select APK | Format selected | - |
| 4 | Create new keystore | Keystore created | 1 min |
| 5 | Select release variant | Variant selected | - |
| 6 | Click Finish | Build starts | - |
| 7 | Wait | Building... | 5-7 min |
| 8 | Wait | Signing... | 1-2 min |
| 9 | Complete | APK ready! | - |

**Total time**: ~10 minutes

---

## After Build Complete

### Next Steps:
1. ✅ APK file created
2. ✅ Ready for testing
3. ✅ Ready to upload to GitHub

See: **GITHUB_SETUP_GUIDE.md** for uploading to GitHub Releases

---

## Important Information

### Keystore Details (SAVE THESE!)
```
File: C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\tuckpro.jks
Password: Tp123456!
Key alias: tuckpro_key
Key password: Tp123456!
```

**Why important?**
- Use same keystore for future updates
- Without it, you cannot create compatible versions
- Keep file safe and backed up

### APK Information
```
Name: app-release.apk
Location: C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\app\build\outputs\apk\release\
Size: Usually 12-18 MB
Version: 1.0.0 (from build.gradle.kts)
```

---

## Ready?

1. Go to Android Studio
2. Click: **Build** menu
3. Click: **Generate Signed Bundle / APK**
4. Follow the dialogs
5. Click through to build
6. Wait for completion
7. Find your APK!

**You've got this!** 🚀
