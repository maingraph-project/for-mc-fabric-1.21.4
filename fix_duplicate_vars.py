import os
import re

def replace_in_file(file_path):
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # 1. Remove redundant declarations in render methods of SelectionList entries
    # The signature is: render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isHovered, float partialTick)
    
    # Pattern to find the render method and remove internal declarations of left, width, height, x, y
    # We'll look for lines like "int x = this.getX();", "int y = this.getY();", "int width = this.getWidth();", etc.
    # and replace them if they are inside a render method that has these as parameters.
    
    changed = False
    
    # Fix pushMatrix/popMatrix (again just in case)
    if 'pushMatrix()' in content:
        content = content.replace('pushMatrix()', 'pushPose()')
        changed = True
    if 'popMatrix()' in content:
        content = content.replace('popMatrix()', 'popPose()')
        changed = True

    # Fix rotate -> mulPose (again just in case)
    if '.pose().rotate(' in content:
        content = re.sub(r'\.pose\(\)\.rotate\((.*?)\)', r'.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(\1))', content)
        changed = True

    # Fix BLUEPRINT_SCRIPTS.get()
    if 'BLUEPRINT_SCRIPTS.get()' in content:
        content = content.replace('BLUEPRINT_SCRIPTS.get()', 'BLUEPRINT_SCRIPTS')
        changed = True

    # Fix the render method duplicate variables
    # We look for the render method signature and then remove the redundant declarations inside its body.
    render_method_pattern = r'@Override\s+public void render\(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isHovered, float partialTick\) \{([\s\S]*?)\}'
    
    def remove_duplicates(match):
        body = match.group(1)
        # Remove lines like:
        # int x = this.getX();
        # int y = this.getY();
        # int left = this.getX();
        # int width = this.getWidth();
        # int height = this.getHeight();
        # Also replace usage of 'x' with 'left' and 'y' with 'top' if they were derived from getX/getY
        
        body = re.sub(r'int x\s*=\s*this\.getX\(\);?\n?\s*', '', body)
        body = re.sub(r'int y\s*=\s*this\.getY\(\);?\n?\s*', '', body)
        body = re.sub(r'int left\s*=\s*this\.getX\(\);?\n?\s*', '', body)
        body = re.sub(r'int width\s*=\s*this\.getWidth\(\);?\n?\s*', '', body)
        body = re.sub(r'int height\s*=\s*this\.getHeight\(\);?\n?\s*', '', body)
        
        # If 'x' was used, replace with 'left'
        body = body.replace(' x,', ' left,').replace('(x,', '(left,').replace(' x ', ' left ')
        # If 'y' was used, replace with 'top'
        body = body.replace(' y,', ' top,').replace('(y,', '(top,').replace(' y ', ' top ')
        
        return f'@Override\n        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isHovered, float partialTick) {{{body}}}'

    new_content = re.sub(render_method_pattern, remove_duplicates, content)
    if new_content != content:
        content = new_content
        changed = True

    if changed:
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"Updated {file_path}")

for root, dirs, files in os.walk('src/main/java'):
    for file in files:
        if file.endswith('.java'):
            replace_in_file(os.path.join(root, file))
