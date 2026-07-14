package com.example;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FavoritesAdapter extends BaseAdapter {
    private final Context context;
    private List<MediaItem> items;
    private final SharedPreferences prefs;
    private final Runnable onFavoritesChanged;

    public FavoritesAdapter(Context context, List<MediaItem> items, Runnable onFavoritesChanged) {
        this.context = context;
        this.items = items;
        this.onFavoritesChanged = onFavoritesChanged;
        this.prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE);
    }

    public void updateData(List<MediaItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @Override public int getCount() { return items.size(); }
    @Override public Object getItem(int i) { return items.get(i); }
    @Override public long getItemId(int i) { return i; }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        if (view == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_image, viewGroup, false);
        }
        MediaItem item = items.get(i);
        ImageView iv = view.findViewById(R.id.ivThumbnail);
        TextView tv = view.findViewById(R.id.tvDate);
        ImageView ivFav = view.findViewById(R.id.ivFavorite);
        View ivVideoIcon = view.findViewById(R.id.ivVideoIcon);

        if (ivVideoIcon != null) ivVideoIcon.setVisibility(item.isVideo() ? View.VISIBLE : View.GONE);

        Glide.with(context)
            .load(item.getUri())
            .transition(DrawableTransitionOptions.withCrossFade())
            .centerCrop()
            .into(iv);

        tv.setText(new SimpleDateFormat("MMM dd, yyyy", Locale.US).format(new Date(item.getDateAdded() * 1000L)));

        ivFav.setImageResource(android.R.drawable.star_on);
        ivFav.setColorFilter(Color.YELLOW);

        String idKey = String.valueOf(item.getId());
        if (idKey.equals("0")) idKey = item.getUri().toString();
        
        final String finalIdKey = idKey;
        ivFav.setOnClickListener(v -> {
            prefs.edit().remove(finalIdKey).apply();
            if (onFavoritesChanged != null) onFavoritesChanged.run();
        });

        view.setOnClickListener(v -> {
            android.util.Log.d("FavoritesAdapter", "Image clicked: " + item.getUri());
            Intent intent = new Intent(context, item.isVideo() ? VideoPreviewActivity.class : ImagePreviewActivity.class);
            intent.putExtra("media_uri", item.getUri().toString());
            intent.putExtra("media_type", item.isVideo() ? "video" : "image");
            intent.putExtra("media_id", finalIdKey);
            android.util.Log.d("FavoritesAdapter", "Media URI sent: " + item.getUri().toString());
            context.startActivity(intent);
        });

        return view;
    }
}
