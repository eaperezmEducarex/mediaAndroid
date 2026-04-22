package com.example.moviesandseries.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.moviesandseries.data.model.Serie;
import com.example.moviesandseries.databinding.ItemMediaCardBinding;

import java.util.ArrayList;
import java.util.List;

public class SeriesAdapter extends RecyclerView.Adapter<SeriesAdapter.SerieViewHolder> {

    // Actualizamos la interfaz
    public interface OnSerieClickListener {
        void onSerieClick(Serie serie);
        void onAddClick(Serie serie); // NUEVO MÉTODO
    }

    private List<Serie> serieList = new ArrayList<>();
    private final OnSerieClickListener listener;
    private Context context;

    public SeriesAdapter(OnSerieClickListener listener) {
        this.listener = listener;
    }

    public void setSeries(List<Serie> series) {
        this.serieList = series;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SerieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        ItemMediaCardBinding binding = ItemMediaCardBinding.inflate(
                LayoutInflater.from(context), parent, false
        );
        return new SerieViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SerieViewHolder holder, int position) {
        Serie serie = serieList.get(position);
        holder.bind(serie);
    }

    @Override
    public int getItemCount() {
        return serieList.size();
    }

    class SerieViewHolder extends RecyclerView.ViewHolder {
        private final ItemMediaCardBinding binding;

        public SerieViewHolder(ItemMediaCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Serie serie) {
            binding.textTitle.setText(serie.name);
            binding.textOverview.setText(serie.overview);
            binding.textSubtitle.setText("Desde: " + serie.firstAirDate + " • ★ " + serie.rating);

            String imageUrl = "https://image.tmdb.org/t/p/w500" + serie.posterPath;

            Glide.with(context)
                    .load(imageUrl)
                    .centerCrop()
                    .into(binding.imagePoster);

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSerieClick(serie);
                }
            });

            // Listener para el botón +
            binding.btnAddPending.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddClick(serie);
                }
            });
        }
    }
}