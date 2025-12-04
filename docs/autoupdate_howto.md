# DocentApp Auto-Update Guide

This guide explains how to remotely update the DocentApp on deployed robots using GitHub Releases.

## Overview

The app checks GitHub for new releases and can download/install updates directly on the device. Users tap "Check Update" in the app, and if a newer version exists, they can download and install it.

**Repository**: `muntakson/DocentApp`

---

## Quick Start: Publishing an Update

### Step 1: Update Version Number

Edit `app/build.gradle.kts` and increment `versionName`:

```kotlin
defaultConfig {
    applicationId = "com.reeman.docent"
    minSdk = 26
    targetSdk = 34
    versionCode = 2          // Increment this too
    versionName = "1.1"      // Change from "1.0" to "1.1"
    ...
}
```

### Step 2: Build the APK

```bash
cd /var/www/seoheebot/DocentApp
./gradlew assembleDebug
```

The APK will be at: `app/build/outputs/apk/debug/app-debug.apk`

For release builds:
```bash
./gradlew assembleRelease
# APK at: app/build/outputs/apk/release/app-release.apk
```

### Step 3: Create GitHub Release

#### Option A: Using GitHub Web UI

1. Go to: https://github.com/muntakson/DocentApp/releases
2. Click **"Draft a new release"**
3. Fill in:
   - **Tag**: `v1.1` (must match versionName with "v" prefix)
   - **Title**: `v1.1` or descriptive name
   - **Description**: Release notes (shown to users)
4. Attach the APK file (drag & drop or click "Attach binaries")
5. Click **"Publish release"**

#### Option B: Using GitHub CLI

```bash
# Create tag
git tag v1.1
git push origin v1.1

# Create release with APK
gh release create v1.1 \
  ./app/build/outputs/apk/debug/app-debug.apk \
  --title "v1.1" \
  --notes "Bug fixes and improvements"
```

#### Option C: Using curl (API)

```bash
# Create release
curl -X POST \
  -H "Authorization: token ghp_YOUR_PAT_HERE" \
  -H "Accept: application/vnd.github.v3+json" \
  https://api.github.com/repos/muntakson/DocentApp/releases \
  -d '{"tag_name":"v1.1","name":"v1.1","body":"Release notes here"}'

# Then upload APK asset (get upload_url from response above)
```

---

## On the Robot/Device

### Checking for Updates

1. Open DocentApp
2. Go to **Dashboard** → **Comm** tab
3. Scroll down to **"OTA Update"** section
4. Tap **"Check Update"**

### If Update Available

- Version info and release notes are displayed
- Tap **"Download & Install"**
- Wait for download (progress bar shown)
- Android package installer opens automatically
- Tap **"Install"** to complete

### For Private Repositories

If your repo is private:

1. Expand **"GitHub Settings"** in the OTA Update section
2. Enter your GitHub Personal Access Token (PAT)
3. Tap **"Save"**

The PAT is stored locally on the device.

---

## Version Numbering

The app compares versions numerically:

| Current | GitHub Tag | Result |
|---------|------------|--------|
| 1.0     | v1.1       | Update available |
| 1.0     | v1.0       | Up to date |
| 1.1     | v1.0       | Up to date (no downgrade) |
| 1.0     | v2.0       | Update available |
| 1.0.0   | v1.0.1     | Update available |

**Tag format**: Must start with `v` (e.g., `v1.0`, `v1.1`, `v2.0.1`)

---

## GitHub Release Requirements

For the update to work, your release must have:

1. **Tag** starting with `v` followed by version number
2. **APK file** attached as a release asset
3. APK filename must end with `.apk`

Example valid release:
```
Tag: v1.1
Assets:
  - app-debug.apk (application/vnd.android.package-archive)
```

---

## Creating a GitHub Personal Access Token (PAT)

Required for private repositories:

1. Go to: https://github.com/settings/tokens
2. Click **"Generate new token (classic)"**
3. Set:
   - **Note**: "DocentApp Updates"
   - **Expiration**: Choose appropriate duration
   - **Scopes**: Check `repo` (for private repos)
4. Click **"Generate token"**
5. Copy the token (starts with `ghp_`)

---

## Automation Script

Create this script to automate releases:

```bash
#!/bin/bash
# release.sh - Automated release script

VERSION=$1
if [ -z "$VERSION" ]; then
    echo "Usage: ./release.sh 1.1"
    exit 1
fi

# Update version in build.gradle.kts
sed -i "s/versionName = \".*\"/versionName = \"$VERSION\"/" app/build.gradle.kts

# Build APK
./gradlew assembleDebug

# Create git tag
git add app/build.gradle.kts
git commit -m "Bump version to $VERSION"
git tag "v$VERSION"
git push origin main
git push origin "v$VERSION"

# Create GitHub release
gh release create "v$VERSION" \
  ./app/build/outputs/apk/debug/app-debug.apk \
  --title "v$VERSION" \
  --notes "Version $VERSION release"

echo "Released v$VERSION!"
```

Usage:
```bash
chmod +x release.sh
./release.sh 1.2
```

---

## Troubleshooting

### "GitHub API error: 404"
- Repository doesn't exist or is private without valid PAT
- Check repo name in `UpdateManager.kt`: `muntakson/DocentApp`

### "No update available" but there should be
- Ensure tag starts with `v` (e.g., `v1.1` not `1.1`)
- Check that new version > current version
- Verify APK is attached to the release

### Download fails
- Check internet connection on device
- For private repos, ensure PAT has `repo` scope
- Check APK file size matches expected

### Install fails
- Ensure `REQUEST_INSTALL_PACKAGES` permission is granted
- On some devices, enable "Install from unknown sources" for DocentApp
- Check device storage space

### "Install blocked"
- Go to device Settings → Security → Install unknown apps
- Enable for DocentApp

---

## Security Notes

1. **PAT Storage**: The GitHub PAT is stored in SharedPreferences on device (not encrypted). Consider using Android Keystore for production.

2. **APK Signing**: For production, use signed release APKs with the same signing key.

3. **HTTPS**: All GitHub API calls use HTTPS.

4. **Verification**: Android verifies APK signature before installation.

---

## Technical Details

### Files Involved

| File | Purpose |
|------|---------|
| `comm/UpdateManager.kt` | GitHub API client, download logic |
| `data/States.kt` | `UpdateState` data class |
| `viewmodel/AppViewModel.kt` | Update functions |
| `ui/dashboard/DashboardScreen.kt` | UI in Comm tab |
| `res/xml/file_paths.xml` | FileProvider configuration |
| `AndroidManifest.xml` | Permissions and FileProvider |

### API Endpoint

```
GET https://api.github.com/repos/muntakson/DocentApp/releases/latest
```

### Download Location

APK is downloaded to: `/storage/emulated/0/Android/data/com.reeman.docent/files/update.apk`

---

## Changing Repository

To use a different GitHub repository, edit `UpdateManager.kt`:

```kotlin
companion object {
    const val GITHUB_OWNER = "your-username"
    const val GITHUB_REPO = "your-repo-name"
}
```

Rebuild and deploy the app with the new configuration.

---

## Checklist for Each Release

- [ ] Increment `versionCode` in build.gradle.kts
- [ ] Update `versionName` in build.gradle.kts
- [ ] Build APK (`./gradlew assembleDebug` or `assembleRelease`)
- [ ] Test APK locally if possible
- [ ] Create GitHub tag with `v` prefix (e.g., `v1.2`)
- [ ] Create GitHub release
- [ ] Attach APK file to release
- [ ] Add release notes
- [ ] Publish release
- [ ] Verify on a test device
