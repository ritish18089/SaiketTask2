import re

content = """package com.example;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
            
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                AuthManager.AuthResult result = authManager.register(username, email, mobile, password);
                
                if (result.success) {
                    syncProfileData();
                    startActivity(new Intent(SignUpActivity.this, HomeActivity.class));
                    finishAffinity();
                } else {
                    progressSignUp.setVisibility(View.GONE);
                    btnSignUpAction.setEnabled(true);
                    Snackbar.make(v, result.error != null ? result.error : "Registration failed.", Snackbar.LENGTH_LONG).show();
                }
            }, 1000);
        });

        findViewById(R.id.tvLoginLink).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
    
    private void syncProfileData() {
        try {
            org.json.JSONObject user = authManager.getCurrentUser();
            if (user != null) {
                android.content.SharedPreferences prefs = getSharedPreferences("profile", MODE_PRIVATE);
                prefs.edit()
                     .putString("username", user.optString("username", ""))
                     .putString("email", user.optString("email", ""))
                     .putString("mobile", user.optString("mobile", ""))
                     .apply();
            }
        } catch (Exception e) {}
    }
}
"""

with open('app/src/main/java/com/example/SignUpActivity.java', 'w') as f:
    f.write(content)
