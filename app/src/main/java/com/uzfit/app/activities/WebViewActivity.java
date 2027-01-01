package com.uzfit.app.activities;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceRequest;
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
 * WebView screen displaying the local UZFIT guide and HTTPS pages.
 * Blocks insecure HTTP and dangerous URL schemes.
 */
public class WebViewActivity extends AppCompatActivity {

    public static final String DEFAULT_LOCAL_GUIDE = "file:///android_asset/uzfit_info.html";
    private static final String LOCAL_ASSET_PREFIX = "file:///android_asset/";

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
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setBuiltInZoomControls(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings.setSafeBrowsingEnabled(true);
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !isAllowedUrl(request.getUrl().toString());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return !isAllowedUrl(url);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                progressBar.setVisibility(View.VISIBLE);
                if (url != null) etUrl.setText(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
            }
        });

        String startUrl = getIntent().getStringExtra("url");
        if (startUrl == null || startUrl.trim().isEmpty() || !isAllowedUrl(startUrl.trim())) {
            startUrl = DEFAULT_LOCAL_GUIDE;
        }
        etUrl.setText(startUrl);
        webView.loadUrl(startUrl);

        findViewById(R.id.btn_web_go).setOnClickListener(v -> {
            String raw = etUrl.getText().toString().trim();
            if (raw.isEmpty()) raw = DEFAULT_LOCAL_GUIDE;
            else if (!raw.contains("://")) raw = "https://" + raw;

            if (!isAllowedUrl(raw)) {
                Toast.makeText(this, "Only HTTPS websites and the local guide are allowed.",
                        Toast.LENGTH_SHORT).show();
                return;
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

    private boolean isAllowedUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return false;
        try {
            if (rawUrl.startsWith(LOCAL_ASSET_PREFIX)) return true;
            Uri uri = Uri.parse(rawUrl);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && uri.getUserInfo() == null;
        } catch (RuntimeException e) {
            return false;
        }
    }

    private void handleBackNavigation() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            finish();
        }
    }
}
