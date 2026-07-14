sed -i '/protected void onCreate/i \
    @Override\
    protected void onSaveInstanceState(Bundle outState) {\
        super.onSaveInstanceState(outState);\
        outState.putInt("selected_tab", bottomNav.getSelectedItemId());\
    }' app/src/main/java/com/example/HomeActivity.java

sed -i '/if (savedInstanceState == null) {/c \
        if (savedInstanceState == null) {\n            fragmentContainer.addView(layoutHome);\n        } else {\n            int id = savedInstanceState.getInt("selected_tab", R.id.nav_home);\n            if (id == R.id.nav_home) fragmentContainer.addView(layoutHome);\n            else if (id == R.id.nav_gallery) {\n                setupGallery();\n                fragmentContainer.addView(layoutGallery);\n            } else if (id == R.id.nav_favorites) {\n                setupFavorites();\n                fragmentContainer.addView(layoutFavorites);\n            } else if (id == R.id.nav_profile) {\n                fragmentContainer.addView(layoutProfile);\n            }\n        }' app/src/main/java/com/example/HomeActivity.java
