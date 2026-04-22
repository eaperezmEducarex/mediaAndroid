package com.example.moviesandseries.ui.auth;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.moviesandseries.R;
import com.example.moviesandseries.databinding.FragmentLoginBinding;
import com.example.moviesandseries.ui.main.MainActivity;
import com.example.moviesandseries.viewmodel.AuthViewModel;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

public class LoginFragment extends Fragment {

    private AuthViewModel viewModel;
    private FragmentLoginBinding binding;
    private GoogleSignInClient googleClient;

    private ActivityResultLauncher<Intent> googleLauncher;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        inicializarLauncherGoogleSignIn();

        configurarGoogleSignIn();

        observeAuthState();

        inicializarBotones();
    }

    private void configurarGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestIdToken(getString(R.string.default_web_client_id))
                .build();

        googleClient = GoogleSignIn.getClient(requireActivity(), gso);
    }

    private void inicializarLauncherGoogleSignIn() {
        googleLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null) {
                        Toast.makeText(getContext(), "Login con Google cancelado.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    gestionarResultadoSignIn(task);
                }
        );
    }

    private void gestionarResultadoSignIn(Task<GoogleSignInAccount> task) {
        try {
            GoogleSignInAccount account = task.getResult(ApiException.class);
            if (account == null || account.getIdToken() == null) {
                Toast.makeText(getContext(), "No se pudo obtener la cuenta de Google.", Toast.LENGTH_LONG).show();
                return;
            }
            viewModel.loginWithGoogle(account.getIdToken());

        } catch (ApiException e) {
            Toast.makeText(getContext(), "Error Google: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void observeAuthState() {
        viewModel.getAuthState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            habilitarInterfaz(state.loading);

            if (state.error != null) {
                Toast.makeText(getContext(), state.error, Toast.LENGTH_LONG).show();
            }

            if (state.user != null) {
                Intent intent = new Intent(requireActivity(), MainActivity.class);
                startActivity(intent);
                requireActivity().finish();
            }
        });
    }

    private void habilitarInterfaz(boolean cargando) {
        binding.btnLogin.setEnabled(!cargando);
        binding.btnGoogle.setEnabled(!cargando);
        binding.etEmail.setEnabled(!cargando);
        binding.etPassword.setEnabled(!cargando);
        // binding.progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE); // Si tienes progressBar
    }

    private void inicializarBotones() {
        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString();
            String pass = binding.etPassword.getText().toString();
            if(!email.isEmpty() && !pass.isEmpty()){
                viewModel.login(email, pass);
            }
        });

        binding.btnGoogle.setOnClickListener(v -> {
            Intent signInIntent = googleClient.getSignInIntent();
            googleLauncher.launch(signInIntent);
        });

        binding.tvRegister.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_login_to_register)
        );
    }
}