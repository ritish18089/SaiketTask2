sed -i '/android.content.SharedPreferences prefsTheme = getSharedPreferences("profile", MODE_PRIVATE);/d' app/src/main/java/com/example/HomeActivity.java
sed -i '/int currentTheme = prefsTheme.getInt("theme", androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);/d' app/src/main/java/com/example/HomeActivity.java
sed -i '/android.widget.TextView tvTheme = layoutProfile.findViewById(R.id.tvCurrentTheme);/d' app/src/main/java/com/example/HomeActivity.java
sed -i '/if (tvTheme != null) {/,/}/d' app/src/main/java/com/example/HomeActivity.java

sed -i '/layoutProfile.findViewById(R.id.menuTheme).setOnClickListener/d' app/src/main/java/com/example/HomeActivity.java
sed -i '/startActivity(new Intent(this, ThemeActivity.class));/d' app/src/main/java/com/example/HomeActivity.java
