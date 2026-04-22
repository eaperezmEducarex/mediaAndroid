package com.example.moviesandseries.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.moviesandseries.data.room.MediaEntity;
import com.example.moviesandseries.databinding.ItemMediaCardBinding;

import java.util.ArrayList;
import java.util.List;

public class WatchlistAdapter extends RecyclerView.Adapter<WatchlistAdapter.WatchlistViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(MediaEntity media);
    }

    private List<MediaEntity> mediaList = new ArrayList<>();
    private final OnItemClickListener listener;
    private Context context;

    public WatchlistAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setList(List<MediaEntity> list) {
        this.mediaList = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WatchlistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        ItemMediaCardBinding binding = ItemMediaCardBinding.inflate(
                LayoutInflater.from(context), parent, false
        );
        return new WatchlistViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull WatchlistViewHolder holder, int position) {
        holder.bind(mediaList.get(position));
    }

    @Override
    public int getItemCount() {
        return mediaList.size();
    }

    public MediaEntity getItem(int position) {
        return mediaList.get(position);
    }

    class WatchlistViewHolder extends RecyclerView.ViewHolder {
        private final ItemMediaCardBinding binding;

        public WatchlistViewHolder(ItemMediaCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(MediaEntity media) {
            binding.textTitle.setText(media.title);

            binding.textOverview.setVisibility(View.GONE);

            String tipo = media.mediaType.equals("movie") ? "Película" : "Serie";
            binding.textSubtitle.setText(tipo + " • Pendiente");

            binding.btnAddPending.setVisibility(View.GONE);

            if (media.posterPath != null) {
                String imageUrl = "https://image.tmdb.org/t/p/w500" + media.posterPath;
                Glide.with(context)
                        .load(imageUrl)
                        .centerCrop()
                        .into(binding.imagePoster);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(media);
                }
            });
        }
    }
}