import re

auth_manager_code = """package com.example;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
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
        context.getSharedPreferences("profile", Context.MODE_PRIVATE).edit().clear().apply();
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
                        userData.put("mobile", mobile);
                        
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
                            json.put("mobile", documentSnapshot.getString("mobile"));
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
"""

login_code = """package com.example;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {
    private AuthManager authManager;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLoginAction;
    private ProgressBar progressLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        authManager = new AuthManager(this);
        if (authManager.isUserLoggedIn()) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
            return;
        }
        
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLoginAction = findViewById(R.id.btnLoginAction);
        progressLogin = findViewById(R.id.progressLogin);

        btnLoginAction.setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
            
            // Validate
            if (email.trim().isEmpty() || password.isEmpty()) {
                Snackbar.make(v, "Email and Password are required.", Snackbar.LENGTH_SHORT).show();
                return;
            }
            
            // Show loading
            progressLogin.setVisibility(View.VISIBLE);
            btnLoginAction.setEnabled(false);
            
            authManager.login(email, password, (success, error) -> {
                if (success) {
                    Snackbar.make(v, "Welcome back!", Snackbar.LENGTH_SHORT).show();
                    syncProfileDataAndGo();
                } else {
                    progressLogin.setVisibility(View.GONE);
                    btnLoginAction.setEnabled(true);
                    Snackbar.make(v, error != null ? error : "Invalid email or password. Please try again.", Snackbar.LENGTH_LONG).show();
                }
            });
        });

        findViewById(R.id.tvSignUpLink).setOnClickListener(v -> {
            startActivity(new Intent(this, SignUpActivity.class));
            finish();
        });
    }
    
    private void syncProfileDataAndGo() {
        authManager.fetchProfile(user -> {
            if (user != null) {
                android.content.SharedPreferences prefs = getSharedPreferences("profile", MODE_PRIVATE);
                prefs.edit()
                     .putString("username", user.optString("username", ""))
                     .putString("email", user.optString("email", ""))
                     .putString("mobile", user.optString("mobile", ""))
                     .apply();
            }
            startActivity(new Intent(LoginActivity.this, HomeActivity.class));
            finishAffinity();
        });
    }
}
"""

signup_code = """package com.example;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

public class SignUpActivity extends AppCompatActivity {
    private AuthManager authManager;
    private TextInputEditText etUsername, etEmail, etMobile, etPassword, etConfirmPassword;
    private MaterialButton btnSignUpAction;
    private ProgressBar progressSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        authManager = new AuthManager(this);
        if (authManager.isUserLoggedIn()) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
            return;
        }
        
        setContentView(R.layout.activity_signup);
        
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSignUpAction = findViewById(R.id.btnSignUpAction);
        progressSignUp = findViewById(R.id.progressSignUp);

        btnSignUpAction.setOnClickListener(v -> {
            String username = etUsername.getText() != null ? etUsername.getText().toString() : "";
            String email = etEmail.getText() != null ? etEmail.getText().toString() : "";
            String mobile = etMobile.getText() != null ? etMobile.getText().toString() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
            String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";
            
            if (username.trim().isEmpty() || email.trim().isEmpty() || password.isEmpty()) {
                Snackbar.make(v, "Username, Email, and Password are required.", Snackbar.LENGTH_SHORT).show();
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                Snackbar.make(v, "Passwords do not match.", Snackbar.LENGTH_SHORT).show();
                return;
            }
            
            progressSignUp.setVisibility(View.VISIBLE);
            btnSignUpAction.setEnabled(false);
            
            authManager.register(username, email, mobile, password, (success, error) -> {
                if (success) {
                    syncProfileDataAndGo();
                } else {
                    progressSignUp.setVisibility(View.GONE);
                    btnSignUpAction.setEnabled(true);
                    Snackbar.make(v, error != null ? error : "Registration failed.", Snackbar.LENGTH_LONG).show();
                }
            });
        });

        findViewById(R.id.tvLoginLink).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
    
    private void syncProfileDataAndGo() {
        authManager.fetchProfile(user -> {
            if (user != null) {
                android.content.SharedPreferences prefs = getSharedPreferences("profile", MODE_PRIVATE);
                prefs.edit()
                     .putString("username", user.optString("username", ""))
                     .putString("email", user.optString("email", ""))
                     .putString("mobile", user.optString("mobile", ""))
                     .apply();
            }
            startActivity(new Intent(SignUpActivity.this, HomeActivity.class));
            finishAffinity();
        });
    }
}
"""

with open('app/src/main/java/com/example/AuthManager.java', 'w') as f:
    f.write(auth_manager_code)

with open('app/src/main/java/com/example/LoginActivity.java', 'w') as f:
    f.write(login_code)

with open('app/src/main/java/com/example/SignUpActivity.java', 'w') as f:
    f.write(signup_code)
