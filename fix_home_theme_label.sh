sed -i '/setupProfile()/a \
        android.content.SharedPreferences prefsTheme = getSharedPreferences("profile", MODE_PRIVATE);\
        int currentTheme = prefsTheme.getInt("theme", androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);\
        android.widget.TextView tvTheme = layoutProfile.findViewById(R.id.tvCurrentTheme);\
        if (tvTheme != null) {\
            if (currentTheme == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES) tvTheme.setText("Dark");\
            else if (currentTheme == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO) tvTheme.setText("Light");\
            else tvTheme.setText("System Default");\
        }' app/src/main/java/com/example/HomeActivity.java
