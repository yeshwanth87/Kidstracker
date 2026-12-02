# Kudoz for iOS (SwiftUI)

A native iOS 18+ SwiftUI copy of the **Kudoz** Kids Behavior Tracker (`com.kudoz.app`), featuring full feature parity with the Android app plus modern Apple platform security.

## Features Included
- **Child Profiles & Switcher**: Custom avatars (16 emojis), 8 accent color themes, monthly Star goals, and mission rewards.
- **Stars (+) & Zaps (-) Logging**: Quick presets, point chips (`5, 10, 15, 20, 25`), custom point values, notes, and date picker.
- **Monthly Mission Report**: Net score, 7 Mission Ranks, Stars vs. Zaps breakdown bar, Top Star Habits, Zaps to Dodge, archived month navigation, and native iOS Share Sheet reports.
- **88 Stargazer Constellation Atlas**: All 88 constellations across 12 months with astronomical briefings, cosmic life lessons, and animated unlock modals.
- **CSV Export & JSON Backup/Restore**: Fully cross-compatible with the Android app's JSON backup schema (`schemaVersion = 1`) via native iOS Share Sheet and Files picker.
- **Firebase Auth & Cloud Firestore Sync**: Uses the same `kudoz-kids-20261118` Firebase backend and `firestore.rules` schema (`users/{uid}/profiles`, `entries`, `presets`), plus full account deletion support.

## Latest iOS Compatibility & Security
- **iOS 18.0+ / Swift 6.0** with strict concurrency (`@MainActor`, `Sendable` patterns).
- **iOS Keychain Storage (`Security.framework`)**: Parent PIN salt, hash, and lockout state are stored in the Keychain with `kSecAttrAccessibleWhenUnlockedThisDeviceOnly` (never in `UserDefaults`).
- **PBKDF2-HMAC-SHA256 Key Derivation**: 120,000 iterations with a 32-byte `SecRandomCopyBytes` salt and constant-time verification.
- **Brute-Force Rate Limiting**: 5 consecutive wrong PIN attempts trigger an escalating cooldown persisted in the Keychain.
- **Face ID / Touch ID (`LocalAuthentication`)**: Optional biometric unlock for Parent Mode.
- **Data Protection at Rest**: Local data file (`kudoz_data.json`) is written with `.completeFileProtection` (`NSFileProtectionComplete`).
- **App Switcher Privacy Blur & Auto-Lock**: Blurs app content in the iOS App Switcher and automatically locks Parent Mode when backgrounded.
- **App Transport Security (ATS) & Privacy Manifest**: `NSAllowsArbitraryLoads = false` and `PrivacyInfo.xcprivacy` included for App Store compliance.

## Setup & Build on macOS (Xcode 16+)
> Note: iOS targets must be compiled and run using Xcode on macOS.

1. **Generate the Xcode Project** using [XcodeGen](https://github.com/yonaskolb/XcodeGen):
   ```bash
   cd Kudoz-iOS
   brew install xcodegen   # if not already installed
   xcodegen generate
   ```
   This creates `Kudoz.xcodeproj` with **Firebase iOS SDK (`13.2.0+`)** (`FirebaseCore`, `FirebaseAuth`, `FirebaseFirestore`) and the required `-ObjC` linker flag.

2. **Add Firebase iOS Config (`GoogleService-Info.plist`)**:
   - Open the Firebase Console for project **`kudoz-kids-20261118`**.
   - Add an **iOS app** with Bundle ID **`com.kudoz.app`**.
   - Download `GoogleService-Info.plist` and place it at `Kudoz-iOS/Kudoz/Resources/GoogleService-Info.plist` (then re-run `xcodegen generate` or drag it into the `Kudoz` target in Xcode).
   - *(Without `GoogleService-Info.plist`, the app still builds and runs locally with all offline features; Cloud Sync will prompt you to add the plist.)*

3. **Open & Run**:
   ```bash
   open Kudoz.xcodeproj
   ```
   Select an iPhone Simulator or your device and press **Cmd + R** to run, or **Cmd + U** to run `KudozTests`.
