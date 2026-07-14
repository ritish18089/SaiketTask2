package com.example;

import android.net.Uri;

public class MediaItem {
    private final long id;
    private final Uri uri;
    private final String fileName;
    private final String mimeType;
    private final boolean isVideo;
    private final long duration;
    private final long dateAdded;
    private final long dateModified;
    private final String albumName;

    public MediaItem(long id, Uri uri, String fileName, String mimeType, boolean isVideo, long duration, long dateAdded, long dateModified, String albumName) {
        this.id = id;
        this.uri = uri;
        this.fileName = fileName;
        this.mimeType = mimeType;
        this.isVideo = isVideo;
        this.duration = duration;
        this.dateAdded = dateAdded;
        this.dateModified = dateModified;
        this.albumName = albumName;
    }

    public long getId() { return id; }
    public Uri getUri() { return uri; }
    public String getFileName() { return fileName; }
    public String getMimeType() { return mimeType; }
    public boolean isVideo() { return isVideo; }
    public long getDuration() { return duration; }
    public long getDateAdded() { return dateAdded; }
    public long getDateModified() { return dateModified; }
    public String getAlbumName() { return albumName; }
}
