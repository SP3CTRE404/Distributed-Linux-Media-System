package com.example.musicsyncclient;

public class SearchResult {
    public String title;
    public String videoId;
    public String thumbnailUrl;

    public SearchResult(String title, String videoId, String thumbnailUrl) {
        this.title = title;
        this.videoId = videoId;
        this.thumbnailUrl = thumbnailUrl;
    }
}