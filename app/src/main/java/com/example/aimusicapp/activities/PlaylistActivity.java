package com.example.aimusicapp.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aimusicapp.R;
import com.example.aimusicapp.adapter.SongAdapter;
import com.example.aimusicapp.model.Song;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class PlaylistActivity extends AppCompatActivity {

    private final List<Song> songList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playlist);
        setupToolbar();

        RecyclerView recyclerView = findViewById(R.id.recyclerSongs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        String type = getIntent().getStringExtra("TYPE");

        if ("happy".equals(type)) {
            songList.add(new Song("Happy Song", "Artist",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"));
        } else {
            songList.add(new Song("Workout Song", "Artist",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"));
        }

        SongAdapter adapter = new SongAdapter(songList, this::openPlayer);
        recyclerView.setAdapter(adapter);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbarPlaylist);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void openPlayer(Song selectedSong) {
        ArrayList<String> titles = new ArrayList<>();
        ArrayList<String> artists = new ArrayList<>();
        ArrayList<String> urls = new ArrayList<>();
        for (Song song : songList) {
            titles.add(song.getTitle());
            artists.add(song.getArtist());
            urls.add(song.getUrl());
        }

        Intent intent = new Intent(this, PlayerActivity.class);
        intent.putStringArrayListExtra("SONG_TITLES", titles);
        intent.putStringArrayListExtra("SONG_ARTISTS", artists);
        intent.putStringArrayListExtra("SONG_URLS", urls);
        intent.putExtra("INDEX", Math.max(songList.indexOf(selectedSong), 0));
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
