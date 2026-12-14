# Step-by-Step: Build APK & Upload to GitHub

## Part 1: Build Release APK in Android Studio

### Step 1.1: Open Android Studio
1. Launch Android Studio
2. Click **"Open"** or **File → Open**
3. Navigate to: `C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER`
4. Select the folder and click **"Open as Project"**

### Step 1.2: Wait for Gradle Sync
- Wait for the bottom right to show "Gradle sync finished"
- This may take 2-5 minutes on first open
- Don't proceed until sync is complete

### Step 1.3: Generate Signed APK
1. Click **"Build"** menu at top
2. Click **"Generate Signed Bundle / APK"**
3. A dialog appears:
   - Select **"APK"** (NOT "Android App Bundle")
   - Click **"Next"**

### Step 1.4: Create Keystore
1. Click **"Create new..."** button
2. Fill in the form:
   - **Key store path**: 
     ```
     C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\tuckpro.jks
     ```
   - **Password**: Create a strong one (e.g., `TuckPro@2026!`)
   - **Confirm Password**: Repeat the same password
   - **Key alias**: `tuckpro_key`
   - **Key password**: Use the same as above
   - **Validity (years)**: `25`
   - **First and Last Name**: `TuckPro`
   - **Organizational Unit**: `Business`
   - **Organization**: `TuckPro`
   - **City**: Your city
   - **State**: Your state
   - **Country Code**: `US` (or your country)
3. Click **"OK"**

**IMPORTANT: Save your password somewhere safe! You need it for future updates.**

### Step 1.5: Select Build Variant
1. **Build Variants** dropdown: Select **"release"**
2. **Signature versions**: Keep as is (defaults)
3. Click **"Finish"**

### Step 1.6: Wait for Build
- Android Studio builds the APK
- Progress shows at bottom right
- Takes 2-5 minutes
- When done, you see: "Build completed successfully"

### Step 1.7: Locate APK
The APK is created at:
```
C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\app\build\outputs\apk\release\app-release.apk
```

**Copy this path, you'll need it soon!**

---

## Part 2: Create GitHub Account (Free)

### Step 2.1: Sign Up
1. Go to: **https://github.com/signup**
2. Enter your email
3. Create password (strong one)
4. Enter username (e.g., `tuckpro-releases`)
5. Click **"Create account"**
6. Verify email (GitHub will send email)

### Step 2.2: Verify Email
1. Check your email
2. Click **"Verify email address"** link
3. GitHub confirms

### Step 2.3: Create New Repository
1. After verification, go to: **https://github.com/new**
2. Or click: **"+"** icon (top right) → **"New repository"**
3. Fill in:
   - **Repository name**: `tuckpro-releases`
   - **Description**: `TuckPro Business Manager - Direct Distribution`
   - **Public** (selected by default)
   - **Initialize with README**: Check this box
   - Click **"Create repository"**

4. You now have: `https://github.com/YOUR-USERNAME/tuckpro-releases`

---

## Part 3: Upload APK to GitHub Releases

### Step 3.1: Create a Release
1. Go to your repository: `https://github.com/YOUR-USERNAME/tuckpro-releases`
2. On the right side, click **"Releases"** or **"Create a release"**
3. Click **"Create a new release"** or **"Draft a new release"** button

### Step 3.2: Fill Release Details
1. **Tag version**: `v1.0.0` (version number)
2. **Release title**: `TuckPro Business Manager v1.0.0 - Initial Release`
3. **Describe this release** (Release Notes):
   ```
   # TuckPro Business Manager v1.0.0

   Initial Release - Phase 8 Complete

   ## Features
   - Owner Dashboard with financial metrics
   - Employee Dashboard with restricted view
   - Sales Reports with filtering
   - Inventory Reports
   - Low-Stock Management Screen
   - CSV Export functionality
   - 100% Offline Operation

   ## Requirements
   - Android 8.0 or higher (API 26+)
   - 50MB free storage
   - Screen size: 4.5" minimum

   ## Installation
   1. Download app-release.apk
   2. Enable "Install from unknown sources" in Settings
   3. Open APK and click Install
   4. Create PIN on first launch (4 digits)

   ## Support
   - Email: support@example.com
   - For issues or feature requests, contact support
   ```

