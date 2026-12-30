package com.uzfit.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.uzfit.app.R;
import com.uzfit.app.data.SessionManager;

/**
 * Generates a simulated 6-digit password reset code saved in SharedPreferences.
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private TextView tvResult;
    private MaterialButton btnGoReset;
    private SessionManager sessionManager;
    private String generatedCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        sessionManager = new SessionManager(this);
        etEmail = findViewById(R.id.et_forgot_email);
        tvResult = findViewById(R.id.tv_forgot_result);
        btnGoReset = findViewById(R.id.btn_go_reset);

        findViewById(R.id.btn_forgot_back).setOnClickListener(v -> finish());

        findViewById(R.id.btn_forgot_submit).setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError(getString(R.string.error_invalid_email));
                return;
            }
            generatedCode = sessionManager.createResetCode(email);
            tvResult.setVisibility(View.VISIBLE);
            if (generatedCode != null) {
                tvResult.setText("Demo Reset Code: " + generatedCode
                        + "\n(Displayed locally because no email server is connected.)");
                btnGoReset.setVisibility(View.VISIBLE);
            } else {
                tvResult.setText("No local account found for that email. Try demo@uzfit.app or register first.");
                btnGoReset.setVisibility(View.GONE);
            }
        });

        btnGoReset.setOnClickListener(v -> {
            Intent intent = new Intent(this, ResetPasswordActivity.class);
            intent.putExtra("demo_code", generatedCode);
            startActivity(intent);
        });
    }
}
