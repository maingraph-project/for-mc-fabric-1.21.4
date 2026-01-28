
import os
import re

def fix_selection_list_methods():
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
            
        # 1. In render methods, use the parameters directly
        # Example: int entryWidth = this.getWidth(); -> int entryWidth = width;
        # Note: We need to be careful to only do this inside render methods.
        
        # 2. In mouseClicked methods, use list.getRowLeft() and list.getRowWidth()
        # Example: this.getX() -> list.getRowLeft()
        # Example: this.getWidth() -> list.getRowWidth()
        
        # Determine the list field name (usually 'list')
        list_field = 'list'
        if 'BlueprintMappingScreen' in path:
            list_field = 'list' # it's 'list' in MappingScreen too
        
        # Replacements for mouseClicked (where this.getX/getWidth are used)
        content = content.replace('this.getX()', f'{list_field}.getRowLeft()')
        content = content.replace('this.getWidth()', f'{list_field}.getRowWidth()')
        content = content.replace('this.getHeight()', '18') # Default height for these entries is 18
        
        # Special case for render method where parameters are available
        # We'll just replace them everywhere for now as getX/getWidth are not valid on Entry anyway.
        # But wait, if they are replaced by list.getRowLeft(), that's also fine in render.
        
        with open(path, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"Updated SelectionList methods in {path}")

if __name__ == "__main__":
    fix_selection_list_methods()
