with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    content = f.read()

import re

new_method = """        public ImageAdapter(List<File> files) { 
            this.files = files;
            this.prefs = getSharedPreferences("favorites", MODE_PRIVATE);
        }
        
        public void updateData(List<File> newFiles) {
            this.files = newFiles;
            notifyDataSetChanged();
        }"""

content = re.sub(r'public ImageAdapter\(List<File> files\) \{.*?\}', new_method, content, flags=re.DOTALL)

with open('app/src/main/java/com/example/HomeActivity.java', 'w') as f:
    f.write(content)
