package com.example.moviesandseries.ui.detalles;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.moviesandseries.data.remote.Resource;
import com.example.moviesandseries.databinding.FragmentDetailBinding;
import com.example.moviesandseries.viewmodel.MediaViewModel;

public class DetailFragment extends Fragment {

    private FragmentDetailBinding binding;
    private MediaViewModel viewModel;
    private String currentTrailerKey = null;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MediaViewModel.class);

        if (getArguments() != null) {
            int mediaId = getArguments().getInt("mediaId");
            String mediaType = getArguments().getString("mediaType");

            cargarDetalles(mediaId, mediaType);

            viewModel.loadVideoTrailer(mediaId, mediaType);
        }
        observarTrailer();

        binding.btnTrailer.setOnClickListener(v -> abrirYoutube());
    }

    private void cargarDetalles(int id, String type) {
        binding.progressBar.setVisibility(View.VISIBLE);

        if ("movie".equals(type)) {
            viewModel.loadMovieDetail(id);
            viewModel.getMovieDetail().observe(getViewLifecycleOwner(), resource -> {
                if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.textTitle.setText(resource.data.title);
                    binding.textGenres.setText(formatearGeneros(resource.data.genres));
                    binding.textSubtitle.setText("Estreno: " + resource.data.releaseDate);
                    binding.textOverview.setText(resource.data.overview);

                    Glide.with(this)
                            .load("https://image.tmdb.org/t/p/w780" + resource.data.backdropPath) // w780 para mejor calidad
                            .into(binding.imageBackdrop);
                }
            });
        } else {
            viewModel.loadSerieDetail(id);
            viewModel.getSerieDetail().observe(getViewLifecycleOwner(), resource -> {
                if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.textTitle.setText(resource.data.name);
                    binding.textSubtitle.setText("Serie de TV • ★ " + resource.data.rating);
                    binding.textGenres.setText(formatearGeneros(resource.data.genres));
                    binding.textOverview.setText(resource.data.overview);

                    Glide.with(this)
                            .load("https://image.tmdb.org/t/p/w780" + resource.data.backdropPath)
                            .into(binding.imageBackdrop);
                }
            });
        }
    }





    //LO DEL TRAILER NO SABÍA HACERLO, LO HA HECHO LA IA Y TAMPOCO






    private void observarTrailer() {
        viewModel.getCurrentVideoKey().observe(getViewLifecycleOwner(), key -> {
            this.currentTrailerKey = key;
            binding.btnTrailer.setEnabled(key != null);
            if (key == null) binding.btnTrailer.setText("Trailer no disponible");
        });
    }
    private void abrirYoutube() {
        if (currentTrailerKey != null) {
            Intent appIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:" + currentTrailerKey));
            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://www.youtube.com/watch?v=" + currentTrailerKey));

            try {
                startActivity(appIntent);
            } catch (Exception ex) {
                startActivity(webIntent);
            }
        } else {
            Toast.makeText(requireContext(), "Buscando trailer...", Toast.LENGTH_SHORT).show();
        }
    }
    private String formatearGeneros(java.util.List<com.example.moviesandseries.data.model.Genre> genres) {
        if (genres == null || genres.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < genres.size(); i++) {
            sb.append(genres.get(i).name);
            if (i < genres.size() - 1) {
                sb.append("  •  ");
            }
        }
        return sb.toString();
    }

}