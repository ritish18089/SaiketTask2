sed -i '/super.onCreate(savedInstanceState);/a \
        android.content.SharedPreferences prefs = getSharedPreferences("profile", MODE_PRIVATE);\
        int mode = prefs.getInt("theme", androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);\
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(mode);' app/src/main/java/com/example/SplashActivity.java
