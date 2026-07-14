package com.example;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class HomeActivity extends AppCompatActivity {
    private static final String TAG = "HomeActivity";

    private FrameLayout fragmentContainer;
    private BottomNavigationView bottomNav;
    
    private View layoutHome;
    private View layoutGallery;
    private View layoutFavorites;
    private View layoutProfile;

    private MediaRepository mediaRepository;
    private FirestoreRepository firestoreRepository;
    private GalleryAdapter galleryAdapter;
    private AlbumAdapter albumAdapter;
    private List<MediaItem> allMediaItems = new ArrayList<>();
    private String currentAlbumName = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_home);

            mediaRepository = new MediaRepository(this);

            fragmentContainer = findViewById(R.id.fragment_container);
            bottomNav = findViewById(R.id.bottomNav);

            LayoutInflater inflater = LayoutInflater.from(this);
            layoutHome = inflater.inflate(R.layout.layout_home, fragmentContainer, false);
            layoutGallery = inflater.inflate(R.layout.layout_gallery, fragmentContainer, false);
            layoutFavorites = inflater.inflate(R.layout.layout_favorites, fragmentContainer, false);
            layoutProfile = inflater.inflate(R.layout.layout_profile, fragmentContainer, false);

            setupHome();
            setupProfile();
            setupGalleryTab();

            bottomNav.setOnItemSelectedListener(item -> {
                fragmentContainer.removeAllViews();
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    fragmentContainer.addView(layoutHome);
                    refreshHomeRecent();
                    return true;
                } else if (id == R.id.nav_gallery) {
                    fragmentContainer.addView(layoutGallery);
                    refreshGallery();
                    return true;
                } else if (id == R.id.nav_favorites) {
                    setupFavorites();
                    fragmentContainer.addView(layoutFavorites);
                    return true;
                } else if (id == R.id.nav_profile) {
                    refreshProfileData();
                    fragmentContainer.addView(layoutProfile);
                    return true;
                }
                return false;
            });

            if (savedInstanceState == null) {
                fragmentContainer.addView(layoutHome);
                refreshHomeRecent();
            } else {
                int id = savedInstanceState.getInt("selected_tab", R.id.nav_home);
                bottomNav.setSelectedItemId(id);
            }

            getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    if (bottomNav.getSelectedItemId() == R.id.nav_gallery) {
                        RecyclerView rvGallery = layoutGallery.findViewById(R.id.rvGallery);
                        if (rvGallery != null) {
                            if (currentAlbumName != null) {
                                currentAlbumName = null;
                                showAlbums();
                                return;
                            } else if (rvGallery.getAdapter() == albumAdapter) {
                                refreshGallery();
                                return;
                            }
                        }
                    }
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                    setEnabled(true);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
        }
    }
    
    @Override
    public void onBackPressed() {
        if (bottomNav.getSelectedItemId() == R.id.nav_gallery) {
            RecyclerView rvGallery = layoutGallery.findViewById(R.id.rvGallery);
            if (rvGallery != null) {
                if (currentAlbumName != null) {
                    currentAlbumName = null;
                    showAlbums();
                    return;
                } else if (rvGallery.getAdapter() == albumAdapter) {
                    refreshGallery();
                    return;
                }
            }
        }
        super.onBackPressed();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("selected_tab", bottomNav.getSelectedItemId());
    }

    private void setupGalleryTab() {
        RecyclerView rvGallery = layoutGallery.findViewById(R.id.rvGallery);
        if (rvGallery == null) return;

        rvGallery.setLayoutManager(new GridLayoutManager(this, 3));
        galleryAdapter = new GalleryAdapter(this, this::openMediaPreview);
        albumAdapter = new AlbumAdapter(this::openAlbumContent);
        rvGallery.setAdapter(galleryAdapter);

        com.google.android.material.textfield.TextInputLayout searchLayout = layoutGallery.findViewById(R.id.searchLayout);
        TextInputEditText etSearch = layoutGallery.findViewById(R.id.etSearch);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (rvGallery.getAdapter() == galleryAdapter) {
                        galleryAdapter.filter(s.toString());
                    }
                }
                @Override public void afterTextChanged(Editable s) {}
            });

            etSearch.setOnFocusChangeListener((v, hasFocus) -> {
                if (searchLayout != null) {
                    searchLayout.setElevation(hasFocus ? 8f : 4f);
                }
            });
        }

        // Setup Tab listeners
        layoutGallery.findViewById(R.id.btnTabAll).setOnClickListener(v -> {
            currentAlbumName = null;
            refreshGallery();
        });
        layoutGallery.findViewById(R.id.btnTabVideos).setOnClickListener(v -> {
            currentAlbumName = null;
            List<MediaItem> videos = allMediaItems.stream().filter(MediaItem::isVideo).collect(Collectors.toList());
            rvGallery.setAdapter(galleryAdapter);
            galleryAdapter.setItems(videos);
        });
        layoutGallery.findViewById(R.id.btnTabRecents).setOnClickListener(v -> {
            currentAlbumName = null;
            long oneWeekAgo = (System.currentTimeMillis() / 1000L) - (7 * 24 * 60 * 60);
            List<MediaItem> recents = allMediaItems.stream().filter(m -> m.getDateAdded() > oneWeekAgo).collect(Collectors.toList());
            rvGallery.setAdapter(galleryAdapter);
            galleryAdapter.setItems(recents);
        });
        layoutGallery.findViewById(R.id.btnTabAlbums).setOnClickListener(v -> {
            showAlbums();
        });
    }

    private void showAlbums() {
        RecyclerView rvGallery = layoutGallery.findViewById(R.id.rvGallery);
        if (rvGallery == null) return;

        rvGallery.setAdapter(albumAdapter);
        new Thread(() -> {
            List<AlbumItem> albums = mediaRepository.fetchAlbums();
            runOnUiThread(() -> albumAdapter.setItems(albums));
        }).start();
    }

    private void openAlbumContent(AlbumItem album) {
        RecyclerView rvGallery = layoutGallery.findViewById(R.id.rvGallery);
        if (rvGallery == null) return;

        currentAlbumName = album.getName();
        List<MediaItem> albumMedia = allMediaItems.stream()
                .filter(m -> album.getName().equals(m.getAlbumName()))
                .collect(Collectors.toList());

        rvGallery.setAdapter(galleryAdapter);
        galleryAdapter.setItems(albumMedia);
    }

    private void refreshGallery() {
        new Thread(() -> {
            allMediaItems = mediaRepository.fetchAllMedia();
            runOnUiThread(() -> {
                RecyclerView rvGallery = layoutGallery.findViewById(R.id.rvGallery);
                if (rvGallery != null) {
                    if (currentAlbumName != null) {
                        rvGallery.setAdapter(galleryAdapter);
                        List<MediaItem> albumMedia = allMediaItems.stream()
                                .filter(m -> currentAlbumName.equals(m.getAlbumName()))
                                .collect(Collectors.toList());
                        galleryAdapter.setItems(albumMedia);
                    } else if (rvGallery.getAdapter() == albumAdapter) {
                        new Thread(() -> {
                            List<AlbumItem> albums = mediaRepository.fetchAlbums();
                            runOnUiThread(() -> albumAdapter.setItems(albums));
                        }).start();
                    } else {
                        rvGallery.setAdapter(galleryAdapter);
                        galleryAdapter.setItems(allMediaItems);
                    }
                }
            });
        }).start();
    }

    private void openMediaPreview(MediaItem media) {
        Intent intent = new Intent(this, media.isVideo() ? VideoPreviewActivity.class : ImagePreviewActivity.class);
        intent.putExtra("media_uri", media.getUri().toString());
        intent.putExtra("media_type", media.isVideo() ? "video" : "image");
        intent.putExtra("media_id", String.valueOf(media.getId()));
        startActivity(intent);
    }

    private void setupHome() {
        layoutHome.findViewById(R.id.cardGallery).setOnClickListener(v -> {
            bottomNav.setSelectedItemId(R.id.nav_gallery);
        });
        layoutHome.findViewById(R.id.cardCamera).setOnClickListener(v -> {
            startActivity(new Intent(this, CustomCameraActivity.class));
        });
    }

    private void refreshHomeRecent() {
        if (layoutHome == null) return;
        
        RecyclerView rvHomeFav = layoutHome.findViewById(R.id.rvHomeFavorites);
        View noFavView = layoutHome.findViewById(R.id.layoutNoFavoritesHome);
        
        if (rvHomeFav == null || noFavView == null) return;

        // Initialize RecyclerView with GridLayoutManager
        if (rvHomeFav.getLayoutManager() == null) {
            GridLayoutManager glm = new GridLayoutManager(this, 2);
            rvHomeFav.setLayoutManager(glm);
        }

        new Thread(() -> {
            List<MediaItem> all = mediaRepository.fetchAllMedia();
            SharedPreferences prefs = getSharedPreferences("favorites", MODE_PRIVATE);
            List<MediaItem> favs = all.stream()
                    .filter(m -> prefs.getBoolean(String.valueOf(m.getId()), false))
                    .limit(4)
                    .collect(Collectors.toList());

            runOnUiThread(() -> {
                if (favs.isEmpty()) {
                    rvHomeFav.setVisibility(View.GONE);
                    noFavView.setVisibility(View.VISIBLE);
                } else {
                    rvHomeFav.setVisibility(View.VISIBLE);
                    noFavView.setVisibility(View.GONE);
                    rvHomeFav.setAdapter(new GalleryAdapter(this, this::openMediaPreview));
                    ((GalleryAdapter)rvHomeFav.getAdapter()).setItems(favs);
                }
            });
        }).start();
    }

    private void setupFavorites() {
        RecyclerView rvFavorites = layoutFavorites.findViewById(R.id.rvFavorites);
        View emptyState = layoutFavorites.findViewById(R.id.emptyStateFavorites);
        TextView tvEmptyTitle = layoutFavorites.findViewById(R.id.tvEmptyTitle);
        TextView tvEmptyDesc = layoutFavorites.findViewById(R.id.tvEmptyDesc);
        
        if (rvFavorites == null) return;

        rvFavorites.setLayoutManager(new GridLayoutManager(this, 3));
        GalleryAdapter adapter = new GalleryAdapter(this, this::openMediaPreview);
        rvFavorites.setAdapter(adapter);

        TextInputEditText etSearch = layoutFavorites.findViewById(R.id.etSearchFavorites);
        com.google.android.material.chip.ChipGroup chipGroup = layoutFavorites.findViewById(R.id.chipGroupFavorites);

        final String[] currentQuery = {""};
        final int[] currentFilterId = {R.id.chipAll};

        Runnable updateFavorites = () -> {
            new Thread(() -> {
                List<MediaItem> all = mediaRepository.fetchAllMedia();
                SharedPreferences prefs = getSharedPreferences("favorites", MODE_PRIVATE);
                
                List<MediaItem> filtered = all.stream()
                        .filter(m -> prefs.getBoolean(String.valueOf(m.getId()), false))
                        .filter(m -> {
                            if (currentFilterId[0] == R.id.chipImages) return !m.isVideo();
                            if (currentFilterId[0] == R.id.chipVideos) return m.isVideo();
                            return true;
                        })
                        .filter(m -> m.getFileName().toLowerCase().contains(currentQuery[0].toLowerCase()))
                        .collect(Collectors.toList());

                runOnUiThread(() -> {
                    if (filtered.isEmpty()) {
                        rvFavorites.setVisibility(View.GONE);
                        emptyState.setVisibility(View.VISIBLE);
                        
                        // Dynamic empty messages
                        if (currentQuery[0].isEmpty()) {
                            if (currentFilterId[0] == R.id.chipImages) {
                                tvEmptyTitle.setText("🖼 No favorite images found");
                                tvEmptyDesc.setText("Add some images to your favorites to see them here.");
                            } else if (currentFilterId[0] == R.id.chipVideos) {
                                tvEmptyTitle.setText("🎥 No favorite videos found");
                                tvEmptyDesc.setText("Add some videos to your favorites to see them here.");
                            } else {
                                tvEmptyTitle.setText("⭐ No favorite items yet");
                                tvEmptyDesc.setText("Items you favorite will appear here.");
                            }
                        } else {
                            tvEmptyTitle.setText("🔍 No results found");
                            tvEmptyDesc.setText("Try a different search term.");
                        }
                    } else {
                        rvFavorites.setVisibility(View.VISIBLE);
                        emptyState.setVisibility(View.GONE);
                        adapter.setItems(filtered);
                    }
                });
            }).start();
        };

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    currentQuery[0] = s.toString();
                    updateFavorites.run();
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        if (chipGroup != null) {
            chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (!checkedIds.isEmpty()) {
                    currentFilterId[0] = checkedIds.get(0);
                    updateFavorites.run();
                }
            });
        }

        updateFavorites.run();
    }

    private void setupProfile() {
        layoutProfile.findViewById(R.id.menuEditProfile).setOnClickListener(v -> startActivity(new Intent(this, EditProfileActivity.class)));
        layoutProfile.findViewById(R.id.menuChangePassword).setOnClickListener(v -> startActivity(new Intent(this, ChangePasswordActivity.class)));
        layoutProfile.findViewById(R.id.menuAboutApp).setOnClickListener(v -> startActivity(new Intent(this, AboutAppActivity.class)));
        
        layoutProfile.findViewById(R.id.btnLogout).setOnClickListener(v -> {
            new AuthManager(this).logout();
            startActivity(new Intent(this, SplashActivity.class));
            finishAffinity();
        });

        // Theme Management
        com.google.android.material.button.MaterialButtonToggleGroup themeGroup = layoutProfile.findViewById(R.id.toggleGroupTheme);
        String currentTheme = ThemeManager.getSavedTheme(this);
        
        if (ThemeManager.THEME_LIGHT.equals(currentTheme)) themeGroup.check(R.id.btnThemeLight);
        else if (ThemeManager.THEME_DARK.equals(currentTheme)) themeGroup.check(R.id.btnThemeDark);
        else themeGroup.check(R.id.btnThemeSystem);

        themeGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                String newTheme;
                if (checkedId == R.id.btnThemeLight) newTheme = ThemeManager.THEME_LIGHT;
                else if (checkedId == R.id.btnThemeDark) newTheme = ThemeManager.THEME_DARK;
                else newTheme = ThemeManager.THEME_SYSTEM;
                
                if (!newTheme.equals(ThemeManager.getSavedTheme(this))) {
                    ThemeManager.setTheme(this, newTheme);
                    refreshProfileData(); // Update label
                    // The theme applies immediately via AppCompatDelegate
                }
            }
        });

        layoutProfile.findViewById(R.id.btnEditProfilePic).setOnClickListener(v -> showProfilePicBottomSheet());
        refreshProfileData();
    }

    private void refreshProfileData() {
        SharedPreferences prefs = getSharedPreferences("profile", MODE_PRIVATE);
        TextView name = layoutProfile.findViewById(R.id.tvProfileName);
        TextView email = layoutProfile.findViewById(R.id.tvProfileEmail);
        ImageView ivPic = layoutProfile.findViewById(R.id.ivProfilePic);
        TextView tvThemeStatus = layoutProfile.findViewById(R.id.tvCurrentThemeStatus);

        if (name != null) name.setText(prefs.getString("username", "User"));
        if (email != null) email.setText(prefs.getString("email", "email@example.com"));
        if (tvThemeStatus != null) tvThemeStatus.setText(ThemeManager.getThemeLabel(this));

        if (ivPic != null) {
            String base64 = prefs.getString("profile_image_base64", null);
            if (base64 != null && !base64.isEmpty()) {
                byte[] decoded = Base64.decode(base64, Base64.DEFAULT);
                ivPic.setImageBitmap(BitmapFactory.decodeByteArray(decoded, 0, decoded.length));
            } else { 
                ivPic.setImageResource(R.drawable.ic_gallery_logo); 
            }
        }
    }

    private void showProfilePicBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.layout_bottom_sheet_profile_pic, null);
        dialog.setContentView(sheetView);
        sheetView.findViewById(R.id.btnTakePhoto).setOnClickListener(v -> { 
            dialog.dismiss(); 
            startActivity(new Intent(this, CustomCameraActivity.class));
        });
        sheetView.findViewById(R.id.btnChooseGallery).setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 3);
        });
        sheetView.findViewById(R.id.btnRemovePhoto).setOnClickListener(v -> {
            new AuthManager(this).updateProfileImageBase64("", (s, e) -> refreshProfileData());
            dialog.dismiss();
        });
        sheetView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshHomeRecent();
        int selectedId = bottomNav.getSelectedItemId();
        if(selectedId == R.id.nav_profile) refreshProfileData();
        else if(selectedId == R.id.nav_favorites) setupFavorites();
        else if(selectedId == R.id.nav_gallery) refreshGallery();
    }

    private void processAndUploadProfilePic(Bitmap bitmap) {
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 256, 256, true);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 75, baos);
        String base64String = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);
        new AuthManager(this).updateProfileImageBase64(base64String, (success, error) -> {
            if (success) refreshProfileData();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == 2) {
                Bundle extras = data.getExtras();
                if(extras != null) {
                    Bitmap imageBitmap = (Bitmap) extras.get("data");
                    if(imageBitmap != null) processAndUploadProfilePic(imageBitmap);
                }
            } else if (requestCode == 3 && data != null) {
                Uri selectedImage = data.getData();
                if (selectedImage != null) {
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImage);
                        processAndUploadProfilePic(bitmap);
                    } catch (IOException e) { Log.e(TAG, "Error", e); }
                }
            }
        }
    }

    class LegacyImageAdapter extends BaseAdapter {
        private final List<MediaItem> items;
        public LegacyImageAdapter(List<MediaItem> items) { this.items = items; }
        @Override public int getCount() { return items.size(); }
        @Override public Object getItem(int i) { return items.get(i); }
        @Override public long getItemId(int i) { return i; }
        @Override public View getView(int i, View view, ViewGroup viewGroup) {
            if (view == null) view = LayoutInflater.from(HomeActivity.this).inflate(R.layout.item_image, viewGroup, false);
            MediaItem item = items.get(i);
            ImageView iv = view.findViewById(R.id.ivThumbnail);
            ImageView ivFav = view.findViewById(R.id.ivFavorite);
            View ivVideoIcon = view.findViewById(R.id.ivVideoIcon);
            if (ivVideoIcon != null) ivVideoIcon.setVisibility(item.isVideo() ? View.VISIBLE : View.GONE);
            Glide.with(HomeActivity.this).load(item.getUri()).into(iv);
            ((TextView)view.findViewById(R.id.tvDate)).setText(new SimpleDateFormat("MMM dd, yyyy", Locale.US).format(new Date(item.getDateAdded() * 1000L)));
            
            SharedPreferences prefs = getSharedPreferences("favorites", MODE_PRIVATE);
            boolean isFav = prefs.getBoolean(String.valueOf(item.getId()), false);
            ivFav.setVisibility(isFav ? View.VISIBLE : View.GONE);
            ivFav.setImageResource(android.R.drawable.star_on);
            ivFav.setColorFilter(Color.YELLOW);
            
            view.setOnClickListener(v -> openMediaPreview(item));
            return view;
        }
    }
}
