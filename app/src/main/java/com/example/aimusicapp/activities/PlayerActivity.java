package com.example.aimusicapp.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.aimusicapp.R;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Locale;

public class PlayerActivity extends AppCompatActivity {

    private ExoPlayer exoPlayer;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private TextView tvTitle;
    private TextView tvArtist;
    private TextView tvCurrentTime;
    private TextView tvDuration;
    private SeekBar seekBar;
    private Button btnPrev;
    private Button btnPlayPause;
    private Button btnNext;

    private ArrayList<String> songTitles;
    private ArrayList<String> songArtists;
    private ArrayList<String> songUrls;
    private int currentIndex = 0;

    private final Runnable progressRunnable = new Runnable() {
        @Override
        public void run() {
            updateSeekBarProgress();
            handler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        setupToolbar();

        bindViews();
        readIntentData();
        setupPlayer();
        setupControls();
        playSong(currentIndex);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbarPlayer);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindViews() {
        tvTitle = findViewById(R.id.tvSongTitle);
        tvArtist = findViewById(R.id.tvSongArtist);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvDuration = findViewById(R.id.tvDuration);
        seekBar = findViewById(R.id.seekBar);
        btnPrev = findViewById(R.id.btnPrev);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnNext = findViewById(R.id.btnNext);
    }

    private void readIntentData() {
        songTitles = getIntent().getStringArrayListExtra("SONG_TITLES");
        songArtists = getIntent().getStringArrayListExtra("SONG_ARTISTS");
        songUrls = getIntent().getStringArrayListExtra("SONG_URLS");
        currentIndex = Math.max(getIntent().getIntExtra("INDEX", 0), 0);

        if (songUrls == null || songUrls.isEmpty()) {
            songTitles = new ArrayList<>();
            songArtists = new ArrayList<>();
            songUrls = new ArrayList<>();
            songTitles.add("Sample Song");
            songArtists.add("Artist");
            songUrls.add("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3");
            currentIndex = 0;
        }

        if (songTitles == null || songTitles.size() != songUrls.size()) {
            songTitles = new ArrayList<>();
            for (int i = 0; i < songUrls.size(); i++) {
                songTitles.add("Song " + (i + 1));
            }
        }

        if (songArtists == null || songArtists.size() != songUrls.size()) {
            songArtists = new ArrayList<>();
            for (int i = 0; i < songUrls.size(); i++) {
                songArtists.add("Unknown Artist");
            }
        }

        if (currentIndex >= songUrls.size()) {
            currentIndex = 0;
        }
    }

    private void setupPlayer() {
        exoPlayer = new ExoPlayer.Builder(this).build();
    }

    private void setupControls() {
        btnPlayPause.setOnClickListener(v -> togglePlayPause());
        btnPrev.setOnClickListener(v -> playPrevious());
        btnNext.setOnClickListener(v -> playNext());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && exoPlayer != null) {
                    exoPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    private void playSong(int index) {
        if (index < 0 || index >= songUrls.size()) {
            return;
        }

        currentIndex = index;
        tvTitle.setText(songTitles.get(currentIndex));
        tvArtist.setText(songArtists.get(currentIndex));

        MediaItem mediaItem = MediaItem.fromUri(songUrls.get(currentIndex));
        exoPlayer.setMediaItem(mediaItem);
        exoPlayer.prepare();
        exoPlayer.play();
        btnPlayPause.setText("Pause");
    }

    private void togglePlayPause() {
        if (exoPlayer == null) {
            return;
        }

        if (exoPlayer.isPlaying()) {
            exoPlayer.pause();
            btnPlayPause.setText("Play");
        } else {
            exoPlayer.play();
            btnPlayPause.setText("Pause");
        }
    }

    private void playNext() {
        if (songUrls == null || songUrls.isEmpty()) {
            return;
        }
        int nextIndex = (currentIndex + 1) % songUrls.size();
        playSong(nextIndex);
    }

    private void playPrevious() {
        if (songUrls == null || songUrls.isEmpty()) {
            return;
        }
        int prevIndex = (currentIndex - 1 + songUrls.size()) % songUrls.size();
        playSong(prevIndex);
    }

    private void updateSeekBarProgress() {
        if (exoPlayer == null) {
            return;
        }

        long current = exoPlayer.getCurrentPosition();
        long duration = exoPlayer.getDuration();

        if (duration > 0) {
            seekBar.setMax((int) duration);
            seekBar.setProgress((int) current);
            tvCurrentTime.setText(formatTime(current));
            tvDuration.setText(formatTime(duration));
        }
    }

    private String formatTime(long millis) {
        long totalSeconds = millis / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.post(progressRunnable);
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(progressRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(progressRunnable);
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
