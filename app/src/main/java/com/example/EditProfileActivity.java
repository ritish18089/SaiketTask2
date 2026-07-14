package com.example;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.snackbar.Snackbar;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import android.graphics.BitmapFactory;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {
    private static final int REQUEST_GALLERY = 1001;
    private static final int REQUEST_CAMERA = 1002;
    private SharedPreferences prefs;
    private ImageView ivEditProfilePic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);
        
        prefs = getSharedPreferences("profile", MODE_PRIVATE);
        EditText etUsername = findViewById(R.id.etUsername);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etMobile = findViewById(R.id.etMobile);
        ivEditProfilePic = findViewById(R.id.ivEditProfilePic);
        
        etUsername.setText(prefs.getString("username", ""));
        etEmail.setText(prefs.getString("email", ""));
        etMobile.setText(prefs.getString("mobile", ""));
        
        loadProfilePic();
        
        findViewById(R.id.btnSave).setOnClickListener(v -> {
            String username = etUsername.getText().toString();
            String email = etEmail.getText().toString();
            String mobile = etMobile.getText().toString();
            
            saveProfileToFirestore(v, username, email, mobile);
        });
        
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());
        
        findViewById(R.id.tvChangePhoto).setOnClickListener(v -> showProfilePicBottomSheet());
        ivEditProfilePic.setOnClickListener(v -> showProfilePicBottomSheet());
    }

    private void saveProfileToFirestore(View v, String username, String email, String mobile) {
        com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            Map<String, Object> userData = new HashMap<>();
            userData.put("username", username);
            userData.put("email", email);
            userData.put("mobileNumber", mobile);
            userData.put("updatedAt", com.google.firebase.Timestamp.now());

            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("users").document(user.getUid())
                .set(userData, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    prefs.edit()
                        .putString("username", username)
                        .putString("email", email)
                        .putString("mobile", mobile)
                        .apply();
                    Snackbar.make(v, "Profile updated successfully.", Snackbar.LENGTH_SHORT).show();
                    v.postDelayed(this::finish, 1000);
                })
                .addOnFailureListener(e -> Snackbar.make(v, "Update failed: " + e.getMessage(), Snackbar.LENGTH_LONG).show());
        }
    }

    private void showProfilePicBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.layout_bottom_sheet_profile_pic, null);
        dialog.setContentView(sheetView);

        String picUrl = prefs.getString("profile_pic_url", null);
        if (picUrl == null || picUrl.isEmpty()) {
            sheetView.findViewById(R.id.btnRemovePhoto).setVisibility(View.GONE);
        }

        sheetView.findViewById(R.id.btnTakePhoto).setOnClickListener(v -> { 
            dialog.dismiss(); 
            startActivity(new Intent(this, CustomCameraActivity.class));
        });
        
        sheetView.findViewById(R.id.btnChooseGallery).setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, REQUEST_GALLERY);
        });

        sheetView.findViewById(R.id.btnRemovePhoto).setOnClickListener(v -> {
            removeProfilePic();
            dialog.dismiss();
        });

        sheetView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void removeProfilePic() {
        com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            Map<String, Object> update = new HashMap<>();
            update.put("profileImageBase64", "");
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("users").document(user.getUid())
                .set(update, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    prefs.edit().remove("profile_image_base64").apply();
                    loadProfilePic();
                });
        }
    }
    
    private void loadProfilePic() {
        String base64String = prefs.getString("profile_image_base64", null);
        if (base64String != null && !base64String.isEmpty()) {
            try {
                byte[] decodedString = Base64.decode(base64String, Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                ivEditProfilePic.setImageBitmap(decodedByte);
            } catch (Exception e) {
                ivEditProfilePic.setImageResource(R.drawable.ic_gallery_logo);
            }
        } else {
            ivEditProfilePic.setImageResource(R.drawable.ic_gallery_logo);
        }
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_GALLERY && resultCode == RESULT_OK && data != null) {
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), data.getData());
                processAndUploadProfilePic(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (requestCode == REQUEST_CAMERA && resultCode == RESULT_OK && data != null) {
            Bundle extras = data.getExtras();
            if(extras != null) {
                Bitmap imageBitmap = (Bitmap) extras.get("data");
                if(imageBitmap != null) {
                    processAndUploadProfilePic(imageBitmap);
                }
            }
        }
    }

    private void processAndUploadProfilePic(Bitmap bitmap) {
        Snackbar.make(ivEditProfilePic, "Updating profile picture...", Snackbar.LENGTH_INDEFINITE).show();
        
        // Resize to 256x256
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 256, 256, true);
        
        // Compress to JPEG 75%
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 75, baos);
        byte[] byteArray = baos.toByteArray();
        
        // Encode to Base64
        String base64String = Base64.encodeToString(byteArray, Base64.DEFAULT);
        
        new AuthManager(this).updateProfileImageBase64(base64String, (success, error) -> {
            if (success) {
                Snackbar.make(ivEditProfilePic, "Profile picture updated!", Snackbar.LENGTH_SHORT).show();
                loadProfilePic();
            } else {
                Snackbar.make(ivEditProfilePic, "Update failed: " + error, Snackbar.LENGTH_LONG).show();
            }
        });
    }
}
