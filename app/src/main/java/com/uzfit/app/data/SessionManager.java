package com.uzfit.app.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Locale;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Manages local demo accounts, session state, profile information and preferences.
 *
 * Authentication remains local/demo-only; this is not a replacement for a
 * trusted server-side identity provider.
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
    private static final String KEY_RESET_EXPIRES_AT = "pending_reset_expires_at";
    private static final String KEY_RESET_ATTEMPTS = "pending_reset_attempts";
    private static final String KEY_FAVORITE_EXERCISES = "favorite_exercises";

    private static final int PBKDF2_ITERATIONS = 210_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32;
    private static final long RESET_CODE_TTL_MS = 10 * 60 * 1000L;
    private static final int MAX_RESET_ATTEMPTS = 5;

    public static final String DEFAULT_API_BASE_URL = "http://10.0.2.2:3000/api";
    public static final String DEMO_EMAIL = "demo@uzfit.app";
    public static final String DEMO_PASS = "uzfit1234";

    private final SharedPreferences prefs;
    private final SecureRandom secureRandom = new SecureRandom();

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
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
            demo.put("passwordSalt", createSalt());
            demo.put("passwordHash", hashPassword(DEMO_PASS, demo.getString("passwordSalt")));
            demo.put("passwordIterations", PBKDF2_ITERATIONS);
            demo.put("goal", "Strength & Form Mastery");
            accounts.put(demo);
            prefs.edit().putString(KEY_ACCOUNTS_JSON, accounts.toString()).apply();
        } catch (JSONException | RuntimeException ignored) {
            // Keep the app usable if secure password setup is unavailable.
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

    private String createSalt() {
        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);
        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    private String hashPassword(String password, String saltText) {
        byte[] passwordBytes = password.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        try {
            byte[] salt = Base64.decode(saltText, Base64.NO_WRAP);
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(passwordBytes, "HmacSHA256"));

            // PBKDF2 block index 1, encoded as four big-endian bytes.
            byte[] saltBlock = new byte[salt.length + 4];
            System.arraycopy(salt, 0, saltBlock, 0, salt.length);
            saltBlock[salt.length + 3] = 1;

            byte[] u = mac.doFinal(saltBlock);
            byte[] derived = u.clone();
            for (int i = 1; i < PBKDF2_ITERATIONS; i++) {
                u = mac.doFinal(u);
                for (int j = 0; j < derived.length; j++) {
                    derived[j] ^= u[j];
                }
            }
            return Base64.encodeToString(derived, Base64.NO_WRAP);
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing is unavailable", e);
        } finally {
            Arrays.fill(passwordBytes, (byte) 0);
        }
    }

    private boolean passwordMatches(JSONObject account, String password) {
        String salt = account.optString("passwordSalt", "");
        String expected = account.optString("passwordHash", "");
        if (salt.isEmpty() || expected.isEmpty()) {
            return false;
        }
        try {
            byte[] actualBytes = Base64.decode(hashPassword(password, salt), Base64.NO_WRAP);
            byte[] expectedBytes = Base64.decode(expected, Base64.NO_WRAP);
            return MessageDigest.isEqual(actualBytes, expectedBytes);
        } catch (RuntimeException e) {
            return false;
        }
    }

    private void storePassword(JSONObject account, String password) throws JSONException {
        String salt = createSalt();
        account.remove("password");
        account.put("passwordSalt", salt);
        account.put("passwordHash", hashPassword(password, salt));
        account.put("passwordIterations", PBKDF2_ITERATIONS);
    }

    /**
     * Registers a simulated local demo user. Passwords are stored as salted
     * PBKDF2 hashes, not plaintext. Returns false when the email already exists.
     */
    public boolean registerAccount(String name, String email, String password, String goal) {
        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);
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
            storePassword(account, password);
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
        } catch (JSONException | RuntimeException e) {
            return false;
        }
    }

    /**
     * Authenticates a local demo account. Existing legacy plaintext records are
     * upgraded to salted PBKDF2 hashes after a successful login.
     */
    public boolean login(String email, String password) {
        if (email == null || password == null) return false;
        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);
        JSONArray accounts = getAccountsArray();
        for (int i = 0; i < accounts.length(); i++) {
            JSONObject obj = accounts.optJSONObject(i);
            if (obj == null || !cleanEmail.equalsIgnoreCase(obj.optString("email"))) {
                continue;
            }

            boolean matches;
            if (!obj.optString("passwordHash", "").isEmpty()) {
                matches = passwordMatches(obj, password);
            } else {
                matches = password.equals(obj.optString("password"));
                if (matches) {
                    try {
                        storePassword(obj, password);
                        prefs.edit().putString(KEY_ACCOUNTS_JSON, accounts.toString()).apply();
                    } catch (JSONException | RuntimeException e) {
                        return false;
                    }
                }
            }

            if (matches) {
                prefs.edit()
                        .putBoolean(KEY_LOGGED_IN, true)
                        .putString(KEY_NAME, obj.optString("name", "Athlete"))
                        .putString(KEY_EMAIL, cleanEmail)
                        .putString(KEY_GOAL, obj.optString("goal", "Strength & Form Mastery"))
                        .apply();
                return true;
            }
            return false;
        }
        return false;
    }

    /**
     * Generates a six-digit local demo reset code. No email is sent.
     * Codes expire after ten minutes and allow at most five verification attempts.
     */
    public String createResetCode(String email) {
        if (email == null) return null;
        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);
        JSONArray accounts = getAccountsArray();
        boolean exists = false;
        for (int i = 0; i < accounts.length(); i++) {
            JSONObject obj = accounts.optJSONObject(i);
            if (obj != null && cleanEmail.equalsIgnoreCase(obj.optString("email"))) {
                exists = true;
                break;
            }
        }
        if (!exists) return null;

        String code = String.format(Locale.US, "%06d", secureRandom.nextInt(1_000_000));
        prefs.edit()
                .putString(KEY_RESET_EMAIL, cleanEmail)
                .putString(KEY_RESET_CODE, code)
                .putLong(KEY_RESET_EXPIRES_AT, System.currentTimeMillis() + RESET_CODE_TTL_MS)
                .putInt(KEY_RESET_ATTEMPTS, 0)
                .apply();
        return code;
    }

    /**
     * Validates the local demo reset code and replaces the password hash.
     */
    public boolean resetPassword(String code, String newPassword) {
        if (code == null || newPassword == null || newPassword.length() < 6) return false;

        String savedCode = prefs.getString(KEY_RESET_CODE, "");
        String resetEmail = prefs.getString(KEY_RESET_EMAIL, "");
        long expiresAt = prefs.getLong(KEY_RESET_EXPIRES_AT, 0L);
        int attempts = prefs.getInt(KEY_RESET_ATTEMPTS, 0);

        if (savedCode.isEmpty() || resetEmail.isEmpty()
                || System.currentTimeMillis() > expiresAt || attempts >= MAX_RESET_ATTEMPTS) {
            clearResetState();
            return false;
        }

        if (!savedCode.equals(code.trim())) {
            int nextAttempts = attempts + 1;
            if (nextAttempts >= MAX_RESET_ATTEMPTS) {
                clearResetState();
            } else {
                prefs.edit().putInt(KEY_RESET_ATTEMPTS, nextAttempts).apply();
            }
            return false;
        }

        JSONArray accounts = getAccountsArray();
        try {
            for (int i = 0; i < accounts.length(); i++) {
                JSONObject obj = accounts.optJSONObject(i);
                if (obj != null && resetEmail.equalsIgnoreCase(obj.optString("email"))) {
                    storePassword(obj, newPassword);
                    prefs.edit()
                            .putString(KEY_ACCOUNTS_JSON, accounts.toString())
                            .remove(KEY_RESET_EMAIL)
                            .remove(KEY_RESET_CODE)
                            .remove(KEY_RESET_EXPIRES_AT)
                            .remove(KEY_RESET_ATTEMPTS)
                            .apply();
                    return true;
                }
            }
        } catch (JSONException | RuntimeException ignored) {
            return false;
        }
        clearResetState();
        return false;
    }

    private void clearResetState() {
        prefs.edit()
                .remove(KEY_RESET_EMAIL)
                .remove(KEY_RESET_CODE)
                .remove(KEY_RESET_EXPIRES_AT)
                .remove(KEY_RESET_ATTEMPTS)
                .apply();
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
