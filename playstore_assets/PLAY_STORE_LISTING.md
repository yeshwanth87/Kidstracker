# Kudoz — Google Play Store Listing Metadata

## 1. App Title & Descriptions
- **App Name** (max 30 characters):  
  `Kudoz: Kids Habit Tracker` (25 chars)

- **Short Description** (max 80 characters):  
  `Turn good habits into stars! Gamified kid behavior tracker with cosmic voyage.` (79 chars)

- **Full Description** (max 4000 characters):  
```text
🌟 Welcome to Kudoz — The Gamified Habit & Behavior Tracker for Kids!

Transform daily routines, chores, and positive behavior into an inspiring cosmic adventure! Kudoz helps parents encourage consistency, responsibility, and emotional growth while giving kids a fun, rewarding experience.

🚀 WHY PARENTS & KIDS LOVE KUDOZ:

⭐ Gamified Star & Zap System
Celebrate positive actions with Stars (+) and address areas for growth with constructive Zaps (-). Set customizable monthly star targets that unlock real-world family rewards (like a trip to the zoo, a favorite book, or extra playtime).

🌌 The 88 Constellation Stargazer Voyage
Say goodbye to boring point tallies! As your child earns stars throughout the month, they unlock real-world astronomical constellations aligned with the seasonal night sky. All 88 official IAU constellations are organized across 12 monthly sky expeditions, complete with fun astronomical briefings, alpha star facts, and inspiring cosmic life lessons.

🔒 Parent-First Security & Privacy
- Offline-First Architecture: All data is stored locally on your device in a secure Room database. The app works 100% offline with zero lag.
- Parental PIN Lock: Keep settings, scoring adjustments, and profile creation securely protected behind a 4-digit parent PIN.
- Optional Firebase Cloud Sync: Choose to backup your data seamlessly across devices using secure Google Cloud authentication, or keep it strictly on your device.
- Zero Ads & Zero Third-Party Trackers: No popups, no surveillance SDKs, no behavioral ad profiling.

👨‍👩‍👧‍👦 Multi-Child Support
Easily create individual profiles for each child with customized avatars, unique theme colors, personalized monthly goals, and custom rewards.

📊 Monthly Mission Reports & Insights
Review monthly progress at a glance! Detailed bar charts and mission logs break down consistency rates, category achievements, and star trends so you can celebrate improvements together.

💾 Backup & Data Export
Your data belongs to you. Export your complete logs anytime in standard CSV or JSON format for safekeeping or printing.

---
✨ Highlights:
• Clean, modern Material 3 Jetpack Compose UI
• Designed with kid-friendly themes and parent-friendly ergonomics
• Offline-first with instant response times
• Ad-free, private, and COPPA compliant
```

---

## 2. Store Categorization & Tags
- **Application Category**: `Parenting` (Secondary: `Education` / `Productivity`)
- **Tags**: 
  - `Parenting`
  - `Habit Tracker`
  - `Chore Chart`
  - `Kids Behavior Tracker`
  - `Gamification`

---

## 3. Google Play Target Audience & Content Rating
- **Target Audience**: 
  - **Primary Users**: Parents & Families.
  - **Age Declaration**: In the Play Console Target Audience section, declare:
    - *Is your app designed for children?* -> Select **Yes** or **Parents / Families**.
    - If participating in the **Designed for Families** program, select target age group: `Ages 6-8`, `Ages 9-12`, and `Parents`.
  - **Content Rating**: **Everyone** (PEGI 3, ESRB Everyone, IARC 3+).
    - Contains no violence, no sexual content, no profanity, no gambling, and no user-to-user chat.

---

## 4. Google Play Data Safety Declaration Answers
When completing the **Data Safety** form in Google Play Console:

| Question | Answer | Note |
|---|---|---|
| **Does your app collect or share user data?** | **Yes** (Only if Cloud Sync is enabled) | If used completely offline, no data leaves the device. |
| **Is all user data encrypted in transit?** | **Yes** | Uses HTTPS/TLS when communicating with Google Firebase. |
| **Can users request their data be deleted?** | **Yes** | Direct "Delete Account & Cloud Data" button in Profiles Screen. |
| **Is this app subject to the Families Policy?** | **Yes** | Follows all COPPA & Google Play Families requirements. |

### Data Types Collected:
1. **Personal Info** (Optional, only when using Cloud Sync):
   - Email address (for Firebase Authentication login).
   - User account ID (Firebase UID).
2. **App Activity / Child Profiles**:
   - First name or nickname, behavior entries, star scores (Stored locally; synced to user's private Firestore if logged in).
   - **NOT** shared with any third party.
3. **Advertising or Analytics**:
   - **None**. No ad IDs, no marketing trackers.

---

## 5. Assets Checklist
- [x] **Signed Android App Bundle**: `app/build/outputs/bundle/release/app-release.aab` (6.03 MB)
- [x] **App Icon**: `playstore_assets/app_icon_512x512.png` (512x512 PNG, 32-bit color)
- [x] **Feature Graphic**: `playstore_assets/feature_graphic_1024x500.png` (1024x500 PNG)
- [x] **Phone Screenshots**:
  - `playstore_assets/screenshots/1_home_milestones.png` (1080x2400)
  - `playstore_assets/screenshots/2_stargazer_atlas.png` (1080x2400)
- [x] **Privacy Policy**: `playstore_assets/PRIVACY_POLICY.md`
