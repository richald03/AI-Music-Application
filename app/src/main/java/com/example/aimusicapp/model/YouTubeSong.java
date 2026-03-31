package com.example.aimusicapp.model;

public class YouTubeSong {
    private String videoId, title, channel;

    public YouTubeSong(String videoId, String title, String channel) {
        this.videoId = videoId;
        this.title = title;
        this.channel = channel;
    }

    public String getVideoId() { return videoId; }
    public String getTitle() { return title; }
    public String getChannel() { return channel; }
}
