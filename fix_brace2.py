with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    lines = f.readlines()

count = 0
for i, line in enumerate(lines):
    count += line.count('{') - line.count('}')
    if count < 0:
        print(f"Negative brace count at line {i+1}: {line.strip()}")
        # break
