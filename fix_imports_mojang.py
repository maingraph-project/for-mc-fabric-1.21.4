import os

def replace_in_file(file_path, replacements):
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    new_content = content
    for old, new in replacements.items():
        new_content = new_content.replace(old, new)
    
    if new_content != content:
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f"Updated {file_path}")

replacements = {
    'import net.minecraft.util.Util;': 'import net.minecraft.Util;',
    'import net.fabricmc.fabric.api.networking.v1.ClientPlayNetworking;': 'import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;',
    'net.fabricmc.fabric.api.networking.v1.ClientPlayNetworking': 'net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking'
}

for root, dirs, files in os.walk('src/main/java'):
    for file in files:
        if file.endswith('.java'):
            replace_in_file(os.path.join(root, file), replacements)

# Also check for NetworkTest.java if it's in the root of src/main/java or similar
replace_in_file('src/main/java/ltd/opens/mg/mc/NetworkTest.java', replacements)
