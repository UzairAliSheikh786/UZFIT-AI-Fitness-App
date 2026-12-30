package com.uzfit.app.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Random;

/**
 * Manages user session, simulated auth accounts, profile info, and app preferences
 * using Android SharedPreferences (Assignment 2 & Assignment 4A).
 */
public class SessionManager {
    private static final String PREF_NAME = "uzfit_shared_prefs";

    private static final String KEY_LOGGED_IN = "is_logged_in";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_GOAL = "user_goal";
    private static final String KEY_AGE = "user_age";
    private static final String KEY_HEIGHT = "user_height_cm";
    private static final String KEY_WEIGHT = "user_weight_kg";
    private static final String KEY_DARK_MODE = "dark_mode_enabled";
    private static final String KEY_NOTIFICATIONS = "reminders_enabled";
    private static final String KEY_API_URL = "api_base_url";
    private static final String KEY_ACCOUNTS_JSON = "registered_accounts_json";
    private static final String KEY_RESET_EMAIL = "pending_reset_email";
    private static final String KEY_RESET_CODE = "pending_reset_code";
    private static final String KEY_FAVORITE_EXERCISES = "favorite_exercises";

    public static final String DEFAULT_API_BASE_URL = "http://10.0.2.2:3000/api";
    public static final String DEMO_EMAIL = "demo@uzfit.app";
    public static final String DEMO_PASS = "uzfit1234";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        ensureDemoAccountExists();
    }

    private void ensureDemoAccountExists() {
        JSONArray accounts = getAccountsArray();
        for (int i = 0; i < accounts.length(); i++) {
            JSONObject obj = accounts.optJSONObject(i);
            if (obj != null && DEMO_EMAIL.equalsIgnoreCase(obj.optString("email"))) {
                return;
            }
        }
        try {
            JSONObject demo = new JSONObject();
            demo.put("name", "Uzair Demo");
            demo.put("email", DEMO_EMAIL);
            demo.put("password", DEMO_PASS);
            demo.put("goal", "Strength & Form Mastery");
            accounts.put(demo);
            prefs.edit().putString(KEY_ACCOUNTS_JSON, accounts.toString()).apply();
        } catch (JSONException ignored) {
            // Safe fallback
        }
    }

    private JSONArray getAccountsArray() {
        String raw = prefs.getString(KEY_ACCOUNTS_JSON, "[]");
        try {
            return new JSONArray(raw);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    /**
     * Registers a new simulated local user in SharedPreferences.
     * Returns false if the email already exists.
     */
    public boolean registerAccount(String name, String email, String password, String goal) {
        String cleanEmail = email.trim().toLowerCase();
        JSONArray accounts = getAccountsArray();
        for (int i = 0; i < accounts.length(); i++) {
            JSONObject obj = accounts.optJSONObject(i);
            if (obj != null && cleanEmail.equalsIgnoreCase(obj.optString("email"))) {
                return false;
            }
        }
        try {
            JSONObject account = new JSONObject();
            account.put("name", name.trim());
            account.put("email", cleanEmail);
            account.put("password", password);
            account.put("goal", goal);
            accounts.put(account);

            prefs.edit()
                    .putString(KEY_ACCOUNTS_JSON, accounts.toString())
                    .putBoolean(KEY_LOGGED_IN, true)
                    .putString(KEY_NAME, name.trim())
                    .putString(KEY_EMAIL, cleanEmail)
                    .putString(KEY_GOAL, goal)
                    .apply();
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    /**
     * Authenticates user against local SharedPreferences accounts.
     */
    public boolean login(String email, String password) {
        String cleanEmail = email.trim().toLowerCase();
        JSONArray accounts = getAccountsArray();
        for (int i = 0; i < accounts.length(); i++) {
            JSONObject obj = accounts.optJSONObject(i);
            if (obj != null
                    && cleanEmail.equalsIgnoreCase(obj.optString("email"))
                    && password.equals(obj.optString("password"))) {
                prefs.edit()
                        .putBoolean(KEY_LOGGED_IN, true)
                        .putString(KEY_NAME, obj.optString("name", "Athlete"))
                        .putString(KEY_EMAIL, cleanEmail)
                        .putString(KEY_GOAL, obj.optString("goal", "Strength & Form Mastery"))
                        .apply();
                return true;
            }
        }
        return false;
    }

    /**
     * Generates a 6-digit simulated password reset code for Forgot Password demo flow.
     */
    public String createResetCode(String email) {
        String cleanEmail = email.trim().toLowerCase();
        JSONArray accounts = getAccountsArray();
        boolean exists = false;
        for (int i = 0; i < accounts.length(); i++) {
            JSONObject obj = accounts.optJSONObject(i);
            if (obj != null && cleanEmail.equalsIgnoreCase(obj.optString("email"))) {
                exists = true;
                break;
            }
        }
        if (!exists) {
            return null;
        }
        String code = String.valueOf(100000 + new Random().nextInt(900000));
        prefs.edit()
                .putString(KEY_RESET_EMAIL, cleanEmail)
                .putString(KEY_RESET_CODE, code)
                .apply();
        return code;
    }

    /**
     * Validates reset code and updates the user's password in SharedPreferences.
     */
    public boolean resetPassword(String code, String newPassword) {
        String savedCode = prefs.getString(KEY_RESET_CODE, "");
        String resetEmail = prefs.getString(KEY_RESET_EMAIL, "");
        if (savedCode.isEmpty() || resetEmail.isEmpty() || !savedCode.equals(code.trim())) {
            return false;
        }
        JSONArray accounts = getAccountsArray();
        try {
            for (int i = 0; i < accounts.length(); i++) {
                JSONObject obj = accounts.optJSONObject(i);
                if (obj != null && resetEmail.equalsIgnoreCase(obj.optString("email"))) {
                    obj.put("password", newPassword);
                    prefs.edit()
                            .putString(KEY_ACCOUNTS_JSON, accounts.toString())
                            .remove(KEY_RESET_CODE)
                            .remove(KEY_RESET_EMAIL)
                            .apply();
                    return true;
                }
            }
        } catch (JSONException ignored) {
            return false;
        }
        return false;
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public void logout() {
        prefs.edit().putBoolean(KEY_LOGGED_IN, false).apply();
    }

    public String getUserName() {
        return prefs.getString(KEY_NAME, "Uzair Athlete");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_EMAIL, DEMO_EMAIL);
    }

    public String getPrimaryGoal() {
        return prefs.getString(KEY_GOAL, "Strength & Form Mastery");
    }

    public int getAge() {
        return prefs.getInt(KEY_AGE, 22);
    }

    public float getHeightCm() {
        return prefs.getFloat(KEY_HEIGHT, 175.0f);
    }

    public float getWeightKg() {
        return prefs.getFloat(KEY_WEIGHT, 72.0f);
    }

    public void saveProfile(String name, int age, float heightCm, float weightKg, String goal) {
        prefs.edit()
                .putString(KEY_NAME, name.trim())
                .putInt(KEY_AGE, age)
                .putFloat(KEY_HEIGHT, heightCm)
                .putFloat(KEY_WEIGHT, weightKg)
                .putString(KEY_GOAL, goal.trim())
                .apply();
    }

    public boolean isDarkModeEnabled() {
        return prefs.getBoolean(KEY_DARK_MODE, true);
    }

    public void setDarkModeEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public boolean isRemindersEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS, true);
    }

    public void setRemindersEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }

    public String getApiBaseUrl() {
        return prefs.getString(KEY_API_URL, DEFAULT_API_BASE_URL);
    }

    public void setApiBaseUrl(String url) {
        String clean = url == null ? DEFAULT_API_BASE_URL : url.trim();
        while (clean.endsWith("/")) {
            clean = clean.substring(0, clean.length() - 1);
        }
        if (clean.isEmpty()) {
            clean = DEFAULT_API_BASE_URL;
        }
        prefs.edit().putString(KEY_API_URL, clean).apply();
    }

    public void toggleFavoriteExercise(String exerciseName) {
        String current = prefs.getString(KEY_FAVORITE_EXERCISES, "");
        String token = exerciseName + ";";
        if (current.contains(token)) {
            current = current.replace(token, "");
        } else {
            current = current + token;
        }
        prefs.edit().putString(KEY_FAVORITE_EXERCISES, current).apply();
    }

    public boolean isFavoriteExercise(String exerciseName) {
        return prefs.getString(KEY_FAVORITE_EXERCISES, "").contains(exerciseName + ";");
    }
}
