package com.example;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.CancellationSignal;
import android.provider.MediaStore;
import android.util.Log;
import android.util.Size;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;

public class MediaImportManager {
    private static final String TAG = "MediaImportManager";
    private final Context context;
    private final ImportedMediaDao dao;

    public MediaImportManager(Context context) {
        this.context = context;
        this.dao = AppDatabase.getDatabase(context).importedMediaDao();
    }

    public void importMedia(Uri uri, boolean isVideo, OnImportListener listener) {
        new Thread(() -> {
            try {
                String fileName = UUID.randomUUID().toString() + (isVideo ? ".mp4" : ".jpg");
                File directory = new File(context.getExternalFilesDir(null), isVideo ? "Movies/MyGalleryEditor" : "Pictures/MyGalleryEditor");
                if (!directory.exists()) directory.mkdirs();

                File destFile = new File(directory, fileName);
                
                // Copy file
                try (InputStream in = context.getContentResolver().openInputStream(uri);
                     FileOutputStream out = new FileOutputStream(destFile)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        out.write(buffer, 0, read);
                    }
                }

                // Generate Thumbnail
                String thumbName = "thumb_" + fileName;
                File thumbFile = new File(directory, thumbName);
                generateThumbnail(destFile, thumbFile, isVideo);

                // Save to Room
                ImportedMedia media = new ImportedMedia();
                media.setFileName(fileName);
                media.setLocalPath(destFile.getAbsolutePath());
                media.setContentUri(uri.toString());
                media.setMediaType(isVideo ? "video" : "image");
                media.setDateImported(System.currentTimeMillis());
                media.setThumbnailPath(thumbFile.getAbsolutePath());
                
                dao.insert(media);
                if (listener != null) listener.onSuccess();

            } catch (Exception e) {
                Log.e(TAG, "Import failed", e);
                if (listener != null) listener.onFailure(e.getMessage());
            }
        }).start();
    }

    private void generateThumbnail(File source, File dest, boolean isVideo) throws Exception {
        Bitmap thumb;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            thumb = isVideo ? 
                ThumbnailUtils.createVideoThumbnail(source, new Size(512, 512), new CancellationSignal()) :
                ThumbnailUtils.createImageThumbnail(source, new Size(512, 512), new CancellationSignal());
        } else {
            thumb = isVideo ?
                ThumbnailUtils.createVideoThumbnail(source.getAbsolutePath(), MediaStore.Video.Thumbnails.MINI_KIND) :
                BitmapFactory.decodeFile(source.getAbsolutePath());
                // For older images, we'd want to downsample, but createScaledBitmap works for now
                if (!isVideo && thumb != null) {
                    thumb = Bitmap.createScaledBitmap(thumb, 512, 512, true);
                }
        }

        if (thumb != null) {
            try (FileOutputStream out = new FileOutputStream(dest)) {
                thumb.compress(Bitmap.CompressFormat.JPEG, 80, out);
            }
        }
    }

    public interface OnImportListener {
        void onSuccess();
        void onFailure(String error);
    }
}
