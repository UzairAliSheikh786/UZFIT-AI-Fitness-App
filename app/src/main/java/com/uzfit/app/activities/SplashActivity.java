package com.uzfit.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.uzfit.app.R;
import com.uzfit.app.data.SessionManager;

/**
 * Launcher Splash Screen displaying UZFIT branding and routing based on session state.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1400L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        SessionManager sessionManager = new SessionManager(this);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent next;
            if (sessionManager.isLoggedIn()) {
                next = new Intent(SplashActivity.this, DashboardActivity.class);
            } else {
                next = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(next);
            finish();
        }, SPLASH_DELAY_MS);
    }
}
