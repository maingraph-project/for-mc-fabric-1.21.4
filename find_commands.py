import os

keywords = ["CommandDispatcher", "literal(", "argument(", "Commands."]
found_files = []

for root, dirs, files in os.walk("src/main/java"):
    for file in files:
        if file.endswith(".java"):
            path = os.path.join(root, file)
            with open(path, 'r', encoding='utf-8', errors='ignore') as f:
                content = f.read()
                for keyword in keywords:
                    if keyword in content:
                        found_files.append((path, keyword))
                        break

if found_files:
    for path, keyword in found_files:
        print(f"Found '{keyword}' in {path}")
else:
    print("No command-related keywords found.")
