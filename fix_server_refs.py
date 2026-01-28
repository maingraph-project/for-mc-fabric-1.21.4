import os
import re

def fix_server_level_to_minecraft_server():
    # 1. Fix BlueprintManager.java
    bp_manager_path = r'f:\modmc\bc\fabric-1.21.4\for-mc\src\main\java\ltd\opens\mg\mc\core\blueprint\BlueprintManager.java'
    if os.path.exists(bp_manager_path):
        with open(bp_manager_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Replace ServerLevel level with MinecraftServer server in method signatures
        content = re.sub(r'public (.*?) (.*?)Async\(ServerLevel level', r'public \1 \2Async(net.minecraft.server.MinecraftServer server', content)
        content = re.sub(r'public (.*?) (.*?)\(ServerLevel level', r'public \1 \2(net.minecraft.server.MinecraftServer server', content)
        
        # Replace level with server inside methods
        content = content.replace('getBlueprintsDir(level)', 'getBlueprintsDir(server)')
        content = content.replace('getBlueprint(level', 'getBlueprint(server')
        content = content.replace('getBlueprintVersion(level', 'getBlueprintVersion(server')
        
        with open(bp_manager_path, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"Fixed {bp_manager_path}")

    # 2. Fix BlueprintNetworkHandler.java
    network_handler_path = r'f:\modmc\bc\fabric-1.21.4\for-mc\src\main\java\ltd\opens\mg\mc\network\BlueprintNetworkHandler.java'
    if os.path.exists(network_handler_path):
        with open(network_handler_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Replace (ServerLevel) player.level() with context.server()
        content = content.replace('(ServerLevel) player.level()', 'context.server()')
        
        with open(network_handler_path, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"Fixed {network_handler_path}")

    # 3. Fix EventDispatcher.java
    event_dispatcher_path = r'f:\modmc\bc\fabric-1.21.4\for-mc\src\main\java\ltd\opens\mg\mc\core\blueprint\EventDispatcher.java'
    if os.path.exists(event_dispatcher_path):
        with open(event_dispatcher_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Replace MaingraphforMC.getServerManager().getBlueprint((ServerLevel)level, name)
        # with MaingraphforMC.getServerManager().getBlueprint(serverLevel.getServer(), name)
        content = content.replace('MaingraphforMC.getServerManager().getBlueprint((ServerLevel)level, name)', 
                                  'MaingraphforMC.getServerManager().getBlueprint(serverLevel.getServer(), name)')
        
        with open(event_dispatcher_path, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"Fixed {event_dispatcher_path}")

if __name__ == "__main__":
    fix_server_level_to_minecraft_server()
