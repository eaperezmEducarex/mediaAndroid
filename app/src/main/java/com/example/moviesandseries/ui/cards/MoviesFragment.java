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
import com.example.moviesandseries.data.model.Movie;
import com.example.moviesandseries.data.room.MediaEntity;
import com.example.moviesandseries.databinding.FragmentMoviesBinding;
import com.example.moviesandseries.ui.adapters.MoviesAdapter;
import com.example.moviesandseries.viewmodel.MediaViewModel;

public class MoviesFragment extends Fragment {

    private FragmentMoviesBinding binding;
    private MediaViewModel viewModel;
    private MoviesAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMoviesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(MediaViewModel.class);

        configurarRecyclerView();
        observarViewModel();

        if (viewModel.getMovies().getValue() == null) {
            viewModel.loadMovies();
        }
    }

    private void configurarRecyclerView() {
        adapter = new MoviesAdapter(new MoviesAdapter.OnMovieClickListener() {
            @Override
            public void onMovieClick(Movie movie) {
                Bundle bundle = new Bundle();
                bundle.putInt("mediaId", movie.id);
                bundle.putString("mediaType", "movie");
                androidx.navigation.Navigation.findNavController(binding.getRoot())
                        .navigate(R.id.action_global_to_detailFragment, bundle);
            }

            @Override
            public void onAddClick(Movie movie) {
                MediaEntity entity = new MediaEntity(
                        movie.id,
                        movie.title,
                        movie.posterPath,
                        "movie",
                        true,
                        null,
                        0,
                        null,
                        ""
                );

                viewModel.saveMedia(entity);
                Toast.makeText(requireContext(), "Añadida a pendientes: " + movie.title, Toast.LENGTH_SHORT).show();
            }
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);
    }

    private void observarViewModel() {
        viewModel.getMovies().observe(getViewLifecycleOwner(), resource -> {
            if (resource != null && resource.data != null) {
                adapter.setMovies(resource.data);
            }
        });
    }
}