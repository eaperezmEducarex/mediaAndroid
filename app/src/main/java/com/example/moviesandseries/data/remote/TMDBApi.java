package com.example.moviesandseries.data.remote;

import com.example.moviesandseries.data.model.Movie;
import com.example.moviesandseries.data.model.Serie;
import com.example.moviesandseries.data.model.ShowResponse;
import com.example.moviesandseries.data.model.VideoResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TMDBApi {

    @GET("movie/popular")
    Call<ShowResponse<Movie>> getPopularMovies(@Query("language") String language);

    @GET("tv/popular")
    Call<ShowResponse<Serie>> getPopularSeries(@Query("language") String language);

    @GET("movie/{movie_id}")
    Call<Movie> getMovieDetails(
            @Path("movie_id") int movieId,
            @Query("language") String language
    );

    @GET("tv/{series_id}")
    Call<Serie> getTvShowDetails(
            @Path("series_id") int seriesId,
            @Query("language") String language
    );

    @GET("movie/{movie_id}/videos")
    Call<VideoResponse> getMovieVideos(
            @Path("movie_id") int movieId,
            @Query("language") String language
    );

    @GET("tv/{series_id}/videos")
    Call<VideoResponse> getTvShowVideos(
            @Path("series_id") int seriesId,
            @Query("language") String language
    );

    @GET("search/movie")
    Call<ShowResponse<Movie>> searchMovies(
            @Query("query") String query,
            @Query("language") String language
    );

    @GET("search/tv")
    Call<ShowResponse<Serie>> searchSeries(
            @Query("query") String query,
            @Query("language") String language
    );

}