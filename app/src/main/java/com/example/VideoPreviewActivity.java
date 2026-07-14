package com.example;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.VideoView;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Activity for previewing videos using Content URIs.
 */
public class VideoPreviewActivity extends AppCompatActivity {
    private static final String TAG = "VideoPreviewActivity";
    private Uri mediaUri;
    private String mediaId;
    private VideoView videoView;
    private ImageView btnFavorite;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Initializing video preview activity");
        
        try {
            setContentView(R.layout.activity_video_preview);

            // 1. Read Intent extras
            Intent intent = getIntent();
            if (intent == null) {
                Log.e(TAG, "Error: Null Intent");
                showErrorAndFinish("Null Intent");
                return;
            }

            String uriString = intent.getStringExtra("media_uri");
            mediaId = intent.getStringExtra("media_id");
            Log.d(TAG, "Video URI received: " + uriString);
            
            // 2. Verify media_uri
            if (uriString == null || uriString.trim().isEmpty()) {
                Log.e(TAG, "Error: Invalid video URI (null or empty)");
                showErrorAndFinish("Invalid video URI");
                return;
            }

            try {
                mediaUri = Uri.parse(uriString);
            } catch (Exception e) {
                Log.e(TAG, "Error: URI Parsing failed", e);
                showErrorAndFinish("URI Parsing failed");
                return;
            }

            if (mediaUri == null) {
                Log.e(TAG, "Error: mediaUri is null after parsing");
                showErrorAndFinish("mediaUri is null");
                return;
            }

            // 3. Check ContentResolver availability
            try (InputStream is = getContentResolver().openInputStream(mediaUri)) {
                if (is == null) {
                    Log.e(TAG, "Error: ContentResolver returned null InputStream for " + mediaUri);
                    showErrorAndFinish("The selected media is unavailable.");
                    return;
                }
            } catch (Exception e) {
                Log.e(TAG, "Error: Video not found or inaccessible: " + mediaUri, e);
                showErrorAndFinish("The selected media is unavailable.");
                return;
            }

            videoView = findViewById(R.id.videoView);
            btnFavorite = findViewById(R.id.btnFavorite);
            prefs = getSharedPreferences("favorites", MODE_PRIVATE);

            if (videoView != null) {
                MediaController mediaController = new MediaController(this);
                mediaController.setAnchorView(videoView);
                videoView.setMediaController(mediaController);
                videoView.setVideoURI(mediaUri);
                
                videoView.setOnErrorListener((mp, what, extra) -> {
                    Log.e(TAG, "VideoView error: what=" + what + ", extra=" + extra);
                    Toast.makeText(this, "Error playing video", Toast.LENGTH_SHORT).show();
                    return true;
                });
                videoView.start();
                Log.d(TAG, "Video playback started");
            }

            if (btnFavorite != null) {
                updateFavoriteIcon();
                btnFavorite.setOnClickListener(v -> toggleFavorite());
            }

            View btnBack = findViewById(R.id.btnBack);
            if (btnBack != null) btnBack.setOnClickListener(v -> finish());
            
            Log.d(TAG, "Video preview successfully initialized");

        } catch (Exception e) {
            Log.e(TAG, "Unexpected error in VideoPreview onCreate", e);
            showErrorAndFinish("Unable to open this video.");
        }
    }

    private void showErrorAndFinish(String logMessage) {
        Log.e(TAG, "Initialization failed: " + logMessage);
        Toast.makeText(this, logMessage.contains("unavailable") ? logMessage : "Unable to open this video.", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void toggleFavorite() {
        try {
            String id = mediaId != null ? mediaId : (mediaUri.getLastPathSegment() != null ? mediaUri.getLastPathSegment() : mediaUri.toString());
            
            boolean isFav = prefs.getBoolean(id, false);
            boolean nextFav = !isFav;
            
            prefs.edit().putBoolean(id, nextFav).apply();
            updateFavoriteIcon();

            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                Map<String, Object> favData = new HashMap<>();
                favData.put("mediaUri", mediaUri.toString());
                favData.put("mediaType", "video");
                favData.put("isFavorite", nextFav);
                favData.put("updatedAt", com.google.firebase.Timestamp.now());

                FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                  .collection("favorites").document(id)
                  .set(favData, com.google.firebase.firestore.SetOptions.merge());
            }
            Toast.makeText(this, nextFav ? "Added to Favorites" : "Removed from Favorites", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "Error toggling favorite", e);
        }
    }

    private void updateFavoriteIcon() {
        String id = mediaId != null ? mediaId : (mediaUri.getLastPathSegment() != null ? mediaUri.getLastPathSegment() : mediaUri.toString());
        boolean isFav = prefs.getBoolean(id, false);
        btnFavorite.setImageResource(isFav ? android.R.drawable.star_on : android.R.drawable.btn_star);
        btnFavorite.setColorFilter(isFav ? android.graphics.Color.YELLOW : android.graphics.Color.WHITE);
    }
}
