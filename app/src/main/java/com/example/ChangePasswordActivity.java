package com.example;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ChangePasswordActivity extends AppCompatActivity {

    private TextInputEditText etCurrent, etNew, etConfirm;
    private MaterialButton btnUpdate;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        mAuth = FirebaseAuth.getInstance();

        etCurrent = findViewById(R.id.etCurrent);
        etNew = findViewById(R.id.etNew);
        etConfirm = findViewById(R.id.etConfirm);
        btnUpdate = findViewById(R.id.btnUpdate);
        
        // Add ProgressBar programmatically if not in XML, 
        // but I will just manage button state for simplicity as per "Do NOT redesign UI"
        
        btnUpdate.setOnClickListener(v -> validateAndUpdatePassword());
    }

    private void validateAndUpdatePassword() {
        String currentPassword = etCurrent.getText().toString().trim();
        String newPassword = etNew.getText().toString().trim();
        String confirmPassword = etConfirm.getText().toString().trim();

        if (TextUtils.isEmpty(currentPassword)) {
            etCurrent.setError("Required");
            return;
        }

        if (newPassword.length() < 8) {
            etNew.setError("Password must be at least 8 characters");
            return;
        }

        if (newPassword.equals(currentPassword)) {
            etNew.setError("New password cannot be the same as current password");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            etConfirm.setError("Passwords do not match");
            return;
        }

        updatePasswordInFirebase(currentPassword, newPassword);
    }

    private void updatePasswordInFirebase(String currentPassword, String newPassword) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_LONG).show();
            return;
        }

        btnUpdate.setEnabled(false);
        btnUpdate.setText("Updating...");

        // 1. Re-authenticate
        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), currentPassword);
        user.reauthenticate(credential).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // 2. Update Password
                user.updatePassword(newPassword).addOnCompleteListener(updateTask -> {
                    btnUpdate.setEnabled(true);
                    btnUpdate.setText("Update Password");
                    
                    if (updateTask.isSuccessful()) {
                        Toast.makeText(this, "Password changed successfully.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String error = updateTask.getException() != null ? updateTask.getException().getMessage() : "Update failed";
                        Toast.makeText(this, "Error: " + error, Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                btnUpdate.setEnabled(true);
                btnUpdate.setText("Update Password");
                Toast.makeText(this, "Authentication failed. Check your current password.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
