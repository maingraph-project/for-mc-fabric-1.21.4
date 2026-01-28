import os
import re

def fix_render_methods():
    for root, dirs, files in os.walk('src/main/java'):
        for file in files:
            if file.endswith('.java'):
                path = os.path.join(root, file)
                with open(path, 'r', encoding='utf-8') as f:
                    content = f.read()
                
                changed = False
                
                # Pattern to match the render method and its body
                render_pattern = r'(@Override\s+public void render\(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isHovered, float partialTick\) \{)([\s\S]*?)(\n\s+\})'
                
                def fix_body(match):
                    header = match.group(1)
                    body = match.group(2)
                    footer = match.group(3)
                    
                    # Remove any line that starts with 'if (y <= 0)' or 'if (x <= 0)'
                    body = re.sub(r'if \([xy] <= 0\) [xy] = top;?\n?\s*', '', body)
                    body = re.sub(r'if \([xy] <= 0\) top = top;?\n?\s*', '', body)
                    
                    # Replace all standalone 'x' with 'left' and 'y' with 'top'
                    # We use word boundaries to avoid replacing 'index', 'partialTick', etc.
                    body = re.sub(r'\bx\b', 'left', body)
                    body = re.sub(r'\by\b', 'top', body)
                    
                    return header + body + footer

                new_content = re.sub(render_pattern, fix_body, content)
                if new_content != content:
                    content = new_content
                    changed = True
                
                if changed:
                    with open(path, 'w', encoding='utf-8') as f:
                        f.write(content)
                    print(f"Updated {path}")

def fix_client_mod_imports():
    file_path = 'src/main/java/ltd/opens/mg/mc/MaingraphforMCClient.java'
    if not os.path.exists(file_path): return
    with open(file_path, 'r', encoding='utf-8') as f:
        lines = f.readlines()
    
    if 'import ltd.opens.mg.mc.network.MGMCNetwork;\n' not in lines:
        # Find the last import and add it after
        last_import_idx = -1
        for i, line in enumerate(lines):
            if line.startswith('import '):
                last_import_idx = i
        
        if last_import_idx != -1:
            lines.insert(last_import_idx + 1, 'import ltd.opens.mg.mc.network.MGMCNetwork;\n')
            with open(file_path, 'w', encoding='utf-8') as f:
                f.writelines(lines)
            print(f"Updated {file_path} with MGMCNetwork import")

fix_render_methods()
fix_client_mod_imports()
