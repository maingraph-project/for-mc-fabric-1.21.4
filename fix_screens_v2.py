
import os
import re

def fix_blueprint_mapping_screen():
    path = r'src/main/java/ltd/opens/mg/mc/client/gui/screens/BlueprintMappingScreen.java'
    if not os.path.exists(path): return
    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # In BlueprintMappingScreen, 'list' was used in the script but the field is 'blueprintList'
    content = content.replace('BlueprintMappingScreen.this.list', 'BlueprintMappingScreen.this.blueprintList')
    
    with open(path, 'w', encoding='utf-8') as f:
        f.write(content)
    print(f"Updated {path}")

def fix_blueprint_workbench_screen():
    path = r'src/main/java/ltd/opens/mg/mc/client/gui/screens/BlueprintWorkbenchScreen.java'
    if not os.path.exists(path): return
    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # In BlueprintWorkbenchScreen:
    # BoundEntry should use boundBlueprintsList
    # BlueprintEntry should use allBlueprintsList
    
    # We need to find where they are. 
    # BlueprintEntry is before BoundBlueprintList/BoundEntry usually.
    
    lines = content.splitlines()
    new_lines = []
    current_class = None
    
    for line in lines:
        if 'private class BlueprintEntry' in line:
            current_class = 'BlueprintEntry'
        elif 'private class BoundEntry' in line:
            current_class = 'BoundEntry'
        elif 'private class BlueprintList' in line or 'private class BoundBlueprintList' in line:
            current_class = None # Reset when entering list classes if needed, but we care about Entry
            
        if current_class == 'BlueprintEntry':
            line = line.replace('BlueprintWorkbenchScreen.this.list', 'BlueprintWorkbenchScreen.this.allBlueprintsList')
        elif current_class == 'BoundEntry':
            line = line.replace('BlueprintWorkbenchScreen.this.list', 'BlueprintWorkbenchScreen.this.boundBlueprintsList')
            
        new_lines.append(line)
        
    content = '\n'.join(new_lines)
    with open(path, 'w', encoding='utf-8') as f:
        f.write(content)
    print(f"Updated {path}")

def fix_blueprint_screen():
    path = r'src/main/java/ltd/opens/mg/mc/client/gui/screens/BlueprintScreen.java'
    if not os.path.exists(path): return
    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    content = content.replace('guiGraphics.pose().translate(state.viewport.panX, state.viewport.panY)', 
                              'guiGraphics.pose().translate((float)state.viewport.panX, (float)state.viewport.panY, 0.0f)')
    
    with open(path, 'w', encoding='utf-8') as f:
        f.write(content)
    print(f"Updated {path}")

def fix_action_nodes():
    path = r'src/main/java/ltd/opens/mg/mc/core/blueprint/nodes/ActionNodes.java'
    if not os.path.exists(path): return
    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    content = content.replace('ResourceLocation.fromNamespaceAndPath(effectName)', 'ResourceLocation.parse(effectName)')
    
    with open(path, 'w', encoding='utf-8') as f:
        f.write(content)
    print(f"Updated {path}")

if __name__ == "__main__":
    fix_blueprint_mapping_screen()
    fix_blueprint_workbench_screen()
    fix_blueprint_screen()
    fix_action_nodes()
