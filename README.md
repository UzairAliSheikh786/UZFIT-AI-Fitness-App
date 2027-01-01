# UZFIT — Android Fitness Application

**Move Smarter. Train Better.**

UZFIT is an Android fitness application developed as a Java and XML-based software engineering project. It brings together workout browsing, workout logging, progress history, profile preferences, and educational fitness guidance in one mobile app.

> **Project status:** Academic / portfolio project. Some flows use local demo data or simulated behaviour. It is not a production medical, coaching, or health-monitoring product.

## Highlights

- Android application built with **Java 17** and **XML layouts** (no Kotlin or Jetpack Compose).
- Dashboard with Overview, Workouts, and Progress sections.
- Exercise catalogue with ListView and GridView adapters.
- Workout logging and local workout history using SQLite.
- Profile, session preferences, and theme settings using SharedPreferences.
- Light and dark themes.
- Rule-based fitness guidance in the AI Coach demo.
- REST API demonstration using HttpURLConnection and JSON parsing.
- WebView demonstration and map/location hand-off.
- Postman collection for API demonstration.

## Technology Stack

| Area | Technologies |
| --- | --- |
| Android | Java 17, Android SDK, AndroidX |
| UI | XML, Material Components, ConstraintLayout, RecyclerView, ViewPager2 |
| Local storage | SharedPreferences, SQLite |
| Networking | HttpURLConnection, JSON |
| Web integration | WebView |
| Build | Gradle, Android Gradle Plugin 8.5.2 |

## Project Structure

```text
.
├── app/
│   ├── src/main/
│   │   ├── java/com/uzfit/app/
│   │   │   ├── activities/
│   │   │   ├── adapters/
│   │   │   ├── data/
│   │   │   ├── fragments/
│   │   │   ├── models/
│   │   │   └── network/
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── menu/
│   │   │   ├── values/
│   │   │   └── values-night/
│   │   └── assets/
│   └── build.gradle
├── gradle/
├── UZFIT_Postman_Collection.json
├── build.gradle
└── settings.gradle
```

## Run the Project

1. Install Android Studio and a compatible JDK 17.
2. Clone this repository.
3. Open the repository root in Android Studio.
4. Allow Gradle to sync and download dependencies.
5. Run the app on an emulator or a connected Android device.

Command-line build (from the repository root, after installing Gradle 8.7 and Android SDK 34):

```bash
gradle assembleDebug
```

The project uses **compileSdk 34**, **minSdk 24**, and **targetSdk 34**. Android Studio may request the Android 14 (API 34) SDK platform.

## Demo Account

The project includes a local demo sign-in flow:

- Email: `demo@uzfit.app`
- Password: `uzfit1234`

You can also use the in-app demo account option where available. These are demonstration credentials, not a production authentication service.

## Data and API Behaviour

- SharedPreferences stores lightweight app preferences and demo session data.
- SQLite stores local workout and progress records.
- The API demonstration uses a configurable base URL. The default emulator host address is `http://10.0.2.2:3000/api`.
- If the API server is unavailable, parts of the demo may show sample/fallback data. A successful UI response does not prove a live backend request succeeded.

## Important Limitations and Security Notes

- Authentication and password recovery are academic/demo flows; do not use real passwords or personal information.
- The AI Coach is rule-based guidance, not a trained AI model or medical advice.
- Sample workout content and API fallback data are illustrative.
- Cleartext networking is disabled by default. The network security configuration permits HTTP only to the Android emulator host `10.0.2.2` for the local demo API; use HTTPS for every non-local backend.
- Android app backup is disabled to reduce exposure of local demo account and workout data.
- Local demo passwords are stored as salted PBKDF2 hashes. Existing plaintext demo records are upgraded after a successful login; authentication remains local-only and is not production identity management.
- The WebView accepts HTTPS pages and the bundled local guide only; mixed content and insecure HTTP navigation are blocked.
- No production security audit or complete automated device-test run is claimed in this repository.

## Testing Checklist

Before presenting or releasing a build, verify these flows on an emulator or physical device:

- [ ] Fresh install and app launch
- [ ] Register, login, logout, and session restoration
- [ ] Form validation and password recovery demo
- [ ] Workout browsing and category selection
- [ ] Log, edit, and view workout history
- [ ] Profile and theme preference persistence
- [ ] API success, timeout, and unavailable-server behaviour
- [ ] WebView navigation and back handling
- [ ] Map/location hand-off
- [ ] Rotation, small-screen layout, and dark mode

## Author

**Uzair Ali**  
BS Software Engineering Student

- GitHub: [@UzairAliSheikh786](https://github.com/UzairAliSheikh786)
- LinkedIn: [Uzair Ali](https://www.linkedin.com/in/uzair-ali-293040375/)

---

*Built for learning, experimentation, and continuous improvement.*

## Search Keywords

android, android-app, android-development, java, java-android, xml-layouts, android-studio, fitness-app, workout-tracker, exercise-library, fitness-tracking, workout-logging, workout-history, progress-tracking, sqlite, sharedpreferences, material-design, constraintlayout, listview, gridview, adapters, android-fragments, android-activities, intents, webview, map-integration, httpurlconnection, rest-api, json-parsing, gradle, dark-mode, mobile-application, software-engineering, academic-project
