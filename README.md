# 🛑 DoomscrollDictator (Version 1.0)

A hardcore, bare-metal Android accessibility service designed to forcibly cure doomscrolling. 

Unlike standard digital wellbeing apps that offer easily-bypassed "snooze" buttons or gentle reminders, DoomscrollDictator runs completely in the background. Once your daily allowance is depleted, it physically forces your phone to press the Home button, instantly ejecting you from the app. 

## ✨ Features

* **Zero-Mercy Enforcement:** Simulates a system-level Home button press when the timer runs out. No bypasses, no "5 more minutes" prompts.
* **The "Scalpel" YouTube Scanner:** Doesn't just block YouTube entirely. It actively reads the screen UI elements in real-time to allow long-form educational videos, but instantly starts ticking the timer if it detects the "YouTube Shorts" UI.
* **Ironclad Memory:** Usage time is written directly to the device's SharedPreferences. Rebooting the phone or force-closing the app will not reset the timer.
* **Automatic Midnight Reset:** Detects date changes and automatically resets the user's allowance to zero at 12:00 AM.
* **Invisible Operation:** Runs silently as a background service without a traditional front-end User Interface (UI).

## 🎯 Current Hit List
* Snapchat (`com.snapchat.android`)
* Pinterest (`com.pinterest`)
* YouTube Shorts (Screen-scraping UI detection)

## ⚙️ How It Works
The app leverages Android's `AccessibilityService` API to monitor `TYPE_WINDOW_STATE_CHANGED` events. 
1. When a target package is opened, it calculates the remaining time from local storage.
2. It plants a `Runnable` time bomb via an OS `Handler`.
3. If the user exits the app before the timer runs out, the bomb is defused and the spent time is saved.
4. If the timer hits zero, it triggers `performGlobalAction(GLOBAL_ACTION_HOME)`.

## 🚀 Installation & Setup
Because this is a powerful system-level tool, it cannot be installed like a normal app from the Play Store.

1. Clone this repository and open it in **Android Studio**.
2. Connect your Android device via USB debugging and hit **Run**.
3. Once installed on your phone, go to **Settings** $\rightarrow$ **Accessibility** $\rightarrow$ **Downloaded Apps** (or Installed Services).
4. Find **DoomscrollDictator** and toggle it **ON**.

*Note: Whenever you push a code update from Android Studio, the OS will automatically disable the accessibility service for security reasons. You must manually toggle it back on.*

## 🗺️ Roadmap (Season 2)
* **Phase 1:** Build a front-end UI (`MainActivity`) to allow users to customize their daily time limit directly on the phone.
* **Phase 2:** Implement an "Emergency Math Override" that forces the user to solve complex arithmetic to earn an extra 5 minutes.
