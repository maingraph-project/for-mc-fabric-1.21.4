import os
import re

def fix_mouse_dragged(file_path):
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()

    # mouseDragged(MouseButtonEvent event, double dragX, double dragY) -> mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY)
    pattern_mouse_dragged = r'@Override\s+public\s+boolean\s+mouseDragged\s*\(\s*MouseButtonEvent\s+(\w+)\s*,\s*double\s+(\w+)\s*,\s*double\s+(\w+)\s*\)\s*\{'
    replacement_mouse_dragged = r'''@Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double \2, double \3) {
        MouseButtonEvent \1 = new MouseButtonEvent(mouseX, mouseY, new MouseButtonEvent.ButtonInfo(button));'''
    
    content = re.sub(pattern_mouse_dragged, replacement_mouse_dragged, content)

    # Fix super calls for mouseDragged
    content = re.sub(r'super\.mouseDragged\s*\(\s*(\w+)\s*,\s*(\w+)\s*,\s*(\w+)\s*\)', r'super.mouseDragged(mouseX, mouseY, button, \2, \3)', content)

    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(content)

# Scan all java files in src/main/java
for root, dirs, files in os.walk('src/main/java'):
    for file in files:
        if file.endswith('.java'):
            fix_mouse_dragged(os.path.join(root, file))
