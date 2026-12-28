NOVA HD PLAYER

Product Requirements Document (PRD)

Project Name: NOVA HD Player
Version: 1.0
Document Type: Product Requirements Document
Platform: Android Mobile + Android TV
Development: Kotlin + HTML + CSS + JavaScript
Video Engine: AndroidX Media3 ExoPlayer
Build System: Gradle
Automation: GitHub Actions

---

1. PROJECT OVERVIEW

NOVA HD Player ਇੱਕ Professional Android Video Player Application ਹੋਵੇਗੀ ਜੋ Android Mobile ਅਤੇ Android Smart TV ਦੋਵਾਂ ਉੱਤੇ ਕੰਮ ਕਰੇਗੀ।

Application ਵਿੱਚ Native Android Video Playback, Web Interface, Multiple Account Management, Encrypted Password Storage ਅਤੇ Android TV Remote Navigation ਹੋਵੇਗੀ।

Project ਨੂੰ Zero ਤੋਂ ਬਣਾਉਣਾ ਹੈ। ਕਿਸੇ ਪੁਰਾਣੇ Project ਜਾਂ ZIP ਦੀ ਲੋੜ ਨਹੀਂ ਹੋਵੇਗੀ।

2. PROJECT OBJECTIVES

- Professional HD Player ਬਣਾਉਣਾ।
- Android Mobile ਅਤੇ TV Support।
- Fullscreen Native Video Playback।
- Multiple Website Accounts।
- Secure Password Management।
- HTML ਅਤੇ Android ਵਿਚਕਾਰ Communication।
- TV Remote Navigation।
- Automatic APK Build।
- Complete Android Studio Project ZIP।

3. TECHNOLOGY STACK

Component| Technology
Programming| Kotlin
Interface| HTML, CSS, JavaScript
Android UI| XML
Video Player| AndroidX Media3
Storage| SharedPreferences / DataStore
Encryption| Android Keystore + AES-GCM
Web Integration| Android WebView
Build System| Gradle
Automation| GitHub Actions
IDE| Android Studio

4. APPLICATION MODULES

4.1 MainActivity.kt

Responsibilities:

- Main Application Interface
- Mobile Layout
- Android TV Layout
- WebView Integration
- JavaScript Integration
- Navigation
- Back Button Handling
- Application Lifecycle

4.2 PlayerActivity.kt

Native Fullscreen Android Video Player.

Features:

- Fullscreen Playback
- Play / Pause
- Forward / Rewind
- Seek Bar
- Audio Track Selection
- Subtitle Selection
- Buffering Indicator
- Error Handling
- Landscape Mode
- Android TV Remote Support

Supported Media Types:

- HLS M3U8
- MP4
- MPEG-DASH

Actual compatibility depends on codecs and stream configuration.

4.3 NovaBridge.kt

HTML ਅਤੇ Android ਵਿਚਕਾਰ JavaScript Bridge।

Required Functions:

- openPlayer()
- saveAccount()
- editAccount()
- deleteAccount()
- getAccounts()
- getAppInfo()

Bridge Security:

- Expose only required methods.
- Validate all inputs.
- Do not expose arbitrary Android APIs.
- Restrict WebView navigation to trusted content.
- Never execute untrusted JavaScript.

4.4 AccountManager.kt

Multiple Account Management System.

Features:

- Add Account
- Edit Account
- Delete Account
- Save Account
- Select Account
- Account List
- Website URL
- Username
- Password
- Restore Saved Accounts

4.5 SecureStorage.kt

Password Security Requirements:

- AES-256-GCM Encryption
- Android Keystore
- Random IV for every encryption
- Encrypted Local Storage
- No Plain Text Password Storage
- Safe Error Handling

5. ANDROID TV REMOTE NAVIGATION

Complete D-Pad Navigation:

Remote Button| Action
UP| Move Up
DOWN| Move Down
LEFT| Previous / Seek Back
RIGHT| Next / Seek Forward
OK| Select
BACK| Go Back
MENU| Open Menu
PLAY| Play
PAUSE| Pause

Requirements:

- Visible Focus Indicator
- Logical Focus Order
- No Mouse Requirement
- No Touch Requirement
- Remote Friendly Buttons
- Focus Restoration

6. NOVA HD PLAYER WEB INTERFACE

Main File: index.html

Design Requirements:

- Premium Dark UI
- HD Visual Appearance
- Glassmorphism
- Responsive Layout
- Neon Blue Highlights
- Smooth Animations
- Mobile Touch Support
- Android TV Focus Support

Main Sections:

1. Home
2. Live TV
3. Movies
4. Series
5. Websites
6. Accounts
7. Settings
8. Video Player

7. WEBSITE MANAGEMENT

Features:

- Add Website
- Website URL
- Username
- Password
- Save Website
- Edit Website
- Delete Website
- Open Website
- Assign Account

