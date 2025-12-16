package com.example.musiclite;

import java.io.Serializable;

public class Song implements java.io.Serializable {
    private final String title;
    private final String artist;
    private final int duration;
    private final String path;

    public Song(String title, String artist, int duration, String path) {
        this.title = title;
        this.artist = artist;
        this.duration = duration;
        this.path = path;
    }

    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public int getDuration() { return duration; }
    public String getPath() { return path; }
}


