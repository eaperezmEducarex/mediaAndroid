package com.example.moviesandseries.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.moviesandseries.data.repository.PreferencesRepository;

public class SettingsViewModel extends AndroidViewModel {

    private final PreferencesRepository repository;

    private final MutableLiveData<String> currentUsername = new MutableLiveData<>();
    private final MutableLiveData<Boolean> currentWifiOnly = new MutableLiveData<>();
    private final MutableLiveData<Integer> currentTheme = new MutableLiveData<>();
    private final MutableLiveData<String> currentLanguage = new MutableLiveData<>();

    public SettingsViewModel(@NonNull Application application) {
        super(application);
        repository = new PreferencesRepository(application);
    }

    public void loadSettings() {
        currentUsername.setValue(repository.getUsername());
        currentWifiOnly.setValue(repository.isWifiOnly());
        currentTheme.setValue(repository.getThemeMode());
        currentLanguage.setValue(repository.getLanguage());
    }

    public void saveSettings(String name, boolean wifiOnly, int themeMode, String language) {
        repository.setUsername(name);
        repository.setWifiOnly(wifiOnly);
        repository.setThemeMode(themeMode);
        repository.setLanguage(language);

        AppCompatDelegate.setDefaultNightMode(themeMode);
    }

    public void resetSettings() {
        repository.clearPreferences();
        loadSettings();
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
    }

    // --- Getters de LiveData ---
    public MutableLiveData<String> getCurrentUsername() { return currentUsername; }
    public MutableLiveData<Boolean> getCurrentWifiOnly() { return currentWifiOnly; }
    public MutableLiveData<Integer> getCurrentTheme() { return currentTheme; }
    public MutableLiveData<String> getCurrentLanguage() { return currentLanguage; }
}