package com.uzfit.app.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.uzfit.app.R;
import com.uzfit.app.data.DatabaseHelper;
import com.uzfit.app.data.SessionManager;

import java.util.List;
import java.util.Locale;

/**
 * Body & Biomechanics screen with BMI calculator, joint-angle reference thresholds,
 * and SQLite progress history log.
 */
public class BiomechanicsActivity extends AppCompatActivity {

    private TextInputEditText etHeight;
    private TextInputEditText etWeight;
    private TextView tvResult;
    private TextView tvLog;
    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_biomechanics);

        sessionManager = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_biomechanics);
        toolbar.setNavigationOnClickListener(v -> finish());

        etHeight = findViewById(R.id.et_bio_height);
        etWeight = findViewById(R.id.et_bio_weight);
        tvResult = findViewById(R.id.tv_bio_result);
        tvLog = findViewById(R.id.tv_bio_progress_log);

        etHeight.setText(String.valueOf(sessionManager.getHeightCm()));
        etWeight.setText(String.valueOf(sessionManager.getWeightKg()));

        findViewById(R.id.btn_bio_calculate).setOnClickListener(v -> calculateAndSave());
        refreshProgressLog();
    }

    private void calculateAndSave() {
        try {
            String rawHeight = etHeight.getText() != null ? etHeight.getText().toString().trim() : "";
            String rawWeight = etWeight.getText() != null ? etWeight.getText().toString().trim() : "";
            double heightCm = Double.parseDouble(rawHeight);
            double weightKg = Double.parseDouble(rawWeight);
            if (heightCm < 90 || heightCm > 250 || weightKg < 25 || weightKg > 300) {
                Toast.makeText(this, "Enter realistic height (90–250 cm) and weight (25–300 kg).", Toast.LENGTH_SHORT).show();
                return;
            }
            double heightM = heightCm / 100.0;
            double bmi = weightKg / (heightM * heightM);
            String category = bmi < 18.5 ? "Underweight"
                    : bmi < 25.0 ? "Healthy Range"
                    : bmi < 30.0 ? "Overweight"
                    : "Obese";

            String formatted = String.format(Locale.US, "BMI: %.1f (%s)", bmi, category);
            tvResult.setText(formatted);

            sessionManager.saveProfile(
                    sessionManager.getUserName(),
                    sessionManager.getAge(),
                    (float) heightCm,
                    (float) weightKg,
                    sessionManager.getPrimaryGoal()
            );
            dbHelper.insertProgressEntry("BMI", Math.round(bmi * 10.0) / 10.0, "kg/m²");
            refreshProgressLog();
            Toast.makeText(this, "BMI saved to SQLite progress log", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Please enter valid numeric values.", Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshProgressLog() {
        List<String> entries = dbHelper.getRecentProgressEntries();
        if (entries.isEmpty()) {
            tvLog.setText("No progress entries recorded yet.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (String line : entries) {
            sb.append("• ").append(line).append("\n");
        }
        tvLog.setText(sb.toString().trim());
    }
}