Only authorized websites and media services should be used.

8. VIDEO PLAYER INTEGRATION

Playback Workflow:

1. User selects a media item.
2. HTML sends the media URL to NovaBridge.
3. Android validates the URL.
4. PlayerActivity opens.
5. Media3 ExoPlayer loads the media.
6. Fullscreen playback starts.
7. Remote controls operate the player.

The player must support appropriate HTTP(S) streams and report unsupported formats clearly.

9. DATA STORAGE

Persist the following:

- Website Information
- Account Names
- Usernames
- Encrypted Passwords
- User Preferences
- Playback Preferences

Data must remain available after application restart.

Deleting an account must remove its stored credentials.

10. PROJECT DIRECTORY STRUCTURE

NOVA_HD_PLAYER/

- settings.gradle.kts
- build.gradle.kts
- gradle.properties
- README.md
- PRD.md

app/

- build.gradle.kts
- proguard-rules.pro

app/src/main/

- AndroidManifest.xml

java/com/nova/hdplayer/

- MainActivity.kt
- PlayerActivity.kt
- NovaBridge.kt
- AccountManager.kt
- SecureStorage.kt

res/layout/

- activity_main.xml
- activity_player.xml

res/values/

- strings.xml
- colors.xml
- themes.xml

assets/

- index.html
- style.css
- app.js

.github/workflows/

- android-build.yml

11. GITHUB ACTIONS

Create automatic Android build workflow.

Requirements:

- Checkout Repository
- Install JDK 17
- Configure Gradle
- Resolve Dependencies
- Build Debug APK
- Upload APK Artifact
- Display Build Errors

Workflow File:

.github/workflows/android-build.yml

Build Command:

./gradlew assembleDebug

APK Output:

app/build/outputs/apk/debug/app-debug.apk

Release APK signing must use securely stored GitHub Secrets. Never commit signing keys or passwords.

12. USER INTERFACE REQUIREMENTS

Mobile:

- Responsive Design
- Touch Friendly Controls
- Portrait and Landscape Support
- Fullscreen Playback

Android TV:

- Landscape Interface
- Large Buttons
- Remote Navigation
- Focus Highlight
- Readable Text
- TV Launcher Support

13. PERFORMANCE REQUIREMENTS

- Smooth Navigation
- Efficient Memory Usage
- Stable Video Playback
- Proper Lifecycle Management
- No Unnecessary Background Services
- No Application Crashes
- Correct Error Messages

14. SECURITY REQUIREMENTS

- Secure Account Storage
- Encrypted Passwords
- URL Validation
- WebView Security
- No Unnecessary Permissions
- No Plain Text Credentials
- No Hardcoded API Keys
- HTTPS Preferred
- No Arbitrary JavaScript Execution

15. TESTING REQUIREMENTS

Test the following:

1. Application Installation
2. First Launch
3. Mobile Interface
4. Android TV Interface
5. D-Pad Navigation
6. Account Creation
7. Account Editing
8. Account Deletion
9. Encrypted Storage
10. Application Restart
11. Native Video Playback
12. HLS Playback
13. MP4 Playback
14. DASH Playback
15. Fullscreen Mode
16. Back Button
17. GitHub Actions Build

16. FINAL DELIVERABLES

The developer or AI must generate:

1. NOVA_HD_PLAYER_COMPLETE.zip

Complete Android Studio Project with all source files.

2. NOVA_HD_PLAYER.apk

Actual compiled Debug APK, if the build environment is available.

3. PRD.md

Complete Project Requirements Document.

4. README.md

Installation and Build Instructions.

5. GitHub Actions Workflow

Automatic APK Build Configuration.

17. ACCEPTANCE CRITERIA

Project will be considered complete only when:

- Android Studio Project opens successfully.
- Gradle Sync completes.
- Kotlin compilation succeeds.
- Mobile interface works.
- Android TV interface works.
- Remote navigation works.
- Accounts can be saved, edited and deleted.
- Passwords are encrypted.
- Native ExoPlayer works with supported test streams.
- GitHub Actions generates an APK artifact.

18. FINAL AI DEVELOPER INSTRUCTIONS

IMPORTANT:

Do not provide only sample code or theoretical explanations.

Create the entire project from scratch.

Generate all required source files and folder structures.

Use consistent package names and working imports.

Verify Gradle configuration and dependencies.

Fix all compilation errors that can be reproduced.

Create the complete ZIP archive.

Build the APK if Android SDK and build tools are available.

Never claim that an APK is tested unless it has actually been built and tested.

If a feature cannot be completed, clearly document the limitation.

FINAL GOAL:

A complete, professional, buildable NOVA HD Player Android application for Mobile and Android TV.

PROJECT NAME: NOVA HD PLAYER

VERSION: 1.0

STATUS: DEVELOPMENT SPECIFICATION