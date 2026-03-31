package com.emsi.movieapp.models; // Vérifie que c'est bien ton package

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Movie implements Serializable {
    @SerializedName("id") private int id;
    @SerializedName("title") private String title;
    @SerializedName("poster_path") private String posterPath;
    @SerializedName("overview") private String overview;
    @SerializedName("release_date") private String releaseDate;
    @SerializedName("vote_average") private double rating;

    // --- Voici les Getters qui te manquaient ! ---

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public String getOverview() {
        return overview;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public double getRating() {
        return rating;
    }
}