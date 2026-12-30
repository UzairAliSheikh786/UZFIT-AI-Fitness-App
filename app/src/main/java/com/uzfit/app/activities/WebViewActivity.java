package com.uzfit.app.activities;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.uzfit.app.R;

/**
 * WebView screen displaying UZFIT information page (Assignment 4D).
 * Supports JavaScript, WebViewClient, URL loading, Back navigation, and Refresh.
 */
public class WebViewActivity extends AppCompatActivity {

    public static final String DEFAULT_LOCAL_GUIDE = "file:///android_asset/uzfit_info.html";

    private WebView webView;
    private EditText etUrl;
    private ProgressBar progressBar;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_webview);
        toolbar.setNavigationOnClickListener(v -> handleBackNavigation());

        webView = findViewById(R.id.webview_uzfit);
        etUrl = findViewById(R.id.et_webview_url);
        progressBar = findViewById(R.id.pb_webview);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setBuiltInZoomControls(false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                progressBar.setVisibility(View.VISIBLE);
                if (url != null) {
                    etUrl.setText(url);
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
            }
        });

        String startUrl = getIntent().getStringExtra("url");
        if (startUrl == null || startUrl.trim().isEmpty()) {
            startUrl = DEFAULT_LOCAL_GUIDE;
        }
        etUrl.setText(startUrl);
        webView.loadUrl(startUrl);

        findViewById(R.id.btn_web_go).setOnClickListener(v -> {
            String raw = etUrl.getText().toString().trim();
            if (raw.isEmpty()) {
                webView.loadUrl(DEFAULT_LOCAL_GUIDE);
                return;
            }
            String lower = raw.toLowerCase();
            if (lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("content:")) {
                Toast.makeText(this, "Unsupported URL scheme blocked for security.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!lower.startsWith("http://") && !lower.startsWith("https://") && !lower.startsWith("file://")) {
                raw = "https://" + raw;
            }
            webView.loadUrl(raw);
        });

        findViewById(R.id.btn_web_refresh).setOnClickListener(v -> webView.reload());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBackNavigation();
            }
        });
    }

    private void handleBackNavigation() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            finish();
        }
    }
}
