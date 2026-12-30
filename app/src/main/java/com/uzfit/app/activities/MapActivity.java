package com.uzfit.app.activities;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.uzfit.app.R;

/**
 * Optional Maps screen (Assignment 4E) displaying a sample fitness location
 * without requiring a secret Google Maps API key or crashing if unavailable.
 */
public class MapActivity extends AppCompatActivity {

    private static final double SAMPLE_LAT = 31.5204;
    private static final double SAMPLE_LNG = 74.3587;
    private static final String SAMPLE_LABEL = "UZFIT Performance Lab";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_map);
        toolbar.setNavigationOnClickListener(v -> finish());

        findViewById(R.id.btn_open_maps_intent).setOnClickListener(v -> openExternalMaps());

        findViewById(R.id.btn_open_osm_web).setOnClickListener(v -> {
            String osmUrl = "https://www.openstreetmap.org/?mlat=" + SAMPLE_LAT
                    + "&mlon=" + SAMPLE_LNG + "#map=15/" + SAMPLE_LAT + "/" + SAMPLE_LNG;
            Intent intent = new Intent(this, WebViewActivity.class);
            intent.putExtra("url", osmUrl);
            startActivity(intent);
        });
    }

    private void openExternalMaps() {
        Uri geoUri = Uri.parse("geo:" + SAMPLE_LAT + "," + SAMPLE_LNG
                + "?q=" + SAMPLE_LAT + "," + SAMPLE_LNG + "(" + Uri.encode(SAMPLE_LABEL) + ")");
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
        try {
            startActivity(mapIntent);
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, "No Maps app installed. Opening OpenStreetMap preview instead.", Toast.LENGTH_LONG).show();
            String osmUrl = "https://www.openstreetmap.org/?mlat=" + SAMPLE_LAT
                    + "&mlon=" + SAMPLE_LNG + "#map=15/" + SAMPLE_LAT + "/" + SAMPLE_LNG;
            Intent webIntent = new Intent(this, WebViewActivity.class);
            webIntent.putExtra("url", osmUrl);
            startActivity(webIntent);
        }
    }
}
