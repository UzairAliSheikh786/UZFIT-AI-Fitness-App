package com.uzfit.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.uzfit.app.R;
import com.uzfit.app.data.SessionManager;

/**
 * Registration screen saving simulated local accounts in SharedPreferences.
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirm;
    private Spinner spGoal;
    private SessionManager sessionManager;

    private final String[] goals = {
            "Strength & Form Mastery",
            "Muscle Building",
            "Fat Loss & Conditioning",
            "Mobility & Posture"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        sessionManager = new SessionManager(this);
        etName = findViewById(R.id.et_reg_name);
        etEmail = findViewById(R.id.et_reg_email);
        etPassword = findViewById(R.id.et_reg_password);
        etConfirm = findViewById(R.id.et_reg_confirm);
        spGoal = findViewById(R.id.sp_reg_goal);

        ArrayAdapter<String> goalAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, goals);
        spGoal.setAdapter(goalAdapter);

        findViewById(R.id.btn_register_back).setOnClickListener(v -> finish());
        findViewById(R.id.tv_go_login).setOnClickListener(v -> finish());
        findViewById(R.id.btn_reg_submit).setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirm = etConfirm.getText() != null ? etConfirm.getText().toString() : "";
        String goal = spGoal.getSelectedItem() != null ? spGoal.getSelectedItem().toString() : goals[0];

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email)
                || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirm)) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }
        if (name.length() < 2) {
            etName.setError("Enter at least 2 characters.");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_invalid_email));
            return;
        }
        if (password.length() < 6) {
            etPassword.setError(getString(R.string.error_short_password));
            return;
        }
        if (!password.equals(confirm)) {
            etConfirm.setError(getString(R.string.error_password_mismatch));
            return;
        }

        if (sessionManager.registerAccount(name, email, password, goal)) {
            Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {
            Toast.makeText(this, "An account with this email already exists.", Toast.LENGTH_LONG).show();
        }
    }
}
