package com.example.moviesandseries.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.moviesandseries.data.model.Movie;
import com.example.moviesandseries.databinding.ItemMediaCardBinding;

import java.util.ArrayList;
import java.util.List;

public class MoviesAdapter extends RecyclerView.Adapter<MoviesAdapter.MovieViewHolder> {

    // Actualizamos la interfaz para soportar el clic en el botón "+"
    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
        void onAddClick(Movie movie); // NUEVO MÉTODO
    }

    private List<Movie> movieList = new ArrayList<>();
    private final OnMovieClickListener listener;
    private Context context;

    public MoviesAdapter(OnMovieClickListener listener) {
        this.listener = listener;
    }

    public void setMovies(List<Movie> movies) {
        this.movieList = movies;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        ItemMediaCardBinding binding = ItemMediaCardBinding.inflate(
                LayoutInflater.from(context), parent, false
        );
        return new MovieViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);
        holder.bind(movie);
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    class MovieViewHolder extends RecyclerView.ViewHolder {
        private final ItemMediaCardBinding binding;

        public MovieViewHolder(ItemMediaCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Movie movie) {
            binding.textTitle.setText(movie.title);
            binding.textOverview.setText(movie.overview);
            binding.textSubtitle.setText("Estreno: " + movie.releaseDate + " • ★ " + movie.rating);

            String imageUrl = "https://image.tmdb.org/t/p/w500" + movie.posterPath;

            Glide.with(context)
                    .load(imageUrl)
                    .centerCrop()
                    .into(binding.imagePoster);

            // 1. Clic en la tarjeta (Ir a detalle)
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMovieClick(movie);
                }
            });

            // 2. Clic en el botón "+" (Añadir a pendientes)
            binding.btnAddPending.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddClick(movie);
                }
            });
        }
    }
}