import re

with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    content = f.read()

replacement = """            File f = files.get(i);
            ImageView ivFav = view.findViewById(R.id.ivFavorite);
            ImageView ivMenu = view.findViewById(R.id.ivMenu);
            ImageView ivVideoIcon = view.findViewById(R.id.ivVideoIcon);
            
            if (ivVideoIcon != null) {
                ivVideoIcon.setVisibility(f.getName().endsWith(".mp4") ? View.VISIBLE : View.GONE);
            }
            Glide"""

content = re.sub(r'ImageView ivFav = view\.findViewById\(R\.id\.ivFavorite\);\s*ImageView ivMenu = view\.findViewById\(R\.id\.ivMenu\);\s*ImageView ivVideoIcon = view\.findViewById\(R\.id\.ivVideoIcon\);\s*if \(ivVideoIcon != null\) \{\s*ivVideoIcon\.setVisibility\(f\.getName\(\)\.endsWith\("\.mp4"\) \? View\.VISIBLE : View\.GONE\);\s*\}\s*File f = files\.get\(i\);\s*Glide', replacement, content, flags=re.DOTALL)

with open('app/src/main/java/com/example/HomeActivity.java', 'w') as f:
    f.write(content)
