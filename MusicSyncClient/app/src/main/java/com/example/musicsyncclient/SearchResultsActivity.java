package com.example.musicsyncclient;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class SearchResultsActivity extends Activity {

    private SearchAdapter adapter;
    private List<SearchResult> songList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_result);

        // 1. Setup Recycler View with CLICK MENU
        RecyclerView recyclerView = findViewById(R.id.rv_search_results);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new SearchAdapter(songList, song -> showActionMenu(song));

        recyclerView.setAdapter(adapter);

        // 2. Setup Search Logic
        EditText searchInput = findViewById(R.id.et_search_query);
        ImageButton searchBtn = findViewById(R.id.btn_do_search);

        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(searchInput.getText().toString());
                return true;
            }
            return false;
        });
        searchBtn.setOnClickListener(v -> performSearch(searchInput.getText().toString()));

        // 3. Hijack Listener for Search Results
        if (MainActivity.musicClient != null) {
            MainActivity.musicClient.setListener(message -> runOnUiThread(() -> handleServerResponse(message)));
        }
    }

    private void showActionMenu(SearchResult song) {
        String[] options = {"Play Now", "Add to Queue", "Cancel"};

        new AlertDialog.Builder(this)
                .setTitle(song.title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // PLAY NOW: Return to Main Screen
                        Intent returnIntent = new Intent();
                        returnIntent.putExtra("SELECTED_ID", song.videoId);
                        returnIntent.putExtra("SELECTED_TITLE", song.title);
                        returnIntent.putExtra("SELECTED_ART", song.thumbnailUrl);
                        setResult(Activity.RESULT_OK, returnIntent);
                        finish();
                    } else if (which == 1) {
                        // ADD TO QUEUE: Send command silently
                        if (MainActivity.musicClient != null) {
                            // SEND FORMAT: "Title;VideoID"
                            String payload = song.title + ";" + song.videoId;
                            MainActivity.musicClient.sendCommand("QUEUE:" + payload);
                            Toast.makeText(this, "Added to Queue", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .show();
    }

    private void performSearch(String query) {
        if (query.isEmpty()) return;
        songList.clear();
        adapter.notifyDataSetChanged();
        if (MainActivity.musicClient != null) MainActivity.musicClient.sendCommand("SEARCH:" + query);
        else Toast.makeText(this, "Not Connected!", Toast.LENGTH_SHORT).show();
    }

    private void handleServerResponse(String message) {
        if (message.startsWith("RESULTS:")) {
            String content = message.substring(8);
            String[] items = content.split("\\|");
            songList.clear();
            for (String item : items) {
                String[] parts = item.split(";");
                if (parts.length >= 3) songList.add(new SearchResult(parts[0], parts[1], parts[2]));
            }
            adapter.notifyDataSetChanged();
        }
    }
}