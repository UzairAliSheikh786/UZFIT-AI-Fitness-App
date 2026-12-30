package com.uzfit.app.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.uzfit.app.R;
import com.uzfit.app.data.DatabaseHelper;
import com.uzfit.app.data.SampleDataProvider;
import com.uzfit.app.models.Exercise;

import java.util.ArrayList;
import java.util.List;

/**
 * Inserts a new workout record into SQLite (Assignment 4B).
 */
public class LogWorkoutActivity extends AppCompatActivity {

    private TextInputEditText etTitle;
    private Spinner spExercise;
    private TextInputEditText etSets;
    private TextInputEditText etReps;
    private TextInputEditText etDuration;
    private TextInputEditText etRom;
    private TextInputEditText etNotes;
    private DatabaseHelper dbHelper;
    private List<Exercise> exercises;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_workout);

        dbHelper = new DatabaseHelper(this);
        MaterialToolbar toolbar = findViewById(R.id.toolbar_log_workout);
        toolbar.setNavigationOnClickListener(v -> finish());

        etTitle = findViewById(R.id.et_log_title);
        spExercise = findViewById(R.id.sp_log_exercise);
        etSets = findViewById(R.id.et_log_sets);
        etReps = findViewById(R.id.et_log_reps);
        etDuration = findViewById(R.id.et_log_duration);
        etRom = findViewById(R.id.et_log_rom);
        etNotes = findViewById(R.id.et_log_notes);

        exercises = SampleDataProvider.getExercises();
        List<String> names = new ArrayList<>();
        for (Exercise e : exercises) {
            names.add(e.getName());
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, names);
        spExercise.setAdapter(spinnerAdapter);

        // Preselect if launched from an exercise card/row
        String preselected = getIntent().getStringExtra("exercise_name");
        if (preselected != null) {
            int idx = names.indexOf(preselected);
            if (idx >= 0) {
                spExercise.setSelection(idx);
            }
            etTitle.setText(preselected + " Session");
        } else {
            etTitle.setText("Evening Training Session");
        }

        findViewById(R.id.btn_log_save).setOnClickListener(v -> saveWorkout());
    }

    private void saveWorkout() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Enter a session title.");
            return;
        }

        int pos = spExercise.getSelectedItemPosition();
        Exercise selected = pos >= 0 && pos < exercises.size() ? exercises.get(pos) : exercises.get(0);

        int sets = parseIntSafe(etSets, 3);
        int reps = parseIntSafe(etReps, 30);
        int duration = parseIntSafe(etDuration, 15);
        double rom = parseDoubleSafe(etRom, 70.0);
        String notes = etNotes.getText() != null ? etNotes.getText().toString().trim() : "";

        long id = dbHelper.insertWorkout(
                title,
                selected.getName(),
                selected.getCategory(),
                Math.max(1, sets),
                Math.max(1, reps),
                Math.max(1, duration),
                Math.max(0.0, rom),
                notes
        );

        if (id > 0) {
            Toast.makeText(this, "Saved to SQLite (ID #" + id + ")", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to save workout record.", Toast.LENGTH_SHORT).show();
        }
    }

    private int parseIntSafe(TextInputEditText field, int fallback) {
        try {
            String raw = field.getText() != null ? field.getText().toString().trim() : "";
            return raw.isEmpty() ? fallback : Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private double parseDoubleSafe(TextInputEditText field, double fallback) {
        try {
            String raw = field.getText() != null ? field.getText().toString().trim() : "";
            return raw.isEmpty() ? fallback : Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
