import os
import re

def replace_in_file(file_path):
    with open(file_path, 'r', encoding='utf-8') as f:
        lines = f.readlines()
    
    new_lines = []
    changed = False
    
    i = 0
    while i < len(lines):
        line = lines[i]
        
        # 1. pushMatrix/popMatrix
        if 'pushMatrix()' in line:
            line = line.replace('pushMatrix()', 'pushPose()')
            changed = True
        if 'popMatrix()' in line:
            line = line.replace('popMatrix()', 'popPose()')
            changed = True
            
        # 2. rotate -> mulPose
        if '.pose().rotate(' in line:
            # Try to handle rotate(angle) -> mulPose(Axis.ZP.rotationDegrees(angle))
            line = re.sub(r'\.pose\(\)\.rotate\((.*?)\)', r'.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(\1))', line)
            changed = True
            
        # 3. BLUEPRINT_SCRIPTS.get()
        if 'BLUEPRINT_SCRIPTS.get()' in line:
            line = line.replace('BLUEPRINT_SCRIPTS.get()', 'BLUEPRINT_SCRIPTS')
            changed = True
            
        # 4. renderContent -> render (Signature change)
        if '@Override' in line and i + 1 < len(lines) and 'void renderContent' in lines[i+1]:
            line = line # Keep @Override
            next_line = lines[i+1]
            # void renderContent(GuiGraphics guiGraphics, int index, int top, boolean isHovered, float partialTick)
            # -> void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isHovered, float partialTick)
            if 'renderContent(GuiGraphics guiGraphics, int index, int top, boolean isHovered, float partialTick)' in next_line:
                next_line = next_line.replace('renderContent(GuiGraphics guiGraphics, int index, int top, boolean isHovered, float partialTick)', 
                                            'render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isHovered, float partialTick)')
                lines[i+1] = next_line
                changed = True
        
        # 5. BlueprintRouter.getBoundBlueprints -> Logic change (handled separately for EventDispatcher)
        
        new_lines.append(line)
        i += 1
        
    if changed:
        with open(file_path, 'w', encoding='utf-8') as f:
            f.writelines(new_lines)
        print(f"Updated {file_path}")

# Special handling for EventDispatcher.java
def fix_event_dispatcher():
    file_path = 'src/main/java/ltd/opens/mg/mc/core/blueprint/EventDispatcher.java'
    if not os.path.exists(file_path): return
    
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    old_block = """            // 获取绑定的蓝图
            for (String id : ids) {
                List<JsonObject> blueprints = BlueprintRouter.getBoundBlueprints(id);
                if (blueprints != null && !blueprints.isEmpty()) {
                    for (JsonObject blueprint : blueprints) {
                        BlueprintEngine.triggerEvent(blueprint, def.id(), event, metadata);
                    }
                }
            }"""
            
    new_block = """            // 获取绑定的蓝图
            for (String id : ids) {
                Set<String> blueprintNames = MaingraphforMC.getServerManager().getRouter().getMappedBlueprints(id);
                for (String name : blueprintNames) {
                    JsonObject blueprint = MaingraphforMC.getServerManager().getBlueprint((ServerLevel)level, name);
                    if (blueprint != null) {
                        BlueprintEngine.triggerEvent(blueprint, def.id(), event, metadata);
                    }
                }
            }"""
            
    if old_block in content:
        new_content = content.replace(old_block, new_block)
        # Add necessary imports if missing
        if 'import java.util.Set;' not in new_content:
            new_content = new_content.replace('import java.util.*;', 'import java.util.*;\nimport java.util.Set;')
        
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f"Updated {file_path}")

for root, dirs, files in os.walk('src/main/java'):
    for file in files:
        if file.endswith('.java'):
            replace_in_file(os.path.join(root, file))

fix_event_dispatcher()
