package com.example.moviesandseries.data.model;

import com.google.gson.annotations.SerializedName;

public class Serie {
    public int id;
    public String name;

    @SerializedName("poster_path")
    public String posterPath;

    @SerializedName("backdrop_path")
    public String backdropPath;

    public String overview;

    @SerializedName("first_air_date")
    public String firstAirDate;

    @SerializedName("vote_average")
    public double rating;

    public java.util.List<Genre> genres;
}