package com.example;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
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
import java.util.List;
import java.util.Locale;

public class RecentEditsAdapter extends RecyclerView.Adapter<RecentEditsAdapter.ViewHolder> {
    private final List<RecentEdit> edits;
    private final Context context;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, HH:mm", Locale.US);

    public RecentEditsAdapter(Context context, List<RecentEdit> edits) {
        this.context = context;
        this.edits = edits;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecentEdit edit = edits.get(position);
        
        Glide.with(context)
                .load(Uri.parse(edit.getThumbnailUri() != null ? edit.getThumbnailUri() : edit.getMediaUri()))
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(holder.ivThumbnail);

        if (edit.getEditedAt() != null) {
            holder.tvDate.setText(dateFormat.format(edit.getEditedAt().toDate()));
        }

        boolean isVideo = "video".equalsIgnoreCase(edit.getMediaType());
        holder.ivVideoIcon.setVisibility(isVideo ? View.VISIBLE : View.GONE);
        
        holder.ivFavorite.setVisibility(View.GONE);
        holder.ivMenu.setVisibility(View.GONE);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, isVideo ? VideoPreviewActivity.class : ImagePreviewActivity.class);
            intent.putExtra("media_uri", edit.getMediaUri());
            intent.putExtra("media_type", edit.getMediaType());
            intent.putExtra("media_id", edit.getMediaId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return edits.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail, ivVideoIcon, ivFavorite, ivMenu;
        TextView tvDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvDate = itemView.findViewById(R.id.tvDate);
            ivVideoIcon = itemView.findViewById(R.id.ivVideoIcon);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
            ivMenu = itemView.findViewById(R.id.ivMenu);
        }
    }
}
