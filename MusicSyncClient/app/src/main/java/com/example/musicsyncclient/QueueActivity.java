package com.example.musicsyncclient;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class QueueActivity extends Activity {

    private SearchAdapter adapter; // Reuse your existing adapter!
    private List<SearchResult> queueList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_queue);

        RecyclerView rv = findViewById(R.id.rv_queue);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // We reuse SearchAdapter because it already displays Title + Art
        // For the listener, we do nothing on click (or maybe "Remove" later)
        adapter = new SearchAdapter(queueList, song -> {
            Toast.makeText(this, song.title, Toast.LENGTH_SHORT).show();
        });
        rv.setAdapter(adapter);

        // HIJACK LISTENER to hear the queue response
        if (MainActivity.musicClient != null) {
            MainActivity.musicClient.setListener(message -> {
                runOnUiThread(() -> handleServerResponse(message));
            });

            // ASK FOR DATA
            MainActivity.musicClient.sendCommand("GET_QUEUE");
        }
    }

    private void handleServerResponse(String message) {
        if (message.startsWith("QUEUE_LIST:")) {
            String content = message.substring(11);
            queueList.clear();

            if (!content.equals("EMPTY")) {
                String[] items = content.split("\\|");
                for (String item : items) {
                    // Format: Title;ID
                    String[] parts = item.split(";");
                    if (parts.length >= 2) {
                        // We don't have Art URL in the queue storage yet,
                        // so pass null or a placeholder for the image
                        queueList.add(new SearchResult(parts[0], parts[1], null));
                    }
                }
            }
            adapter.notifyDataSetChanged();
        }
    }
}