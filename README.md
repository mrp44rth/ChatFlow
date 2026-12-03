<div align="center">

# 💬 Chat Admin Panel

**A sleek, edge-to-edge Android client built with Kotlin and Jetpack Compose for seamless mobile chat administration.**

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-0F9D58?style=for-the-badge)](https://apilevels.com/)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-1A73E8?style=for-the-badge)](https://apilevels.com/)

<br />

[Features](#-features) •
[Architecture](#-architecture) •
[Tech Stack](#-tech-stack) •
[Getting Started](#-getting-started) •
[Customization](#-customization) •
[Testing](#-testing)

</div>

---

## ✨ Overview

**Chat Admin Panel** delivers a distraction-free, native-feeling Android experience wrapped around your web-based chat administration dashboard. Designed with modern **Jetpack Compose** and **Edge-to-Edge** window inset handling, it eliminates clunky browser chrome while preserving full mobile responsiveness, smart keyboard resizing for chat inputs, file uploads, and smooth system navigation.

---

## 🚀 Features

| Feature | Description |
| :--- | :--- |
| 🖥️ **Pure Web Body Experience** | Zero clutter — removes address bars, toolbars, and overlays so 100% of the viewport is dedicated to the admin workspace. |
| ⌨️ **Smart Keyboard (IME) Insets** | Uses `WindowInsets.safeDrawing` alongside `adjustResize` so the viewport smoothly shrinks when typing, keeping the message input bar docked directly above the soft keyboard. |
| 📱 **Edge-to-Edge & Safe Area Protection** | Respects Android status bars, display cutouts, 3-button navigation bars, and gesture bars without overlapping or clipping content. |
| 🔙 **Native Back Navigation** | Automatically navigates backward through panel history or exits fullscreen media, while handing control cleanly back to Android at the root screen. |
| 📎 **File Upload & Media Support** | Built-in `WebChromeClient` file chooser (`<input type="file">`) and fullscreen custom video view support. |
| 📊 **Minimalist Progress Indicator** | Ultra-thin `2.5dp` animated hairline `LinearProgressIndicator` at the top edge that fades out seamlessly once loading finishes. |
| 🍪 **Persistent Sessions & Cookies** | First-party and third-party cookie persistence, DOM storage, and database caching enabled out of the box so admin sessions stay signed in. |
| 🔗 **External Scheme Handling** | Cleanly delegates `tel:`, `mailto:`, `sms:`, and deep-link intents to native Android apps. |

---

## 🏗️ Architecture

```mermaid
flowchart TD
    A[MainActivity<br/>enableEdgeToEdge] --> B[BrowserScreen<br/>Jetpack Compose]
    B --> C[WindowInsets.safeDrawing<br/>Status Bar • Nav Bar • Soft Keyboard IME]
    B --> D[Hairline Progress Indicator<br/>AnimatedVisibility]
    B --> E[BackHandler<br/>History & Fullscreen Media]
    C --> F[AndroidView<br/>Configured WebView]
    F --> G[WebViewClient<br/>Navigation • Schemes • SSL]
    F --> H[WebChromeClient<br/>Progress • File Picker • Fullscreen Video]
```

---

## 🛠️ Tech Stack

- **Language:** [Kotlin 2.2.10](https://kotlinlang.org/)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) with [Material Design 3](https://m3.material.io/)
- **Build System:** Gradle Kotlin DSL (`AGP 9.1.1`, Version Catalog via `gradle/libs.versions.toml`)
- **Web Engine:** Android `WebView` with responsive mobile viewport, JS, DOM storage, and `CookieManager`
- **Testing:** [JUnit 4](https://junit.org/junit4/) & [Robolectric](https://robolectric.org/) for fast local JVM verification
- **JDK Compatibility:** Java 11

---

## 📂 Project Structure

```text
Chat Admin Panel/
├── app/
│   ├── build.gradle.kts                     # Module Gradle config & dependencies
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml          # Permissions, soft input mode & launcher config
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt          # Edge-to-edge entry point
│       │   │   ├── browser/
│       │   │   │   └── BrowserScreen.kt     # Core WebView, IME insets, file chooser & back stack
│       │   │   └── ui/theme/
│       │   │       ├── Color.kt             # Material 3 color palette
│       │   │       ├── Theme.kt             # Dynamic & static M3 theme
│       │   │       └── Type.kt              # App typography definitions
│       │   └── res/
│       │       ├── mipmap-anydpi-v26/       # Adaptive launcher icons
│       │       ├── values/strings.xml       # App name ("Chat Admin Panel")
│       │       └── xml/
│       │           └── network_security_config.xml
│       └── test/java/com/example/
│           └── ExampleRobolectricTest.kt    # Robolectric unit tests
├── gradle/
│   └── libs.versions.toml                   # Centralized dependency version catalog
├── build.gradle.kts                         # Root project Gradle config
└── settings.gradle.kts                      # Project name & module includes
```

---

## ⚙️ Getting Started

### Prerequisites

- **Android Studio** (Ladybug / Meerkat or newer recommended)
- **JDK 11+**
- **Android SDK 36** (Min SDK 24 / Android 7.0+)

### Installation & Build

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/<your-repo-name>.git
   cd <your-repo-name>
   ```

2. **Open in Android Studio**
   - Launch Android Studio and choose **Open**.
   - Select the cloned project directory and allow Gradle to sync.

3. **Build a Debug APK from the command line**
   ```bash
   ./gradlew :app:assembleDebug
   ```
   The generated APK will be located at:
   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```

4. **Build a Release APK**
   Provide signing credentials via environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) and run:
   ```bash
   ./gradlew :app:assembleRelease
   ```

---

## 🎨 Customization

### Change the Target Panel URL
Update the `TARGET_URL` constant in `app/src/main/java/com/example/browser/BrowserScreen.kt`:

```kotlin
const val TARGET_URL = "https://your-panel-domain.example/"
```

### Change the App Name
Update `app/src/main/res/values/strings.xml` and `settings.gradle.kts`:

```xml
<resources>
    <string name="app_name">Chat Admin Panel</string>
</resources>
```

### Network & Security Settings
Cleartext and certificate trust behavior can be adjusted in:
- `app/src/main/res/xml/network_security_config.xml`
- `onReceivedSslError` inside `BrowserScreen.kt` *(for production environments with valid CA certificates, tighten SSL handling to reject untrusted certificates).*

---

## 🧪 Testing

Run the local JVM and Robolectric unit test suite without needing an emulator:

```bash
./gradlew :app:testDebugUnitTest
```

---

## 🔐 Permissions

| Permission | Purpose |
| :--- | :--- |
| `android.permission.INTERNET` | Loads the remote Chat Admin Panel and handles real-time messaging traffic. |
| `android.permission.ACCESS_NETWORK_STATE` | Enables network connectivity awareness for reliable loading. |

---

## 🤝 Contributing

Contributions, issues, and feature requests are welcome!

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-improvement`)
3. Commit your changes (`git commit -m "Add amazing improvement"`)
4. Push to the branch (`git push origin feature/amazing-improvement`)
5. Open a Pull Request

---

## 📄 License

This project is open source. Add a `LICENSE` file (such as [MIT](https://choosealicense.com/licenses/mit/)) to specify your preferred licensing terms.

---

<div align="center">
  <sub>Built with ❤️ using Kotlin & Jetpack Compose</sub>
</div>
