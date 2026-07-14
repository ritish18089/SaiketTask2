import re

with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    content = f.read()

new_listener = """
        layoutHome.findViewById(R.id.cardCamera).setOnClickListener(v -> {
            startActivity(new Intent(this, CustomCameraActivity.class));
        });
    }"""

content = re.sub(r'layoutHome\.findViewById\(R\.id\.cardCamera\)\.setOnClickListener\(v -> \{.*?\}\);\s*\}', new_listener, content, flags=re.DOTALL)

with open('app/src/main/java/com/example/HomeActivity.java', 'w') as f:
    f.write(content)
