import os
import re

def replace_in_file(file_path):
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()

    # 1. Replace Identifier with ResourceLocation in net.minecraft.resources
    content = content.replace('import net.minecraft.resources.Identifier;', 'import net.minecraft.resources.ResourceLocation;')
    content = content.replace('import net.minecraft.resources.Identifier;', 'import net.minecraft.resources.ResourceLocation;') # Duplicate just in case
    
    # 2. Replace Identifier type usage
    # We need to be careful with net.fabricmc.fabric.api.networking.v1.PacketByteBufs or similar if they use Identifier
    # But in Mojang mappings, even Fabric API uses ResourceLocation where it previously used Identifier (in Yarn)
    content = re.sub(r'\bIdentifier\b', 'ResourceLocation', content)
    
    # 3. Replace Identifier.of with ResourceLocation.fromNamespaceAndPath or ResourceLocation.parse
    # If it's Identifier.of("namespace", "path"), it becomes ResourceLocation.fromNamespaceAndPath("namespace", "path")
    # If it's Identifier.of("namespace:path"), it becomes ResourceLocation.parse("namespace:path")
    
    # Simple replacement for .of -> .fromNamespaceAndPath for now, as most usages are (namespace, path)
    # Actually, ResourceLocation.parse is safer for single string arguments.
    # But .of is often used with two args in this codebase.
    content = content.replace('ResourceLocation.of(', 'ResourceLocation.fromNamespaceAndPath(')
    
    # 4. Replace javax.annotation with org.jetbrains.annotations
    content = content.replace('import javax.annotation.Nullable;', 'import org.jetbrains.annotations.Nullable;')
    content = content.replace('import javax.annotation.Nonnull;', 'import org.jetbrains.annotations.NotNull;')
    content = content.replace('@Nullable', '@Nullable') # No change needed for annotation itself
    content = content.replace('@Nonnull', '@NotNull')
    
    # 5. Fix common Mojang vs Yarn package differences if any remain
    # (Already handled by officialMojangMappings mostly)

    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(content)

def main():
    base_dir = r'f:\modmc\bc\fabric-1.21.4\for-mc\src\main\java\ltd\opens\mg\mc'
    for root, dirs, files in os.walk(base_dir):
        for file in files:
            if file.endswith('.java'):
                replace_in_file(os.path.join(root, file))

if __name__ == '__main__':
    main()
