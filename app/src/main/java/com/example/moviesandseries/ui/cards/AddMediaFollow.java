package com.example.moviesandseries.ui.cards;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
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

import com.example.moviesandseries.data.model.Movie;
import com.example.moviesandseries.data.model.Serie;
import com.example.moviesandseries.data.room.MediaEntity;
import com.example.moviesandseries.databinding.FragmentAddMediaBinding;
import com.example.moviesandseries.utils.ImageUtils;
import com.example.moviesandseries.viewmodel.MediaViewModel;

import java.util.Calendar;
import java.util.List;

import static android.app.Activity.RESULT_OK;

public class AddMediaFollow extends Fragment {

    private FragmentAddMediaBinding binding;
    private MediaViewModel viewModel;

    private int selectedTmdbId = 0;
    private String selectedPosterPath = null;
    private byte[] fotoBlob = null; // Para guardar la imagen personalizada

    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAddMediaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(MediaViewModel.class);

        binding.editDate.setOnClickListener(v -> mostrarDatePicker());

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        fotoBlob = ImageUtils.uriToBlob(requireContext().getContentResolver(), uri);
                        binding.imagePreview.setImageBitmap(ImageUtils.blobToBitmap(fotoBlob));
                        binding.imagePreview.setVisibility(View.VISIBLE);
                    }
                }
        );

        binding.layoutImageUpload.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        binding.btnSearch.setOnClickListener(v -> realizarBusqueda());

        observarResultadosBusqueda();

        binding.btnSave.setOnClickListener(v -> guardar());

        if (getArguments() != null) {
            String title = getArguments().getString("prefillTitle");
            String type = getArguments().getString("prefillType");

            if (title != null) {
                binding.editTitle.setText(title);
            }
            if (type != null) {
                if (type.equals("movie")) binding.rbMovie.setChecked(true);
                else binding.rbSerie.setChecked(true);
            }
        }
    }

    private void realizarBusqueda() {
        String query = binding.editTitle.getText().toString();
        if (query.isEmpty()) {
            binding.editTitle.setError("Escribe algo para buscar");
            return;
        }

        String tipo = binding.rbMovie.isChecked() ? "movie" : "tv";
        Toast.makeText(getContext(), "Buscando en TMDB...", Toast.LENGTH_SHORT).show();

        viewModel.searchMedia(query, tipo);
    }

    private void observarResultadosBusqueda() {
        viewModel.getSearchMoviesResult().observe(getViewLifecycleOwner(), movies -> {
            if (binding.rbMovie.isChecked() && movies != null) {
                mostrarDialogoSeleccionPeliculas(movies);
            }
        });

        viewModel.getSearchSeriesResult().observe(getViewLifecycleOwner(), series -> {
            if (binding.rbSerie.isChecked() && series != null) {
                mostrarDialogoSeleccionSeries(series);
            }
        });
    }

    private void mostrarDialogoSeleccionPeliculas(List<Movie> movies) {
        if (movies.isEmpty()) {
            Toast.makeText(getContext(), "No se encontraron resultados", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] nombres = new String[movies.size()];
        for (int i = 0; i < movies.size(); i++) {
            nombres[i] = movies.get(i).title + " (" + movies.get(i).releaseDate + ")";
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Selecciona una película")
                .setItems(nombres, (dialog, which) -> {
                    Movie seleccionada = movies.get(which);
                    // Rellenamos los datos automáticamente al seleccionar
                    binding.editTitle.setText(seleccionada.title);
                    selectedTmdbId = seleccionada.id;
                    selectedPosterPath = seleccionada.posterPath;
                })
                .show();
    }

    private void mostrarDialogoSeleccionSeries(List<Serie> series) {
        if (series.isEmpty()) {
            Toast.makeText(getContext(), "No se encontraron resultados", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] nombres = new String[series.size()];
        for (int i = 0; i < series.size(); i++) {
            nombres[i] = series.get(i).name + " (" + series.get(i).firstAirDate + ")";
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Selecciona una serie")
                .setItems(nombres, (dialog, which) -> {
                    Serie seleccionada = series.get(which);
                    binding.editTitle.setText(seleccionada.name);
                    selectedTmdbId = seleccionada.id;
                    selectedPosterPath = seleccionada.posterPath;
                })
                .show();
    }

    private void mostrarDatePicker() {
        final Calendar c = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (view, y, m, d) ->
                binding.editDate.setText(d + "/" + (m + 1) + "/" + y),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void guardar() {
        String titulo = binding.editTitle.getText().toString();
        String fecha = binding.editDate.getText().toString();

        if (titulo.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(getContext(), "Rellena título y fecha", Toast.LENGTH_SHORT).show();
            return;
        }

        String tipo = binding.rbMovie.isChecked() ? "movie" : "tv";

        MediaEntity media = new MediaEntity(
                selectedTmdbId,
                titulo,
                selectedPosterPath,
                tipo,
                false,
                fecha,
                binding.ratingBar.getRating(), // Valoración (estrellas)
                fotoBlob,
                ""
        );

        viewModel.saveMedia(media);
        Toast.makeText(getContext(), "Guardado correctamente", Toast.LENGTH_SHORT).show();

        requireActivity().getSupportFragmentManager().popBackStack();
    }
}