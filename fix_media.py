import re

with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    content = f.read()

# 1. replace getAllImages() with getAllMedia()
get_all_media = """    private List<File> getAllMedia() {
        List<File> mediaList = new ArrayList<>();
        File picDir = getExternalFilesDir("Pictures");
        if (picDir != null && picDir.exists()) {
            File[] files = picDir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.getName().endsWith(".jpg") || f.getName().endsWith(".png")) {
                        mediaList.add(f);
                    }
                }
            }
        }
        
        File movDir = getExternalFilesDir("Movies");
        if (movDir != null && movDir.exists()) {
            File[] files = movDir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.getName().endsWith(".mp4")) {
                        mediaList.add(f);
                    }
                }
            }
        }
        
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            String[] projection = {MediaStore.Images.Media.DATA};
            try (android.database.Cursor cursor = getContentResolver().query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    projection, null, null, MediaStore.Images.Media.DATE_ADDED + " DESC")) {
                if (cursor != null) {
                    int column_index_data = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                    while (cursor.moveToNext()) {
                        String path = cursor.getString(column_index_data);
                        File f = new File(path);
                        if (f.exists() && !mediaList.contains(f)) {
                            mediaList.add(f);
                        }
                    }
                }
            } catch (Exception e) {}
        }
        
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            String[] projection = {MediaStore.Video.Media.DATA};
            try (android.database.Cursor cursor = getContentResolver().query(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    projection, null, null, MediaStore.Video.Media.DATE_ADDED + " DESC")) {
                if (cursor != null) {
                    int column_index_data = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA);
                    while (cursor.moveToNext()) {
                        String path = cursor.getString(column_index_data);
                        File f = new File(path);
                        if (f.exists() && !mediaList.contains(f)) {
                            mediaList.add(f);
                        }
                    }
                }
            } catch (Exception e) {}
        }
        
        Collections.sort(mediaList, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()));
        return mediaList;
    }"""

content = re.sub(r'private List<File> getAllImages\(\) \{.*?return images;\s*\}', get_all_media, content, flags=re.DOTALL)
content = content.replace("getAllImages()", "getAllMedia()")

# 2. Update ImageAdapter click listener
adapter_click = """            view.setOnClickListener(v -> {
                if (f.getName().endsWith(".mp4")) {
                    Intent intent = new Intent(HomeActivity.this, VideoPreviewActivity.class);
                    intent.putExtra("video_path", f.getAbsolutePath());
                    startActivity(intent);
                } else {
                    Intent intent = new Intent(HomeActivity.this, ImagePreviewActivity.class);
                    intent.putExtra("image_path", f.getAbsolutePath());
                    startActivity(intent);
                }
            });"""

content = re.sub(r'view\.setOnClickListener\(v -> \{\s*Intent intent = new Intent\(HomeActivity\.this, ImagePreviewActivity\.class\);\s*intent\.putExtra\("image_path", f\.getAbsolutePath\(\)\);\s*startActivity\(intent\);\s*\}\);', adapter_click, content)

# 3. Add video icon overlay in item_image if it's not already there. Wait, I should edit item_image.xml later.
# For now, I can just update the Gallery tabs to handle "Videos" tab.

with open('app/src/main/java/com/example/HomeActivity.java', 'w') as f:
    f.write(content)
