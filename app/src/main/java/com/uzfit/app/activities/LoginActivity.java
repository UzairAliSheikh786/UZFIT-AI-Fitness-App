package com.uzfit.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.uzfit.app.R;
import com.uzfit.app.data.SessionManager;

/**
 * Login screen with input validation, show/hide password (XML endIconMode),
 * demo account helper, and SharedPreferences session persistence.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);
        etEmail = findViewById(R.id.et_login_email);
        etPassword = findViewById(R.id.et_login_password);

        findViewById(R.id.btn_login_submit).setOnClickListener(v -> attemptLogin());

        findViewById(R.id.btn_fill_demo).setOnClickListener(v -> {
            etEmail.setText(SessionManager.DEMO_EMAIL);
            etPassword.setText(SessionManager.DEMO_PASS);
            Toast.makeText(this, "Demo credentials filled — tap Sign In", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.tv_forgot_password).setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));

        findViewById(R.id.tv_go_register).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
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

        if (sessionManager.login(email, password)) {
            Toast.makeText(this, "Welcome to UZFIT!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Invalid email or password. Try demo@uzfit.app / uzfit1234", Toast.LENGTH_LONG).show();
        }
    }
}