### Step 3.3: Attach APK File
1. Scroll down to **"Attach binaries by dropping them here"** section
2. **Drag and drop** `app-release.apk` from:
   ```
   C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\app\build\outputs\apk\release\app-release.apk
   ```
3. Or click to browse and select the file
4. Wait for upload (shows progress)

**File size**: Usually 10-20MB
**Upload time**: 1-5 minutes depending on internet

### Step 3.4: Publish Release
1. At bottom, click **"Publish release"** button
2. GitHub creates the release
3. You see confirmation: "Release v1.0.0 published"

---

## Part 4: Share the Download Link

### Step 4.1: Get the Release URL
1. After publishing, you're on the release page
2. URL looks like:
   ```
   https://github.com/YOUR-USERNAME/tuckpro-releases/releases/tag/v1.0.0
   ```

### Step 4.2: Share with Users
Send this link to customers:
```
Download TuckPro Business Manager:
https://github.com/YOUR-USERNAME/tuckpro-releases/releases/tag/v1.0.0

Installation instructions:
1. Download app-release.apk
2. Enable unknown sources in Settings
3. Open APK and install
4. Set 4-digit PIN on first launch
```

### Step 4.3: Direct Download Link
Users can also download directly by right-clicking on the APK file in the release and selecting **"Save link as..."**

---

## Part 5: Future Updates

### For Version 1.0.1:
1. Make changes in Android Studio
2. Build new APK: **Build → Generate Signed Bundle / APK**
3. Use **same keystore** (tuckpro.jks) and password
4. Go to GitHub releases: **"Draft a new release"**
5. Tag: `v1.0.1`
6. Attach new APK
7. Publish

**Important**: Always use the same keystore file for all updates!

---

## Troubleshooting

### "Build failed" in Android Studio
- File → Invalidate Caches → Invalidate and Restart
- Wait for Gradle sync to complete
- Try Build → Clean Project first

### "Cannot find APK file"
- Check: `C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER\app\build\outputs\apk\release\`
- Build again if file not there

### "GitHub upload slow"
- Check internet connection
- Try again later
- Large files (>20MB) take longer

### "Users can't install APK"
- Ensure they enable "Install from unknown sources"
- Instructions vary by Android version
- Provide Android version-specific steps

### "APK corrupted during download"
- GitHub auto-verifies checksums
- If still issue, re-upload new release

---

## Verification Checklist

- [ ] Android Studio project opens without errors
- [ ] Gradle sync completes
- [ ] APK builds successfully
- [ ] APK file exists at build/outputs/apk/release/
- [ ] GitHub account created
- [ ] Repository created
- [ ] Release created with version tag
- [ ] APK uploaded to release
- [ ] Release published
- [ ] Download link works
- [ ] Link shared with users

---

## Example URLs

**Your Repository:**
```
https://github.com/YOUR-USERNAME/tuckpro-releases
```

**Your Release:**
```
https://github.com/YOUR-USERNAME/tuckpro-releases/releases/tag/v1.0.0
```

**Direct APK Download:**
```
https://github.com/YOUR-USERNAME/tuckpro-releases/releases/download/v1.0.0/app-release.apk
```

---

## Support

If you get stuck:
1. Check GitHub Help: https://docs.github.com/en/repositories/releasing-projects-on-github
2. Android Studio Help: https://developer.android.com/studio/build
3. Contact your tech support

---

**Next Steps After Sharing:**
1. Monitor download count on GitHub
2. Collect user feedback
3. Plan Phase 9 updates
4. Create new releases as needed

**Ready to distribute!** 🚀
