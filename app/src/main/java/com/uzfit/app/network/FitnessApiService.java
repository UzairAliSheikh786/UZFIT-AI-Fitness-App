package com.uzfit.app.network;

import android.os.Handler;
import android.os.Looper;

import com.uzfit.app.models.ApiItem;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Simple REST API client using HttpURLConnection and org.json (Assignment 4C).
 * Falls back cleanly to clearly labeled demo JSON when the backend is unreachable.
 */
public class FitnessApiService {

    public interface ApiCallback {
        void onResult(ApiResult result);
    }

    public static class ApiResult {
        public final boolean isLive;
        public final int httpCode;
        public final String sourceLabel;
        public final String rawJson;
        public final String errorMessage;
        public final List<ApiItem> items;

        public ApiResult(boolean isLive, int httpCode, String sourceLabel,
                         String rawJson, String errorMessage, List<ApiItem> items) {
            this.isLive = isLive;
            this.httpCode = httpCode;
            this.sourceLabel = sourceLabel;
            this.rawJson = rawJson;
            this.errorMessage = errorMessage;
            this.items = items;
        }
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void fetchExercises(String baseUrl, ApiCallback callback) {
        executor.execute(() -> {
            String fullUrl = baseUrl + "/exercises";
            HttpURLConnection conn = null;
            try {
                URL url = new URL(fullUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(3500);
                conn.setReadTimeout(3500);
                conn.setRequestProperty("Accept", "application/json");

                int code = conn.getResponseCode();
                InputStream stream = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
                String body = readStream(stream);

                if (code >= 200 && code < 300) {
                    List<ApiItem> parsed = parseExercisesJson(body);
                    ApiResult res = new ApiResult(true, code,
                            "LIVE REST API (" + fullUrl + ")",
                            prettyJson(body),
                            null,
                            parsed);
                    mainHandler.post(() -> callback.onResult(res));
                    return;
                }
                throw new Exception("HTTP " + code);
            } catch (Exception ex) {
                String fallbackJson = buildDemoFallbackJson();
                List<ApiItem> demoItems = parseExercisesJson(fallbackJson);
                ApiResult fallback = new ApiResult(
                        false,
                        0,
                        "DEMO FALLBACK DATA (Backend unreachable)",
                        prettyJson(fallbackJson),
                        "Could not connect to " + fullUrl + " — " + ex.getMessage(),
                        demoItems
                );
                mainHandler.post(() -> callback.onResult(fallback));
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    public void checkHealth(String baseUrl, ApiCallback callback) {
        executor.execute(() -> {
            String fullUrl = baseUrl + "/health";
            HttpURLConnection conn = null;
            try {
                URL url = new URL(fullUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(3500);
                conn.setReadTimeout(3500);
                conn.setRequestProperty("Accept", "application/json");

                int code = conn.getResponseCode();
                String body = readStream(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
                List<ApiItem> items = new ArrayList<>();
                JSONObject obj = new JSONObject(body);
                items.add(new ApiItem(
                        "Health Status: " + obj.optString("status", "ok").toUpperCase(),
                        obj.optString("service", "UZFIT API"),
                        "Server Probe",
                        "Timestamp: " + obj.optString("timestamp", "N/A"),
                        "HTTP " + code
                ));
                ApiResult res = new ApiResult(true, code, "LIVE REST API (" + fullUrl + ")",
                        prettyJson(body), null, items);
                mainHandler.post(() -> callback.onResult(res));
            } catch (Exception ex) {
                String demoHealth = "{\"status\":\"demo\",\"service\":\"UZFIT Local Demo Fallback\",\"note\":\"Start backend server on port 3000 to test live connection\"}";
                List<ApiItem> items = new ArrayList<>();
                items.add(new ApiItem(
                        "Health Status: DEMO MODE",
                        "Offline Fallback",
                        "Local JSON",
                        "Configure API URL to reach your live UZFIT backend.",
                        "No live server"
                ));
                ApiResult res = new ApiResult(false, 0, "DEMO FALLBACK DATA (Offline)",
                        prettyJson(demoHealth),
                        "Unable to reach " + fullUrl + " — " + ex.getMessage(),
                        items);
                mainHandler.post(() -> callback.onResult(res));
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private List<ApiItem> parseExercisesJson(String json) {
        List<ApiItem> items = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.optJSONObject(i);
                if (o == null) continue;
                String name = o.optString("name", "Exercise");
                String category = o.optString("category", "Fitness");
                String joint = o.optString("primary_joint", "Joint");
                String desc = o.optString("description", "");
                int ext = o.optInt("extended_threshold_deg", 155);
                int bot = o.optInt("bottom_threshold_deg", 95);
                items.add(new ApiItem(name, category, joint, desc, ext + "° / " + bot + "°"));
            }
        } catch (Exception ignored) {
            // Return whatever was parsed
        }
        return items;
    }

    private String readStream(InputStream stream) throws Exception {
        if (stream == null) return "[]";
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }

    private String prettyJson(String raw) {
        try {
            String trimmed = raw.trim();
            if (trimmed.startsWith("[")) {
                return new JSONArray(trimmed).toString(2);
            }
            if (trimmed.startsWith("{")) {
                return new JSONObject(trimmed).toString(2);
            }
        } catch (Exception ignored) {
            // Fallback to raw
        }
        return raw;
    }

    private String buildDemoFallbackJson() {
        return "["
                + "{\"slug\":\"squat\",\"name\":\"Bodyweight & Barbell Squat\",\"category\":\"Lower Body Compound\","
                + "\"primary_joint\":\"Knee (Hip-Knee-Ankle)\",\"extended_threshold_deg\":158,\"bottom_threshold_deg\":100,"
                + "\"description\":\"Demo fallback: Tracks knee flexion depth and bilateral symmetry.\"},"
                + "{\"slug\":\"pushup\",\"name\":\"Strict Push-Up\",\"category\":\"Upper Body Push\","
                + "\"primary_joint\":\"Elbow (Shoulder-Elbow-Wrist)\",\"extended_threshold_deg\":155,\"bottom_threshold_deg\":95,"
                + "\"description\":\"Demo fallback: Measures elbow flexion depth and plank alignment.\"},"
                + "{\"slug\":\"curl\",\"name\":\"Dumbbell Biceps Curl\",\"category\":\"Upper Body Pull\","
                + "\"primary_joint\":\"Elbow (Shoulder-Elbow-Wrist)\",\"extended_threshold_deg\":150,\"bottom_threshold_deg\":55,"
                + "\"description\":\"Demo fallback: Evaluates peak curl angle and controlled extension.\"}"
                + "]";
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}
