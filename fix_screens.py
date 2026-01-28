import os
import re

def fix_screen_methods(file_path):
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()

    # 1. mouseClicked(MouseButtonEvent event, boolean isDouble) -> mouseClicked(double mouseX, double mouseY, int button)
    # Note: we ignore isDouble for now as Minecraft's mouseClicked doesn't provide it directly, 
    # and the mod seems to pass 'false' mostly anyway.
    pattern_mouse_clicked = r'@Override\s+public\s+boolean\s+mouseClicked\s*\(\s*MouseButtonEvent\s+(\w+)\s*,\s*boolean\s+(\w+)\s*\)\s*\{'
    replacement_mouse_clicked = r'''@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        MouseButtonEvent \1 = new MouseButtonEvent(mouseX, mouseY, new MouseButtonEvent.ButtonInfo(button));
        boolean \2 = false; // standard mouseClicked doesn't provide double click info'''
    
    content = re.sub(pattern_mouse_clicked, replacement_mouse_clicked, content)

    # 2. mouseReleased(MouseButtonEvent event) -> mouseReleased(double mouseX, double mouseY, int button)
    pattern_mouse_released = r'@Override\s+public\s+boolean\s+mouseReleased\s*\(\s*MouseButtonEvent\s+(\w+)\s*\)\s*\{'
    replacement_mouse_released = r'''@Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        MouseButtonEvent \1 = new MouseButtonEvent(mouseX, mouseY, new MouseButtonEvent.ButtonInfo(button));'''
    
    content = re.sub(pattern_mouse_released, replacement_mouse_released, content)

    # 3. keyPressed(KeyEvent event) -> keyPressed(int keyCode, int scanCode, int modifiers)
    pattern_key_pressed = r'@Override\s+public\s+boolean\s+keyPressed\s*\(\s*KeyEvent\s+(\w+)\s*\)\s*\{'
    replacement_key_pressed = r'''@Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        KeyEvent \1 = new KeyEvent(keyCode, scanCode, modifiers);'''
    
    content = re.sub(pattern_key_pressed, replacement_key_pressed, content)

    # 4. keyReleased(KeyEvent event) -> keyReleased(int keyCode, int scanCode, int modifiers)
    pattern_key_released = r'@Override\s+public\s+boolean\s+keyReleased\s*\(\s*KeyEvent\s+(\w+)\s*\)\s*\{'
    replacement_key_released = r'''@Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        KeyEvent \1 = new KeyEvent(keyCode, scanCode, modifiers);'''
    
    content = re.sub(pattern_key_released, replacement_key_released, content)

    # 5. charTyped(CharacterEvent event) -> charTyped(char codePoint, int modifiers)
    pattern_char_typed = r'@Override\s+public\s+boolean\s+charTyped\s*\(\s*CharacterEvent\s+(\w+)\s*\)\s*\{'
    replacement_char_typed = r'''@Override
    public boolean charTyped(char codePoint, int modifiers) {
        CharacterEvent \1 = new CharacterEvent(codePoint, modifiers);'''
    
    content = re.sub(pattern_char_typed, replacement_char_typed, content)

    # 6. Fix super calls
    content = re.sub(r'super\.mouseClicked\s*\(\s*(\w+)\s*,\s*(\w+)\s*\)', r'super.mouseClicked(mouseX, mouseY, button)', content)
    content = re.sub(r'super\.mouseReleased\s*\(\s*(\w+)\s*\)', r'super.mouseReleased(mouseX, mouseY, button)', content)
    content = re.sub(r'super\.keyPressed\s*\(\s*(\w+)\s*\)', r'super.keyPressed(keyCode, scanCode, modifiers)', content)
    content = re.sub(r'super\.keyReleased\s*\(\s*(\w+)\s*\)', r'super.keyReleased(keyCode, scanCode, modifiers)', content)
    content = re.sub(r'super\.charTyped\s*\(\s*(\w+)\s*\)', r'super.charTyped(codePoint, modifiers)', content)

    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(content)

# Scan all java files in src/main/java
for root, dirs, files in os.walk('src/main/java'):
    for file in files:
        if file.endswith('.java'):
            fix_screen_methods(os.path.join(root, file))
