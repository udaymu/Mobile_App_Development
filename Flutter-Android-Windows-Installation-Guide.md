# Flutter + Android on Windows — Detailed Installation Guide

**Your setup:** Windows PC → develop and test **Android apps** (including the touch-macro app) with **Flutter + Dart** and **Android Studio**.

Follow the steps **in order**. Do not skip ahead. Each section ends with a **verification** step so you know that part worked before continuing.

**Estimated time:** 1–2 hours (mostly downloads).

---

## Table of Contents

1. [Before You Start — Check Your PC](#1-before-you-start--check-your-pc)
2. [Install Git](#2-install-git)
3. [Install Android Studio](#3-install-android-studio)
4. [Create an Android Emulator (Virtual Phone)](#4-create-an-android-emulator-virtual-phone)
5. [Install the Flutter SDK](#5-install-the-flutter-sdk)
6. [Add Flutter to PATH](#6-add-flutter-to-path)
7. [Run flutter doctor and Fix Issues](#7-run-flutter-doctor-and-fix-issues)
8. [Install Cursor / VS Code Extensions (Optional)](#8-install-cursor--vs-code-extensions-optional)
9. [Create and Run Your First Test App](#9-create-and-run-your-first-test-app)
10. [Set Up Your Real Android Phone (USB)](#10-set-up-your-real-android-phone-usb)
11. [Run the Test App on Your Phone](#11-run-the-test-app-on-your-phone)
12. [Troubleshooting Common Problems](#12-troubleshooting-common-problems)
13. [You Are Ready When…](#13-you-are-ready-when)
14. [Quick Command Reference](#14-quick-command-reference)

---

## 1. Before You Start — Check Your PC

### Minimum requirements

| Requirement | Details |
|-------------|---------|
| **OS** | Windows 10 or 11 (64-bit) |
| **Disk space** | At least **15 GB free** (Android Studio + SDK + emulator images are large) |
| **RAM** | 8 GB minimum; **16 GB recommended** (emulator uses a lot of RAM) |
| **CPU** | 64-bit processor with virtualization enabled |

### Enable virtualization (important for emulator)

The Android emulator runs much faster if **virtualization** is on.

1. Open **Task Manager** (`Ctrl + Shift + Esc`).
2. Go to the **Performance** tab → **CPU**.
3. Check **Virtualization:** should say **Enabled**.

If it says **Disabled**, reboot into BIOS/UEFI and enable:
- **Intel:** Intel VT-x / Virtualization Technology  
- **AMD:** AMD-V / SVM Mode  

(Search your laptop model + “enable virtualization BIOS” if unsure.)

### Windows developer mode (optional but helpful)

1. **Settings** → **Privacy & security** → **For developers**
2. Turn on **Developer Mode**

---

## 2. Install Git

Git tracks code versions. Flutter and many tools expect it to be installed.

### Steps

1. Open: [https://git-scm.com/download/win](https://git-scm.com/download/win)
2. Download **64-bit Git for Windows Setup**.
3. Run the installer.
4. Recommended options (defaults are usually fine):
   - **Editor:** choose any (or “Use Visual Studio Code” / Notepad)
   - **PATH:** **Git from the command line and also from 3rd-party software**
   - **HTTPS:** OpenSSL library
   - **Line endings:** Checkout Windows-style, commit Unix-style
   - Rest: **Next** → **Install**

### Verification

Open **PowerShell** (Windows key → type `PowerShell` → Enter):

```powershell
git --version
```

**Expected:** something like `git version 2.43.0.windows.1`

If you see “not recognized”, close PowerShell, open a **new** window, and try again.

---

## 3. Install Android Studio

Android Studio provides the **Android SDK**, **build tools**, and **emulator**.

### Steps

1. Open: [https://developer.android.com/studio](https://developer.android.com/studio)
2. Download **Android Studio** for Windows.
3. Run the installer (`android-studio-....exe`).
4. Setup Wizard — typical choices:
   - **Setup Type:** Standard
   - Accept licenses
   - Let it download the **Android SDK** (large download; wait until finished)

5. When Android Studio opens the welcome screen, you may see **Android Studio Setup** again — allow SDK components to finish installing.

### Install Android SDK components (if not done automatically)

1. On the welcome screen: **More Actions** → **SDK Manager**  
   (Or inside a project: **File** → **Settings** → **Languages & Frameworks** → **Android SDK**)

2. **SDK Platforms** tab — check:
   - **Android 14.0 (API 34)** or latest stable
   - **Android 13.0 (API 33)** (good to have one older version too)

3. **SDK Tools** tab — ensure these are checked:
   - **Android SDK Build-Tools**
   - **Android SDK Command-line Tools (latest)**
   - **Android Emulator**
   - **Android SDK Platform-Tools**
   - **Google USB Driver** (needed for some physical phones)

4. Click **Apply** → accept licenses → wait for download.

### Verification

In PowerShell:

```powershell
# Default SDK location on Windows:
Test-Path "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
```

**Expected:** `True`

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" version
```

**Expected:** `Android Debug Bridge version ...`

---

## 4. Create an Android Emulator (Virtual Phone)

A virtual phone on your PC so you can test without always using a USB cable.

### Steps (in Android Studio)

1. Welcome screen → **More Actions** → **Virtual Device Manager**  
   (Older versions: **AVD Manager**)

2. Click **+** or **Create Virtual Device**

3. **Category:** Phone → choose **Pixel 7** or **Pixel 6** → **Next**

4. **System Image:**
   - Pick a **Recommended** image (e.g. **API 34**, “UpsideDownCake”)
   - Click **Download** next to it if not installed
   - Wait for download → **Next**

5. **AVD Configuration:** name it e.g. `Pixel_7_API_34` → **Finish**

6. In the device list, click the **Play ▶** button next to your virtual device.

7. Wait until a phone window appears on your desktop (first boot can take 1–3 minutes).

### Verification

- Emulator window shows Android home screen.
- Leave it running for the next steps, or close it — you can start it again later from Virtual Device Manager or via `flutter emulators --launch`.

---

## 5. Install the Flutter SDK

Flutter is the framework we use for the app UI. It includes the `flutter` command-line tool.

### Steps

1. Open: [https://docs.flutter.dev/get-started/install/windows](https://docs.flutter.dev/get-started/install/windows)

2. Download the latest **flutter_windows_xxx-stable.zip** (not the master/beta channel for beginners).

3. **Extract the zip** to a folder **without spaces** in the path.  
   **Recommended location:**

   ```
   C:\flutter
   ```

   **Do not** put Flutter under:
   - `C:\Program Files\` (permission issues)
   - A path with spaces like `C:\My Projects\flutter`

4. After extract, you should have:

   ```
   C:\flutter\bin\flutter.bat
   C:\flutter\bin\dart.bat
   ```

### Verification (before PATH)

```powershell
& C:\flutter\bin\flutter.bat --version
```

**Expected:** Flutter version line + Dart version (e.g. `Flutter 3.x.x • channel stable`).

---

## 6. Add Flutter to PATH

So you can type `flutter` from any folder in PowerShell.

### Steps

1. Press **Windows key**, type **environment variables**, open **Edit the system environment variables**.

2. Click **Environment Variables…**

3. Under **User variables** (top section), select **Path** → **Edit**.

4. Click **New** → add:

   ```
   C:\flutter\bin
   ```

5. Click **OK** on all dialogs.

6. **Close all PowerShell / Terminal windows** and open a **new** PowerShell.

### Verification

```powershell
flutter --version
```

**Expected:** same version output as before, without the full `C:\flutter\bin\...` path.

If “flutter is not recognized”, double-check the path and that you opened a **new** terminal.

---

## 7. Run flutter doctor and Fix Issues

`flutter doctor` checks your installation and tells you what is missing.

### Run

```powershell
flutter doctor
```

### Typical output and what to do

| Check | If it shows ✗ or ! | Fix |
|-------|-------------------|-----|
| **Flutter** | Should be ✓ | Reinstall Flutter if broken |
| **Windows Version** | ✓ | — |
| **Android toolchain** | ✗ Android licenses | Run below |
| **Android Studio** | ✗ not found | Install Studio or set path (usually auto-detected) |
| **Chrome** | optional | Ignore for Android-only |
| **Visual Studio** | ✗ | **Ignore** for Android-only (needed only for Windows desktop apps) |
| **Connected device** | ! no devices | Normal until emulator is running or phone is plugged in |

### Accept Android licenses

```powershell
flutter doctor --android-licenses
```

Type **`y`** and Enter for each license prompt.

### Run doctor again

```powershell
flutter doctor
```

**Goal for Android development:**

```
[✓] Flutter
[✓] Windows Version
[✓] Android toolchain - develop for Android devices
[✓] Android Studio
[✓] Connected device (when emulator or phone is attached)
```

A yellow `!` on **Visual Studio** is **fine** — you are not building Windows desktop apps.

### Point Flutter at Android SDK (only if doctor says SDK not found)

If Android SDK is in the default location, Flutter usually finds it. If not:

```powershell
flutter config --android-sdk "$env:LOCALAPPDATA\Android\Sdk"
```

Then run `flutter doctor` again.

---

## 8. Install Cursor / VS Code Extensions (Optional)

You already use **Cursor**. These extensions help with Flutter/Dart editing (syntax, run buttons).

### Steps in Cursor

1. Open Cursor.
2. **Extensions** (`Ctrl + Shift + X`).
3. Search and install:
   - **Flutter** (by Dart Code)
   - **Dart** (often installed automatically with Flutter)

### Verification

- Open any `.dart` file later — you should see syntax highlighting and no “Dart SDK not found” warning in the status bar after a Flutter project exists.

---

## 9. Create and Run Your First Test App

This confirms **everything** works before we build the touch-macro app.

### Create project

```powershell
cd "C:\My Projects\Visiual_Studio\Personal Projects"
flutter create hello_android
cd hello_android
```

`flutter create` takes 1–2 minutes the first time.

### Start emulator (if not already running)

**Option A — Android Studio:** Virtual Device Manager → **Play ▶**

**Option B — PowerShell:**

```powershell
flutter emulators
```

Note the emulator id (e.g. `Pixel_7_API_34`), then:

```powershell
flutter emulators --launch Pixel_7_API_34
```

Wait until the emulator is fully booted (home screen visible).

### Run the app

```powershell
cd "C:\My Projects\Visiual_Studio\Personal Projects\hello_android"
flutter run
```

- First run downloads Gradle dependencies — **can take 5–15 minutes**. Do not cancel.
- When asked for a device, pick the emulator if multiple are listed.
- **Expected:** app opens on emulator with a counter and **+** button; tapping **+** increases the number.

### Verification checklist

- [ ] `flutter create` completed without errors  
- [ ] `flutter run` finished with `Syncing files to device...`  
- [ ] Demo app visible on emulator  
- [ ] **+** button works  

### Stop the app

In the terminal where `flutter run` is active, press **`q`** to quit.

---

## 10. Set Up Your Real Android Phone (USB)

The touch-macro app must be tested on a **real phone** (overlays and accessibility behave differently on emulators). Set this up now.

### On your Android phone

1. **Settings** → **About phone**
2. Find **Build number** (may be under **Software information**)
3. Tap **Build number** **7 times** quickly
4. Message: **You are now a developer**

5. Go back → **Settings** → **System** → **Developer options**  
   (On some phones: **Settings** → **Developer options** directly)

6. Enable:
   - **USB debugging**
   - (Optional) **Stay awake** — screen stays on while charging; helpful during dev

7. **Default USB configuration** (if present): set to **File transfer** / **MTP** (not “Charge only”)

### Connect to Windows

1. Use a **data-capable USB cable** (some cables charge only).
2. Plug phone into PC.
3. On phone: popup **Allow USB debugging?** → check **Always allow from this computer** → **Allow**

### Install phone USB driver (if PC does not see phone)

**Samsung:** [Samsung USB Driver](https://developer.samsung.com/android-usb-driver)  
**Google Pixel:** usually works with Google USB Driver from SDK Manager  
**Other brands:** search “[brand] USB driver Windows”

Or in Android Studio: **SDK Manager** → **SDK Tools** → **Google USB Driver** → Apply.

### Verification on Windows

```powershell
flutter devices
```

**Expected:** list includes something like:

```
sdk gphone64 arm64 (mobile) • emulator-5554 • android-arm64 • Android 14 (API 34) (emulator)
SM G991B (mobile)           • R58N...       • android-arm64 • Android 14 (API 34)
```

Your phone model/name should appear when plugged in and USB debugging is allowed.

If phone is missing:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
```

- **unauthorized** → tap Allow on phone again  
- **no devices** → try another cable/port, install driver  
- **offline** → unplug, revoke USB debugging authorizations on phone, replug  

---

## 11. Run the Test App on Your Phone

```powershell
cd "C:\My Projects\Visiual_Studio\Personal Projects\hello_android"
flutter run
```

If both emulator and phone are connected, Flutter asks you to choose — pick your **physical device**.

**First install on phone may ask:**

- **Install via USB?** → Allow  
- **Play Protect** “unknown app” — debug builds from your PC are normal for development → Allow if prompted  

**Expected:** same demo counter app on your real phone.

### Verification

- [ ] App installs and opens on phone  
- [ ] **+** button works on phone  

---

## 12. Troubleshooting Common Problems

### `flutter` is not recognized

- PATH must include `C:\flutter\bin`
- Open a **new** PowerShell after changing PATH

### `flutter doctor` — Android licenses not accepted

```powershell
flutter doctor --android-licenses
```

### Gradle build failed / timeout on first `flutter run`

- Check internet connection
- Run again:

```powershell
cd hello_android
flutter clean
flutter pub get
flutter run
```

### Emulator is very slow

- Enable virtualization in BIOS (Section 1)
- In AVD Manager, edit device → increase **RAM** to 2048–4096 MB if you have 16 GB system RAM
- Use a **x86_64** system image with **Google APIs** (not ARM on Intel PCs)

### `adb` does not see phone

1. Revoke USB debugging on phone → Developer options → **Revoke USB debugging authorizations**
2. Unplug, replug, Allow again
3. Try USB 2.0 port on PC
4. Install manufacturer USB driver

### Windows Firewall / antivirus blocking

- Allow **Android Studio**, **java**, **adb**, **flutter** through firewall when prompted
- Corporate antivirus may block emulator — add exclusions for `%LOCALAPPDATA%\Android\Sdk`

### Disk space errors

- Android SDK + emulator images need several GB
- Clear old images: Android Studio → SDK Manager → SDK Platforms → uncheck unused API levels

### PowerShell execution policy (rare)

If scripts fail:

```powershell
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
```

---

## 13. You Are Ready When…

Check every item before asking to build the touch-macro app:

### Software installed

- [ ] `git --version` works  
- [ ] Android Studio installed  
- [ ] Android SDK + Platform-Tools installed  
- [ ] At least one emulator created  
- [ ] Flutter extracted to `C:\flutter`  
- [ ] `flutter` in PATH — `flutter --version` works  
- [ ] `flutter doctor` — Android toolchain ✓, Android Studio ✓  
- [ ] Android licenses accepted  

### Test app works

- [ ] `flutter create hello_android` succeeded  
- [ ] `flutter run` works on **emulator**  
- [ ] `flutter run` works on **physical phone** via USB  

### Phone ready

- [ ] Developer options enabled  
- [ ] USB debugging enabled  
- [ ] Phone appears in `flutter devices` when plugged in  

### Optional but helpful

- [ ] Cursor Flutter + Dart extensions installed  
- [ ] You know project folder: `C:\My Projects\Visiual_Studio\Personal Projects`  

When all are checked, tell me: **“Installation done, ready to build touch macro app.”**

---

## 14. Quick Command Reference

Run these from your project folder after setup:

| Task | Command |
|------|---------|
| Check environment | `flutter doctor` |
| List emulators | `flutter emulators` |
| Start emulator | `flutter emulators --launch <id>` |
| List connected devices | `flutter devices` |
| Create new project | `flutter create my_app_name` |
| Get dependencies | `flutter pub get` |
| Run app (debug) | `flutter run` |
| Run on specific device | `flutter run -d <device_id>` |
| Hot reload (while running) | press `r` in terminal |
| Hot restart | press `R` |
| Quit run session | press `q` |
| Clean build cache | `flutter clean` |
| Build APK for phone | `flutter build apk` |
| Run automated tests | `flutter test` |

**APK output after build:**

```
build\app\outputs\flutter-apk\app-release.apk
```

Copy to phone and install for sharing (enable “Install unknown apps” for your file app if needed).

---

## What Happens Next (After Install)

When you confirm setup is complete, the touch-macro app will need **extra Android permissions** (not part of Flutter install):

1. **Display over other apps** — for the recording overlay  
2. **Accessibility service** — for replaying touches at coordinates  

Those are enabled **inside the app** on your phone after we build it — not during this install guide.

---

*Guide version: 1.0 — Windows 10/11, Android only, Flutter stable.*
