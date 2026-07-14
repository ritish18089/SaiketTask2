with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    content = f.read()

target = """                .setPositiveButton("Logout", (d, w) -> {
                    SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
                    prefs.edit().clear().apply();
                    startActivity(new Intent(this, SplashActivity.class));
                    finishAffinity();
                })"""
replacement = """                .setPositiveButton("Logout", (d, w) -> {
                    new AuthManager(this).logout();
                    getSharedPreferences("session", MODE_PRIVATE).edit().clear().apply();
                    getSharedPreferences("profile", MODE_PRIVATE).edit().clear().apply();
                    startActivity(new Intent(this, SplashActivity.class));
                    finishAffinity();
                })"""

content = content.replace(target, replacement)

with open('app/src/main/java/com/example/HomeActivity.java', 'w') as f:
    f.write(content)
