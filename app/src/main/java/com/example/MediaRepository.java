package com.example;

import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MediaRepository {
    private static final String TAG = "MediaRepository";
    private final Context context;

    public MediaRepository(Context context) {
        this.context = context;
    }

    public List<MediaItem> fetchAllMedia() {
        List<MediaItem> mediaList = new ArrayList<>();
        
        // 1. Fetch Images
        fetchFromUri(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, false, mediaList);
        
        // 2. Fetch Videos
        fetchFromUri(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true, mediaList);
        
        // 3. Sort by date added desc
        mediaList.sort((a, b) -> Long.compare(b.getDateAdded(), a.getDateAdded()));
        
        return mediaList;
    }

    public List<AlbumItem> fetchAlbums() {
        List<MediaItem> allMedia = fetchAllMedia();
        Map<String, List<MediaItem>> albumMap = new HashMap<>();

        for (MediaItem item : allMedia) {
            String albumName = item.getAlbumName() != null ? item.getAlbumName() : "Unknown";
            if (!albumMap.containsKey(albumName)) {
                albumMap.put(albumName, new ArrayList<>());
            }
            albumMap.get(albumName).add(item);
        }

        List<AlbumItem> albums = new ArrayList<>();
        for (Map.Entry<String, List<MediaItem>> entry : albumMap.entrySet()) {
            List<MediaItem> items = entry.getValue();
            if (!items.isEmpty()) {
                albums.add(new AlbumItem(entry.getKey(), items.get(0).getUri(), items.size()));
            }
        }
        
        // Sort albums by name
        albums.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        
        return albums;
    }

    private void fetchFromUri(Uri contentUri, boolean isVideo, List<MediaItem> mediaList) {
        String[] projection = {
                MediaStore.MediaColumns._ID,
                MediaStore.MediaColumns.DISPLAY_NAME,
                MediaStore.MediaColumns.MIME_TYPE,
                MediaStore.MediaColumns.DATE_ADDED,
                MediaStore.MediaColumns.DATE_MODIFIED,
                MediaStore.MediaColumns.BUCKET_DISPLAY_NAME,
                isVideo ? MediaStore.Video.Media.DURATION : MediaStore.MediaColumns._ID // Duration only for video
        };

        try (Cursor cursor = context.getContentResolver().query(
                contentUri,
                projection,
                null,
                null,
                null
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                int idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID);
                int nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME);
                int mimeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE);
                int dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED);
                int dateModCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED);
                int albumCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME);
                int durationCol = isVideo ? cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION) : -1;

                do {
                    long id = cursor.getLong(idCol);
                    String name = cursor.getString(nameCol);
                    String mime = cursor.getString(mimeCol);
                    long dateAdded = cursor.getLong(dateAddedCol);
                    long dateMod = cursor.getLong(dateModCol);
                    String album = cursor.getString(albumCol);
                    long duration = isVideo ? cursor.getLong(durationCol) : 0;

                    Uri uri = ContentUris.withAppendedId(contentUri, id);
                    
                    mediaList.add(new MediaItem(id, uri, name, mime, isVideo, duration, dateAdded, dateMod, album));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching media: " + e.getMessage());
        }
    }

    public void deleteMedia(MediaItem item) {
        context.getContentResolver().delete(item.getUri(), null, null);
    }
}
