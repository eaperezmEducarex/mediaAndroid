package com.example.moviesandseries.ui.cards;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.moviesandseries.R;
import com.example.moviesandseries.databinding.FragmentSettingsBinding;
import com.example.moviesandseries.viewmodel.SettingsViewModel;
import com.google.firebase.auth.FirebaseAuth;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SettingsViewModel viewModel;

    private final String[] langCodes = {"es-ES", "en-US", "fr-FR", "de-DE"};
    private final String[] langNames = {"Español", "English", "Français", "Deutsch"};

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, langNames);
        binding.spinnerLanguage.setAdapter(adapter);

        setupObservers();

        viewModel.loadSettings();

        binding.btnSaveSettings.setOnClickListener(v -> {
            String name = binding.etUsername.getText().toString();
            boolean wifi = binding.switchWifi.isChecked();
            int theme = binding.rbDark.isChecked() ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
            String lang = langCodes[binding.spinnerLanguage.getSelectedItemPosition()];

            viewModel.saveSettings(name, wifi, theme, lang);
            Toast.makeText(requireContext(), "Ajustes guardados", Toast.LENGTH_SHORT).show();
        });

        binding.btnResetSettings.setOnClickListener(v -> {
            viewModel.resetSettings();
            Toast.makeText(requireContext(), "Preferencias reseteadas", Toast.LENGTH_SHORT).show();
        });

        binding.btnLogout.setOnClickListener(v -> {
            com.example.moviesandseries.data.repository.AuthRepository repo =
                    new com.example.moviesandseries.data.repository.AuthRepository();
            repo.signOut();

            com.google.android.gms.auth.api.signin.GoogleSignInOptions gso =
                    new com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(
                            com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN)
                            .requestEmail()
                            .requestIdToken(getString(R.string.default_web_client_id))
                            .build();

            com.google.android.gms.auth.api.signin.GoogleSignInClient googleClient =
                    com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(requireActivity(), gso);

            googleClient.signOut().addOnCompleteListener(task -> {
                Toast.makeText(getContext(), "Sesión cerrada", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(requireActivity(), com.example.moviesandseries.ui.auth.AuthActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        });
    }

    private void setupObservers() {
        viewModel.getCurrentUsername().observe(getViewLifecycleOwner(), name ->
                binding.etUsername.setText(name));

        viewModel.getCurrentWifiOnly().observe(getViewLifecycleOwner(), isWifi ->
                binding.switchWifi.setChecked(isWifi));

        viewModel.getCurrentTheme().observe(getViewLifecycleOwner(), mode -> {
            if (mode == AppCompatDelegate.MODE_NIGHT_YES) binding.rbDark.setChecked(true);
            else binding.rbLight.setChecked(true);
        });

        viewModel.getCurrentLanguage().observe(getViewLifecycleOwner(), lang -> {
            for(int i=0; i<langCodes.length; i++) {
                if(langCodes[i].equals(lang)) {
                    binding.spinnerLanguage.setSelection(i);
                    break;
                }
            }
        });
    }
}