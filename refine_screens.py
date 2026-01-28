import os
import re

def fix_screen_methods(file_path):
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()

    # Fix duplicate mouseX/mouseY declarations
    content = re.sub(r'double\s+mouseX\s*=\s*event\.x\(\);\s*', '', content)
    content = re.sub(r'double\s+mouseY\s*=\s*event\.y\(\);\s*', '', content)

    # Fix isDouble usage if it's already declared
    # Actually, the script already added 'boolean isDouble = false;'
    
    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(content)

# Scan all java files in src/main/java
for root, dirs, files in os.walk('src/main/java'):
    for file in files:
        if file.endswith('.java'):
            fix_screen_methods(os.path.join(root, file))
