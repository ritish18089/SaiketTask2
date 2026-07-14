import re
with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    lines = f.readlines()

new_lines = []
skip = False
for line in lines:
    if "if (savedInstanceState == null) {" in line:
        skip = True
    
    if skip:
        if "fragmentContainer.addView(layoutProfile);" in line or "}" in line:
            if "}" in line and "fragmentContainer" not in line:
                # Need to be careful. The block ends with `}`.
                pass
    if not skip:
        new_lines.append(line)

