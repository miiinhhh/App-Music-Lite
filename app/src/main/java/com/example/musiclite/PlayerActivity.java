package com.example.musiclite;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class PlayerActivity extends AppCompatActivity {

    private ImageButton btnPlayPause, btnNext, btnPrev;
    private SeekBar seekBar;
    private TextView tvCurrent, tvTotal;

    private MusicService musicService;
    private boolean serviceBound = false;
    private Handler handler = new Handler();

    private ArrayList<Song> playlist;
    private int songIndex;

    private ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            MusicService.LocalBinder localBinder = (MusicService.LocalBinder) binder;
            musicService = localBinder.getService();
            serviceBound = true;
            updateSeekBar();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            serviceBound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);
        seekBar = findViewById(R.id.seekBar);
        tvCurrent = findViewById(R.id.tvCurrentTime);
        tvTotal = findViewById(R.id.tvTotalTime);

        playlist = (ArrayList<Song>) getIntent().getSerializableExtra("playlist");
        songIndex = getIntent().getIntExtra("songIndex", 0);

        startMusicService();

        btnPlayPause.setOnClickListener(v -> {
            if (!serviceBound) return;
            if (musicService.isPlaying()) {
                musicService.pause();
                btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
            } else {
                musicService.resume();
                btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
            }
        });

        btnNext.setOnClickListener(v -> {
            if (serviceBound) musicService.next();
        });

        btnPrev.setOnClickListener(v -> {
            if (serviceBound) musicService.previous();
        });
    }

    private void startMusicService() {
        Intent serviceIntent = new Intent(this, MusicService.class);
        serviceIntent.setAction(MusicService.ACTION_START_PLAYBACK);
        serviceIntent.putExtra("playlist", playlist);
        serviceIntent.putExtra("songIndex", songIndex);

        ContextCompat.startForegroundService(this, serviceIntent);
        bindService(serviceIntent, connection, BIND_AUTO_CREATE);
    }

    private void updateSeekBar() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (serviceBound && musicService.isPlaying()) {
                    int current = musicService.getCurrentPosition();
                    int total = musicService.getDuration();
                    seekBar.setMax(total);
                    seekBar.setProgress(current);
                    tvCurrent.setText(formatTime(current));
                    tvTotal.setText(formatTime(total));
                }
                handler.postDelayed(this, 500);
            }
        }, 500);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && serviceBound) musicService.seekTo(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private String formatTime(int ms) {
        int totalSeconds = ms / 1000;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    @Override
    protected void onDestroy() {
        if (serviceBound) {
            unbindService(connection);
            serviceBound = false;
        }
        super.onDestroy();
    }
}
