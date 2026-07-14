with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    content = f.read()

import re

# We need to add logic for the new favorites components
setup_favorites = """
    private void setupFavorites() {
        GridView gridViewFavorites = layoutFavorites.findViewById(R.id.gridViewFavorites);
        android.widget.LinearLayout emptyStateFavorites = layoutFavorites.findViewById(R.id.emptyStateFavorites);
        
        SharedPreferences prefs = getSharedPreferences("favorites", MODE_PRIVATE);
        List<File> favFiles = new ArrayList<>();
        Map<String, ?> allEntries = prefs.getAll();
        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            if ((Boolean) entry.getValue()) {
                File f = new File(entry.getKey());
                if (f.exists()) {
                    favFiles.add(f);
                }
            }
        }
        
        // Sort by date added (assuming lastModified is proxy)
        Collections.sort(favFiles, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()));
        
        if (favFiles.isEmpty()) {
            gridViewFavorites.setVisibility(View.GONE);
            emptyStateFavorites.setVisibility(View.VISIBLE);
        } else {
            gridViewFavorites.setVisibility(View.VISIBLE);
            emptyStateFavorites.setVisibility(View.GONE);
            ImageAdapter adapter = new ImageAdapter(favFiles);
            gridViewFavorites.setAdapter(adapter);
            
            gridViewFavorites.setOnItemClickListener((parent, view, position, id) -> {
                Intent intent = new Intent(HomeActivity.this, ImagePreviewActivity.class);
                intent.putExtra("image_path", favFiles.get(position).getAbsolutePath());
                startActivity(intent);
            });
        }
        
        layoutFavorites.findViewById(R.id.btnOpenGallery).setOnClickListener(v -> {
            bottomNav.setSelectedItemId(R.id.nav_gallery);
        });
        
        com.google.android.material.textfield.TextInputEditText etSearchFavorites = layoutFavorites.findViewById(R.id.etSearchFavorites);
        etSearchFavorites.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                String query = s.toString().toLowerCase();
                List<File> filtered = new ArrayList<>();
                for (File f : favFiles) {
                    if (f.getName().toLowerCase().contains(query)) {
                        filtered.add(f);
                    }
                }
                if (gridViewFavorites.getAdapter() != null) {
                    ((ImageAdapter) gridViewFavorites.getAdapter()).updateData(filtered);
                }
            }
        });
        
        com.google.android.material.button.MaterialButton tabRecents = layoutFavorites.findViewById(R.id.tabFavoritesRecents);
        com.google.android.material.button.MaterialButton tabViewAll = layoutFavorites.findViewById(R.id.tabFavoritesViewAll);
        
        tabRecents.setOnClickListener(v -> {
            tabRecents.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#4F46E5")));
            tabViewAll.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#333333")));
        });
        
        tabViewAll.setOnClickListener(v -> {
            bottomNav.setSelectedItemId(R.id.nav_gallery);
            // reset UI state slightly for next time
            tabRecents.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#4F46E5")));
            tabViewAll.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#333333")));
        });
    }
"""

# Find setupFavorites() and replace it
match = re.search(r'private void setupFavorites\(\) \{.*?\}\n', content, re.DOTALL)
if match:
    content = content.replace(match.group(0), setup_favorites + "\n")
else:
    print("Could not find setupFavorites")

with open('app/src/main/java/com/example/HomeActivity.java', 'w') as f:
    f.write(content)
