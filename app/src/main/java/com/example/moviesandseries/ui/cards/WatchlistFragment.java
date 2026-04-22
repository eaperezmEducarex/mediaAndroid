package com.example.moviesandseries.ui.cards;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.moviesandseries.R;
import com.example.moviesandseries.data.room.MediaEntity;
import com.example.moviesandseries.databinding.FragmentWatchlistBinding;
import com.example.moviesandseries.ui.adapters.WatchlistAdapter;
import com.example.moviesandseries.viewmodel.MediaViewModel;

public class WatchlistFragment extends Fragment {

    private FragmentWatchlistBinding binding;
    private MediaViewModel viewModel;
    private WatchlistAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentWatchlistBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(MediaViewModel.class);

        configurarRecyclerView();

        viewModel.getPendingList().observe(getViewLifecycleOwner(), list -> {
            if (list == null || list.isEmpty()) {
                binding.layoutEmpty.setVisibility(View.VISIBLE);
                binding.recyclerViewWatchlist.setVisibility(View.GONE);
            } else {
                binding.layoutEmpty.setVisibility(View.GONE);
                binding.recyclerViewWatchlist.setVisibility(View.VISIBLE);
                adapter.setList(list);
            }
        });

        binding.btnGoToExplore.setOnClickListener(v -> {
            Navigation.findNavController(view).navigate(R.id.exploreFragment);
        });
        configurarSwipeParaEliminar();
    }

    private void configurarSwipeParaEliminar() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT
        ) {
            @Override
            public boolean onMove(@NonNull androidx.recyclerview.widget.RecyclerView recyclerView,
                                  @NonNull androidx.recyclerview.widget.RecyclerView.ViewHolder viewHolder,
                                  @NonNull androidx.recyclerview.widget.RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull androidx.recyclerview.widget.RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();

                com.example.moviesandseries.data.room.MediaEntity itemToDelete = adapter.getItem(position);

                viewModel.deleteMedia(itemToDelete);

                com.google.android.material.snackbar.Snackbar.make(binding.recyclerViewWatchlist, "Eliminado de pendientes", com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
                        .setAction("Deshacer", v -> viewModel.saveMedia(itemToDelete))
                        .show();
            }
        };

        new androidx.recyclerview.widget.ItemTouchHelper(callback).attachToRecyclerView(binding.recyclerViewWatchlist);
    }

    private void configurarRecyclerView() {
        adapter = new WatchlistAdapter(media -> {
            Bundle bundle = new Bundle();
            bundle.putInt("mediaId", media.tmdbId);
            bundle.putString("mediaType", media.mediaType);

            try {
                Navigation.findNavController(binding.getRoot())
                        .navigate(R.id.detailFragment, bundle);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        binding.recyclerViewWatchlist.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewWatchlist.setAdapter(adapter);
    }
}