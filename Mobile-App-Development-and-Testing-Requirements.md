# Android App on Windows — Beginner Technical Guide (Personal Projects)

**Your setup:** Windows PC → build an **Android app** only.

This guide skips project-management methodology. It covers what to install, which programming language to use, how code becomes an app on your phone, and how to test that it works.

---

## Table of Contents

1. [What You Are Actually Building](#1-what-you-are-actually-building)
2. [Recommended Stack for You (Windows + Android)](#2-recommended-stack-for-you-windows--android)
3. [Programming Language Options (Android Only)](#3-programming-language-options-android-only)
4. [Install Everything on Windows — Step by Step](#4-install-everything-on-windows--step-by-step)
5. [Enable USB Debugging on Your Android Phone](#5-enable-usb-debugging-on-your-android-phone)
6. [How App Code Becomes a Runnable Android App](#6-how-app-code-becomes-a-runnable-android-app)
7. [Does Your App Need a Backend (Server)?](#7-does-your-app-need-a-backend-server)
8. [How to Test Your App — Step by Step](#8-how-to-test-your-app--step-by-step)
9. [Types of Testing (What Each One Means)](#9-types-of-testing-what-each-one-means)
10. [Emulator vs Real Phone](#10-emulator-vs-real-phone)
11. [Publishing to Google Play Store](#11-publishing-to-google-play-store)
12. [Accounts and Costs](#12-accounts-and-costs)
13. [What to Tell an AI Assistant](#13-what-to-tell-an-ai-assistant)
14. [Quick Reference Checklist](#14-quick-reference-checklist)

---

## 1. What You Are Actually Building

An Android app is **software that runs on your phone**. On your Windows PC you work with:

1. **Source code** — text files in a programming language (instructions for the computer).
2. **A build step** — Windows turns that code into an **`.apk`** or **`.aab`** file (the installable Android app).
3. **A way to run it** — an **Android emulator** on your PC (virtual phone), or your **real Android phone** connected by USB or Wi‑Fi.

You do **not** need to learn the whole language before starting. You can describe what you want to an AI assistant, which writes the code — but you **must** install the tools below so the app can run and you can test it.

**You do not need a Mac.** Everything in this guide runs on Windows.

---

## 2. Recommended Stack for You (Windows + Android)

| Choice | Language | Main tools | Best for |
|--------|----------|------------|----------|
| **Flutter** (recommended) | **Dart** | Flutter SDK + Android Studio | Personal projects, modern UI, lots of tutorials, AI-friendly |
| **Android native** | **Kotlin** | Android Studio only | “Official” Android path, maximum Android-specific control |
| **React Native + Expo** | **JavaScript** | Node.js + Android Studio + Expo Go app | If you already know web/JavaScript |
| **.NET MAUI** | **C#** | Visual Studio 2022 | If you already use C# |

### Default recommendation: **Flutter + Dart**

Why for a beginner on Windows:

- Works fully on **Windows** (no Mac needed).
- One clear workflow: `flutter run` → app on emulator or phone.
- Large community; easy to find examples and AI-generated code.
- Builds a real `.apk` you can install on any Android phone.

**Alternative:** **Kotlin + Android Studio** if you want the “pure Android” path Google documents officially. Slightly steeper learning curve for UI, but no extra SDK beyond Android Studio.

---

## 3. Programming Language Options (Android Only)

### Flutter path (recommended)

| Piece | Technology |
|-------|------------|
| App UI + logic | **Dart** |
| IDE / editor | **Cursor** or **VS Code** (+ Flutter extension), or Android Studio |
| Build & emulator | **Flutter SDK** + **Android Studio** (for Android SDK + emulator) |
| Output file | `.apk` (side-load) or `.aab` (Play Store) |

You write Dart. Flutter draws the UI and compiles to native Android code.

### Android native path

| Piece | Technology |
|-------|------------|
| App UI + logic | **Kotlin** (Java is older; use Kotlin for new projects) |
| IDE | **Android Studio** only |
| UI toolkit | **Jetpack Compose** (modern) or XML layouts (older style) |
| Output file | `.apk` or `.aab` |

### React Native + Expo path

| Piece | Technology |
|-------|------------|
| App logic + UI | **JavaScript** or **TypeScript** |
| Quick test on phone | **Expo Go** app — scan QR, no USB required |
| Full Android build | Android Studio + Expo build tools |

### Backend (only if the app uses internet / login / cloud data)

| Need | Easiest on Windows |
|------|-------------------|
| Login, cloud database, file storage | **Firebase** (free tier; Google account) |
| Custom API | **Node.js** or **Python** running on your PC during dev |

**Backend** = a program on a server (or Firebase in the cloud) that your app talks to over the internet. Many personal apps do **not** need one at first.

---

## 4. Install Everything on Windows — Step by Step

Follow **either** Path A (Flutter) **or** Path B (Kotlin). Do not skip Android Studio — both paths need it for the emulator and Android SDK.

### Path A — Flutter (recommended)

#### Step 1: Install Git

- Download: [https://git-scm.com/download/win](https://git-scm.com/download/win)
- Install with default options.

#### Step 2: Install Android Studio

- Download: [https://developer.android.com/studio](https://developer.android.com/studio)
- During setup, install:
  - **Android SDK**
  - **Android SDK Platform** (latest stable)
  - **Android Virtual Device** (AVD)
- Open Android Studio → **More Actions** → **Virtual Device Manager** → **Create Device** → pick a phone (e.g. Pixel 7) → download a system image → Finish.

#### Step 3: Install Flutter SDK

- Download: [https://docs.flutter.dev/get-started/install/windows](https://docs.flutter.dev/get-started/install/windows)
- Extract to a folder **without spaces**, e.g. `C:\flutter`
- Add to PATH:
  - Windows Search → “Environment Variables”
  - Under **User variables** → **Path** → **Edit** → **New** → `C:\flutter\bin`
- Open **PowerShell** (new window) and run:

```powershell
flutter doctor
```

Fix every item marked with ✗ (Flutter tells you what to run, e.g. `flutter doctor --android-licenses` — type `y` to accept).

#### Step 4: Install Cursor or VS Code

- **Cursor** — you already use this.
- Optional: install the **Flutter** and **Dart** extensions.

#### Step 5: Verify — create and run a test app

```powershell
cd "C:\My Projects\Visiual_Studio\Personal Projects"
flutter create hello_android
cd hello_android
flutter run
```

- If an emulator is running (or a phone is connected), the app should open and show a demo counter screen.
- If this works, your environment is ready.

---

### Path B — Android native (Kotlin)

#### Step 1–2: Git + Android Studio

Same as Path A (Steps 1–2), including creating a Virtual Device.

#### Step 3: Create a test app in Android Studio

1. Open Android Studio → **New Project**
2. Choose **Empty Activity** (or **Empty Compose Activity**)
3. Language: **Kotlin**, Minimum SDK: **API 24** or higher
4. Click the green **Run ▶** button → select your emulator

If the app opens on the emulator, you are ready.

---

### Path C — React Native + Expo (optional)

1. Install **Node.js LTS**: [https://nodejs.org](https://nodejs.org)
2. Install **Android Studio** (same as above)
3. In PowerShell:

```powershell
npx create-expo-app@latest MyApp
cd MyApp
npx expo start
```

4. Install **Expo Go** from Play Store on your phone → scan the QR code (phone and PC on same Wi‑Fi).

---

### Optional: Firebase (only if you need login or cloud data)

1. Go to [https://console.firebase.google.com](https://console.firebase.google.com)
2. Create a project with your Google account
3. Add an **Android app** (you will need your app’s package name, e.g. `com.yourname.myapp`)
4. Download `google-services.json` into the Android project folder (AI or docs will tell you exactly where)

No extra install on Windows for basic Firebase use.

---

## 5. Enable USB Debugging on Your Android Phone

Use this to install and test the app on your **real phone** from Windows.

1. On phone: **Settings** → **About phone** → tap **Build number** 7 times → Developer mode enabled.
2. **Settings** → **Developer options** → turn on **USB debugging**.
3. Connect phone to PC with a USB cable.
4. On phone: tap **Allow** when asked to trust this computer.
5. In PowerShell:

```powershell
# Flutter path — should list your phone
flutter devices
```

Or for native Android, Android Studio’s device dropdown should show your phone.

**If the phone is not detected:** install your phone manufacturer’s USB driver (Samsung, Xiaomi, etc.) or the [Google USB Driver](https://developer.android.com/studio/run/win-usb) via Android Studio SDK Manager.

**Wireless debugging (Android 11+):** Developer options → **Wireless debugging** — useful once USB works; optional for beginners.

---

## 6. How App Code Becomes a Runnable Android App

```
Project folder on your Windows PC
        ↓
Run build (flutter run / Android Studio ▶ / expo start)
        ↓
.apk installed on emulator or phone
        ↓
You open the app and tap through screens to test
```

| Your stack | Command to run (in project folder) | Result |
|------------|-----------------------------------|--------|
| **Flutter** | `flutter run` | App on emulator or USB phone |
| **Flutter (release APK)** | `flutter build apk` | File: `build\app\outputs\flutter-apk\app-release.apk` |
| **Kotlin** | Android Studio **Run ▶** | App on emulator or phone |
| **Expo** | `npx expo start` | App in Expo Go via QR code |

- **Debug build** — for daily testing; installs quickly.
- **Release build** — optimized; use before sharing widely or uploading to Play Store.

To install a release `.apk` manually: copy the file to your phone and open it (you may need to allow “Install from unknown sources” for that file manager).

---

## 7. Does Your App Need a Backend (Server)?

| App type | Backend? | What to use |
|----------|----------|-------------|
| Calculator, timer, notes on one phone | **No** | Save data on the device only |
| Todo list, habit tracker (one phone) | **No** | Local storage (SQLite, shared preferences) |
| Login, sync across phones, chat | **Yes** | **Firebase** (easiest) |
| Payments | **Yes** | Firebase or custom API + payment provider |

**Start without a backend** when possible. Add Firebase when you need accounts or cloud backup.

---

## 8. How to Test Your App — Step by Step

### Step 1 — Run after every change

1. Run the app (`flutter run` or Android Studio ▶).
2. Confirm it **opens without crashing**.
3. If it crashes, note **what you tapped** and copy any **red error text** from PowerShell — share that when asking for a fix.

### Step 2 — Test each feature (happy path)

List what your app should do, then try each once:

**Example — habit tracker:**

| Feature | What you do | Working = |
|---------|-------------|-----------|
| Add habit | Enter name, tap Save | Appears on home list |
| Mark done | Tap today’s checkbox | Shows as completed |
| Delete | Tap delete | Removed from list |
| Reopen app | Swipe app away, open again | Habits still saved |

Do this for **your** app’s screens.

### Step 3 — Test when things go wrong

- Tap **Back** (phone or app bar) — correct screen?
- **Empty required fields** — error message, not a crash?
- **Wi‑Fi off** (if app uses internet) — clear message, not frozen screen?
- **Rotate phone** — layout still usable?
- **Kill app** and reopen — data still there?

### Step 4 — Test on your real Android phone

1. USB debugging on (Section 5).
2. `flutter run` or Run ▶ in Android Studio — choose your **physical device**, not only the emulator.
3. Walk through every feature again on the real device.

### Step 5 — Simple bug list

| What I did | Expected | Actually happened |
|------------|----------|-------------------|
| Save with empty title | Error toast | App closed |

Share this when asking AI to fix bugs.

---

## 9. Types of Testing (What Each One Means)

For personal projects, **manual testing** (Section 8) is enough at first.

| Type | How | Need it now? |
|------|-----|--------------|
| **Manual** | You tap through the app | **Yes — always** |
| **Unit tests** | `flutter test` or Gradle tests | Optional; AI can add later |
| **Automated UI** | Robot taps through flows (Maestro, etc.) | Optional before big releases |

**Flutter automated tests:**

```powershell
flutter test
```

**Android native:**

```powershell
cd android
.\gradlew test
```

Green = passed. Red = failed. You can ignore these until the app is more complex.

---

## 10. Emulator vs Real Phone

| | **Emulator (on Windows)** | **Your Android phone** |
|---|---------------------------|-------------------------|
| Setup | Created in Android Studio | USB debugging + cable |
| Speed | Often faster than old phones | Shows real performance |
| Camera / GPS | Simulated | Real hardware |
| When to use | Every day while coding | Before calling a version “done” |

**Rule:** develop on the emulator; **always verify on your real phone** before you consider a feature finished.

**Start emulator from command line (Flutter):**

```powershell
flutter emulators
flutter emulators --launch <emulator_id>
```

---

## 11. Publishing to Google Play Store

You can use the app **only on your own phone** without paying anything. Publishing publicly needs:

| Requirement | Details |
|-------------|---------|
| **Google Play Console** account | ~$25 one-time registration |
| **Release build** | `.aab` file (Flutter: `flutter build appbundle`) |
| **App icon** | 512×512 PNG |
| **Screenshots** | Phone screenshots from emulator or device |
| **Short description** | What the app does |
| **Privacy policy URL** | Required for most apps; can be a simple public web page |

**Stages:**

1. **Debug on your phone** — free, no Play account required.
2. **Internal testing** — share with a few people via Play Console.
3. **Production** — anyone can download from Play Store.

For learning and personal use, step 1 is often enough.

---

## 12. Accounts and Costs

| Item | Needed when | Cost |
|------|-------------|------|
| **Google account** | Android SDK, Firebase, Play Store | Free |
| **Google Play Console** | Publish to Play Store | ~$25 one-time |
| **Firebase** | Login / cloud data (optional) | Free tier for personal use |

**Testing on your own phone:** no paid account required.

---

## 13. What to Tell an AI Assistant

When you ask to build your Android app, include:

1. **Platform:** Android only  
2. **OS:** Windows 11 (or your version)  
3. **Stack:** “Use Flutter” (or Kotlin / Expo)  
4. **What the app does** — screens and buttons in plain language  
5. **Internet:** offline only OR Firebase for login/data  
6. **Ask for:** install steps, `flutter run` commands, and a test checklist for your phone  

**Example prompt:**

> Personal Android app on Windows 11. I’m a beginner. Use Flutter and Dart. Build a habit tracker: home list, add habit screen, mark done daily, data saved on device only. Give me exact PowerShell commands to create the project, run on emulator, run on my USB-connected Android phone, and a table to test every feature.

---

## 14. Quick Reference Checklist

### One-time setup (Windows + Android)

- [ ] Git installed  
- [ ] Android Studio installed + one virtual device created  
- [ ] Flutter SDK installed + `flutter doctor` shows no blocking issues *(Flutter path)*  
- [ ] `flutter create` test app runs on emulator  
- [ ] USB debugging enabled on your Android phone  
- [ ] Test app runs on **real phone** via USB  

### Every time you add a feature

- [ ] App runs without crash on emulator  
- [ ] Feature works when you tap through it normally  
- [ ] Back button and empty inputs handled  
- [ ] Tested on real phone  

### Before sharing or publishing

- [ ] All main features tested on real phone  
- [ ] Wi‑Fi off tested (if app uses internet)  
- [ ] `flutter build apk` or `flutter build appbundle` succeeds  
- [ ] Play Console account + store assets (if publishing)  

---

## Your Starting Point (Summary)

| Step | Action |
|------|--------|
| 1 | Install **Git**, **Android Studio**, **Flutter SDK** |
| 2 | Run `flutter doctor` until clean |
| 3 | Run `flutter create my_app` and `flutter run` on emulator |
| 4 | Enable USB debugging; run same app on your phone |
| 5 | Use **Cursor** to build your real app idea in Flutter/Dart |
| 6 | Test manually after each feature (Section 8) |
| 7 | Add **Firebase** only if you need login or cloud sync |

You do not need to master Dart first — but you **do** need these tools installed, and you **do** need to open the app on emulator and phone to confirm it works.

---

*Document version: 3.0 — Windows + Android only (personal projects).*
