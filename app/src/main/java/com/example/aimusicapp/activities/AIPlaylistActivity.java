package com.example.aimusicapp.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.method.ScrollingMovementMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.aimusicapp.BuildConfig;
import com.example.aimusicapp.R;
import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AIPlaylistActivity extends AppCompatActivity {

    EditText inputMood;
    Button btnGenerate;
    TextView txtResult;
    private final Handler loadingHandler = new Handler(Looper.getMainLooper());
    private Runnable loadingRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai);
        setupToolbar();

        inputMood = findViewById(R.id.inputMood);
        btnGenerate = findViewById(R.id.btnGenerate);
        txtResult = findViewById(R.id.txtResult);
        txtResult.setMovementMethod(new ScrollingMovementMethod());
        txtResult.setVerticalScrollBarEnabled(true);

        btnGenerate.setOnClickListener(v -> generatePlaylist());
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbarAi);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void generatePlaylist() {
        String mood = inputMood.getText().toString();
        if (mood.trim().isEmpty()) {
            txtResult.setText("Enter a mood to generate a playlist.");
            return;
        }
        if (!isMusicRelatedQuery(mood)) {
            txtResult.setText("This AI feature is for music only. Please enter a mood, genre, artist, or music-related request.");
            return;
        }
        if (BuildConfig.GEMINI_API_KEY == null
                || BuildConfig.GEMINI_API_KEY.trim().isEmpty()
                || "your_api_key_here".equalsIgnoreCase(BuildConfig.GEMINI_API_KEY.trim())) {
            txtResult.setText("Gemini API key is missing.");
            return;
        }

        btnGenerate.setEnabled(false);
        btnGenerate.setText("Generating...");
        startLoadingAnimation();

        new Thread(() -> {
            try {
                OkHttpClient client = new OkHttpClient();
                String modelName = resolveModelName(client);
                if (modelName == null || modelName.trim().isEmpty()) {
                    runOnUiThread(() -> {
                        stopLoadingAnimation();
                        txtResult.setText("No Gemini model available for generateContent. Check API enablement and key permissions.");
                        btnGenerate.setEnabled(true);
                        btnGenerate.setText("Generate Playlist");
                    });
                    return;
                }

                JSONObject payload = new JSONObject();
                JSONArray contents = new JSONArray();
                JSONObject part = new JSONObject().put("text",
                        "For my music app, return at least 10 songs for mood: " + mood
                                + ". Output plain text only in this format: "
                                + "1. Song Title - Artist. "
                                + "No markdown, no asterisks, no explanations, no extra text.");
                JSONObject content = new JSONObject().put("parts", new JSONArray().put(part));
                contents.put(content);
                payload.put("contents", contents);

                RequestBody body = RequestBody.create(
                        payload.toString(), MediaType.parse("application/json"));

                Request request = new Request.Builder()
                        .url("https://generativelanguage.googleapis.com/v1beta/" + modelName + ":generateContent?key="
                                + BuildConfig.GEMINI_API_KEY)
                        .post(body)
                        .build();

                Response response = client.newCall(request).execute();
                String raw = response.body() != null ? response.body().string() : "";

                if (!response.isSuccessful()) {
                    String msg = buildGeminiErrorMessage(response.code(), raw);
                    String out = msg;
                    runOnUiThread(() -> {
                        stopLoadingAnimation();
                        txtResult.setText(out);
                        btnGenerate.setEnabled(true);
                        btnGenerate.setText("Generate Playlist");
                    });
                    return;
                }

                runOnUiThread(() -> {
                    stopLoadingAnimation();
                    String resultText = extractResultText(raw);
                    String cleaned = cleanResponseText(resultText.isEmpty() ? raw : resultText, mood);
                    txtResult.setText(cleaned);
                    txtResult.scrollTo(0, 0);
                    btnGenerate.setEnabled(true);
                    btnGenerate.setText("Generate Playlist");
                });

            } catch (Exception e) {
                String out = buildGeminiExceptionMessage(e);
                runOnUiThread(() -> {
                    stopLoadingAnimation();
                    txtResult.setText(out);
                    btnGenerate.setEnabled(true);
                    btnGenerate.setText("Generate Playlist");
                });
            }
        }).start();
    }

    private void startLoadingAnimation() {
        stopLoadingAnimation();
        loadingRunnable = new Runnable() {
            int dots = 0;

            @Override
            public void run() {
                StringBuilder dotText = new StringBuilder();
                for (int i = 0; i < dots; i++) {
                    dotText.append(".");
                }
                txtResult.setText("Generating your AI playlist" + dotText + "\n\nPlease wait...");
                dots = (dots + 1) % 4;
                loadingHandler.postDelayed(this, 420);
            }
        };
        loadingHandler.post(loadingRunnable);
    }

    private void stopLoadingAnimation() {
        if (loadingRunnable != null) {
            loadingHandler.removeCallbacks(loadingRunnable);
            loadingRunnable = null;
        }
    }

    private String resolveModelName(OkHttpClient client) {
        try {
            Request listRequest = new Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models?key=" + BuildConfig.GEMINI_API_KEY)
                    .build();
            Response listResponse = client.newCall(listRequest).execute();
            if (!listResponse.isSuccessful()) {
                return null;
            }
            String raw = listResponse.body() != null ? listResponse.body().string() : "";
            JSONObject json = new JSONObject(raw);
            JSONArray models = json.optJSONArray("models");
            if (models == null || models.length() == 0) {
                return null;
            }

            List<String> candidates = new ArrayList<>();
            for (int i = 0; i < models.length(); i++) {
                JSONObject model = models.optJSONObject(i);
                if (model == null) {
                    continue;
                }
                JSONArray methods = model.optJSONArray("supportedGenerationMethods");
                boolean supportsGenerate = false;
                if (methods != null) {
                    for (int j = 0; j < methods.length(); j++) {
                        if ("generateContent".equals(methods.optString(j))) {
                            supportsGenerate = true;
                            break;
                        }
                    }
                }
                if (supportsGenerate) {
                    String name = model.optString("name");
                    if (!name.isEmpty()) {
                        candidates.add(name);
                    }
                }
            }

            String[] preferred = new String[] {
                    "models/gemini-2.5-flash",
                    "models/gemini-2.0-flash",
                    "models/gemini-1.5-flash",
                    "models/gemini-1.5-pro"
            };
            for (String p : preferred) {
                for (String c : candidates) {
                    if (c.equals(p) || c.startsWith(p + "-")) {
                        return c;
                    }
                }
            }

            return candidates.isEmpty() ? null : candidates.get(0);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String extractResultText(String raw) {
        try {
            JSONObject json = new JSONObject(raw);
            JSONArray candidates = json.optJSONArray("candidates");
            if (candidates == null || candidates.length() == 0) {
                return "";
            }
            JSONObject first = candidates.optJSONObject(0);
            if (first == null) {
                return "";
            }
            JSONObject content = first.optJSONObject("content");
            if (content == null) {
                return "";
            }
            JSONArray parts = content.optJSONArray("parts");
            if (parts == null || parts.length() == 0) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < parts.length(); i++) {
                JSONObject part = parts.optJSONObject(i);
                if (part == null) {
                    continue;
                }
                String text = part.optString("text");
                if (!text.isEmpty()) {
                    if (sb.length() > 0) {
                        sb.append("\n");
                    }
                    sb.append(text);
                }
            }
            return sb.toString().trim();
        } catch (Exception ignored) {
            return "";
        }
    }

    private String cleanResponseText(String text, String mood) {
        if (text == null) {
            return "";
        }
        String noMarkdown = text
                .replace("*", "")
                .replace("#", "")
                .replace("`", "")
                .replace("_", "")
                .trim();

        String[] lines = noMarkdown.split("\\r?\\n");
        StringBuilder filtered = new StringBuilder();
        int count = 0;
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            boolean looksLikeSong = line.matches("^\\d+\\..*-.*$");
            if (looksLikeSong) {
                if (filtered.length() > 0) {
                    filtered.append("\n\n");
                }
                filtered.append(line);
                count++;
                if (count >= 10) {
                    break;
                }
            }
        }

        String header = "Here's the top 10 music for " + mood.trim() + ":\n\n";
        if (filtered.length() > 0) {
            return header + filtered;
        }

        return header + noMarkdown;
    }

    private boolean isMusicRelatedQuery(String query) {
        String q = query == null ? "" : query.toLowerCase().trim();
        if (q.isEmpty()) {
            return false;
        }

        String[] musicKeywords = new String[] {
                "music", "song", "songs", "playlist", "mood", "genre", "artist",
                "party", "chill", "happy", "sad", "workout", "sleep", "focus",
                "pop", "rock", "jazz", "lofi", "hip hop", "edm"
        };
        for (String k : musicKeywords) {
            if (q.contains(k)) {
                return true;
            }
        }

        String[] unrelatedKeywords = new String[] {
                "code", "program", "python", "java", "bug", "math", "homework",
                "weather", "news", "politics", "stock", "bitcoin", "recipe",
                "travel", "flight", "hotel", "doctor", "disease", "legal", "law"
        };
        for (String k : unrelatedKeywords) {
            if (q.contains(k)) {
                return false;
            }
        }

        return true;
    }

    private String buildGeminiErrorMessage(int httpCode, String rawBody) {
        String reason = extractGeminiReason(rawBody);

        if (httpCode == 429 || containsAny(reason, "quota", "rate_limit", "resource_exhausted", "too_many_requests")) {
            return "AI quota limit reached (429). Please wait and try again later, or check your Gemini billing/quota.";
        }
        if (httpCode == 401) {
            return "AI authentication failed (401). Check your Gemini API key.";
        }
        if (httpCode == 403) {
            return "AI access denied (403). Check API restrictions, API enablement, and project permissions.";
        }
        if (httpCode == 404 || containsAny(reason, "model_not_found", "not_found")) {
            return "AI model not found (404). Try a different available Gemini model.";
        }
        if (httpCode >= 500) {
            return "Gemini service is temporarily unavailable (" + httpCode + "). Please try again shortly.";
        }
        if (httpCode == 400) {
            return "Bad AI request (400). Please try another prompt.";
        }
        if (!reason.isEmpty()) {
            return "AI request failed (" + httpCode + "): " + reason + ".";
        }
        return "AI request failed (" + httpCode + ").";
    }

    private String buildGeminiExceptionMessage(Exception e) {
        String msg = e.getMessage() == null ? "" : e.getMessage().toLowerCase().trim();
        if (containsAny(msg, "timeout", "timed out")) {
            return "AI request timed out. Please check your connection and try again.";
        }
        if (containsAny(msg, "unable to resolve host", "failed to connect", "network", "connection")) {
            return "Network error while contacting Gemini. Please check internet access and try again.";
        }
        if (containsAny(msg, "ssl", "certificate", "handshake")) {
            return "Secure connection error while contacting Gemini. Please try again.";
        }
        return "AI request error: " + e.getMessage();
    }

    private String extractGeminiReason(String rawBody) {
        try {
            JSONObject errorJson = new JSONObject(rawBody);
            JSONObject error = errorJson.optJSONObject("error");
            if (error == null) {
                return "";
            }
            JSONArray errors = error.optJSONArray("errors");
            if (errors != null && errors.length() > 0) {
                JSONObject first = errors.optJSONObject(0);
                if (first != null) {
                    String reason = first.optString("reason");
                    if (!reason.isEmpty()) {
                        return reason;
                    }
                }
            }
            return error.optString("message", "");
        } catch (Exception ignored) {
            return "";
        }
    }

    private boolean containsAny(String source, String... candidates) {
        if (source == null || source.isEmpty()) {
            return false;
        }
        for (String candidate : candidates) {
            if (source.contains(candidate)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        stopLoadingAnimation();
        super.onDestroy();
    }
}
