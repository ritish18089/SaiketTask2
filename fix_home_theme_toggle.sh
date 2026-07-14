sed -i '/private void setupProfile() {/a \
        android.content.SharedPreferences prefsTheme = getSharedPreferences("profile", MODE_PRIVATE);\
        int currentTheme = prefsTheme.getInt("theme", androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);\
        com.google.android.material.button.MaterialButtonToggleGroup toggleGroup = layoutProfile.findViewById(R.id.toggleGroupTheme);\
        if (currentTheme == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES) toggleGroup.check(R.id.btnThemeDark);\
        else if (currentTheme == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO) toggleGroup.check(R.id.btnThemeLight);\
        else toggleGroup.check(R.id.btnThemeSystem);\
        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {\
            if (isChecked) {\
                int mode = androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;\
                String msg = "System Theme Applied";\
                if (checkedId == R.id.btnThemeDark) { mode = androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES; msg = "Dark Theme Applied"; }\
                else if (checkedId == R.id.btnThemeLight) { mode = androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO; msg = "Light Theme Applied"; }\
                prefsTheme.edit().putInt("theme", mode).apply();\
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(mode);\
                com.google.android.material.snackbar.Snackbar.make(layoutProfile, msg, com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).show();\
            }\
        });' app/src/main/java/com/example/HomeActivity.java
