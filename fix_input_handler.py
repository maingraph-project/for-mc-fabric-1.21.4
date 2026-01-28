
import os
import re

def fix_input_handler():
    path = r'src/main/java/ltd/opens/mg/mc/client/gui/blueprint/menu/BlueprintMenuInputHandler.java'
    if not os.path.exists(path):
        print(f"File not found: {path}")
        return

    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()

    # Fix handleOnClickNodeMenu to use event.x() and event.y()
    if 'public static NodeDefinition handleOnClickNodeMenu(BlueprintMenu menu, MouseButtonEvent event,' in content:
        # Add local variables for mouseX and mouseY
        insertion_point = content.find('int x = (int) menuX;')
        if insertion_point != -1:
            content = content[:insertion_point] + 'double mouseX = event.x();\n        double mouseY = event.y();\n        ' + content[insertion_point:]

    # Fix typo wi+ width
    content = content.replace('wi+ width', 'width')

    with open(path, 'w', encoding='utf-8') as f:
        f.write(content)
    print(f"Updated {path}")

if __name__ == "__main__":
    fix_input_handler()
