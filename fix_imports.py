import os
import re

files_to_fix = [
    r"src\main\java\ltd\opens\mg\mc\client\gui\screens\InputModalScreen.java",
    r"src\main\java\ltd\opens\mg\mc\client\gui\screens\BlueprintSelectionScreen.java",
    r"src\main\java\ltd\opens\mg\mc\client\gui\screens\BlueprintSelectionForMappingScreen.java",
    r"src\main\java\ltd\opens\mg\mc\client\gui\screens\BlueprintMappingScreen.java",
    r"src\main\java\ltd\opens\mg\mc\client\gui\screens\AddMappingIdScreen.java",
    r"src\main\java\ltd\opens\mg\mc\client\gui\screens\AboutScreen.java",
    r"src\main\java\ltd\opens\mg\mc\client\gui\blueprint\menu\BlueprintMenuInputHandler.java",
    r"src\main\java\ltd\opens\mg\mc\client\gui\blueprint\menu\BlueprintMenuHandler.java",
    r"src\main\java\ltd\opens\mg\mc\client\gui\blueprint\menu\BlueprintMenu.java",
    r"src\main\java\ltd\opens\mg\mc\client\gui\blueprint\handler\BlueprintNodeHandler.java"
]

search_pattern = r"import net\.minecraft\.client\.input\.(CharacterEvent|KeyEvent|MouseButtonEvent);"
replacement = r"import ltd.opens.mg.mc.client.input.\1;"

for relative_path in files_to_fix:
    full_path = os.path.join(os.getcwd(), relative_path)
    if os.path.exists(full_path):
        with open(full_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        new_content = re.sub(search_pattern, replacement, content)
        
        if new_content != content:
            with open(full_path, 'w', encoding='utf-8') as f:
                f.write(new_content)
            print(f"Fixed: {relative_path}")
        else:
            print(f"No changes needed: {relative_path}")
    else:
        print(f"File not found: {relative_path}")
