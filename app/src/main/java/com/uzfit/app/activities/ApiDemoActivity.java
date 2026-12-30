package com.uzfit.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.uzfit.app.R;
import com.uzfit.app.adapters.ApiDataAdapter;
import com.uzfit.app.data.SessionManager;
import com.uzfit.app.network.FitnessApiService;

/**
 * REST API Integration Demo Screen (Assignment 4C).
 * Sends HTTP requests, parses JSON responses, displays errors cleanly, and falls back
 * transparently to labeled demo JSON when no backend server is reachable.
 */
public class ApiDemoActivity extends AppCompatActivity {

    private EditText etBaseUrl;
    private TextView tvSource;
    private TextView tvError;
    private TextView tvRawJson;
    private ProgressBar pbLoading;
    private ApiDataAdapter adapter;

    private SessionManager sessionManager;
    private FitnessApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_api_demo);

        sessionManager = new SessionManager(this);
        apiService = new FitnessApiService();

        MaterialToolbar toolbar = findViewById(R.id.toolbar_api);
        toolbar.setNavigationOnClickListener(v -> finish());

        etBaseUrl = findViewById(R.id.et_api_base_url);
        tvSource = findViewById(R.id.tv_api_source);
        tvError = findViewById(R.id.tv_api_error);
        tvRawJson = findViewById(R.id.tv_api_raw_json);
        pbLoading = findViewById(R.id.pb_api_loading);

        etBaseUrl.setText(sessionManager.getApiBaseUrl());

        ListView lvItems = findViewById(R.id.lv_api_items);
        adapter = new ApiDataAdapter(this);
        lvItems.setAdapter(adapter);

        findViewById(R.id.btn_api_fetch_exercises).setOnClickListener(v -> runRequest(true));
        findViewById(R.id.btn_api_health).setOnClickListener(v -> runRequest(false));
    }

    private void runRequest(boolean exercisesEndpoint) {
        String url = etBaseUrl.getText().toString().trim();
        sessionManager.setApiBaseUrl(url);
        String cleanUrl = sessionManager.getApiBaseUrl();

        pbLoading.setVisibility(View.VISIBLE);
        tvError.setVisibility(View.GONE);
        tvSource.setText("Sending HTTP GET request...");

        FitnessApiService.ApiCallback callback = result -> {
            pbLoading.setVisibility(View.GONE);
            tvSource.setText(result.sourceLabel);
            tvRawJson.setText(result.rawJson);
            adapter.setItems(result.items);

            if (result.errorMessage != null && !result.errorMessage.isEmpty()) {
                tvError.setVisibility(View.VISIBLE);
                tvError.setText(result.errorMessage);
            } else {
                tvError.setVisibility(View.GONE);
            }
        };

        if (exercisesEndpoint) {
            apiService.fetchExercises(cleanUrl, callback);
        } else {
            apiService.checkHealth(cleanUrl, callback);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (apiService != null) {
            apiService.shutdown();
        }
    }
}
