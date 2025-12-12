package com.example.musicsyncclient;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.bumptech.glide.Glide;

public class MainActivity extends Activity {

    // STATIC so Search and Queue activities can access the connection
    public static MusicClient musicClient;

    private boolean isPlaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getActionBar() != null) {
            getActionBar().hide();
        }

        setContentView(R.layout.activity_main);

        musicClient = new MusicClient();

        // 1. Initial Listener Setup
        setupMainListener();

        // 2. Connection Logic (UPDATED)
        Button connectButton = findViewById(R.id.btn_connect);
        connectButton.setOnClickListener(v -> {
            EditText ipInput = findViewById(R.id.et_server_ip);
            String serverIp = ipInput.getText().toString();

            if (serverIp.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter an IP!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Connect
            musicClient.connect(serverIp, 5000);

            // SWAP UI: Hide Input -> Show Connected Text
            findViewById(R.id.layout_connection).setVisibility(View.INVISIBLE);
            findViewById(R.id.tv_connection_status).setVisibility(View.VISIBLE);
        });

        // 3. Playback Controls
        setupControls();

        // 4. Search Button (Opens Search Screen)
        findViewById(R.id.btn_search).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchResultsActivity.class);
            startActivityForResult(intent, 100);
        });

        // 5. Queue Button (Opens Queue Screen)
        findViewById(R.id.btn_queue).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, QueueActivity.class);
            startActivity(intent);
        });
    }

    // Listener Logic: Logs messages when on the main screen
    private void setupMainListener() {
        musicClient.setListener(message -> {
            android.util.Log.d("MAIN", "Server: " + message);
        });
    }

    // Crucial: Take back the listener when we return from other screens
    @Override
    protected void onResume() {
        super.onResume();
        if (musicClient != null) {
            setupMainListener();
        }
    }

    // Handle selection from Search Screen
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            String videoId = data.getStringExtra("SELECTED_ID");
            String songTitle = data.getStringExtra("SELECTED_TITLE");
            String artUrl = data.getStringExtra("SELECTED_ART");

            if (videoId != null) {
                // A. Send Command
                musicClient.sendCommand("PLAY_URL:" + videoId);

                // B. Update UI - TITLE
                TextView titleView = findViewById(R.id.tv_title);
                titleView.setText(songTitle);
                titleView.setVisibility(View.VISIBLE); // Reveal Title

                // C. Update UI - ART
                ImageView albumArt = findViewById(R.id.img_album_art);
                Glide.with(this)
                        .load(artUrl)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(albumArt);

                // D. Show other hidden elements (Card + Controls)
                findViewById(R.id.card_album_art).setVisibility(View.VISIBLE);
                findViewById(R.id.layout_controls).setVisibility(View.VISIBLE);

                // E. Update Play State
                isPlaying = true;
                updatePlayButton();
            }
        }
    }

    private void setupControls() {
        ImageButton prevButton = findViewById(R.id.btn_prev);
        prevButton.setOnClickListener(v -> musicClient.sendCommand("PREV"));

        ImageButton nextButton = findViewById(R.id.btn_next);
        nextButton.setOnClickListener(v -> musicClient.sendCommand("NEXT"));

        ImageButton playButton = findViewById(R.id.btn_play);
        playButton.setOnClickListener(v -> {
            musicClient.sendCommand("PLAY_PAUSE");
            isPlaying = !isPlaying;
            updatePlayButton();
        });
    }

    private void updatePlayButton() {
        ImageButton playBtn = findViewById(R.id.btn_play);
        if (isPlaying) {
            playBtn.setImageResource(android.R.drawable.ic_media_pause);
        } else {
            playBtn.setImageResource(android.R.drawable.ic_media_play);
        }
    }
}