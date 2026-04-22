package com.example.moviesandseries.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.moviesandseries.data.repository.AuthRepository;
import com.example.moviesandseries.ui.auth.AuthState;
import com.google.firebase.auth.FirebaseUser;

public class AuthViewModel extends ViewModel {

    private final AuthRepository repo;
    private final MutableLiveData<AuthState> authState = new MutableLiveData<>();

    public AuthViewModel() {
        this.repo = new AuthRepository();
    }

    public LiveData<AuthState> getAuthState() {
        return authState;
    }

    public FirebaseUser getCurrentUser() {
        return repo.getCurrentUser();
    }

    public void loginWithGoogle(String idToken) {
        if (idToken == null || idToken.trim().isEmpty()) {
            authState.setValue(AuthState.error("No se pudo obtener el token de Google."));
            return;
        }
        authState.setValue(AuthState.loading());
        repo.loginWithGoogle(idToken, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                authState.postValue(AuthState.success(user));
            }
            @Override
            public void onError(String message) {
                authState.postValue(AuthState.error(message));
            }
        });
    }

    public void login(String email, String password) {
        authState.setValue(AuthState.loading());
        repo.loginWithEmail(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                authState.postValue(AuthState.success(user));
            }
            @Override
            public void onError(String message) {
                authState.postValue(AuthState.error(message));
            }
        });
    }

    public void register(String email, String password) {
        authState.setValue(AuthState.loading());
        repo.register(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                authState.postValue(AuthState.success(user));
            }
            @Override
            public void onError(String message) {
                authState.postValue(AuthState.error(message));
            }
        });
    }

    public void logout() {
        repo.signOut();
    }
}