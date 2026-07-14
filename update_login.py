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
            
            // Simulate network delay for UX
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                AuthManager.AuthResult result = authManager.login(email, password);
                
                if (result.success) {
                    Snackbar.make(v, "Welcome back!", Snackbar.LENGTH_SHORT).show();
                    // Migrate user info to the old "profile" SharedPreferences for compatibility
                    syncProfileData();
                    startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                    finishAffinity();
                } else {
                    progressLogin.setVisibility(View.GONE);
                    btnLoginAction.setEnabled(true);
                    Snackbar.make(v, result.error != null ? result.error : "Invalid email or password. Please try again.", Snackbar.LENGTH_LONG).show();
                }
            }, 1000);
        });

        findViewById(R.id.tvSignUpLink).setOnClickListener(v -> {
            startActivity(new Intent(this, SignUpActivity.class));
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

with open('app/src/main/java/com/example/LoginActivity.java', 'w') as f:
    f.write(content)
