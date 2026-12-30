package com.uzfit.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.uzfit.app.R;
import com.uzfit.app.data.SessionManager;

/**
 * Validates the 6-digit demo reset code and updates password in SharedPreferences.
 */
public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputEditText etCode;
    private TextInputEditText etNewPw;
    private TextInputEditText etConfirmPw;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        sessionManager = new SessionManager(this);
        etCode = findViewById(R.id.et_reset_code);
        etNewPw = findViewById(R.id.et_reset_new_pw);
        etConfirmPw = findViewById(R.id.et_reset_confirm_pw);

        String prefill = getIntent().getStringExtra("demo_code");
        if (prefill != null && !prefill.isEmpty()) {
            etCode.setText(prefill);
        }

        findViewById(R.id.btn_reset_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_reset_submit).setOnClickListener(v -> attemptReset());
    }

    private void attemptReset() {
        String code = etCode.getText() != null ? etCode.getText().toString().trim() : "";
        String newPw = etNewPw.getText() != null ? etNewPw.getText().toString() : "";
        String confirmPw = etConfirmPw.getText() != null ? etConfirmPw.getText().toString() : "";

        if (TextUtils.isEmpty(code) || TextUtils.isEmpty(newPw) || TextUtils.isEmpty(confirmPw)) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }
        if (newPw.length() < 6) {
            etNewPw.setError(getString(R.string.error_short_password));
            return;
        }
        if (!newPw.equals(confirmPw)) {
            etConfirmPw.setError(getString(R.string.error_password_mismatch));
            return;
        }

        if (sessionManager.resetPassword(code, newPw)) {
            Toast.makeText(this, "Password updated! Please sign in.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Invalid or expired reset code.", Toast.LENGTH_SHORT).show();
        }
    }
}
