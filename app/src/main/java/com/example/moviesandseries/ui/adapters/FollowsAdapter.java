package com.example.moviesandseries.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.moviesandseries.data.room.MediaEntity;
import com.example.moviesandseries.databinding.ItemMediaCardBinding;
import com.example.moviesandseries.utils.ImageUtils;

import java.util.ArrayList;
import java.util.List;

public class FollowsAdapter extends RecyclerView.Adapter<FollowsAdapter.FollowViewHolder> {

    public interface OnFollowClickListener {
        void onFollowClick(MediaEntity media);
    }

    private List<MediaEntity> followsList = new ArrayList<>();
    private final OnFollowClickListener listener;
    private Context context;

    public FollowsAdapter(OnFollowClickListener listener) {
        this.listener = listener;
    }

    public void setList(List<MediaEntity> list) {
        this.followsList = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FollowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        ItemMediaCardBinding binding = ItemMediaCardBinding.inflate(
                LayoutInflater.from(context), parent, false
        );
        return new FollowViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FollowViewHolder holder, int position) {
        holder.bind(followsList.get(position));
    }

    @Override
    public int getItemCount() {
        return followsList.size();
    }

    class FollowViewHolder extends RecyclerView.ViewHolder {
        private final ItemMediaCardBinding binding;

        public FollowViewHolder(ItemMediaCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(MediaEntity media) {
            binding.textTitle.setText(media.title);

            binding.textOverview.setText(media.dateWatched);
            binding.textOverview.setMaxLines(1);

            String tipo = "movie".equals(media.mediaType) ? "Película" : "Serie";
            binding.textSubtitle.setText(tipo);

            binding.btnAddPending.setVisibility(android.view.View.GONE);

            if (media.userImage != null) {
                binding.imagePoster.setImageBitmap(ImageUtils.blobToBitmap(media.userImage));
            } else if (media.posterPath != null && !media.posterPath.isEmpty()) {
            } else {
                binding.imagePoster.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            binding.getRoot().setOnClickListener(v -> listener.onFollowClick(media));
        }
    }
}