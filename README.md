# Cloud Downloader Android app

This Android app is a lightweight WebView client for the Cloud Downloader running on your Ubuntu server.

## Build an installable APK with GitHub Actions

1. Create a new GitHub repository, for example `cloud-downloader-android`.
2. Upload the contents of this project ZIP to the repository (upload the files inside the folder, not the ZIP itself).
3. Open the repository's **Actions** tab.
4. Select **Build Cloud Downloader APK** and click **Run workflow**, or push to the `main` branch.
5. Open the completed workflow run and download the artifact named **Cloud-Downloader-debug-apk**.
6. Extract the artifact ZIP. Install `app-debug.apk` on your Android phone. If Android asks, allow installation from that browser/file manager.

## First launch

The app asks for your HTTPS server URL. Enter your Cloudflare address with `/downloader/` at the end, for example:

`https://YOUR-CLOUDFLARE-HOST.trycloudflare.com/downloader/`

The app remembers the address. If your Cloudflare Quick Tunnel URL changes, tap **Server** in the top bar and update it.

## Security notes

- Use the HTTPS Cloudflare URL, not your server's private IP.
- The Downloader PIN is entered in the existing web page; this app does not hard-code or store it.
- Anyone who has the tunnel URL still needs the Downloader PIN.
- This is a debug-signed APK produced by GitHub Actions, suitable for personal installation. A production release would need your own signing key.
