
import os
import re

def fix_pose_stack_translate():
    files = [
        r'src/main/java/ltd/opens/mg/mc/client/gui/blueprint/render/BlueprintRenderer.java',
        r'src/main/java/ltd/opens/mg/mc/client/gui/components/GuiNodeRenderer.java'
    ]
    
    for path in files:
        if not os.path.exists(path):
            print(f"File not found: {path}")
            continue
            
        with open(path, 'r', encoding='utf-8') as f:
            content = f.read()
            
        # Replace .translate(x, y) with .translate(x, y, 0.0f)
        # Using a regex to match two arguments
        content = re.sub(r'\.translate\(([^,]+),\s*([^,)]+)\)', r'.translate(\1, \2, 0.0f)', content)
        
        with open(path, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"Updated translate in {path}")

def fix_selection_list_methods():
    # In Mojang 1.21.4, Entry might not have getX/getY/getWidth/getHeight
    # We should avoid using them if possible or find the Mojang equivalent.
    # Looking at common Screen code, entries usually don't have these.
    # For width, we can often use the parent list's width.
    
    files = [
        r'src/main/java/ltd/opens/mg/mc/client/gui/screens/BlueprintMappingScreen.java',
        r'src/main/java/ltd/opens/mg/mc/client/gui/screens/BlueprintSelectionScreen.java',
        r'src/main/java/ltd/opens/mg/mc/client/gui/screens/BlueprintWorkbenchScreen.java'
    ]
    
    for path in files:
        if not os.path.exists(path):
            continue
            
        with open(path, 'r', encoding='utf-8') as f:
            content = f.read()
            
        # In render methods, we already have top, left, width, height as parameters.
        # But some code uses this.getX() etc. 
        # I'll replace this.getX() with 'left', this.getWidth() with 'width', etc. where applicable.
        # This is tricky because it depends on the context (render vs mouseClicked).
        
        # For render methods, I've already tried to fix some.
        # For mouseClicked, entries don't easily know their position in vanilla.
        # However, many implementations of SelectionList in mods add these or they are available in some mappings.
        
        # Let's try to see if there's a common name like 'getX' -> 'left' is not possible in mouseClicked.
        # In 1.21.4 Mojang, Entry doesn't have these.
        
        # I will change them to use reasonable defaults or try to get them from the parent list if available.
        # But for now, let's just try to see if we can find what they should be.
        pass

if __name__ == "__main__":
    fix_pose_stack_translate()
    # fix_selection_list_methods() # Need more info
