
import os
import re

def fix_input_calls_v2():
    # File 1: BlueprintEventHandler.java
    # We need to revert menuHandler/nodeHandler calls to use 'event'
    # And ensure EditBox calls use primitives.
    path1 = r'src/main/java/ltd/opens/mg/mc/client/gui/blueprint/handler/BlueprintEventHandler.java'
    if os.path.exists(path1):
        with open(path1, 'r', encoding='utf-8') as f:
            content = f.read()
            
        # Revert menuHandler/nodeHandler
        content = content.replace('menuHandler.keyPressed(event.key(), event.scanCode(), event.modifiers())', 'menuHandler.keyPressed(event)')
        content = content.replace('nodeHandler.keyPressed(event.key(), event.scanCode(), event.modifiers())', 'nodeHandler.keyPressed(event)')
        content = content.replace('menuHandler.charTyped(event.codePoint(), event.modifiers())', 'menuHandler.charTyped(event)')
        
        with open(path1, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"Fixed {path1}")

    # File 2: BlueprintMenuInputHandler.java
    # We need to replace EditBox calls with primitives.
    path2 = r'src/main/java/ltd/opens/mg/mc/client/gui/blueprint/menu/BlueprintMenuInputHandler.java'
    if os.path.exists(path2):
        with open(path2, 'r', encoding='utf-8') as f:
            content = f.read()
            
        # Use more flexible regex for EditBox calls
        content = re.sub(r'\.getSearchEditBox\(\)\.keyPressed\(event\)', 
                         r'.getSearchEditBox().keyPressed(event.key(), event.scanCode(), event.modifiers())', content)
        content = re.sub(r'\.getSearchEditBox\(\)\.charTyped\(event\)', 
                         r'.getSearchEditBox().charTyped(event.codePoint(), event.modifiers())', content)
        content = re.sub(r'\.getSearchEditBox\(\)\.mouseClicked\(event, false\)', 
                         r'.getSearchEditBox().mouseClicked(event.x(), event.y(), event.buttonInfo().button())', content)
                         
        with open(path2, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"Fixed {path2}")

if __name__ == "__main__":
    fix_input_calls_v2()
