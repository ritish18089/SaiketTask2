sed -i '/toggleGroup.check(R.id.btnThemeSystem);/a \
        android.widget.TextView tvThemeStatus = layoutProfile.findViewById(R.id.tvCurrentThemeStatus);\
        if (tvThemeStatus != null) {\
            if (currentTheme == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES) tvThemeStatus.setText("Current Theme (Dark)");\
            else if (currentTheme == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO) tvThemeStatus.setText("Current Theme (Light)");\
            else tvThemeStatus.setText("Current Theme (System)");\
        }' app/src/main/java/com/example/HomeActivity.java

sed -i '/androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(mode);/a \
                android.widget.TextView tvThemeStatus = layoutProfile.findViewById(R.id.tvCurrentThemeStatus);\
                if (tvThemeStatus != null) {\
                    if (mode == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES) tvThemeStatus.setText("Current Theme (Dark)");\
                    else if (mode == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO) tvThemeStatus.setText("Current Theme (Light)");\
                    else tvThemeStatus.setText("Current Theme (System)");\
                }' app/src/main/java/com/example/HomeActivity.java
