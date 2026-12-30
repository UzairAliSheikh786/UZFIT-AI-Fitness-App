# UZFIT — Android Studio Project (Java + XML)

**Application Name:** UZFIT — AI-Powered Fitness & Biomechanics Platform  
**Tagline:** Move Smarter. Train Better.  
**Language:** Java 17 (Zero Kotlin)  
**Layouts:** XML (Zero Jetpack Compose)  
**Target SDK:** API 34 (Min SDK 24 — Android 7.0+)

---

## 1. How to Open & Build in Android Studio

1. Open **Android Studio** (Hedgehog / Iguana / Jellyfish / Koala or newer).
2. Click **Open** and select the **`android/`** folder inside this repository.
3. Let Android Studio run **Gradle Sync** (downloads AndroidX + Material libraries automatically).
4. Choose an **Android Emulator** (API 26–34 recommended) or connect a physical phone with USB debugging enabled.
5. Click **Run ▶** (Shift + F10) to install and launch **UZFIT**.
6. To export an APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

> **Demo Login Credentials:** `demo@uzfit.app` / `uzfit1234`  
> (You can also tap **Use Demo Account** on the Login screen or register a new local account.)

---

## 2. Project Structure

```text
android/
├── build.gradle                              # Root Groovy build script (AGP 8.5.2)
├── settings.gradle                           # Project name "UZFIT", includes :app
├── gradle.properties
├── UZFIT_Postman_Collection.json             # Postman v2.1 collection (Assignment 4C)
└── app/
    ├── build.gradle                          # Java 17, AppCompat, Material, RecyclerView
    └── src/main/
        ├── AndroidManifest.xml               # Permissions & all 14 Activities registered
        ├── assets/uzfit_info.html            # Bundled HTML/CSS/JS page for WebView
        ├── java/com/uzfit/app/
        │   ├── UZFITApp.java                 # Restores saved Dark/Light theme on launch
        │   ├── activities/                   # 14 Java Activities
        │   ├── fragments/                    # OverviewFragment, WorkoutsFragment, ProgressFragment
        │   ├── adapters/                     # ListView, GridView, RecyclerView, ViewPager2, API
        │   ├── models/                       # Exercise, WorkoutCategory, WorkoutRecord, ApiItem
        │   ├── data/                         # SessionManager (SharedPreferences), DatabaseHelper (SQLite), SampleDataProvider
        │   └── network/                      # FitnessApiService (HttpURLConnection + org.json)
        └── res/
            ├── layout/                       # XML layouts (ConstraintLayout, LinearLayout, GridLayout)
            ├── drawable/                     # Vector icons + rounded card/hero backgrounds
            ├── menu/                         # Options, Drawer, Context, and Popup menus
            ├── values/                       # Light colors, themes, strings, dimens
            └── values-night/                 # Dark charcoal/emerald/gold theme resources
```

---

## 3. Implemented Assignment Requirements

### Assignment 1 — Feasibility Study
- Provided at root: **`../UZFIT_Feasibility_Study.md`**
- Covers introduction, problem statement, proposed solution, functional requirements, tech stack, APIs, technical & economic feasibility, risks/limitations, and open-source alternatives.

### Assignment 2 — Auth, UI & Layouts
- **Screens:** `SplashActivity`, `LoginActivity`, `RegisterActivity`, `ForgotPasswordActivity`, `ResetPasswordActivity`, `DashboardActivity`, `ProfileActivity`, Logout.
- **Validation & Controls:** Email/password validation, show/hide password toggle (`TextInputLayout`), simulated login & registration, explicit `Intent` navigation.
- **Persistence:** Login state, registered accounts, reset codes, profile data, and theme preference saved in `SharedPreferences` (`SessionManager.java`).
- **Resources:** Reusable strings in `strings.xml`, Light (`values/`) & Dark (`values-night/`) themes.
- **Layouts:** `ConstraintLayout` (`activity_splash.xml`, `activity_login.xml`), `LinearLayout` (`activity_register.xml`, `activity_profile.xml`), `GridLayout` (6 dashboard cards in `fragment_overview.xml`).

### Assignment 3 — Lists, Adapters & Navigation
- **ListView:** Exercise library (`WorkoutsFragment`, `ExerciseListActivity`) + REST API results (`ApiDemoActivity`).
- **GridView:** Workout category selector (`WorkoutsFragment` with `CategoryGridAdapter`).
- **Custom Adapters:** `ExerciseListAdapter`, `CategoryGridAdapter`, `ApiDataAdapter`.
- **RecyclerView:** SQLite workout history (`ProgressFragment` with `WorkoutRecyclerAdapter`).
- **Menus:** Options Menu (`menu_dashboard_options.xml`), Context Menu on long-press (`menu_exercise_context.xml`), Popup Menu on row/card overflow (`menu_workout_popup.xml`).
- **Navigation:** `DrawerLayout` + `NavigationView`, `TabLayout` + `ViewPager2` (`Overview`, `Workouts`, `Progress`).
- **Data-Source Separation:** `SampleDataProvider` (internal app data) vs `FitnessApiService` (HTTP REST / demo fallback).

