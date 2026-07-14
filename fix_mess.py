with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    lines = f.readlines()

out = []
for i, line in enumerate(lines):
    if i == 182: # line 183 (0-indexed 182 is '    });')
        if line.strip() == '});':
            continue
    if i >= 195 and i <= 198: # the left over '    } else if (currentTab == 1) { showAlbumsView(); } }'
        continue
    out.append(line)

with open('app/src/main/java/com/example/HomeActivity.java', 'w') as f:
    f.writelines(out)
