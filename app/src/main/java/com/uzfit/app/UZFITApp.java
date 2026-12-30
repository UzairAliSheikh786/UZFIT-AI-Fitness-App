package com.uzfit.app;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.uzfit.app.data.SessionManager;

/**
 * Application entry point that applies the user's saved dark/light theme on startup.
 */
public class UZFITApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        SessionManager sessionManager = new SessionManager(this);
        if (sessionManager.isDarkModeEnabled()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}
