package com.example;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.ViewHolder> {
    private List<AlbumItem> items = new ArrayList<>();
    private final OnAlbumClickListener listener;

    public AlbumAdapter(OnAlbumClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<AlbumItem> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_album, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AlbumItem item = items.get(position);
        
        Glide.with(holder.itemView.getContext())
                .load(item.getCoverUri())
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(holder.ivCover);

        holder.tvName.setText(item.getName());
        holder.tvCount.setText(String.format(Locale.US, "%d items", item.getItemCount()));
        
        holder.itemView.setOnClickListener(v -> listener.onAlbumClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvName, tvCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.ivAlbumCover);
            tvName = itemView.findViewById(R.id.tvAlbumName);
            tvCount = itemView.findViewById(R.id.tvItemCount);
        }
    }

    public interface OnAlbumClickListener {
        void onAlbumClick(AlbumItem album);
    }
}
