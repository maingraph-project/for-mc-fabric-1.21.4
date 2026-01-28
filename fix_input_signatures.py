
import os
import re

def fix_input_calls():
    files = [
        r'src/main/java/ltd/opens/mg/mc/client/gui/blueprint/handler/BlueprintEventHandler.java',
        r'src/main/java/ltd/opens/mg/mc/client/gui/blueprint/menu/BlueprintMenuInputHandler.java'
    ]
    
    for path in files:
        if not os.path.exists(path): continue
        with open(path, 'r', encoding='utf-8') as f:
            content = f.read()
            
        # 1. EditBox.keyPressed(event) -> EditBox.keyPressed(event.key(), event.scanCode(), event.modifiers())
        content = re.sub(r'(\w+)\.keyPressed\(event\)', r'\1.keyPressed(event.key(), event.scanCode(), event.modifiers())', content)
        
        # 2. EditBox.charTyped(event) -> EditBox.charTyped(event.codePoint(), event.modifiers())
        content = re.sub(r'(\w+)\.charTyped\(event\)', r'\1.charTyped(event.codePoint(), event.modifiers())', content)
        
        # 3. EditBox.mouseClicked(event, false) -> EditBox.mouseClicked(event.x(), event.y(), event.buttonInfo().button())
        content = re.sub(r'(\w+)\.mouseClicked\(event, false\)', r'\1.mouseClicked(event.x(), event.y(), event.buttonInfo().button())', content)
        
        with open(path, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"Updated input calls in {path}")

def fix_blueprint_screen_scale():
    path = r'src/main/java/ltd/opens/mg/mc/client/gui/screens/BlueprintScreen.java'
    if not os.path.exists(path): return
    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()
        
    content = content.replace('guiGraphics.pose().scale(state.viewport.zoom, state.viewport.zoom)', 
                              'guiGraphics.pose().scale((float)state.viewport.zoom, (float)state.viewport.zoom, 1.0f)')
                              
    with open(path, 'w', encoding='utf-8') as f:
        f.write(content)
    print(f"Updated scale in {path}")

if __name__ == "__main__":
    fix_input_calls()
    fix_blueprint_screen_scale()
