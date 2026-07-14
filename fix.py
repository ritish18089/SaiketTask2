with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    content = f.read()

import re
# We just want to replace everything from `private void initGalleryViews()` up to `private void updateTabStyles`
start_str = "private void refreshGalleryTab() {"
end_str = "private List<File> filterImages(List<File> source) {"
match = re.search(r'private void initGalleryViews\(\).*?' + start_str, content, re.DOTALL)
if not match:
    # let's just insert initGalleryViews before refreshGalleryTab
    new_init = """
    private void initGalleryViews() {
        tabRecents = layoutGallery.findViewById(R.id.tabRecents);
        tabAlbums = layoutGallery.findViewById(R.id.tabAlbums);
        tabViewAll = layoutGallery.findViewById(R.id.tabViewAll);
        gridViewGallery = layoutGallery.findViewById(R.id.gridViewGallery);
        gridViewAlbums = layoutGallery.findViewById(R.id.gridViewAlbums);
        etSearchGallery = layoutGallery.findViewById(R.id.etSearchGallery);

        tabRecents.setOnClickListener(v -> {
            currentTab = 0;
            updateTabStyles(tabRecents, tabAlbums, tabViewAll);
            showImagesView(filterImages(getAllImages()));
        });

        tabAlbums.setOnClickListener(v -> {
            currentTab = 1;
            updateTabStyles(tabAlbums, tabRecents, tabViewAll);
            showAlbumsView();
        });

        tabViewAll.setOnClickListener(v -> {
            currentTab = 2;
            updateTabStyles(tabViewAll, tabRecents, tabAlbums);
            showImagesView(filterImages(getAllImages()));
        });

        etSearchGallery.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                currentSearchQuery = s.toString().toLowerCase(java.util.Locale.US);
                refreshGalleryTab();
            }
        });
    }
"""
    content = content.replace("private void refreshGalleryTab() {", new_init + "\n    private void refreshGalleryTab() {")

# let's remove the bad block in refreshGalleryTab
content = content.replace("""    private void refreshGalleryTab() {
        if(currentTab == 0 || currentTab == 2) {
            showImagesView(filterImages(getAllImages()));
        tabAlbums.setOnClickListener(v -> {
            currentTab = 1;
            updateTabStyles(tabAlbums, tabRecents, tabViewAll);
            showAlbumsView();
        });

        tabViewAll.setOnClickListener(v -> {
            currentTab = 2;
            updateTabStyles(tabViewAll, tabRecents, tabAlbums);
            showImagesView(filterImages(getAllImages()));
        });

        etSearchGallery.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                currentSearchQuery = s.toString().toLowerCase(Locale.US);
                refreshGalleryTab();
            }
        });
    }
        } else if (currentTab == 1) {
            showAlbumsView();
        }
    }""", """    private void refreshGalleryTab() {
        if (currentTab == 0 || currentTab == 2) {
            showImagesView(filterImages(getAllImages()));
        } else if (currentTab == 1) {
            showAlbumsView();
        }
    }""")

with open('app/src/main/java/com/example/HomeActivity.java', 'w') as f:
    f.write(content)
