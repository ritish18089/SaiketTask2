package com.example;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;

public class AboutAppActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_app);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Contact links
        findViewById(R.id.tvContactEmail).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:ritish1808@gmail.com"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Gallery Editor Support");
            try {
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
            }
        });

        // Legal links
        findViewById(R.id.tvPrivacyPolicy).setOnClickListener(v -> openLegalPage(
                "Privacy Policy",
                "Gallery Editor values your privacy. This application accesses your device's photos, videos, and camera only to provide image editing and media management features. Your personal information, photos, and videos remain on your device unless you explicitly choose to share them. User account information is securely managed through Firebase Authentication. We do not sell or share your personal information with third parties. Permissions requested by the app are used only for camera access, media browsing, image editing, and saving edited files. By using Gallery Editor, you agree to this privacy policy."
        ));

        findViewById(R.id.tvTerms).setOnClickListener(v -> openLegalPage(
                "Terms & Conditions",
                "Welcome to Gallery Editor. By using this application, you agree to use it responsibly and in accordance with applicable laws. The application is intended solely for viewing, editing, organizing, and managing your personal photos and videos. You are responsible for any content you create, edit, or share using the application. The developer is not responsible for any loss of data caused by accidental deletion, device issues, or misuse of the application. Continued use of Gallery Editor indicates acceptance of these terms."
        ));

        findViewById(R.id.tvLicenses).setOnClickListener(v -> openLegalPage(
                "Open Source Licenses",
                "Gallery Editor is built using several open-source technologies.\n\nLibraries and Technologies:\n\n• Java\n• Android Studio\n• Firebase Authentication\n• Cloud Firestore\n• CameraX\n• MediaStore\n• Material Design 3\n• AndroidX Libraries\n• Glide (if used for image loading)\n\nWe sincerely thank the open-source community for providing these technologies that helped build Gallery Editor."
        ));
    }

    private void openLegalPage(String title, String content) {
        Intent intent = new Intent(this, LegalDetailActivity.class);
        intent.putExtra(LegalDetailActivity.EXTRA_TITLE, title);
        intent.putExtra(LegalDetailActivity.EXTRA_CONTENT, content);
        startActivity(intent);
    }
}
