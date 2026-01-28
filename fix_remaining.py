
import os
import re

def fix_networking():
    files = [
        r'src/main/java/ltd/opens/mg/mc/command/MGMCCommand.java',
        r'src/main/java/ltd/opens/mg/mc/core/blueprint/engine/NodeLogicRegistry.java'
    ]
    
    for path in files:
        if not os.path.exists(path):
            continue
            
        with open(path, 'r', encoding='utf-8') as f:
            content = f.read()
            
        # Add import if missing
        if 'import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;' not in content:
            content = content.replace('package ', 'import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;\npackage ', 1)
            content = content.replace('package ', 'package ', 1) # dummy to fix the above if it was already there
            
        # Replace player.connection.send(new XPayload(...)) with ServerPlayNetworking.send(player, new XPayload(...))
        content = re.sub(r'(\w+)\.connection\.send\(new\s+([\w.]+)\(([^)]*)\)\)', r'ServerPlayNetworking.send(\1, new \2(\3))', content)
        
        with open(path, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"Updated networking in {path}")

def fix_list_access():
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
            
        # Determine the class name
        class_name = os.path.basename(path).replace('.java', '')
        
        # Use explicit outer class reference for 'list' or 'idList'
        # In BlueprintMappingScreen, we have both 'list' and 'idList'
        if class_name == 'BlueprintMappingScreen':
            # IdEntry uses idList
            # BlueprintEntry (if it exists) uses list
            # Wait, let's see where the errors were.
            # Line 253 in IdList: list.getRowLeft() -> super.getRowLeft()
            content = content.replace('return list.getRowLeft() + 5;', 'return super.getRowLeft() + 5;')
            
            # In entries, use BlueprintMappingScreen.this.list or BlueprintMappingScreen.this.idList
            # Actually, I'll just use the outer class reference for all 'list' and 'idList' calls in entries.
            content = content.replace('list.getRowWidth()', f'{class_name}.this.list.getRowWidth()')
            content = content.replace('list.getRowLeft()', f'{class_name}.this.list.getRowLeft()')
            content = content.replace('idList.getRowWidth()', f'{class_name}.this.idList.getRowWidth()')
            content = content.replace('idList.getRowLeft()', f'{class_name}.this.idList.getRowLeft()')
        else:
            # For others, they only have 'list'
            content = content.replace('list.getRowWidth()', f'{class_name}.this.list.getRowWidth()')
            content = content.replace('list.getRowLeft()', f'{class_name}.this.list.getRowLeft()')
            
        with open(path, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"Updated list access in {path}")

if __name__ == "__main__":
    fix_networking()
    fix_list_access()
