<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Welldone Health - Doctor Portal & Clinic Queue Management App

Welldone Health is a high-fidelity, premium Android application built with **Jetpack Compose** and **Material Design 3**. Designed specifically for healthcare professionals, this app streamlines clinical operations by providing a unified dashboard to manage the patient queue, consult Electronic Health Records (EHR), track patient vitals history with visual trends, generate prescriptions, and stay in touch with reception and clinic staff.

View the app in AI Studio: [https://ai.studio/apps/3eb8b82e-5ec1-45a7-9cac-9d64084f2485](https://ai.studio/apps/3eb8b82e-5ec1-45a7-9cac-9d64084f2485)

---

## 🏗️ Technology Stack & Architecture

- **UI Framework**: Jetpack Compose (Material 3 components and styling)
- **Architecture**: MVVM (Model-View-ViewModel) with StateFlows
- **Navigation**: Jetpack Compose Navigation (10 distinct screen destinations)
- **Testing**: Robolectric (local UI/compose testing) and Roborazzi (visual regression/screenshot tests)
- **Build Engine**: Gradle 9.4.1 (Kotlin DSL `build.gradle.kts` configuration)

---

## 🌟 Key Features Implemented

1. **Doctor Authentication Flow** (`LoginScreen.kt`): Select doctor profiles, username/password forms, custom loading feedback, and login status sync.
2. **Dashboard Welcome Greeting** (`WelcomeScreen.kt`): Elegant physician welcome card showing active token status and quick navigation.
3. **Interactive Patient Queue Monitor** (`PatientQueueScreen.kt`):
   - **Metrics Bar**: Waiting list size, completed sessions count, delay signals, and billing statistics.
   - **Layout Manager**: Instantly switch between **Tiles (Grid)**, **List**, and **Table** formats.
   - **Status Streams**: View check-ins by status tabs (Queue, Recent, Delay) with full-text search capability.
   - **Check-In Drawer**: Slide-up sheet to register new patients.
4. **Electronic Health Records (EHR)** (`PatientEhrScreen.kt`): Access patient details, complaint history, vitals, and simulated lab-report file upload/delete operations.
5. **Vitals History Trends** (`PatientTrendsScreen.kt`): Track Blood Pressure, Pulse rate, Fasting/Post-prandial blood sugar, and Hemoglobin levels.
6. **Consultation Prescription Editor** (`PrescriptionScreen.kt`): Electronic prescription drafting pad with medicine recommendations lookup, digital signature line, and auto-save.
7. **Staff Messages Stream** (`MessagesView` in `MainActivity.kt`): Local communication hub to exchange instructions between the doctor and clinic nurses.
8. **Notification Log** (`NotificationsScreen.kt`): System log tracking patient check-ins, UPI payments, and ABHA registration consents.

---

## 🚀 How to Run Locally

### Prerequisites
- **Android Studio** (Koala | 2024.1.1 or newer is recommended)
- **JDK 17** (Ensure your Java Home points to JDK 17)

### Step-by-Step Instructions

1. **Clone/Open the Project**:
   - Open Android Studio.
   - Choose **Open** and select this directory (`/Users/mohitupraity/Downloads/healthcare-main`).

2. **Configure Environment Variables**:
   - Create a file named `.env` in this directory (refer to `.env.example`).
   - Set the `GEMINI_API_KEY` to your Gemini API key:
     ```env
     GEMINI_API_KEY=your_gemini_api_key
     ```

3. **Decoded Keystore Setup**:
   - The app's `build.gradle.kts` uses a custom signing configuration. The wrapper build is fully set up.
   - *Note:* I have already decoded the binary `debug.keystore` from `debug.keystore.base64` in the root folder, so the project compiles and builds out of the box without requiring you to remove the `signingConfig` line!

4. **Build and Run**:
   - **Using Android Studio**: Click the green **Run** button to compile and install the application on your active emulator or connected physical Android device.
   - **Using CLI**:
     ```bash
     # To build the debug APK
     ./gradlew assembleDebug
     
     # To install the debug APK on a connected device
     ./gradlew installDebug
     ```

5. **Running Local Tests**:
   - To run standard unit and Robolectric tests:
     ```bash
     ./gradlew test
     ```
   - To record/verify Roborazzi visual screenshot tests:
     ```bash
     ./gradlew recordRoborazziDebug
     ```
     *(Screenshots are generated and recorded inside `app/src/test/screenshots`)*
