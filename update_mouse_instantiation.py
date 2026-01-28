import os
import re

def update_mouse_button_event_instantiation(directory):
    pattern = re.compile(r'new\s+MouseButtonEvent\s*\(\s*([^,]+)\s*,\s*([^,]+)\s*,\s*new\s+MouseButtonEvent\.ButtonInfo\s*\(\s*([^)]+)\s*\)\s*\)')
    
    for root, dirs, files in os.walk(directory):
        for file in files:
            if file.endswith(".java"):
                path = os.path.join(root, file)
                with open(path, 'r', encoding='utf-8') as f:
                    content = f.read()
                
                new_content = pattern.sub(r'new MouseButtonEvent(\1, \2, new MouseButtonEvent.ButtonInfo(\3), 0)', content)
                
                if new_content != content:
                    with open(path, 'w', encoding='utf-8') as f:
                        f.write(new_content)
                    print(f"Updated {path}")

if __name__ == "__main__":
    update_mouse_button_event_instantiation("src/main/java/ltd/opens/mg/mc/client/gui/screens")
