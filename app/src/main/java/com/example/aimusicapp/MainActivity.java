package com.example.aimusicapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.aimusicapp.activities.AIPlaylistActivity;
import com.example.aimusicapp.activities.PlaylistActivity;
import com.example.aimusicapp.activities.YouTubePlaylistActivity;

public class MainActivity extends AppCompatActivity {

    Button btnHappy, btnWorkout, btnAI, btnYoutube;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnHappy = findViewById(R.id.btnHappy);
        btnWorkout = findViewById(R.id.btnWorkout);
        btnAI = findViewById(R.id.btnAI);
        btnYoutube = findViewById(R.id.btnYoutube);

        btnHappy.setOnClickListener(v -> openPlaylist("happy"));
        btnWorkout.setOnClickListener(v -> openPlaylist("workout"));
        btnAI.setOnClickListener(v -> openAI());
        btnYoutube.setOnClickListener(v ->
            startActivity(new Intent(this, YouTubePlaylistActivity.class)));
    }

    private void openPlaylist(String type) {
        Intent intent = new Intent(this, PlaylistActivity.class);
        intent.putExtra("TYPE", type);
        startActivity(intent);
    }

    private void openAI() {
        startActivity(new Intent(this, AIPlaylistActivity.class));
    }
}
