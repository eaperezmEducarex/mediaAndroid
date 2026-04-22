package com.example.moviesandseries.ui.cards;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.moviesandseries.R;
import com.example.moviesandseries.databinding.FragmentFollowsBinding;
import com.example.moviesandseries.ui.adapters.FollowsAdapter;
import com.example.moviesandseries.viewmodel.MediaViewModel;

public class FollowsFragment extends Fragment {

    private FragmentFollowsBinding binding;
    private MediaViewModel viewModel;
    private FollowsAdapter adapter;
    private NavController navController;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFollowsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d("MISMIS", "FollowsFragment -> onViewCreated: INICIADO"); // 1. ¿Entra aquí?

        viewModel = new ViewModelProvider(requireActivity()).get(MediaViewModel.class);
        navController = Navigation.findNavController(view);

        configurarRecyclerView();

        viewModel.getFollowsList().observe(getViewLifecycleOwner(), list -> {
            // 2. ¿Llegan datos?
            if (list == null) {
                Log.d("MISMIS", "Lista: NULL");
            } else {
                Log.d("MISMIS", "Lista: Tamaño = " + list.size());
            }

            if (list == null || list.isEmpty()) {
                binding.layoutEmpty.setVisibility(View.VISIBLE);
                binding.recyclerViewFollows.setVisibility(View.GONE);
                // FORZAMOS QUE EL FAB SE VEA (Por si acaso estaba oculto)
                binding.fabAddFollow.setVisibility(View.VISIBLE);
            } else {
                binding.layoutEmpty.setVisibility(View.GONE);
                binding.recyclerViewFollows.setVisibility(View.VISIBLE);
                adapter.setList(list);
                binding.fabAddFollow.setVisibility(View.VISIBLE);
            }
        });

        // 3. ¿El botón existe?
        if (binding.fabAddFollow != null) {
            Log.d("MISMIS", "El botón FAB existe en el layout y se ha encontrado");
        } else {
            Log.e("MISMIS", "ERROR CRÍTICO: binding.fabAddFollow es NULL");
        }

        binding.fabAddFollow.setOnClickListener(v -> {
            Log.d("MISMIS", "Click en botón +");
            try {
                navController.navigate(R.id.action_followsFragment_to_addMediaFollow);
            } catch (Exception e) {
                Log.e("MISMIS", "Error navegando: " + e.getMessage());
            }
        });
    }

    private void configurarRecyclerView() {
        adapter = new FollowsAdapter(media -> {
            Bundle bundle = new Bundle();
            bundle.putInt("dbId", media.id);
            navController.navigate(R.id.detailSecondFragment, bundle);
        });

        binding.recyclerViewFollows.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewFollows.setAdapter(adapter);
    }
}