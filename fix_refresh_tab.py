import re

with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    content = f.read()

new_method = """    private void refreshGalleryTab() {
        if(currentTab == 0 || currentTab == 2) {
            showImagesView(filterImages(getAllMedia()));
        } else if (currentTab == 1) {
            showAlbumsView();
        } else if (currentTab == 3) {
            List<File> videosOnly = new ArrayList<>();
            for (File f : getAllMedia()) {
                if (f.getName().endsWith(".mp4")) videosOnly.add(f);
            }
            showImagesView(filterImages(videosOnly));
        }
    }"""

content = re.sub(r'private void refreshGalleryTab\(\) \{.*?\}', new_method, content, flags=re.DOTALL, count=1)

with open('app/src/main/java/com/example/HomeActivity.java', 'w') as f:
    f.write(content)
