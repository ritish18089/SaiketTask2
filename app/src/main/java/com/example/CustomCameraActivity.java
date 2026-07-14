package com.example;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.FocusMeteringAction;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.MeteringPoint;
import androidx.camera.core.MeteringPointFactory;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.video.MediaStoreOutputOptions;
import androidx.camera.video.Quality;
import androidx.camera.video.QualitySelector;
import androidx.camera.video.Recorder;
import androidx.camera.video.Recording;
import androidx.camera.video.VideoCapture;
import androidx.camera.video.VideoRecordEvent;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.tabs.TabLayout;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CustomCameraActivity extends AppCompatActivity {
    private static final String TAG = "CustomCamera";
    private static final int REQUEST_CODE_PERMISSIONS = 10;
    private static final String[] REQUIRED_PERMISSIONS = new String[]{
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
    };

    private PreviewView viewFinder;
    private ImageButton btnCapture, btnFlipCamera, btnFlash, btnBack;
    private ImageView ivGalleryPreview, focusView;
    private TabLayout tabLayoutMode;
    private TextView tvTimer;
    private View viewRecordingIndicator;

    private ImageCapture imageCapture;
    private VideoCapture<Recorder> videoCapture;
    private Recording recording;
    private Camera camera;
    private ProcessCameraProvider cameraProvider;
    private ExecutorService cameraExecutor;

    private int cameraFacing = CameraSelector.LENS_FACING_BACK;
    private int flashMode = ImageCapture.FLASH_MODE_OFF;
    private boolean isVideoMode = false;
    private long recordingStartTime = 0;
    private final Handler timerHandler = new Handler(Looper.getMainLooper());

    private MediaRepository mediaRepository;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            long millis = System.currentTimeMillis() - recordingStartTime;
            int seconds = (int) (millis / 1000);
            int minutes = seconds / 60;
            tvTimer.setText(String.format(Locale.US, "%02d:%02d", minutes, seconds % 60));
            timerHandler.postDelayed(this, 1000);
        }
    };

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_camera);

        mediaRepository = new MediaRepository(this);
        cameraExecutor = Executors.newSingleThreadExecutor();

        initViews();
        setupListeners();
        updateGalleryPreview();

        if (allPermissionsGranted()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS);
        }
    }

    private void initViews() {
        viewFinder = findViewById(R.id.viewFinder);
        btnCapture = findViewById(R.id.btnCapture);
        btnFlipCamera = findViewById(R.id.btnFlipCamera);
        btnFlash = findViewById(R.id.btnFlash);
        btnBack = findViewById(R.id.btnBack);
        ivGalleryPreview = findViewById(R.id.ivGalleryPreview);
        focusView = findViewById(R.id.focusView);
        tabLayoutMode = findViewById(R.id.tabLayoutMode);
        tvTimer = findViewById(R.id.tvTimer);
        viewRecordingIndicator = findViewById(R.id.viewRecordingIndicator);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        
        btnFlipCamera.setOnClickListener(v -> {
            cameraFacing = (cameraFacing == CameraSelector.LENS_FACING_BACK) 
                    ? CameraSelector.LENS_FACING_FRONT : CameraSelector.LENS_FACING_BACK;
            startCamera();
        });

        btnFlash.setOnClickListener(v -> toggleFlash());

        btnCapture.setOnClickListener(v -> {
            if (isVideoMode) captureVideo();
            else takePhoto();
        });

        tabLayoutMode.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isVideoMode = tab.getPosition() == 1;
                btnCapture.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                        isVideoMode ? Color.RED : Color.WHITE));
                // No need to restart camera, use cases are bound together if supported
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        ivGalleryPreview.setOnClickListener(v -> {
            List<MediaItem> media = mediaRepository.fetchAllMedia();
            if (!media.isEmpty()) {
                MediaItem item = media.get(0);
                Intent intent = new Intent(this, item.isVideo() ? VideoPreviewActivity.class : ImagePreviewActivity.class);
                intent.putExtra("media_uri", item.getUri().toString());
                intent.putExtra("media_type", item.isVideo() ? "video" : "image");
                startActivity(intent);
            }
        });

        // Pinch to zoom
        ScaleGestureDetector scaleGestureDetector = new ScaleGestureDetector(this, 
            new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(@NonNull ScaleGestureDetector detector) {
                    if (camera != null) {
                        float currentZoomRatio = camera.getCameraInfo().getZoomState().getValue().getZoomRatio();
                        camera.getCameraControl().setZoomRatio(currentZoomRatio * detector.getScaleFactor());
                    }
                    return true;
                }
            });

        viewFinder.setOnTouchListener((v, event) -> {
            scaleGestureDetector.onTouchEvent(event);
            if (event.getAction() == MotionEvent.ACTION_UP) {
                tapToFocus(event.getX(), event.getY());
            }
            return true;
        });
    }

    private void toggleFlash() {
        if (cameraFacing == CameraSelector.LENS_FACING_FRONT) {
            Toast.makeText(this, "Flash not available for front camera", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (flashMode == ImageCapture.FLASH_MODE_OFF) {
            flashMode = ImageCapture.FLASH_MODE_ON;
            btnFlash.setImageResource(android.R.drawable.ic_menu_compass); // Placeholder for On
            btnFlash.setColorFilter(Color.YELLOW);
        } else if (flashMode == ImageCapture.FLASH_MODE_ON) {
            flashMode = ImageCapture.FLASH_MODE_AUTO;
            btnFlash.setImageResource(android.R.drawable.ic_menu_compass); // Placeholder for Auto
            btnFlash.setColorFilter(Color.CYAN);
        } else {
            flashMode = ImageCapture.FLASH_MODE_OFF;
            btnFlash.setImageResource(android.R.drawable.ic_menu_compass); // Placeholder for Off
            btnFlash.clearColorFilter();
        }
        
        if (imageCapture != null) imageCapture.setFlashMode(flashMode);
    }

    private void tapToFocus(float x, float y) {
        if (camera == null) return;

        MeteringPointFactory factory = viewFinder.getMeteringPointFactory();
        MeteringPoint point = factory.createPoint(x, y);
        FocusMeteringAction action = new FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF)
                .setAutoCancelDuration(3, java.util.concurrent.TimeUnit.SECONDS)
                .build();

        camera.getCameraControl().startFocusAndMetering(action);
        
        // Visual indicator
        focusView.setX(x - focusView.getWidth() / 2f);
        focusView.setY(y - focusView.getHeight() / 2f);
        focusView.setVisibility(View.VISIBLE);
        AlphaAnimation fadeOut = new AlphaAnimation(1.0f, 0.0f);
        fadeOut.setDuration(1000);
        fadeOut.setStartOffset(2000);
        fadeOut.setAnimationListener(new Animation.AnimationListener() {
            @Override public void onAnimationEnd(Animation animation) { focusView.setVisibility(View.GONE); }
            @Override public void onAnimationStart(Animation animation) {}
            @Override public void onAnimationRepeat(Animation animation) {}
        });
        focusView.startAnimation(fadeOut);
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(viewFinder.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setFlashMode(flashMode)
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                Recorder recorder = new Recorder.Builder()
                        .setQualitySelector(QualitySelector.from(Quality.HIGHEST))
                        .build();
                videoCapture = VideoCapture.withOutput(recorder);

                CameraSelector cameraSelector = new CameraSelector.Builder()
                        .requireLensFacing(cameraFacing)
                        .build();

                cameraProvider.unbindAll();
                camera = cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture, videoCapture);

            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Use case binding failed", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void takePhoto() {
        if (imageCapture == null) return;
        
        String name = "IMG_" + System.currentTimeMillis();
        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/GalleryEditor");
        }

        ImageCapture.OutputFileOptions outputOptions = new ImageCapture.OutputFileOptions.Builder(
                getContentResolver(), MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues).build();

        imageCapture.takePicture(outputOptions, ContextCompat.getMainExecutor(this), new ImageCapture.OnImageSavedCallback() {
            @Override
            public void onImageSaved(@NonNull ImageCapture.OutputFileResults results) {
                Toast.makeText(CustomCameraActivity.this, "Photo saved", Toast.LENGTH_SHORT).show();
                updateGalleryPreview();
            }
            @Override
            public void onError(@NonNull ImageCaptureException e) {
                Log.e(TAG, "Capture failed: " + e.getMessage());
            }
        });
    }

    private void captureVideo() {
        if (videoCapture == null) return;

        if (recording != null) {
            recording.stop();
            recording = null;
            return;
        }

        String name = "VID_" + System.currentTimeMillis();
        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/GalleryEditor");
        }

        MediaStoreOutputOptions options = new MediaStoreOutputOptions.Builder(
                getContentResolver(), MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
                .setContentValues(contentValues)
                .build();

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) return;
        
        recording = videoCapture.getOutput()
                .prepareRecording(this, options)
                .withAudioEnabled()
                .start(ContextCompat.getMainExecutor(this), recordEvent -> {
                    if (recordEvent instanceof VideoRecordEvent.Start) {
                        tvTimer.setVisibility(View.VISIBLE);
                        viewRecordingIndicator.setVisibility(View.VISIBLE);
                        startBlinkingIndicator();
                        recordingStartTime = System.currentTimeMillis();
                        timerHandler.postDelayed(timerRunnable, 0);
                        btnCapture.setImageResource(android.R.drawable.ic_media_pause);
                    } else if (recordEvent instanceof VideoRecordEvent.Finalize) {
                        tvTimer.setVisibility(View.GONE);
                        viewRecordingIndicator.setVisibility(View.GONE);
                        viewRecordingIndicator.clearAnimation();
                        timerHandler.removeCallbacks(timerRunnable);
                        btnCapture.setImageResource(0);
                        updateGalleryPreview();
                        if (!((VideoRecordEvent.Finalize) recordEvent).hasError()) {
                            Toast.makeText(this, "Video saved", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void startBlinkingIndicator() {
        AlphaAnimation blink = new AlphaAnimation(0.0f, 1.0f);
        blink.setDuration(500);
        blink.setRepeatMode(Animation.REVERSE);
        blink.setRepeatCount(Animation.INFINITE);
        viewRecordingIndicator.startAnimation(blink);
    }

    private void updateGalleryPreview() {
        new Thread(() -> {
            List<MediaItem> media = mediaRepository.fetchAllMedia();
            if (!media.isEmpty()) {
                runOnUiThread(() -> Glide.with(this).load(media.get(0).getUri()).centerCrop().into(ivGalleryPreview));
            }
        }).start();
    }

    private boolean allPermissionsGranted() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) return false;
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSIONS && allPermissionsGranted()) startCamera();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
    }
}
