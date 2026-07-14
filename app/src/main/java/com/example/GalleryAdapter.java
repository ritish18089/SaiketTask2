package com.example;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.ViewHolder> {
    private List<MediaItem> items = new ArrayList<>();
    private List<MediaItem> allItems = new ArrayList<>();
    private final OnMediaClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private final SharedPreferences favPrefs;

    public GalleryAdapter(Context context, OnMediaClickListener listener) {
        this.listener = listener;
        this.favPrefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE);
    }

    public void setItems(List<MediaItem> items) {
        this.allItems = items;
        this.items = new ArrayList<>(items);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        if (query.isEmpty()) {
            items = new ArrayList<>(allItems);
        } else {
            List<MediaItem> filtered = new ArrayList<>();
            for (MediaItem item : allItems) {
                if (item.getFileName().toLowerCase().contains(query.toLowerCase())) {
                    filtered.add(item);
                }
            }
            items = filtered;
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MediaItem item = items.get(position);
        
        Glide.with(holder.itemView.getContext())
                .load(item.getUri())
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(holder.ivThumbnail);

        holder.tvDate.setText(dateFormat.format(new Date(item.getDateAdded() * 1000L)));
        
        holder.ivVideoIcon.setVisibility(item.isVideo() ? View.VISIBLE : View.GONE);
        
        boolean isFav = favPrefs.getBoolean(String.valueOf(item.getId()), false);
        holder.ivFavorite.setVisibility(isFav ? View.VISIBLE : View.GONE);
        if (isFav) {
            holder.ivFavorite.setImageResource(android.R.drawable.star_on);
            holder.ivFavorite.setColorFilter(Color.YELLOW);
        }
        
        holder.itemView.setOnClickListener(v -> listener.onMediaClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail, ivFavorite, ivVideoIcon;
        TextView tvDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
            ivVideoIcon = itemView.findViewById(R.id.ivVideoIcon);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }

    public interface OnMediaClickListener {
        void onMediaClick(MediaItem media);
    }
}
