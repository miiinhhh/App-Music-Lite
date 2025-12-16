package com.example.musiclite;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvSongs;
    private SongsAdapter adapter;
    private ArrayList<Song> list = new ArrayList<>();
    private Button btnRequestPermission;

    private static final int PERM_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rvSongs = findViewById(R.id.rvSongs);
        rvSongs.setLayoutManager(new LinearLayoutManager(this));

        btnRequestPermission = findViewById(R.id.btnRequestPermission);

        if (hasPermissions()) {
            btnRequestPermission.setVisibility(View.GONE);
            rvSongs.setVisibility(View.VISIBLE);
            loadSongsFromMediaStore();
        } else {
            btnRequestPermission.setVisibility(View.VISIBLE);
            rvSongs.setVisibility(View.GONE);
        }

        btnRequestPermission.setOnClickListener(v -> requestPermissions());
    }

    private boolean hasPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.POST_NOTIFICATIONS}, PERM_CODE);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, PERM_CODE);
        }
    }

    private void loadSongsFromMediaStore() {
        list.clear();
        ContentResolver contentResolver = getContentResolver();
        Uri musicUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATA // Path
        };
        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";

        Cursor cursor = contentResolver.query(musicUri, projection, selection, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int titleColumn = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE);
            int artistColumn = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST);
            int durationColumn = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION);
            int pathColumn = cursor.getColumnIndex(MediaStore.Audio.Media.DATA);

            do {
                String title = cursor.getString(titleColumn);
                String artist = cursor.getString(artistColumn);
                int duration = cursor.getInt(durationColumn);
                String path = cursor.getString(pathColumn);
                list.add(new Song(title, artist, duration, path));
            } while (cursor.moveToNext());

            cursor.close();
        }

        if (list.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy bài hát nào", Toast.LENGTH_SHORT).show();
        }

        adapter = new SongsAdapter(list, (song, position) -> {
            Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
            intent.putExtra("songIndex", list.indexOf(song));
            intent.putExtra("playlist", list);
            startActivity(intent);
        });
        rvSongs.setAdapter(adapter);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERM_CODE && grantResults.length > 0) {
            boolean allPermissionsGranted = true;
            for (int grantResult : grantResults) {
                if (grantResult != PackageManager.PERMISSION_GRANTED) {
                    allPermissionsGranted = false;
                    break;
                }
            }

            if (allPermissionsGranted) {
                btnRequestPermission.setVisibility(View.GONE);
                rvSongs.setVisibility(View.VISIBLE);
                loadSongsFromMediaStore();
            } else {
                Toast.makeText(this, "Cần cấp quyền truy cập nhạc và thông báo", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Cần cấp quyền truy cập nhạc và thông báo", Toast.LENGTH_SHORT).show();
        }
    }
}
