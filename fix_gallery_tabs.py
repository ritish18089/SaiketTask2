import re

with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    content = f.read()

# 1. Add tabVideos field
content = content.replace("private com.google.android.material.button.MaterialButton tabRecents, tabAlbums, tabViewAll;", "private com.google.android.material.button.MaterialButton tabRecents, tabAlbums, tabVideos, tabViewAll;")

# 2. Update initGalleryViews
new_init = """    private void initGalleryViews() {
        tabRecents = layoutGallery.findViewById(R.id.tabRecents);
        tabAlbums = layoutGallery.findViewById(R.id.tabAlbums);
        tabVideos = layoutGallery.findViewById(R.id.tabVideos);
        tabViewAll = layoutGallery.findViewById(R.id.tabViewAll);
        gridViewGallery = layoutGallery.findViewById(R.id.gridViewGallery);
        gridViewAlbums = layoutGallery.findViewById(R.id.gridViewAlbums);
        etSearchGallery = layoutGallery.findViewById(R.id.etSearchGallery);

        tabRecents.setOnClickListener(v -> {
            currentTab = 0;
            updateTabStyles(tabRecents, tabAlbums, tabVideos, tabViewAll);
            showImagesView(filterImages(getAllMedia()));
        });

        tabAlbums.setOnClickListener(v -> {
            currentTab = 1;
            updateTabStyles(tabAlbums, tabRecents, tabVideos, tabViewAll);
            showAlbumsView();
        });
        
        tabVideos.setOnClickListener(v -> {
            currentTab = 3;
            updateTabStyles(tabVideos, tabRecents, tabAlbums, tabViewAll);
            List<File> videosOnly = new ArrayList<>();
            for (File f : getAllMedia()) {
                if (f.getName().endsWith(".mp4")) videosOnly.add(f);
            }
            showImagesView(filterImages(videosOnly));
        });

        tabViewAll.setOnClickListener(v -> {
            currentTab = 2;
            updateTabStyles(tabViewAll, tabRecents, tabAlbums, tabVideos);
            showImagesView(filterImages(getAllMedia())); 
        });

        etSearchGallery.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                currentSearchQuery = s.toString().toLowerCase(Locale.US);
                refreshGalleryTab();
            }
        });
    }"""

content = re.sub(r'private void initGalleryViews\(\) \{.*?\}\s*\}', new_init, content, flags=re.DOTALL)

with open('app/src/main/java/com/example/HomeActivity.java', 'w') as f:
    f.write(content)
