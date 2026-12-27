# StreamList Android APK (Built-In Ad & Popup Blocker)

Native Android WebView wrapper around your live **`https://yards-c0c3e.web.app`** app — keeping the exact same live Google Sheet sync, refresh rate (30s / 15s / 1m / 5m), and dark UI, while blocking third-party ads, pop-unders, scam popups, and redirects at the network layer.

## What's Blocked Automatically
- `playsza.st/js/bootstrap.min.js` (`aclib.runPop` pop-under / fake "Deletion Starting" scam popup script)
- `musikazblai.org` (AliExpress banner ads)
- `procdncache.com` (back-button redirect hijacks)
- `chatango.com` (`crichd-to.chatango.com` chat redirects & widget)
- `histats.com` (trackers) & common pop-under / banner ad networks
- All JS `window.open()` popups (`onCreateWindow` returns `false`) and external redirects

## Build the `.apk` (Free — No Android Studio Needed)
1. Push this `streamlist-android` folder to a new GitHub repository.
2. Open the **Actions** tab → click **Build StreamList APK** → **Run workflow**.
3. When it finishes (~2 minutes), download **`StreamList-debug-apk`** (`app-debug.apk`), transfer it to your phone, and tap to install.

## Or Build Locally (If You Have Android Studio)
1. Open `g:\My Drive\Google Antigravity\streamlist-android` in Android Studio.
2. Wait for Gradle sync, then click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
