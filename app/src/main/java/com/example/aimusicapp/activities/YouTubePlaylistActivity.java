package com.example.aimusicapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aimusicapp.BuildConfig;
import com.example.aimusicapp.R;
import com.example.aimusicapp.adapter.YouTubeSongAdapter;
import com.example.aimusicapp.model.YouTubeSong;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class YouTubePlaylistActivity extends AppCompatActivity {

    EditText input;
    Button btnSearch;
    RecyclerView recyclerView;

    List<YouTubeSong> list = new ArrayList<>();
    YouTubeSongAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_youtube_playlist);

        input = findViewById(R.id.inputQuery);
        btnSearch = findViewById(R.id.btnSearch);
        recyclerView = findViewById(R.id.recyclerViewYoutube);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new YouTubeSongAdapter(list, song -> {
            Intent i = new Intent(this, YouTubePlayerActivity.class);
            i.putExtra("VIDEO_ID", song.getVideoId());
            startActivity(i);
        });

        recyclerView.setAdapter(adapter);

        btnSearch.setOnClickListener(v -> search());
    }

    private void search() {
        String query = input.getText().toString();
        if (query.trim().isEmpty()) {
            Toast.makeText(this, "Enter a search query", Toast.LENGTH_SHORT).show();
            return;
        }
        if (BuildConfig.YOUTUBE_API_KEY == null
                || BuildConfig.YOUTUBE_API_KEY.trim().isEmpty()
                || "your_api_key_here".equalsIgnoreCase(BuildConfig.YOUTUBE_API_KEY.trim())) {
            Toast.makeText(this, "Set a valid YOUTUBE_API_KEY in local.properties", Toast.LENGTH_LONG).show();
            return;
        }

        btnSearch.setEnabled(false);
        btnSearch.setText("Searching...");

        new Thread(() -> {
            try {
                OkHttpClient client = new OkHttpClient();
                String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.toString());

                String url = "https://www.googleapis.com/youtube/v3/search"
                        + "?part=snippet"
                        + "&maxResults=10"
                        + "&type=video"
                        + "&videoCategoryId=10"
                        + "&q=" + encodedQuery
                        + "&key=" + BuildConfig.YOUTUBE_API_KEY;

                Request request = new Request.Builder().url(url).build();
                Response response = client.newCall(request).execute();
                String bodyString = response.body() != null ? response.body().string() : "";

                if (!response.isSuccessful()) {
                    String message = "Search failed: " + response.code();
                    if (response.code() == 403) {
                        message = "403 Forbidden: enable YouTube Data API v3 and check API key restrictions/quota";
                        try {
                            JSONObject errorJson = new JSONObject(bodyString);
                            JSONObject error = errorJson.optJSONObject("error");
                            if (error != null) {
                                JSONArray errors = error.optJSONArray("errors");
                                if (errors != null && errors.length() > 0) {
                                    JSONObject first = errors.optJSONObject(0);
                                    if (first != null) {
                                        String reason = first.optString("reason");
                                        if (!reason.isEmpty()) {
                                            message = "403: " + reason + " (check API enabled/restrictions/quota)";
                                        }
                                    }
                                }
                            }
                        } catch (Exception ignored) {
                        }
                    }
                    final String errorMessage = message;
                    runOnUiThread(() -> {
                        btnSearch.setEnabled(true);
                        btnSearch.setText("Search");
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                    });
                    return;
                }

                JSONObject json = new JSONObject(bodyString);
                JSONArray items = json.getJSONArray("items");

                list.clear();

                for (int i = 0; i < items.length(); i++) {
                    JSONObject item = items.getJSONObject(i);
                    String videoId = item.getJSONObject("id").getString("videoId");
                    JSONObject snippet = item.getJSONObject("snippet");

                    list.add(new YouTubeSong(
                            videoId,
                            snippet.getString("title"),
                            snippet.getString("channelTitle")
                    ));
                }

                runOnUiThread(() -> {
                    adapter.notifyDataSetChanged();
                    btnSearch.setEnabled(true);
                    btnSearch.setText("Search");
                    if (list.isEmpty()) {
                        Toast.makeText(this, "No results found", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnSearch.setEnabled(true);
                    btnSearch.setText("Search");
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }
}
