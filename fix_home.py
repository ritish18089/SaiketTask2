import re

with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    lines = f.readlines()

out_lines = []
skip = False
brace_count = 0
for line in lines:
    if "private void setupFavorites()" in line and not skip:
        skip = True
        brace_count = line.count('{') - line.count('}')
        out_lines.append("""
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
            tabRecents.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#4F46E5")));
            tabViewAll.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#333333")));
        });
    }
""")
        continue
        
    if skip:
        brace_count += line.count('{') - line.count('}')
        if brace_count == 0:
            skip = False
        continue
        
    out_lines.append(line)

with open('app/src/main/java/com/example/HomeActivity.java', 'w') as f:
    f.writelines(out_lines)
