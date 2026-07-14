package com.example;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ImportedGalleryAdapter extends RecyclerView.Adapter<ImportedGalleryAdapter.ViewHolder> {
    private List<ImportedMedia> items = new ArrayList<>();
    private final OnMediaClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public ImportedGalleryAdapter(OnMediaClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<ImportedMedia> items) {
        this.items = items;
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
        ImportedMedia item = items.get(position);
        
        Glide.with(holder.itemView.getContext())
                .load(item.getThumbnailPath())
                .placeholder(R.drawable.ic_gallery_logo)
                .into(holder.ivThumbnail);

        holder.tvDate.setText(dateFormat.format(new Date(item.getDateImported())));
        
        holder.ivVideoIcon.setVisibility("video".equals(item.getMediaType()) ? View.VISIBLE : View.GONE);
        holder.ivFavorite.setVisibility(item.isFavorite() ? View.VISIBLE : View.GONE);
        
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
        void onMediaClick(ImportedMedia media);
    }
}
