package com.example.moviesandseries.ui.auth;

import com.google.firebase.auth.FirebaseUser;

public class AuthState {
    public FirebaseUser user;
    public String error;
    public boolean loading;

    public AuthState(FirebaseUser user, String error, boolean loading) {
        this.user = user;
        this.error = error;
        this.loading = loading;
    }

    public static AuthState loading() {
        return new AuthState(null, null, true);
    }

    public static AuthState success(FirebaseUser user) {
        return new AuthState(user, null, false);
    }

    public static AuthState error(String message) {
        return new AuthState(null, message, false);
    }
}