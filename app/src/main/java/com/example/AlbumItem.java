package com.example;

import android.net.Uri;

public class AlbumItem {
    private final String name;
    private final Uri coverUri;
    private final int itemCount;

    public AlbumItem(String name, Uri coverUri, int itemCount) {
        this.name = name;
        this.coverUri = coverUri;
        this.itemCount = itemCount;
    }

    public String getName() { return name; }
    public Uri getCoverUri() { return coverUri; }
    public int getItemCount() { return itemCount; }
}
