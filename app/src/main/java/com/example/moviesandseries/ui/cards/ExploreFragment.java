package com.example.moviesandseries.ui.cards;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.moviesandseries.R;
import com.example.moviesandseries.data.room.MediaEntity;
import com.example.moviesandseries.databinding.FragmentExploreBinding;
import com.example.moviesandseries.ui.cards.MoviesFragment;
import com.example.moviesandseries.ui.cards.SeriesFragment;
import com.example.moviesandseries.viewmodel.MediaViewModel;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Random;

public class ExploreFragment extends Fragment {

    private FragmentExploreBinding binding;
    private MediaViewModel viewModel;
    private boolean isWelcomeChecked = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentExploreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        viewModel = new ViewModelProvider(requireActivity()).get(MediaViewModel.class);

        establecerAdaptadorViewPager();
        vincularTabLayoutConViewPager();

        if (!isWelcomeChecked) {
            checkWelcomeConditions();
            isWelcomeChecked = true;
        }
    }

    private void checkWelcomeConditions() {
        String nombreUsuario = viewModel.getUserName();

        if (nombreUsuario.isEmpty()) {
            mostrarDialogoSinNombre();
        } else {
            viewModel.getPendingList().observe(getViewLifecycleOwner(), list -> {
                viewModel.getPendingList().removeObservers(getViewLifecycleOwner());

                if (list != null && !list.isEmpty()) {
                    int randomIndex = new Random().nextInt(list.size());
                    MediaEntity randomMedia = list.get(randomIndex);
                    mostrarDialogoConPendientes(nombreUsuario, randomMedia);
                }
            });
        }
    }

    private void mostrarDialogoSinNombre() {
        new AlertDialog.Builder(requireContext())
                .setTitle("¡Hola!")
                .setMessage("Para personalizar tu experiencia, puedes configurar tu nombre en los ajustes. ¿Quieres hacerlo ahora?")
                .setPositiveButton("Ir a Ajustes", (dialog, which) -> {
                    Navigation.findNavController(binding.getRoot())
                            .navigate(R.id.action_global_settingsFragment);
                })
                .setNegativeButton("Más tarde", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void mostrarDialogoConPendientes(String nombre, MediaEntity media) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Hola, " + nombre)
                .setMessage("¿Has visto ya tu pendiente " + media.title + "?")
                .setPositiveButton("Añadir Seguimiento", (dialog, which) -> {
                    Bundle bundle = new Bundle();
                    bundle.putString("prefillTitle", media.title);
                    bundle.putString("prefillType", media.mediaType);

                    Navigation.findNavController(binding.getRoot())
                            .navigate(R.id.action_exploreFragment_to_addMediaFollow, bundle);
                })
                .setNegativeButton("Aún no", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void establecerAdaptadorViewPager() {
        binding.viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                switch (position) {
                    case 0: return new MoviesFragment();
                    case 1: return new SeriesFragment();
                    default: return new MoviesFragment();
                }
            }

            @Override
            public int getItemCount() {
                return 2;
            }
        });
    }

    private void vincularTabLayoutConViewPager() {
        new TabLayoutMediator(binding.tabLayout, binding.viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("Películas");
                            break;
                        case 1:
                            tab.setText("Series");
                            break;
                    }
                }).attach();
    }
}