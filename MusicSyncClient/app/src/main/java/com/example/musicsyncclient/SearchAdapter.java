package com.example.musicsyncclient;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide; // Import Glide
import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.ViewHolder> {

    private final List<SearchResult> songs;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(SearchResult song);
    }

    public SearchAdapter(List<SearchResult> songs, OnItemClickListener listener) {
        this.songs = songs;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SearchResult song = songs.get(position);

        // 1. Set Title
        holder.titleText.setText(song.title);

        // 2. Load Image with Glide
        Glide.with(holder.itemView.getContext())
                .load(song.thumbnailUrl)
                .into(holder.thumbnail);

        // 3. Handle Click
        holder.itemView.setOnClickListener(v -> listener.onItemClick(song));
    }

    @Override
    public int getItemCount() {
        return songs.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleText;
        ImageView thumbnail;

        public ViewHolder(View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.tv_song_title);
            thumbnail = itemView.findViewById(R.id.img_thumbnail);
        }
    }
}