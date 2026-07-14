import re

with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    content = f.read()

replacement = """            ImageView ivFav = view.findViewById(R.id.ivFavorite);
            ImageView ivMenu = view.findViewById(R.id.ivMenu);
            ImageView ivVideoIcon = view.findViewById(R.id.ivVideoIcon);
            
            if (ivVideoIcon != null) {
                ivVideoIcon.setVisibility(f.getName().endsWith(".mp4") ? View.VISIBLE : View.GONE);
            }"""

content = re.sub(r'ImageView ivFav = view\.findViewById\(R\.id\.ivFavorite\);\s*ImageView ivMenu = view\.findViewById\(R\.id\.ivMenu\);', replacement, content)

with open('app/src/main/java/com/example/HomeActivity.java', 'w') as f:
    f.write(content)
