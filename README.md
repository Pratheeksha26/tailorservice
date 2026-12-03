# Tailor Service

Tailor Service is a native Android application for connecting customers with tailors. It provides role-based dashboards for **customers, tailors, and administrators**, along with authentication, garment measurements, appointments, and appointment status tracking.

The app is built with **Kotlin**, uses Firebase for authentication and cloud data storage, and follows a package structure divided by activities, fragments, adapters, models, and utilities.

## Features

### Authentication
- Firebase email/password registration and login
- Automatic session restoration
- Role-based navigation after login
- Separate dashboards for admins, tailors, and customers

### Customer Features
- Register an account and sign in
- Manage personal profile information
- Submit and view garment measurements
- Browse available tailors
- Create and view appointments

### Tailor Features
- View assigned appointments
- Browse appointments by workflow status
- Update appointment progress
- View customer and measurement details

### Admin Features
- View registered users
- View registered tailors
- Manage appointments and users
- Monitor service activity

### Appointment Workflow
The app includes appointment views for the following states:

- **Appointment:** Newly created appointments
- **Approved:** Accepted appointments
- **In Progress:** Work currently being completed
- **Completed:** Finished appointments

## Tech Stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| Platform | Android |
| UI | XML layouts, ViewBinding, DataBinding |
| Minimum SDK | API 24 (Android 7.0) |
| Target/Compile SDK | API 34 (Android 14) |
| Backend | Firebase Authentication, Cloud Firestore, Firebase Storage |
| Navigation | AndroidX Navigation |
| UI Components | Material Components, RecyclerView, ViewPager |
| Image Loading | Glide |
| Async Operations | Kotlin Coroutines |
| Build System | Gradle Kotlin DSL |
| Testing | JUnit and Espresso |

## Architecture

The project uses Android Activities and Fragments with Firebase accessed directly from the app layer.

```text
app/src/main/java/com/example/tailorservice/
├── activities/       # Authentication, dashboards, and measurement screens
├── adapters/         # RecyclerView and ViewPager adapters
├── fragments/        # Role-specific UI and workflow screens
├── models/           # Firestore data models
└── utils/            # Shared Firebase and helper utilities
```

## Project Structure

```text
TAILOR-SERVICE/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/tailorservice/
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   ├── test/                 # Local unit tests
│   │   └── androidTest/          # Instrumented Android tests
│   ├── build.gradle.kts          # App module configuration
│   └── proguard-rules.pro
├── gradle/
│   ├── libs.versions.toml        # Dependency version catalog
│   └── wrapper/
├── build.gradle.kts              # Project-level Gradle configuration
├── settings.gradle.kts
├── gradlew                       # Unix Gradle wrapper
└── gradlew.bat                   # Windows Gradle wrapper
```

## Key Source Components

### Activities

- `LoginActivity` — Firebase login and role-based dashboard routing
- `RegisterActivity` — Account registration
- `UserDashboardActivity` — Customer dashboard
- `TailorDashboardActivity` — Tailor dashboard
- `AdminDashboardActivity` — Administrator dashboard
- `MeasurementActivity` — Add garment measurements
- `ViewMeasurementActivity` — Review saved measurements

### Fragments

- `AppointmentFragment` — Appointment creation and scheduling
- `AppointmentListFragment` — Appointment overview
- `ApprovedFragment` — Approved appointments
- `InProgressFragment` — In-progress appointments
- `CompletedFragment` — Completed appointments
- `AdminUserListFragment` — User management for administrators
- `TailorListFragment` — Tailor directory and selection
- `UserAppointmentFragment` — Customer appointment information

### Models

- `User` — Customer account data
- `Tailor` — Tailor account data
- `Admin` — Administrator account data
- `Appointment` — Appointment details and status
- `Measurement` — Customer garment measurements

## Firebase Setup

This app uses Firebase services. Firebase configuration is applied through the Google Services Gradle plugin.

### 1. Create a Firebase project

1. Open the [Firebase Console](https://console.firebase.google.com/).
2. Create a Firebase project or select an existing project.
3. Add an Android application to the project.
4. Set the Android package name to:

```text
com.example.tailorservice
```

### 2. Download configuration

Download `google-services.json` from the Firebase project settings and place it in:

```text
app/google-services.json
```

> This file is required for Firebase Authentication and Firestore to work. Do not commit real or private configuration credentials to public repositories.

### 3. Enable Firebase services

Enable the following products in Firebase:

- **Authentication** → Email/Password provider
- **Cloud Firestore** → Create database
- **Storage** — if image upload features are used

### 4. Configure Firestore collections

The login implementation expects user records to be stored in the `users` collection. Records may use either of these formats:

- The Firestore document ID is the Firebase Authentication UID.
- The document contains a `userId` field matching the Firebase Authentication UID.

Each user document should include a `userType` field:

```text
admin
customer
or tailor
```

After login, the app routes the user to the matching dashboard based on `userType`. The fallback is the customer dashboard.

## Building the Project

### Prerequisites

- Android Studio (recent stable release recommended)
- JDK 11 or newer
- Android SDK Platform 34
- An emulator or Android device running Android 7.0 (API 24) or newer
- Internet access for Gradle dependencies and Firebase

### Run with Android Studio

1. Clone the repository:

```bash
git clone https://github.com/Pratheeksha26/TAILOR-SERVICE.git
```

2. Open the project directory in Android Studio.
3. Add `app/google-services.json` for your Firebase project.
4. Allow Gradle synchronization to complete.
5. Select an emulator or connected device.
6. Run the **app** configuration.

### Run from the terminal

Linux/macOS:

```bash
./gradlew assembleDebug
```

Windows:

```powershell
gradlew.bat assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Testing

Run local unit tests:

```bash
./gradlew test
```

Run all checks and build tasks:

```bash
./gradlew check
```

Android instrumented tests require a connected device or running emulator:

```bash
./gradlew connectedAndroidTest
```

The project currently includes the standard Android test source sets for JUnit and Espresso.

## Security Recommendations

- Restrict Firebase API access with appropriate authentication and Firestore Security Rules.
- Do not expose unrestricted write access to user, appointment, measurement, or admin collections.
- Validate role changes on the backend or through secure rules rather than relying only on the Android client.
- Keep `google-services.json` configuration separate from API secrets and private credentials.
- Add password validation, account recovery, email verification, and user deletion flows where appropriate.
- Add input validation and limits to prevent malformed Firestore documents.

## Potential Improvements

- Add a repository or service layer for Firebase operations
- Introduce a ViewModel and a unidirectional UI state pattern
- Move role and appointment authorization into hardened Firebase rules
- Add end-to-end appointment and measurement tests
- Add pagination for large user and appointment lists
- Support offline caching and synchronization
- Add loading, empty, error, and retry states consistently
- Improve accessibility and support for dark mode
- Add CI workflows for Gradle builds and tests
- Add screenshots and a demo APK
- Add a license file

## Contributing

1. Fork the repository.
2. Create a feature branch:

```bash
git checkout -b feature/your-feature-name
```

3. Make and test your changes.
4. Commit your changes:

```bash
git commit -m "Add your feature"
```

5. Push the branch and open a Pull Request:

```bash
git push origin feature/your-feature-name
```

## License

No license has been specified for this repository. Add a `LICENSE` file if you intend to make the project open source and choose the permissions and limitations that apply.

## Author

**Pratheeksha26**

- GitHub: [@Pratheeksha26](https://github.com/Pratheeksha26)
