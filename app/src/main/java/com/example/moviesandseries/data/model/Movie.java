package com.example.moviesandseries.data.model;

import com.google.gson.annotations.SerializedName;

public class Movie {
    public int id;
    public String title;

    @SerializedName("poster_path")
    public String posterPath;

    @SerializedName("backdrop_path")
    public String backdropPath;

    public String overview;

    @SerializedName("release_date")
    public String releaseDate;

    @SerializedName("vote_average")
    public double rating;

    public java.util.List<Genre> genres;
}