package com.example.movie_ticket_app.models;

import java.io.Serializable;

public class Movie implements Serializable {
    private String id;
    private String title;
    private String description;
    private String posterUrl;
    private String genre;
    private double rating;

    public Movie() {}

    public Movie(String title, String description, String genre, String posterUrl, double rating) {
        this.title = title;
        this.description = description;
        this.genre = genre;
        this.posterUrl = posterUrl;
        this.rating = rating;
    }

    public Movie(String id, String title, String description, String posterUrl, String genre, double rating) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.posterUrl = posterUrl;
        this.genre = genre;
        this.rating = rating;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
}
