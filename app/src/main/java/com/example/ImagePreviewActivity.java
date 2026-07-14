package com.example;

import android.app.WallpaperManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.widget.SeekBar;
import android.widget.TextView;
import com.google.android.material.button.MaterialButton;
import android.content.res.ColorStateList;
import android.transition.TransitionManager;
import android.transition.AutoTransition;
import android.view.ViewGroup;
import java.io.OutputStream;
import java.util.Objects;

/**
 * Robust activity for previewing images using Content URIs.
 */
public class ImagePreviewActivity extends AppCompatActivity {
    private static final String TAG = "ImagePreviewActivity";
    
    private Uri mediaUri;
    private String mediaType;
    private String mediaId;
    private int mediaIdLocal = -1;
    private String mediaPathLocal;
    private ImageView ivPreview;
    private ImageView btnFavorite;
    private SharedPreferences prefs;
    
    // Editing related
    private Bitmap originalBitmap;
    private Bitmap currentBitmap;
    private DrawingView drawingView;
    private CropOverlayView cropOverlay;
    private View editorControls;
    private String currentEditMode = "none";
    
    private float brightness = 0, contrast = 1, saturation = 1, exposure = 1;
    private float shadows = 0, highlights = 0;
    
    @Nullable private FirebaseFirestore db;
    @Nullable private FirebaseAuth mAuth;
    private FirestoreRepository firestoreRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Enable Edge-to-Edge support
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        
        setContentView(R.layout.activity_image_preview);

        ivPreview = findViewById(R.id.ivPreview);
        btnFavorite = findViewById(R.id.btnFavorite);
        drawingView = findViewById(R.id.drawingView);
        cropOverlay = findViewById(R.id.cropOverlay);
        editorControls = findViewById(R.id.editorControls);
        prefs = getSharedPreferences("favorites", MODE_PRIVATE);

        // 1. Read Intent extras
        String uriString = getIntent().getStringExtra("media_uri");
        mediaType = getIntent().getStringExtra("media_type");
        mediaId = getIntent().getStringExtra("media_id");
        mediaIdLocal = getIntent().getIntExtra("media_id_local", -1);
        mediaPathLocal = getIntent().getStringExtra("media_path");

        // 2. Parse Uri
        if (mediaPathLocal != null) {
            mediaUri = Uri.fromFile(new File(mediaPathLocal));
        } else {
            mediaUri = Uri.parse(uriString);
        }

        // Load bitmap for editing
        loadBitmapForEditing();

        // Safe initialization of Firebase components
        try {
            mAuth = FirebaseAuth.getInstance();
            db = FirebaseFirestore.getInstance();
            firestoreRepository = new FirestoreRepository();
        } catch (Exception e) {
            Log.w(TAG, "Firebase not initialized: " + e.getMessage());
        }

        // 3. Load ONLY using Glide (for preview)
        Glide.with(this)
                .load(mediaUri)
                .into(ivPreview);

        updateFavoriteIcon();
        btnFavorite.setOnClickListener(v -> toggleFavorite());
        setupClickListeners();
        setupEditorListeners();

