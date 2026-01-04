# Aura Stylist - Android App

Native Android shell for the Aura Stylist web application. This app wraps the React-based web app in a WebView container with native Android features including splash screen, permissions management, and JavaScript bridge.

## 📱 Overview

Aura Stylist is an AI-powered fashion assistant that provides personalized styling recommendations, outfit visualization, voice consultations, and weekly outfit planning. This Android app provides a native mobile experience while keeping the core logic in the web application.

## 🏗️ Architecture

- **Web App Repository**: [v0-aura-stylist-agent](../v0-aura-stylist-agent)
- **Android Shell**: This repository
- **Pattern**: WebView container with native permissions and JavaScript bridge

### Components

- **SplashActivity**: Launch screen with branding
- **MainActivity**: WebView container with full-screen app
- **CustomWebViewClient**: Handles page loading, errors, and navigation
- **CustomWebChromeClient**: Manages permissions (camera, mic, location) and file uploads
- **PermissionManager**: Runtime permission handling
- **JavaScriptInterface**: Native-to-web communication bridge

## 🚀 Getting Started

### Prerequisites

- **Android Studio**: Hedgehog (2023.1.1) or newer
- **JDK**: 11 or newer
- **Android SDK**: API 24+ (Android 7.0+)
- **Gradle**: 8.9+ (included in wrapper)

### Installation

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd aura-stylist-android
   ```

2. **Open in Android Studio**:
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned directory
   - Wait for Gradle sync to complete

3. **Run the app**:
   - Connect an Android device or start an emulator
   - Click the "Run" button (green triangle) or press `Shift + F10`
   - Select your device/emulator from the list

## 🔧 Configuration

### Build Variants

The app has three build variants with different web app URLs:

| Variant   | URL                                      | Purpose                    |
|-----------|------------------------------------------|----------------------------|
| `debug`   | `http://10.0.2.2:3000`                  | Local development          |
| `staging` | `https://staging.aura-stylist.vercel.app` | Staging/testing           |
| `release` | `https://v0-aura-stylist-agent.vercel.app` | Production                |

To change build variant in Android Studio:
- Go to **Build > Select Build Variant**
- Choose `debug`, `staging`, or `release`

### Web App URLs

Edit URLs in `app/build.gradle.kts`:

```kotlin
buildConfigField("String", "WEB_URL_DEV", "\"http://10.0.2.2:3000\"")
buildConfigField("String", "WEB_URL_STAGING", "\"https://staging.aura-stylist.vercel.app\"")
buildConfigField("String", "WEB_URL_PROD", "\"https://v0-aura-stylist-agent.vercel.app\"")
```

**Note**: For physical devices in development, replace `10.0.2.2` with your computer's local IP address (e.g., `192.168.1.100:3000`).

## 🔐 Permissions

The app requests the following permissions:

| Permission       | Purpose                                          | Required |
|------------------|--------------------------------------------------|----------|
| **Camera**       | Outfit visualization ("Fit Check" feature)       | Yes      |
| **Microphone**   | Voice consultation                               | Yes      |
| **Location**     | Weather-based styling & nearby stores            | Yes      |
| **Storage**      | Saving outfit photos                             | No       |
| **Internet**     | Loading web app and API calls                    | Yes      |

All permissions are handled with proper rationale dialogs and fallback to settings if denied.

## 🌉 JavaScript Bridge

The app exposes a JavaScript interface for native-to-web communication:

```javascript
// Check if running in Android WebView
if (window.AndroidInterface) {

  // Get app version
  const version = window.AndroidInterface.getNativeVersion(); // "1.0.0"

  // Share content
  window.AndroidInterface.shareContent("Check out my outfit!", imageUrl);

  // Save image to gallery
  window.AndroidInterface.saveToGallery(base64Image, "outfit.jpg");

  // Check permission status
  const hasCameraPermission = window.AndroidInterface.checkPermission("camera");

  // Request permission
  window.AndroidInterface.requestPermission("location");

  // Show toast
  window.AndroidInterface.showToast("Image saved!");

  // Get device info
  const deviceInfo = window.AndroidInterface.getDeviceInfo();
  // Returns JSON: { platform, osVersion, apiLevel, manufacturer, model, appVersion }
}
```

### Detecting WebView in Web App

Add to your web app (e.g., in `App.tsx` or a utility file):

```typescript
const isAndroidWebView = () => {
  const ua = navigator.userAgent.toLowerCase();
  return ua.includes('aurastylist') ||
         window.AndroidInterface !== undefined;
};

// Usage
if (isAndroidWebView()) {
  // Use native features
  window.AndroidInterface?.shareContent(...);
} else {
  // Use web fallback (e.g., Web Share API)
  navigator.share(...);
}
```

## 📦 Building for Release

### Generate Signed APK/AAB

1. **Create a keystore** (first time only):
   ```bash
   keytool -genkey -v -keystore aura-stylist.keystore \
     -alias aura-stylist -keyalg RSA -keysize 2048 -validity 10000
   ```

