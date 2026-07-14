with open('app/src/main/java/com/example/HomeActivity.java', 'r') as f:
    text = f.read()

print("Open braces:", text.count('{'))
print("Close braces:", text.count('}'))
