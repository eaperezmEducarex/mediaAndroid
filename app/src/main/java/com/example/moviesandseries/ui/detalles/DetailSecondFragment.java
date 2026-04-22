package com.example.moviesandseries.ui.detalles;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.moviesandseries.data.room.MediaEntity;
import com.example.moviesandseries.databinding.FragmentDetailSecondBinding;
import com.example.moviesandseries.utils.ImageUtils;
import com.example.moviesandseries.viewmodel.MediaViewModel;

public class DetailSecondFragment extends Fragment {

    private FragmentDetailSecondBinding binding;
    private MediaViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDetailSecondBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MediaViewModel.class);

        if (getArguments() != null) {
            int dbId = getArguments().getInt("dbId", -1);
            if (dbId != -1) {
                cargarDatos(dbId);
            }
        }
    }

    private void cargarDatos(int dbId) {
        viewModel.getFollowsList().observe(getViewLifecycleOwner(), list -> {
            if (list != null) {
                for (MediaEntity media : list) {
                    if (media.id == dbId) {
                        pintarPantalla(media);
                        break;
                    }
                }
            }
        });
    }

    private void pintarPantalla(MediaEntity media) {
        binding.textTitle.setText(media.title);

        String tipo = "movie".equals(media.mediaType) ? "Película" : "Serie";
        binding.textSubtitle.setText(tipo + " • Visto");

        // CORREGIDO: Usamos dateWatched en lugar de viewDate
        binding.textDate.setText(media.dateWatched);

        binding.ratingBar.setRating(media.userRating);

        if (media.posterPath != null && !media.posterPath.isEmpty()) {
            String url = "https://image.tmdb.org/t/p/w500" + media.posterPath;
            Glide.with(this).load(url).centerCrop().into(binding.imageHeader);
        } else {
            binding.imageHeader.setImageResource(android.R.color.darker_gray);
        }

        if (media.userImage != null) {
            binding.imageMemory.setImageBitmap(ImageUtils.blobToBitmap(media.userImage));
            binding.imageMemory.setPadding(0, 0, 0, 0);
        }
    }
}