        // Apply WindowInsets for status and navigation bars
        View toolbar = findViewById(R.id.toolbar);
        View bottomActions = findViewById(R.id.bottomActions);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_layout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            if (toolbar != null) toolbar.setPadding(0, systemBars.top, 0, 0);
            if (bottomActions != null) {
                View innerLayout = findViewById(R.id.bottomActionsContent);
                if (innerLayout != null) {
                    innerLayout.setPadding(innerLayout.getPaddingLeft(), 
                        innerLayout.getPaddingTop(), 
                        innerLayout.getPaddingRight(), 
                        systemBars.bottom);
                } else {
                    bottomActions.setPadding(0, 0, 0, systemBars.bottom);
                }
            }
            return insets;
        });
    }

    private void loadBitmapForEditing() {
        Log.d(TAG, "Loading bitmap for editing from: " + mediaUri);
        new Thread(() -> {
            try {
                Bitmap bitmap;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(), mediaUri), (decoder, info, source) -> {
                        decoder.setMutableRequired(true);
                    });
                } else {
                    bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), mediaUri).copy(Bitmap.Config.ARGB_8888, true);
                }
                
                if (bitmap == null) {
                    Log.e(TAG, "Bitmap decoding failed, result is null");
                    runOnUiThread(() -> Toast.makeText(this, "Failed to load image for editing.", Toast.LENGTH_SHORT).show());
                    return;
                }

                originalBitmap = bitmap;
                currentBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true);
                Log.d(TAG, "Bitmap loaded successfully: " + originalBitmap.getWidth() + "x" + originalBitmap.getHeight());
            } catch (OutOfMemoryError e) {
                Log.e(TAG, "OOM while loading bitmap", e);
                runOnUiThread(() -> Toast.makeText(this, "Image is too large to edit.", Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                Log.e(TAG, "Error loading bitmap", e);
                runOnUiThread(() -> Toast.makeText(this, "Error loading image.", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void setupEditorListeners() {
        findViewById(R.id.btnCancelEdit).setOnClickListener(v -> exitEditMode(false));
        findViewById(R.id.btnApplyEdit).setOnClickListener(v -> exitEditMode(true));

        // Adjust mode listeners
        SeekBar seekBar = findViewById(R.id.editorSeekBar);
        TextView label = findViewById(R.id.tvSliderLabel);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                String currentAdj = label.getText().toString();
                float val = progress / 100f;
                if ("Brightness".equals(currentAdj)) brightness = (progress - 100) * 2;
                else if ("Contrast".equals(currentAdj)) contrast = val;
                else if ("Saturation".equals(currentAdj)) saturation = val;
                else if ("Exposure".equals(currentAdj)) exposure = val;
                else if ("Shadows".equals(currentAdj)) shadows = (progress - 100) / 2f;
                else if ("Highlights".equals(currentAdj)) highlights = (progress - 100) / 2f;
                applyAdjustments();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        findViewById(R.id.btnAdjBrightness).setOnClickListener(v -> { label.setText("Brightness"); seekBar.setProgress((int)(brightness/2 + 100)); });
        findViewById(R.id.btnAdjContrast).setOnClickListener(v -> { label.setText("Contrast"); seekBar.setProgress((int)(contrast * 100)); });
        findViewById(R.id.btnAdjSaturation).setOnClickListener(v -> { label.setText("Saturation"); seekBar.setProgress((int)(saturation * 100)); });
        findViewById(R.id.btnAdjExposure).setOnClickListener(v -> { label.setText("Exposure"); seekBar.setProgress((int)(exposure * 100)); });
        findViewById(R.id.btnAdjShadows).setOnClickListener(v -> { label.setText("Shadows"); seekBar.setProgress((int)(shadows * 2 + 100)); });
        findViewById(R.id.btnAdjHighlights).setOnClickListener(v -> { label.setText("Highlights"); seekBar.setProgress((int)(highlights * 2 + 100)); });

        // Crop listeners
        findViewById(R.id.btnRatioFree).setOnClickListener(v -> cropOverlay.setAspectRatio(0));
        findViewById(R.id.btnRatio1_1).setOnClickListener(v -> cropOverlay.setAspectRatio(1f));
        findViewById(R.id.btnRatio4_3).setOnClickListener(v -> cropOverlay.setAspectRatio(4f/3f));
        findViewById(R.id.btnRatio16_9).setOnClickListener(v -> cropOverlay.setAspectRatio(16f/9f));
        findViewById(R.id.btnRotate).setOnClickListener(v -> rotateBitmap(90));
        findViewById(R.id.btnFlipH).setOnClickListener(v -> flipBitmap(true));

        // Filter listeners
        findViewById(R.id.btnFilterNone).setOnClickListener(v -> {
            currentBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true);
            ivPreview.setImageBitmap(currentBitmap);
        });
        findViewById(R.id.btnFilterGray).setOnClickListener(v -> applyFilter("Gray"));
        findViewById(R.id.btnFilterSepia).setOnClickListener(v -> applyFilter("Sepia"));
        findViewById(R.id.btnFilterInvert).setOnClickListener(v -> applyFilter("Invert"));

        // Markup listeners
        findViewById(R.id.btnDrawPencil).setOnClickListener(v -> {
            drawingView.setEraser(false);
            drawingView.setBrushSize(8f);
            Toast.makeText(this, "Pencil Selected", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btnDrawBrush).setOnClickListener(v -> {
            drawingView.setEraser(false);
            drawingView.setBrushSize(24f);
            Toast.makeText(this, "Brush Selected", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btnDrawEraser).setOnClickListener(v -> {
            drawingView.setEraser(true);
            Toast.makeText(this, "Eraser Selected", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btnDrawUndo).setOnClickListener(v -> drawingView.undo());
        findViewById(R.id.btnDrawRedo).setOnClickListener(v -> drawingView.redo());
        findViewById(R.id.btnDrawColor).setOnClickListener(v -> {
            int[] colors = {Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW, Color.WHITE, Color.BLACK};
            String[] names = {"Red", "Green", "Blue", "Yellow", "White", "Black"};
            new AlertDialog.Builder(this)
                .setTitle("Pick Color")
                .setItems(names, (dialog, which) -> {
                    drawingView.setColor(colors[which]);
                })
                .show();
        });

        // Frame listeners
        findViewById(R.id.btnFrameNone).setOnClickListener(v -> {
            currentBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true);
            ivPreview.setImageBitmap(currentBitmap);
        });
        findViewById(R.id.btnFrameClassic).setOnClickListener(v -> applyFrame("Classic"));
        findViewById(R.id.btnFramePolaroid).setOnClickListener(v -> applyFrame("Polaroid"));
    }

    private void enterEditMode(String mode) {
        currentEditMode = mode;
        updateToolbarUI(mode);
        
        TransitionManager.beginDelayedTransition((ViewGroup) findViewById(R.id.main_layout), new AutoTransition());
        
        editorControls.setVisibility(View.VISIBLE);
        // We no longer hide bottomActions, we keep it for tool selection
        
        findViewById(R.id.adjustControls).setVisibility(View.GONE);
        findViewById(R.id.cropControls).setVisibility(View.GONE);
        findViewById(R.id.markupControls).setVisibility(View.GONE);
        findViewById(R.id.frameControls).setVisibility(View.GONE);
        findViewById(R.id.filterControls).setVisibility(View.GONE);
        
        cropOverlay.setVisibility(View.GONE);
        drawingView.setVisibility(View.GONE);

        if ("adjust".equals(mode)) {
            findViewById(R.id.adjustControls).setVisibility(View.VISIBLE);
        } else if ("crop".equals(mode)) {
            findViewById(R.id.cropControls).setVisibility(View.VISIBLE);
            cropOverlay.setVisibility(View.VISIBLE);
        } else if ("markup".equals(mode)) {
            findViewById(R.id.markupControls).setVisibility(View.VISIBLE);
            drawingView.setVisibility(View.VISIBLE);
        } else if ("frame".equals(mode)) {
            findViewById(R.id.frameControls).setVisibility(View.VISIBLE);
        } else if ("filter".equals(mode)) {
            findViewById(R.id.filterControls).setVisibility(View.VISIBLE);
        }
    }

    private void exitEditMode(boolean apply) {
        if (apply) {
            if ("crop".equals(currentEditMode)) {
                performCrop();
            } else if ("markup".equals(currentEditMode)) {
                performMarkup();
            }
            ivPreview.setImageBitmap(currentBitmap);
            originalBitmap = currentBitmap.copy(Bitmap.Config.ARGB_8888, true);
        } else {
            currentBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true);
            ivPreview.setImageBitmap(currentBitmap);
        }
        
        TransitionManager.beginDelayedTransition((ViewGroup) findViewById(R.id.main_layout), new AutoTransition());
        
        editorControls.setVisibility(View.GONE);
        cropOverlay.setVisibility(View.GONE);
        drawingView.setVisibility(View.GONE);
        currentEditMode = "none";
        updateToolbarUI("none");
    }

    private void updateToolbarUI(String activeTool) {
        int[] toolIds = {R.id.btnCrop, R.id.btnAdjust, R.id.btnFrame, R.id.btnFilter, R.id.btnMarkup};
        String[] tools = {"crop", "adjust", "frame", "filter", "markup"};
        
        int activeColor = getColor(R.color.md_theme_dark_primary);
        int inactiveColor = Color.parseColor("#909094");
        
        ViewGroup container = findViewById(R.id.bottomActionsContent);
        TransitionManager.beginDelayedTransition(container, new AutoTransition().setDuration(200));
        
        for (int i = 0; i < toolIds.length; i++) {
            MaterialButton btn = findViewById(toolIds[i]);
            if (btn == null) continue;
            
            boolean isActive = tools[i].equals(activeTool);
            
            if (isActive) {
                btn.setBackgroundTintList(ColorStateList.valueOf(activeColor));
                btn.setTextColor(Color.parseColor("#1B1B1F")); // Dark on light accent
            } else {
                btn.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
                btn.setTextColor(inactiveColor);
            }
        }
    }

    private void applyAdjustments() {
        if (originalBitmap == null) {
            Log.w(TAG, "applyAdjustments: originalBitmap is null");
            Toast.makeText(this, "Image not loaded yet.", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            Bitmap bm = originalBitmap.copy(Bitmap.Config.ARGB_8888, true);
            if (bm == null) return;
            
            Canvas canvas = new Canvas(bm);
            Paint paint = new Paint();
            
            ColorMatrix cm = new ColorMatrix();
            cm.setSaturation(saturation);
            
            // Simplified adjustment matrix including exposure and contrast
            float scale = exposure;
            float translate = brightness;
            
            float[] matrix = {
                contrast * scale, 0, 0, 0, translate + shadows,
                0, contrast * scale, 0, 0, translate + shadows,
                0, 0, contrast * scale, 0, translate + shadows,
                0, 0, 0, 1, 0
            };
            cm.postConcat(new ColorMatrix(matrix));
            
            paint.setColorFilter(new ColorMatrixColorFilter(cm));
            canvas.drawBitmap(bm, 0.0f, 0.0f, paint);
            
            currentBitmap = bm;
            ivPreview.setImageBitmap(currentBitmap);
        } catch (OutOfMemoryError e) {
            Log.e(TAG, "OOM in applyAdjustments", e);
            Toast.makeText(this, "Memory error during adjustment.", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "Error in applyAdjustments", e);
        }
    }

    private void rotateBitmap(int degrees) {
        if (currentBitmap == null) {
            Toast.makeText(this, "Image not loaded.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Matrix matrix = new Matrix();
            matrix.postRotate(degrees);
            Bitmap rotated = Bitmap.createBitmap(currentBitmap, 0, 0, currentBitmap.getWidth(), currentBitmap.getHeight(), matrix, true);
            if (rotated != null) {
                currentBitmap = rotated;
                ivPreview.setImageBitmap(currentBitmap);
            }
        } catch (OutOfMemoryError e) {
            Log.e(TAG, "OOM in rotateBitmap", e);
        } catch (Exception e) {
            Log.e(TAG, "Error rotating bitmap", e);
        }
    }

    private void flipBitmap(boolean horizontal) {
        if (currentBitmap == null) {
            Toast.makeText(this, "Image not loaded.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Matrix matrix = new Matrix();
            if (horizontal) matrix.postScale(-1, 1, currentBitmap.getWidth()/2f, currentBitmap.getHeight()/2f);
            else matrix.postScale(1, -1, currentBitmap.getWidth()/2f, currentBitmap.getHeight()/2f);
            Bitmap flipped = Bitmap.createBitmap(currentBitmap, 0, 0, currentBitmap.getWidth(), currentBitmap.getHeight(), matrix, true);
            if (flipped != null) {
                currentBitmap = flipped;
                ivPreview.setImageBitmap(currentBitmap);
            }
        } catch (OutOfMemoryError e) {
            Log.e(TAG, "OOM in flipBitmap", e);
        } catch (Exception e) {
            Log.e(TAG, "Error flipping bitmap", e);
        }
    }

    private void performCrop() {
        if (currentBitmap == null) {
            Log.e(TAG, "performCrop: currentBitmap is null. MediaUri: " + mediaUri);
            Toast.makeText(this, "Error: Image not loaded for cropping.", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "performCrop: Width=" + currentBitmap.getWidth() + ", Height=" + currentBitmap.getHeight() + ", Uri=" + mediaUri);

        try {
            RectF r = cropOverlay.getCropRect();
            // Map overlay coordinates back to bitmap
            float scaleX = (float)currentBitmap.getWidth() / cropOverlay.getWidth();
            float scaleY = (float)currentBitmap.getHeight() / cropOverlay.getHeight();
            
            int x = (int)(r.left * scaleX);
            int y = (int)(r.top * scaleY);
            int w = (int)(r.width() * scaleX);
            int h = (int)(r.height() * scaleY);
            
            x = Math.max(0, x); y = Math.max(0, y);
            w = Math.min(w, currentBitmap.getWidth() - x);
            h = Math.min(h, currentBitmap.getHeight() - y);

            if (w <= 0 || h <= 0) {
                Log.w(TAG, "Invalid crop dimensions: " + w + "x" + h);
                return;
            }

            Bitmap cropped = Bitmap.createBitmap(currentBitmap, x, y, w, h);
            if (cropped != null) {
                currentBitmap = cropped;
            }
        } catch (OutOfMemoryError e) {
            Log.e(TAG, "OOM during crop", e);
            Toast.makeText(this, "Image too large to crop.", Toast.LENGTH_SHORT).show();
        } catch (IllegalArgumentException e) {
            Log.e(TAG, "Invalid crop parameters", e);
            Toast.makeText(this, "Invalid crop area.", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "Error during crop", e);
            Toast.makeText(this, "Crop failed.", Toast.LENGTH_SHORT).show();
        }
    }

    private void performMarkup() {
        Bitmap drawing = drawingView.getDrawingBitmap();
        Canvas canvas = new Canvas(currentBitmap);
        Rect src = new Rect(0, 0, drawing.getWidth(), drawing.getHeight());
        Rect dst = new Rect(0, 0, currentBitmap.getWidth(), currentBitmap.getHeight());
        canvas.drawBitmap(drawing, src, dst, (Paint) null);
    }

    private void applyFilter(String type) {
        if (originalBitmap == null) return;
        Bitmap bm = originalBitmap.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(bm);
        Paint paint = new Paint();
        ColorMatrix cm = new ColorMatrix();

        if ("Gray".equals(type)) {
            cm.setSaturation(0);
        } else if ("Sepia".equals(type)) {
            cm.setSaturation(0);
            ColorMatrix sepia = new ColorMatrix();
            sepia.setScale(1f, 0.95f, 0.82f, 1f);
            cm.postConcat(sepia);
        } else if ("Invert".equals(type)) {
            float[] mat = {
                -1,  0,  0, 0, 255,
                 0, -1,  0, 0, 255,
                 0,  0, -1, 0, 255,
                 0,  0,  0, 1, 0
            };
            cm.set(mat);
        }

        paint.setColorFilter(new ColorMatrixColorFilter(cm));
        canvas.drawBitmap(bm, 0, 0, paint);
        currentBitmap = bm;
        ivPreview.setImageBitmap(currentBitmap);
    }

    private void applyFrame(String type) {
        currentBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(currentBitmap);
        Paint paint = new Paint();
        
        if ("Classic".equals(type)) {
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(currentBitmap.getWidth() * 0.05f);
            canvas.drawRect(0.0f, 0.0f, (float)currentBitmap.getWidth(), (float)currentBitmap.getHeight(), paint);
        } else if ("Polaroid".equals(type)) {
            int border = (int)(currentBitmap.getWidth() * 0.08f);
            int bottom = (int)(currentBitmap.getWidth() * 0.2f);
            Bitmap polaroid = Bitmap.createBitmap(currentBitmap.getWidth() + border * 2, 
                                                 currentBitmap.getHeight() + border + bottom, 
                                                 Bitmap.Config.ARGB_8888);
            Canvas pCanvas = new Canvas(polaroid);
            pCanvas.drawColor(Color.WHITE);
            pCanvas.drawBitmap(currentBitmap, border, border, null);
            currentBitmap = polaroid;
        }
        
        ivPreview.setImageBitmap(currentBitmap);
        Toast.makeText(this, type + " Frame Applied", Toast.LENGTH_SHORT).show();
    }

    private void saveEditedImage() {
        Toast.makeText(this, "Saving...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                String fileName = "Edited_" + System.currentTimeMillis() + ".jpg";
                android.content.ContentValues values = new android.content.ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/GalleryEditor");
                }

                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                        currentBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
                    }
                    saveMetadataToFirestore(uri, fileName);
                    updateRoomDatabase();
                    runOnUiThread(() -> Toast.makeText(this, "Saved to Gallery!", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                Log.e(TAG, "Save failed", e);
                runOnUiThread(() -> Toast.makeText(this, "Save failed", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }



    private void saveMetadataToFirestore(Uri savedUri, String fileName) {
        if (firestoreRepository == null || mAuth == null || mAuth.getCurrentUser() == null) return;

        // Ensure we have a unique ID for the document to update existing entries
        String id;
        if (mediaId != null && !mediaId.isEmpty()) {
            id = mediaId;
        } else if (mediaIdLocal != -1) {
            id = "local_" + mediaIdLocal;
        } else {
            id = mediaUri != null ? mediaUri.toString().replaceAll("[^a-zA-Z0-9]", "_") : "unknown_" + System.currentTimeMillis();
        }
        
        RecentEdit edit = new RecentEdit(
            id,
            mAuth.getCurrentUser().getUid(),
            savedUri.toString(),
            mediaType != null ? mediaType : "image",
            com.google.firebase.Timestamp.now(),
            fileName,
            savedUri.toString()
        );

        firestoreRepository.saveRecentEdit(edit);
    }

    private void updateRoomDatabase() {
        if (mediaIdLocal == -1) return;
        new Thread(() -> {
            ImportedMedia media = AppDatabase.getDatabase(this).importedMediaDao().getById(mediaIdLocal);
            if (media != null) {
                media.setEdited(true);
                media.setLastEdited(System.currentTimeMillis());
                // Optional: Update localPath if we want the edited version to be the primary one in app storage
                AppDatabase.getDatabase(this).importedMediaDao().update(media);
            }
        }).start();
    }

    private void toggleFavorite() {
        try {
            if (mediaIdLocal != -1) {
                new Thread(() -> {
                    ImportedMedia media = AppDatabase.getDatabase(this).importedMediaDao().getById(mediaIdLocal);
                    if (media != null) {
                        boolean nextFav = !media.isFavorite();
                        media.setFavorite(nextFav);
                        AppDatabase.getDatabase(this).importedMediaDao().update(media);
                        runOnUiThread(() -> {
                            updateFavoriteIcon();
                            Toast.makeText(this, nextFav ? "Added to Favorites" : "Removed from Favorites", Toast.LENGTH_SHORT).show();
                        });
                    }
                }).start();
                return;
            }
            
            String id = mediaId != null ? mediaId : (mediaUri.getLastPathSegment() != null ? mediaUri.getLastPathSegment() : mediaUri.toString());
            
            boolean isFav = prefs.getBoolean(id, false);
            boolean nextFav = !isFav;
            
            prefs.edit().putBoolean(id, nextFav).apply();
            updateFavoriteIcon();
            
            if (mAuth != null && db != null) {
                FirebaseUser user = mAuth.getCurrentUser();
                if (user != null) {
                    Map<String, Object> favData = new HashMap<>();
                    favData.put("mediaUri", mediaUri.toString());
                    favData.put("mediaType", mediaType);
                    favData.put("isFavorite", nextFav);
                    favData.put("updatedAt", com.google.firebase.Timestamp.now());

                    db.collection("users").document(user.getUid())
                      .collection("favorites").document(id)
                      .set(favData)
                      .addOnFailureListener(e -> Log.e(TAG, "Firestore favorite sync failed", e));
                }
            }
            Toast.makeText(this, nextFav ? "Added to Favorites" : "Removed from Favorites", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "Error updating favorite status", e);
        }
    }

    private void setupClickListeners() {
        safeSetClickListener(R.id.btnDelete, v -> {
            new AlertDialog.Builder(this)
                .setTitle("Delete Media")
                .setMessage("Are you sure you want to delete this?")
                .setPositiveButton("Delete", (d, w) -> deleteMedia())
                .setNegativeButton("Cancel", null)
                .show();
        });
        
        safeSetClickListener(R.id.btnShare, v -> shareMedia());
        safeSetClickListener(R.id.btnCrop, v -> enterEditMode("crop"));
        safeSetClickListener(R.id.btnAdjust, v -> enterEditMode("adjust"));
        safeSetClickListener(R.id.btnFrame, v -> enterEditMode("frame"));
        safeSetClickListener(R.id.btnFilter, v -> enterEditMode("filter"));
        safeSetClickListener(R.id.btnMarkup, v -> enterEditMode("markup"));
        safeSetClickListener(R.id.btnExport, v -> saveEditedImage());

        ImageView btnMenu = findViewById(R.id.btnMenu);
        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> {
                PopupMenu popup = new PopupMenu(this, v);
                popup.getMenu().add("Set as Wallpaper");
                popup.getMenu().add("Details");
                popup.setOnMenuItemClickListener(item -> {
                    String title = item.getTitle() != null ? item.getTitle().toString() : "";
                    if ("Set as Wallpaper".equals(title)) {
                        setWallpaper();
                    } else if ("Details".equals(title)) {
                        Toast.makeText(this, "Details: " + mediaUri.toString(), Toast.LENGTH_LONG).show();
                    }
                    return true;
                });
                popup.show();
            });
        }
    }

    private void safeSetClickListener(int viewId, android.view.View.OnClickListener listener) {
        android.view.View v = findViewById(viewId);
        if (v != null) {
            v.setOnClickListener(listener);
        }
    }

    private void deleteMedia() {
        Log.d(TAG, "Deleting media: " + mediaUri);
        new Thread(() -> {
            try {
                getContentResolver().delete(mediaUri, null, null);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Deleted successfully", Toast.LENGTH_SHORT).show();
                    finish();
                });
            } catch (Exception e) {
                Log.e(TAG, "Delete failed", e);
                runOnUiThread(() -> Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void setWallpaper() {
        String[] options = {"Home Screen", "Lock Screen", "Home & Lock Screen"};
        new AlertDialog.Builder(this)
                .setTitle("Set Wallpaper")
                .setItems(options, (dialog, which) -> {
                    int flags;
                    if (which == 0) flags = WallpaperManager.FLAG_SYSTEM;
                    else if (which == 1) flags = WallpaperManager.FLAG_LOCK;
                    else flags = WallpaperManager.FLAG_SYSTEM | WallpaperManager.FLAG_LOCK;
                    performSetWallpaper(flags);
                })
                .show();
    }

    private void performSetWallpaper(int flags) {
        WallpaperManager wm = WallpaperManager.getInstance(this);
        if (!wm.isWallpaperSupported()) {
            Toast.makeText(this, "Wallpaper not supported", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                Bitmap bitmap;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(), mediaUri));
                } else {
                    bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), mediaUri);
                }
                
                if (bitmap == null) throw new IOException("Failed to decode bitmap");

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    wm.setBitmap(bitmap, null, true, flags);
                } else {
                    wm.setBitmap(bitmap);
                }
                runOnUiThread(() -> Toast.makeText(this, "Wallpaper applied successfully.", Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                Log.e(TAG, "Error setting wallpaper", e);
                runOnUiThread(() -> Toast.makeText(this, "Failed to set wallpaper", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
    
    private void shareMedia() {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_STREAM, mediaUri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Share Media"));
        } catch (Exception e) {
            Log.e(TAG, "Share failed", e);
            Toast.makeText(this, "Could not share", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateFavoriteIcon() {
        try {
            if (btnFavorite == null) return;
            
            if (mediaIdLocal != -1) {
                new Thread(() -> {
                    ImportedMedia media = AppDatabase.getDatabase(this).importedMediaDao().getById(mediaIdLocal);
                    if (media != null) {
                        boolean isFav = media.isFavorite();
                        runOnUiThread(() -> {
                            btnFavorite.setImageResource(isFav ? android.R.drawable.star_on : android.R.drawable.btn_star);
                            btnFavorite.setColorFilter(isFav ? Color.YELLOW : Color.WHITE);
                        });
                    }
                }).start();
                return;
            }

            String id = mediaId != null ? mediaId : (mediaUri != null ? mediaUri.getLastPathSegment() : null);
            if (id == null && mediaUri != null) id = mediaUri.toString();
            
            if (id != null) {
                boolean isFav = prefs.getBoolean(id, false);
                btnFavorite.setImageResource(isFav ? android.R.drawable.star_on : android.R.drawable.btn_star);
                btnFavorite.setColorFilter(isFav ? Color.YELLOW : Color.WHITE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating favorite icon", e);
        }
    }
    
    private void showFeatureToast(String feature) {
        Toast.makeText(this, feature + " feature coming soon!", Toast.LENGTH_SHORT).show();
    }
}
