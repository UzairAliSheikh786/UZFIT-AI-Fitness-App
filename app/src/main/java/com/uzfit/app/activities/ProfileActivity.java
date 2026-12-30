package com.uzfit.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.uzfit.app.R;
import com.uzfit.app.data.SessionManager;

/**
 * Profile and Settings screen persisting data and dark/light theme choice in SharedPreferences.
 */
public class ProfileActivity extends AppCompatActivity {

    private TextView tvHeaderName;
    private TextView tvHeaderEmail;
    private TextInputEditText etName;
    private TextInputEditText etGoal;
    private TextInputEditText etAge;
    private TextInputEditText etHeight;
    private TextInputEditText etWeight;
    private SwitchCompat swDarkMode;
    private SwitchCompat swReminders;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);
        MaterialToolbar toolbar = findViewById(R.id.toolbar_profile);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvHeaderName = findViewById(R.id.tv_prof_header_name);
        tvHeaderEmail = findViewById(R.id.tv_prof_header_email);
        etName = findViewById(R.id.et_prof_name);
        etGoal = findViewById(R.id.et_prof_goal);
        etAge = findViewById(R.id.et_prof_age);
        etHeight = findViewById(R.id.et_prof_height);
        etWeight = findViewById(R.id.et_prof_weight);
        swDarkMode = findViewById(R.id.sw_dark_mode);
        swReminders = findViewById(R.id.sw_reminders);

        loadProfile();

        swDarkMode.setOnCheckedChangeListener((btn, checked) -> {
            sessionManager.setDarkModeEnabled(checked);
            AppCompatDelegate.setDefaultNightMode(
                    checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        swReminders.setOnCheckedChangeListener((btn, checked) ->
                sessionManager.setRemindersEnabled(checked));

        findViewById(R.id.btn_prof_save).setOnClickListener(v -> saveProfile());

        findViewById(R.id.btn_prof_logout).setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void loadProfile() {
        String name = sessionManager.getUserName();
        tvHeaderName.setText(name);
        tvHeaderEmail.setText(sessionManager.getUserEmail());
        etName.setText(name);
        etGoal.setText(sessionManager.getPrimaryGoal());
        etAge.setText(String.valueOf(sessionManager.getAge()));
        etHeight.setText(String.valueOf(sessionManager.getHeightCm()));
        etWeight.setText(String.valueOf(sessionManager.getWeightKg()));
        swDarkMode.setChecked(sessionManager.isDarkModeEnabled());
        swReminders.setChecked(sessionManager.isRemindersEnabled());
    }

    private void saveProfile() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String goal = etGoal.getText() != null ? etGoal.getText().toString().trim() : "Strength & Form Mastery";
        if (TextUtils.isEmpty(name)) {
            etName.setError("Name cannot be empty.");
            return;
        }
        int age = parseIntSafe(etAge, -1);
        float height = parseFloatSafe(etHeight, -1.0f);
        float weight = parseFloatSafe(etWeight, -1.0f);

        if (age < 13 || age > 100) {
            etAge.setError("Enter age between 13 and 100.");
            Toast.makeText(this, "Enter a valid age (13–100).", Toast.LENGTH_SHORT).show();
            return;
        }
        if (height < 90.0f || height > 250.0f) {
            etHeight.setError("Enter height between 90 and 250 cm.");
            Toast.makeText(this, "Enter a valid height (90–250 cm).", Toast.LENGTH_SHORT).show();
            return;
        }
        if (weight < 25.0f || weight > 300.0f) {
            etWeight.setError("Enter weight between 25 and 300 kg.");
            Toast.makeText(this, "Enter a valid weight (25–300 kg).", Toast.LENGTH_SHORT).show();
            return;
        }

        sessionManager.saveProfile(name, age, height, weight, goal);
        tvHeaderName.setText(name);
        Toast.makeText(this, "Profile saved to SharedPreferences", Toast.LENGTH_SHORT).show();
    }

    private int parseIntSafe(TextInputEditText field, int fallback) {
        try {
            String raw = field.getText() != null ? field.getText().toString().trim() : "";
            return raw.isEmpty() ? fallback : Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private float parseFloatSafe(TextInputEditText field, float fallback) {
        try {
            String raw = field.getText() != null ? field.getText().toString().trim() : "";
            return raw.isEmpty() ? fallback : Float.parseFloat(raw);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
