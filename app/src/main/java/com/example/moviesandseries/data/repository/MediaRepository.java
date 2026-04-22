package com.example.moviesandseries.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.moviesandseries.data.model.Movie;
import com.example.moviesandseries.data.model.Serie;
import com.example.moviesandseries.data.model.ShowResponse;
import com.example.moviesandseries.data.model.Video;
import com.example.moviesandseries.data.model.VideoResponse;
import com.example.moviesandseries.data.remote.Resource;
import com.example.moviesandseries.data.remote.RetrofitClient;
import com.example.moviesandseries.data.remote.TMDBApi;
import com.example.moviesandseries.data.room.MediaDao;
import com.example.moviesandseries.data.room.MediaDatabase;
import com.example.moviesandseries.data.room.MediaEntity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MediaRepository {
    private final TMDBApi api;
    private final MediaDao mediaDao;
    private final Executor executor;
    private String currentUserId;

    public MediaRepository(Application application) {
        api = RetrofitClient.getApi();
        MediaDatabase database = MediaDatabase.getInstance(application);
        mediaDao = database.mediaDao();
        executor = Executors.newSingleThreadExecutor();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            currentUserId = user.getUid();
        } else {
            currentUserId = "";
        }
    }

    public void insertLocal(MediaEntity media) {
        media.userId = currentUserId;
        executor.execute(() -> {
            mediaDao.insert(media);
        });
    }

    public void deleteLocal(MediaEntity media) {
        executor.execute(() -> {
            mediaDao.delete(media);
        });
    }

    public LiveData<List<MediaEntity>> getPendingList() {
        return mediaDao.getPendingMedia(currentUserId);
    }

    public LiveData<List<MediaEntity>> getFollowsList() {
        return mediaDao.getFollowsMedia(currentUserId);
    }

    public interface MovieListCallback {
        void onResult(Resource<List<Movie>> result);
    }

    public interface SerieListCallback {
        void onResult(Resource<List<Serie>> result);
    }

    public interface MovieDetailCallback {
        void onResult(Resource<Movie> result);
    }

    public interface SerieDetailCallback {
        void onResult(Resource<Serie> result);
    }

    public interface VideoCallback {
        void onSuccess(String videoKey);
        void onError(String message);
    }

    public void getPopularMovies(MovieListCallback callback) {
        callback.onResult(Resource.loading());
        api.getPopularMovies("es-ES").enqueue(new Callback<ShowResponse<Movie>>() {
            @Override
            public void onResponse(Call<ShowResponse<Movie>> call, Response<ShowResponse<Movie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onResult(Resource.success(response.body().results));
                } else {
                    callback.onResult(Resource.error("Error al cargar películas"));
                }
            }

            @Override
            public void onFailure(Call<ShowResponse<Movie>> call, Throwable t) {
                callback.onResult(Resource.error("Fallo de red: " + t.getMessage()));
            }
        });
    }

    public void getPopularSeries(SerieListCallback callback) {
        callback.onResult(Resource.loading());
        api.getPopularSeries("es-ES").enqueue(new Callback<ShowResponse<Serie>>() {
            @Override
            public void onResponse(Call<ShowResponse<Serie>> call, Response<ShowResponse<Serie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onResult(Resource.success(response.body().results));
                } else {
                    callback.onResult(Resource.error("Error al cargar series"));
                }
            }

            @Override
            public void onFailure(Call<ShowResponse<Serie>> call, Throwable t) {
                callback.onResult(Resource.error("Fallo de red: " + t.getMessage()));
            }
        });
    }

    public void getMovieDetail(int movieId, MovieDetailCallback callback) {
        callback.onResult(Resource.loading());
        api.getMovieDetails(movieId, "es-ES").enqueue(new Callback<Movie>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onResult(Resource.success(response.body()));
                } else {
                    callback.onResult(Resource.error("No se encontró la película"));
                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                callback.onResult(Resource.error("Error: " + t.getMessage()));
            }
        });
    }

    public void getSerieDetail(int seriesId, SerieDetailCallback callback) {
        callback.onResult(Resource.loading());
        api.getTvShowDetails(seriesId, "es-ES").enqueue(new Callback<Serie>() {
            @Override
            public void onResponse(Call<Serie> call, Response<Serie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onResult(Resource.success(response.body()));
                } else {
                    callback.onResult(Resource.error("No se encontró la serie"));
                }
            }

            @Override
            public void onFailure(Call<Serie> call, Throwable t) {
                callback.onResult(Resource.error("Error: " + t.getMessage()));
            }
        });
    }

    public void getVideoTrailer(int mediaId, String type, VideoCallback callback) {
        Call<VideoResponse> call;
        if ("movie".equals(type)) {
            call = api.getMovieVideos(mediaId, "es-ES");
        } else {
            call = api.getTvShowVideos(mediaId, "es-ES");
        }

        call.enqueue(new Callback<VideoResponse>() {
            @Override
            public void onResponse(Call<VideoResponse> call, Response<VideoResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().results != null) {
                    for (Video video : response.body().results) {
                        if ("YouTube".equals(video.site) && "Trailer".equals(video.type)) {
                            callback.onSuccess(video.key);
                            return;
                        }
                    }
                    callback.onError("No hay tráiler disponible");
                } else {
                    callback.onError("Error al buscar videos");
                }
            }

            @Override
            public void onFailure(Call<VideoResponse> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void searchMovies(String query, MovieListCallback callback) {
        api.searchMovies(query, "es-ES").enqueue(new Callback<ShowResponse<Movie>>() {
            @Override
            public void onResponse(Call<ShowResponse<Movie>> call, Response<ShowResponse<Movie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onResult(Resource.success(response.body().results));
                } else {
                    callback.onResult(Resource.error("Error al buscar películas"));
                }
            }
            @Override
            public void onFailure(Call<ShowResponse<Movie>> call, Throwable t) {
                callback.onResult(Resource.error("Error: " + t.getMessage()));
            }
        });
    }

    public void searchSeries(String query, SerieListCallback callback) {
        api.searchSeries(query, "es-ES").enqueue(new Callback<ShowResponse<Serie>>() {
            @Override
            public void onResponse(Call<ShowResponse<Serie>> call, Response<ShowResponse<Serie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onResult(Resource.success(response.body().results));
                } else {
                    callback.onResult(Resource.error("Error al buscar series"));
                }
            }
            @Override
            public void onFailure(Call<ShowResponse<Serie>> call, Throwable t) {
                callback.onResult(Resource.error("Error: " + t.getMessage()));
            }
        });
    }
}