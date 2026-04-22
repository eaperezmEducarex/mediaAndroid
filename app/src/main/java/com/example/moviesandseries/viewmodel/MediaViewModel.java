package com.example.moviesandseries.viewmodel;

import android.app.Application; // Importante

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel; // Cambiamos ViewModel por AndroidViewModel
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.moviesandseries.data.model.Movie;
import com.example.moviesandseries.data.model.Serie;
import com.example.moviesandseries.data.remote.Resource;
import com.example.moviesandseries.data.repository.MediaRepository;
import com.example.moviesandseries.data.repository.PreferencesRepository;
import com.example.moviesandseries.data.room.MediaEntity;

import java.util.List;

public class MediaViewModel extends AndroidViewModel {

    private final MediaRepository repository;
    private final PreferencesRepository preferencesRepository;
    private final MutableLiveData<Resource<List<Movie>>> movies = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Serie>>> series = new MutableLiveData<>();

    private final MutableLiveData<Resource<Movie>> movieDetail = new MutableLiveData<>();
    private final MutableLiveData<Resource<Serie>> serieDetail = new MutableLiveData<>();
    private final MutableLiveData<String> currentVideoKey = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> searchMoviesResult = new MutableLiveData<>();
    private final MutableLiveData<List<Serie>> searchSeriesResult = new MutableLiveData<>();

    public LiveData<List<Movie>> getSearchMoviesResult() { return searchMoviesResult; }
    public LiveData<List<Serie>> getSearchSeriesResult() { return searchSeriesResult; }

    public MediaViewModel(@NonNull Application application) {
        super(application);
        repository = new MediaRepository(application);
        preferencesRepository = new PreferencesRepository(application);
    }

    public LiveData<Resource<List<Movie>>> getMovies() { return movies; }
    public LiveData<Resource<List<Serie>>> getSeries() { return series; }
    public LiveData<Resource<Movie>> getMovieDetail() { return movieDetail; }
    public LiveData<Resource<Serie>> getSerieDetail() { return serieDetail; }
    public LiveData<String> getCurrentVideoKey() { return currentVideoKey; }

    public void loadMovies() {
        repository.getPopularMovies(result -> movies.postValue(result));
    }

    public void loadSeries() {
        repository.getPopularSeries(result -> series.postValue(result));
    }

    public void loadMovieDetail(int id) {
        repository.getMovieDetail(id, result -> movieDetail.postValue(result));
    }

    public void loadSerieDetail(int id) {
        repository.getSerieDetail(id, result -> serieDetail.postValue(result));
    }

    public String getUserName() {
        return preferencesRepository.getUsername();
    }

    public void loadVideoTrailer(int mediaId, String type) {
        repository.getVideoTrailer(mediaId, type, new MediaRepository.VideoCallback() {
            @Override
            public void onSuccess(String videoKey) { currentVideoKey.postValue(videoKey); }
            @Override
            public void onError(String message) { currentVideoKey.postValue(null); }
        });
    }

    public void searchMedia(String query, String type) {
        if ("movie".equals(type)) {
            repository.searchMovies(query, result -> {
                if (result.data != null) searchMoviesResult.postValue(result.data);
            });
        } else {
            repository.searchSeries(query, result -> {
                if (result.data != null) searchSeriesResult.postValue(result.data);
            });
        }
    }

    public LiveData<List<MediaEntity>> getPendingList() {
        return repository.getPendingList();
    }

    public LiveData<List<MediaEntity>> getFollowsList() {
        return repository.getFollowsList();
    }

    public void saveMedia(MediaEntity media) {
        repository.insertLocal(media);
    }

    public void deleteMedia(MediaEntity media) {
        repository.deleteLocal(media);
    }
}