2. **Configure signing** in `app/build.gradle.kts`:
   ```kotlin
   android {
       signingConfigs {
           create("release") {
               storeFile = file("../aura-stylist.keystore")
               storePassword = System.getenv("KEYSTORE_PASSWORD")
               keyAlias = "aura-stylist"
               keyPassword = System.getenv("KEY_PASSWORD")
           }
       }

       buildTypes {
           release {
               signingConfig = signingConfigs.getByName("release")
               // ...
           }
       }
   }
   ```

3. **Build the release version**:
   ```bash
   # APK
   ./gradlew assembleRelease

   # AAB (for Play Store)
   ./gradlew bundleRelease
   ```

4. **Find the output**:
   - APK: `app/build/outputs/apk/release/app-release.apk`
   - AAB: `app/build/outputs/bundle/release/app-release.aab`

## 🧪 Testing

### Run on Emulator

1. Create an emulator in Android Studio:
   - **Tools > Device Manager**
   - Click "Create Device"
   - Select a device (e.g., Pixel 5)
   - Select a system image (API 24+)
   - Finish and launch

2. Run the app (see "Getting Started" above)

### Run on Physical Device

1. **Enable Developer Options** on your Android device:
   - Go to **Settings > About Phone**
   - Tap "Build Number" 7 times
   - Go back to **Settings > Developer Options**
   - Enable "USB Debugging"

2. **Connect via USB** and run the app

### Test Permissions

- Camera: Navigate to "Visualize" tab
- Microphone: Navigate to "Voice" tab
- Location: Check weather on "Stylist" tab or "Stores" tab

## 🛠️ Development

### Project Structure

```
aura-stylist-android/
├── app/
│   ├── src/main/
│   │   ├── java/com/aura/stylist/
│   │   │   ├── MainActivity.kt              # Main WebView activity
│   │   │   ├── SplashActivity.kt            # Splash screen
│   │   │   ├── CustomWebViewClient.kt       # WebView client
│   │   │   ├── CustomWebChromeClient.kt     # Chrome client (permissions)
│   │   │   ├── JavaScriptInterface.kt       # JS bridge
│   │   │   └── PermissionManager.kt         # Permission handling
│   │   ├── res/                             # Resources (layouts, strings, etc.)
│   │   └── AndroidManifest.xml              # App manifest
│   ├── build.gradle.kts                     # App-level build config
│   └── proguard-rules.pro                   # ProGuard rules
├── gradle/                                   # Gradle wrapper
├── config/                                   # Configuration files
│   ├── app-config.json                      # App settings
│   └── web-url.properties                   # Web URLs
├── build.gradle.kts                         # Project-level build config
├── settings.gradle.kts                      # Gradle settings
└── README.md                                # This file
```

### Debugging

#### WebView Debugging

1. Enable WebView debugging in `MainActivity.kt`:
   ```kotlin
   if (BuildConfig.DEBUG) {
       WebView.setWebContentsDebuggingEnabled(true)
   }
   ```

2. Open Chrome on your computer:
   - Navigate to `chrome://inspect`
   - Select your device
   - Click "Inspect" on the WebView

#### Logcat

View logs in Android Studio:
- **View > Tool Windows > Logcat**
- Filter by package: `com.aura.stylist`
- Filter by tag: `WebView`

### Common Issues

#### Issue: "ERR_CONNECTION_REFUSED" in debug mode

**Solution**: Make sure the web app is running locally on port 3000:
```bash
cd ../v0-aura-stylist-agent
npm run dev
```

For physical devices, update the URL in `build.gradle.kts` to your computer's IP:
```kotlin
buildConfigField("String", "WEB_URL_DEV", "\"http://192.168.1.100:3000\"")
```

#### Issue: Permissions not working

**Solution**: Check that:
1. Permissions are declared in `AndroidManifest.xml`
2. Runtime permissions are requested in `PermissionManager.kt`
3. Web app is using HTTPS (required for camera/mic in WebView)

#### Issue: JavaScript interface not available

**Solution**: Ensure JavaScript is enabled and interface is added:
```kotlin
webView.settings.javaScriptEnabled = true
webView.addJavascriptInterface(AndroidJavaScriptInterface(...), "AndroidInterface")
```

## 📄 License

This project follows the same license as the main web application.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/my-feature`
3. Commit changes: `git commit -am 'Add my feature'`
4. Push to branch: `git push origin feature/my-feature`
5. Submit a pull request

## 📞 Support

For issues or questions:
- **Web App Issues**: See main [v0-aura-stylist-agent](../v0-aura-stylist-agent) repository
- **Android Issues**: Create an issue in this repository
- **Email**: support@aurastylist.com

## 🔗 Related

- **Web App**: [v0-aura-stylist-agent](../v0-aura-stylist-agent)
- **iOS App**: Coming soon

---

Built with ❤️ by the Aura Stylist team
