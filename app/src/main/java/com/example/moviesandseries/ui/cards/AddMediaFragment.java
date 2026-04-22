package com.example.moviesandseries.ui.cards;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.moviesandseries.data.room.MediaEntity;
import com.example.moviesandseries.databinding.FragmentAddMediaBinding;
import com.example.moviesandseries.utils.ImageUtils;
import com.example.moviesandseries.viewmodel.MediaViewModel;

import java.util.Calendar;

import static android.app.Activity.RESULT_OK;

public class AddMediaFragment extends Fragment {

    private FragmentAddMediaBinding binding;
    private MediaViewModel viewModel;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private byte[] fotoBlob = null;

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
                        Uri imageUri = result.getData().getData();
                        fotoBlob = ImageUtils.uriToBlob(requireContext().getContentResolver(), imageUri);

                        binding.imagePreview.setImageBitmap(ImageUtils.blobToBitmap(fotoBlob));
                        binding.imagePreview.setVisibility(View.VISIBLE);
                    }
                }
        );

        binding.layoutImageUpload.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        binding.btnSave.setOnClickListener(v -> guardarSeguimiento());
    }

    private void mostrarDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(requireContext(),
                (view, year1, monthOfYear, dayOfMonth) ->
                        binding.editDate.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1),
                year, month, day).show();
    }

    private void guardarSeguimiento() {
        String titulo = binding.editTitle.getText().toString();
        String fecha = binding.editDate.getText().toString();
        float rating = binding.ratingBar.getRating();
        String tipo = binding.rbMovie.isChecked() ? "movie" : "tv";

        if (titulo.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(getContext(), "Rellena título y fecha", Toast.LENGTH_SHORT).show();
            return;
        }

        MediaEntity nuevoSeguimiento = new MediaEntity(
                0,
                titulo,
                null,
                tipo,
                false,
                fecha,
                rating,
                fotoBlob,
                ""
        );

        viewModel.saveMedia(nuevoSeguimiento);
        Toast.makeText(getContext(), "Guardado correctamente", Toast.LENGTH_SHORT).show();

        requireActivity().getSupportFragmentManager().popBackStack();
    }
}