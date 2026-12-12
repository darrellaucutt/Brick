# 🧱 Brick your Apps

**Brick your Apps** is an Android focus and digital wellbeing application designed to eliminate distractions by temporarily restricting ("bricking") selected apps on your phone.

---

## 📱 Features

* **App Selection List:** View and manage installed applications on your device using a simple toggle interface.
* **Instant Accessibility Blocker:** Leverages a background `AccessibilityService` (`AppBlockerAccessibilityService`) to detect when a blocked app enters the foreground and instantly redirects the user back to the Home screen (`GLOBAL_ACTION_HOME`).
* **Blocker Intent Notification:** Launches `MainActivity` with a blocker intent tag when a restricted app is blocked.
* **Database Purge & Refresh:** Dynamically query installed launcher applications on the device and update Room database persistence.
* **Reactive Persistence:** Built on **Room Database**, Kotlin `Flow`, and the **Repository Pattern** to keep UI and background service states seamlessly synchronized.
* **Custom Brick & Mortar Theme:** Designed with a custom Jetpack Compose Material 3 color palette evoking red clay bricks and mortar.

---

## 🛠 Tech Stack & Architecture

* **UI Layer:** [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3 design system.
* **Architecture:** MVVM (Model-View-ViewModel) + Repository Pattern.
* **Local Storage:** [Room Database](https://developer.android.com/training/data-storage/room) powered by [KSP](https://kotlinlang.org/docs/ksp-overview.html).
* **Asynchronous & Reactive Programming:** Kotlin Coroutines & `StateFlow`.
* **Background System Integration:** Android `AccessibilityService`.

---

## 🔒 Permissions & Security

| Permission | Description |
| :--- | :--- |
| `BIND_ACCESSIBILITY_SERVICE` | Required by `AppBlockerAccessibilityService` to detect foreground window state changes (`TYPE_WINDOW_STATE_CHANGED`) and execute `GLOBAL_ACTION_HOME`. |
| `QUERY_ALL_PACKAGES` | Allows querying installed user-facing launcher applications to populate the block list. |
| `SYSTEM_ALERT_WINDOW` | Enables drawing over other apps if overlay blocking mode is active. |

---

## 🚀 Getting Started

### Prerequisites
* **Android Studio** (2024+ recommended)
* **JDK 17 or 21**
* **Android Device or Emulator** running Android 7.0 (API 24) or higher

### Building the Project
1. Clone the repository.
2. Open the project in Android Studio.
3. Sync Gradle and build the app:
   ```bash
   ./gradlew assembleDebug
   ```

### Enabling Accessibility Service on Device
1. Launch the **Brick your Apps** application.
2. On first launch, the app prompts to open **Settings > Accessibility**.
3. Select **Brick Your Apps** from the list of downloaded services and turn it **ON**.
4. Select the apps you want to brick and turn focus mode on!