### Assignment 4 — Persistence & Integration
- **SharedPreferences:** `SessionManager.java` (login state, accounts, profile, theme, reminders, API base URL, favorites).
- **SQLite:** `DatabaseHelper.java` (`uzfit.db` with `workouts`, `exercise_history`, and `user_progress` tables; create, insert, read, delete, and KPI aggregation).
- **REST API + JSON:** `FitnessApiService.java` using `HttpURLConnection` + `org.json` on a background thread with configurable base URL (`http://10.0.2.2:3000/api` default), error handling, and transparent demo fallback.
- **Postman Collection:** `android/UZFIT_Postman_Collection.json` with sample requests & JSON responses.
- **WebView:** `WebViewActivity.java` with `INTERNET` permission, JavaScript enabled, `WebViewClient`, URL bar, Back navigation, and Reload button loading `assets/uzfit_info.html`.
- **Maps (Optional, Keyless):** `MapActivity.java` showing a sample UZFIT Performance Lab marker (`31.5204° N, 74.3587° E`) using implicit `geo:` intent + OpenStreetMap WebView fallback (no secret API key needed).

---

## 4. Live Demonstration Walkthrough

1. Launch the app → **Splash Screen** displays logo & tagline, then routes to **Login**.
2. Tap **Use Demo Account** → **Sign In** (show password toggle & validation first if asked).
3. Optional: show **Forgot Password** → generated 6-digit demo code → **Reset Password**.
4. On **Dashboard (`Overview` tab)**: point out the `GridLayout` 6 cards and real SQLite KPIs (`Sessions`, `Total Reps`, `Est. kcal`).
5. Open the **Navigation Drawer** (hamburger icon) and **Options Menu** (3-dot icon) → demonstrate **Toggle Theme** (Dark ↔ Light).
6. Switch to **Workouts tab**: tap a category in `GridView` to filter `ListView`, then **long-press** an exercise to show the **Context Menu**.
7. Tap the **+** FAB (`LogWorkoutActivity`) → save a workout into **SQLite**.
8. Switch to **Progress tab**: show the newly saved workout in `RecyclerView` and tap its 3-dot icon to show the **Popup Menu** (`View Details` / `Delete Record`).
9. Open **AI Fitness Coach** and **Body & Biomechanics** (calculate & save BMI to SQLite).
10. Open **REST API Demo**: tap **Fetch Exercises** to demonstrate HTTP GET + JSON parsing + raw JSON preview (and honest demo fallback if backend isn't running).
11. Open **UZFIT Info Web** (`WebView`): show interactive JS tip button, URL bar, Back navigation, and Reload.
12. Open **Fitness Location** (`MapActivity`): demonstrate keyless Maps intent / OpenStreetMap preview.
13. Open **Profile** → edit name/goal, save to `SharedPreferences`, then **Logout**.

---

## 5. Viva Preparation Q&A

1. **Why use `SharedPreferences` vs `SQLite`?**  
   `SharedPreferences` stores lightweight key-value pairs (login state, theme, username, API URL). `SQLite` stores structured relational rows that need querying and aggregation (`workouts`, `exercise_history`, `user_progress`).
2. **What is the role of an Adapter?**  
   An Adapter (`BaseAdapter`, `RecyclerView.Adapter`) bridges a Java data list (`List<Exercise>`) to UI views (`ListView`, `GridView`, `RecyclerView`), using the `ViewHolder` pattern for smooth scrolling.
3. **How are Options, Context, and Popup Menus different?**  
   Options Menu lives in the top app bar (`onCreateOptionsMenu`); Context Menu appears on long-press of a view (`registerForContextMenu`); Popup Menu anchors to a specific button (`new PopupMenu(context, view)`).
4. **Why run `HttpURLConnection` on a background thread?**  
   Android throws `NetworkOnMainThreadException` if network I/O runs on the UI thread. `FitnessApiService` uses `ExecutorService` and posts parsed JSON results back to the UI via `Handler(Looper.getMainLooper())`.
5. **What does `WebViewClient` do?**  
   It keeps clicked links inside the app's `WebView` instead of launching the external browser, and lets us show/hide the loading progress bar (`onPageStarted` / `onPageFinished`).
6. **How does Day/Night theming work?**  
   Colors and themes are duplicated in `res/values/` (light) and `res/values-night/` (dark). Calling `AppCompatDelegate.setDefaultNightMode(...)` automatically swaps them.
7. **Why is `10.0.2.2` used as the default emulator API URL?**  
   Inside the Android Emulator, `127.0.0.1` refers to the emulator itself; `10.0.2.2` routes to the host computer's `localhost`.

## Search Keywords

android, android-development, java, xml-layouts, fitness-app, ai-fitness, workout-tracker, material-design, sqlite, sharedpreferences, mobile-app-development
