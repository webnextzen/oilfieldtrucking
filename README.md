# Oilfield Trucking AI Android
Java WebView project for https://oilfieldtrucking.ai. Package ai.oilfieldtrucking.app, version 1.0.0 (1), SDK 24–36.

## Build without Android Studio
Create a private GitHub repository, extract this archive and upload its contents (including hidden .github folder) at repository root. Push to main. Actions > Build Android > Run workflow. Download Debug APK from Artifacts. Gradle is provisioned by CI; no wrapper is included. Local builds require Gradle 8.11.1, JDK 17 and Android SDK 36.

## Release signing (Windows PowerShell)
For a NEW Play listing, generate a dedicated upload key using JDK keytool:
```
keytool -genkeypair -v -keystore oilfield-upload.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
[Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path 'oilfield-upload.jks'))) | Set-Clipboard
```
In GitHub Settings > Secrets and variables > Actions add KEYSTORE_BASE64 (clipboard), KEYSTORE_PASSWORD, KEY_ALIAS (upload), KEY_PASSWORD. Keep key and passwords securely backed up; never commit them. For existing Play listings use their registered upload key and exact package ID instead. Run workflow with signed_release enabled. Download signed release artifact. Upload AAB to internal testing, opt in, test, then submit production when eligible. Increment versionCode for subsequent uploads.

## Branding and limitations
Website logo could not be downloaded in the authoring environment. Included OT monogram is a temporary original placeholder, not the official logo. Replace all five mipmap PNGs with authorized website artwork at 48/72/96/144/192 pixels before publishing. Default launch screen uses the app icon and dark theme; no custom animated splash. External domains open outside the WebView; external OAuth/payment flows may require website-side return/deep-link integration. File picker supports documents/media, not a dedicated camera capture intent. Downloads use app-specific storage; blob downloads and cross-domain authenticated downloads are not implemented. No push notifications or native billing. Location and media permissions are prompted only for the trusted website. No custom JavaScript bridge. SSL errors use WebView default cancellation. No background location. Verify all website flows on real devices, including Android 16 insets, video, file selection, permissions, offline retry, login and payments. Audit digital subscriptions for Google Play billing requirements; verify privacy policy, Data safety, account deletion and website authorization before release. This source was not compiled or device-tested in the authoring environment. CI is the first build verification.
