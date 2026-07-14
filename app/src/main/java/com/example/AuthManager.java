package com.example;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class AuthManager {
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private Context context;

    public AuthManager(Context context) {
        this.context = context;
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public boolean isUserLoggedIn() {
        return mAuth.getCurrentUser() != null;
    }

    public void logout() {
        mAuth.signOut();
        // Clear login session from SharedPreferences, but keep Firestore data
        context.getSharedPreferences("profile", Context.MODE_PRIVATE).edit().clear().apply();
        context.getSharedPreferences("session", Context.MODE_PRIVATE).edit().clear().apply();
    }

    public interface AuthCallback {
        void onComplete(boolean success, String error);
    }
    
    public interface ProfileCallback {
        void onComplete(JSONObject user);
    }

    public void login(String email, String password, AuthCallback callback) {
        if (email == null || email.trim().isEmpty()) {
            callback.onComplete(false, "Email is required.");
            return;
        }
        if (password == null || password.isEmpty()) {
            callback.onComplete(false, "Password is required.");
            return;
        }
        
        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    callback.onComplete(true, null);
                } else {
                    String error = "Invalid email or password. Please try again.";
                    if (task.getException() != null) {
                        String exMsg = task.getException().getMessage();
                        if (exMsg != null && exMsg.contains("no user record")) {
                            error = "No account found with this email. Please sign up first.";
                        } else if (exMsg != null && exMsg.contains("password")) {
                            error = "Incorrect password.";
                        }
                    }
                    callback.onComplete(false, error);
                }
            });
    }

    public void register(String username, String email, String mobile, String password, AuthCallback callback) {
        if (email == null || email.trim().isEmpty()) { callback.onComplete(false, "Email is required."); return; }
        if (password == null || password.isEmpty()) { callback.onComplete(false, "Password is required."); return; }
        if (username == null || username.trim().isEmpty()) { callback.onComplete(false, "Username is required."); return; }
        
        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        Map<String, Object> userData = new HashMap<>();
                        userData.put("username", username);
                        userData.put("email", email);
                        userData.put("mobileNumber", mobile);
                        userData.put("profileImageUrl", "");
                        userData.put("theme", "system");
                        userData.put("updatedAt", com.google.firebase.Timestamp.now());
                        
                        db.collection("users").document(user.getUid())
                            .set(userData)
                            .addOnSuccessListener(aVoid -> callback.onComplete(true, null))
                            .addOnFailureListener(e -> callback.onComplete(false, "Failed to save profile."));
                    } else {
                        callback.onComplete(false, "User creation failed.");
                    }
                } else {
                    String error = "Registration failed.";
                    if (task.getException() != null) {
                        String exMsg = task.getException().getMessage();
                        if (exMsg != null && exMsg.contains("already in use")) {
                            error = "This email is already registered. Please log in.";
                        } else {
                            error = exMsg;
                        }
                    }
                    callback.onComplete(false, error);
                }
            });
    }
    
    public void updateProfileImageBase64(String base64String, AuthCallback callback) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            callback.onComplete(false, "User not logged in.");
            return;
        }

        Map<String, Object> update = new HashMap<>();
        update.put("profileImageBase64", base64String);
        update.put("updatedAt", com.google.firebase.Timestamp.now());

        db.collection("users").document(user.getUid())
            .set(update, SetOptions.merge())
            .addOnSuccessListener(aVoid -> {
                context.getSharedPreferences("profile", Context.MODE_PRIVATE)
                    .edit().putString("profile_image_base64", base64String).apply();
                callback.onComplete(true, null);
            })
            .addOnFailureListener(e -> callback.onComplete(false, "Failed to update Firestore: " + e.getMessage()));
    }

    public void fetchProfile(ProfileCallback callback) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            db.collection("users").document(user.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        try {
                            JSONObject json = new JSONObject();
                            json.put("username", documentSnapshot.getString("username"));
                            json.put("email", documentSnapshot.getString("email"));
                            json.put("mobile", documentSnapshot.getString("mobileNumber"));
                            json.put("profileImageBase64", documentSnapshot.getString("profileImageBase64"));
                            callback.onComplete(json);
                        } catch (JSONException e) {
                            callback.onComplete(null);
                        }
                    } else {
                        callback.onComplete(null);
                    }
                })
                .addOnFailureListener(e -> callback.onComplete(null));
        } else {
            callback.onComplete(null);
        }
    }
}
