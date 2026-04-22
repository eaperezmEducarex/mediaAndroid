package com.example.moviesandseries.ui.cards;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.moviesandseries.R;
import com.example.moviesandseries.data.model.Serie;
import com.example.moviesandseries.data.room.MediaEntity;
import com.example.moviesandseries.databinding.FragmentSeriesBinding;
import com.example.moviesandseries.ui.adapters.SeriesAdapter;
import com.example.moviesandseries.viewmodel.MediaViewModel;

public class SeriesFragment extends Fragment {

    private FragmentSeriesBinding binding;
    private MediaViewModel viewModel;
    private SeriesAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSeriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(MediaViewModel.class);

        configurarRecyclerView();
        observarViewModel();

        if (viewModel.getSeries().getValue() == null) {
            viewModel.loadSeries();
        }
    }

    private void configurarRecyclerView() {
        adapter = new SeriesAdapter(new SeriesAdapter.OnSerieClickListener() {
            @Override
            public void onSerieClick(Serie serie) {
                Bundle bundle = new Bundle();
                bundle.putInt("mediaId", serie.id);
                bundle.putString("mediaType", "tv");
                androidx.navigation.Navigation.findNavController(binding.getRoot())
                        .navigate(R.id.action_global_to_detailFragment, bundle);
            }

            @Override
            public void onAddClick(Serie serie) {
                MediaEntity entity = new MediaEntity(
                        serie.id,
                        serie.name,
                        serie.posterPath,
                        "tv",
                        true,
                        null,
                        0,
                        null,
                        "" // <--- AÑADIDO: Parámetro userId vacío (se rellena en el Repo)
                );

                viewModel.saveMedia(entity);
                Toast.makeText(requireContext(), "Añadida a pendientes: " + serie.name, Toast.LENGTH_SHORT).show();
            }
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);
    }

    private void observarViewModel() {
        viewModel.getSeries().observe(getViewLifecycleOwner(), resource -> {
            if (resource != null && resource.data != null) {
                adapter.setSeries(resource.data);
            }
        });
    }
}