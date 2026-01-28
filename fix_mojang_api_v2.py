import os
import re

def fix_network_registry():
    file_path = 'src/main/java/ltd/opens/mg/mc/network/MGMCNetwork.java'
    if not os.path.exists(file_path): return
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    content = content.replace('PayloadTypeRegistry.playToServer()', 'PayloadTypeRegistry.playC2S()')
    content = content.replace('PayloadTypeRegistry.playToClient()', 'PayloadTypeRegistry.playS2C()')
    
    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(content)
    print(f"Updated {file_path}")

def fix_client_main():
    file_path = 'src/main/java/ltd/opens/mg/mc/MaingraphforMCClient.java'
    if not os.path.exists(file_path): return
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    content = content.replace('.wasPressed()', '.consumeClick()')
    content = content.replace('MGMCRegistries.BLUEPRINT_WORKBENCH_MENU.get()', 'MGMCRegistries.BLUEPRINT_WORKBENCH_MENU')
    
    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(content)
    print(f"Updated {file_path}")

def fix_permission_levels():
    paths = [
        'src/main/java/ltd/opens/mg/mc/core/blueprint/nodes/GetEntityInfoNode.java',
        'src/main/java/ltd/opens/mg/mc/network/BlueprintNetworkHandler.java'
    ]
    for path in paths:
        if not os.path.exists(path): continue
        with open(path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Change .getProfilePermissions(...).level().id() to .getProfilePermissions(...)
        content = content.replace('.getProfilePermissions(serverPlayer.getGameProfile()).level().id()', '.getProfilePermissions(serverPlayer.getGameProfile())')
        content = content.replace('.getProfilePermissions(player.getGameProfile()).level()', '.getProfilePermissions(player.getGameProfile())')
        
        with open(path, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"Updated {path}")

def fix_clear_entries():
    # Find all SelectionList classes and add a public clear() method that calls clearEntries()
    for root, dirs, files in os.walk('src/main/java'):
        for file in files:
            if file.endswith('.java'):
                path = os.path.join(root, file)
                with open(path, 'r', encoding='utf-8') as f:
                    content = f.read()
                
                if 'extends ObjectSelectionList<' in content or 'extends AbstractSelectionList<' in content:
                    # Add public void clear() { clearEntries(); } if not present
                    if 'public void clear() {' not in content:
                        # Find the first { of the class and insert it there or after constructor
                        # Simple way: find the class declaration and add it after the first {
                        content = re.sub(r'(class\s+\w+\s+extends\s+(Object|Abstract)SelectionList<.*?>\s*\{)', r'\1\n        public void clear() { clearEntries(); }', content)
                        
                        # Also replace usage of list.clearEntries() with list.clear()
                        # This needs to be done in files that USE these lists
                
                with open(path, 'w', encoding='utf-8') as f:
                    f.write(content)

    # Second pass to replace .clearEntries() with .clear() in all files
    for root, dirs, files in os.walk('src/main/java'):
        for file in files:
            if file.endswith('.java'):
                path = os.path.join(root, file)
                with open(path, 'r', encoding='utf-8') as f:
                    content = f.read()
                
                if '.clearEntries()' in content:
                    # Don't replace the definition we just added
                    content = content.replace('.clearEntries()', '.clear()')
                    # But if we just replaced 'public void clear() { clear() }', fix it back
                    content = content.replace('public void clear() { clear(); }', 'public void clear() { clearEntries(); }')
                    
                    with open(path, 'w', encoding='utf-8') as f:
                        f.write(content)
                    print(f"Updated {path} (clearEntries -> clear)")

fix_network_registry()
fix_client_main()
fix_permission_levels()
fix_clear_entries()
