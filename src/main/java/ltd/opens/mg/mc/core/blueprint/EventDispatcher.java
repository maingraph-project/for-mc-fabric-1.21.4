package ltd.opens.mg.mc.core.blueprint;

import com.google.gson.JsonObject;
import ltd.opens.mg.mc.MaingraphforMC;
import ltd.opens.mg.mc.core.blueprint.engine.BlueprintEngine;
import ltd.opens.mg.mc.core.blueprint.routing.BlueprintRouter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 通用事件分发器
 * 负责监听 Minecraft 事件并根据 NodeDefinition 中的元数据分发到蓝图引擎。
 */
public class EventDispatcher {

    private static final Map<Class<?>, List<NodeDefinition>> EVENT_NODES = new ConcurrentHashMap<>();
    private static final Set<Class<?>> REGISTERED_CLASSES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<Class<?>, List<NodeDefinition>> CONCRETE_CACHE = new ConcurrentHashMap<>();

    /**
     * 初始化分发器，从注册表中提取所有事件节点并注册监听。
     */
    public static void init() {
        EVENT_NODES.clear();
        REGISTERED_CLASSES.clear();
        CONCRETE_CACHE.clear();

        for (NodeDefinition def : NodeRegistry.getAllDefinitions()) {
            EventMetadata metadata = (EventMetadata) def.properties().get("event_metadata");
            if (metadata != null) {
                EVENT_NODES.computeIfAbsent(metadata.eventClass(), k -> new ArrayList<>()).add(def);
                // Fabric does not have a central event bus, so we don't auto-register here.
                // Instead, each Fabric event callback will call handleEvent.
                REGISTERED_CLASSES.add(metadata.eventClass());
            }
        }
        MaingraphforMC.LOGGER.info("EventDispatcher initialized with {} event types", EVENT_NODES.size());
    }

    public static void clear() {
        CONCRETE_CACHE.clear();
    }

    /**
     * 手动分发事件。
     * 在 Fabric 中，由各个事件监听器调用此方法。
     */
    public static void handleEvent(Object event) {
        Class<?> concreteClass = event.getClass();
        List<NodeDefinition> defs = CONCRETE_CACHE.computeIfAbsent(concreteClass, clazz -> {
            List<NodeDefinition> matched = new ArrayList<>();
            for (Map.Entry<Class<?>, List<NodeDefinition>> entry : EVENT_NODES.entrySet()) {
                if (entry.getKey().isAssignableFrom(clazz)) {
                    matched.addAll(entry.getValue());
                }
            }
            return matched.isEmpty() ? Collections.emptyList() : matched;
        });

        // 获取 Level (通过 ContextProvider)
        for (NodeDefinition def : defs) {
            EventMetadata metadata = (EventMetadata) def.properties().get("event_metadata");
            if (metadata == null) continue;

            Level level = metadata.contextProvider().getLevel(event);
            if (!(level instanceof ServerLevel serverLevel)) {
                continue;
            }

            String routingId = null;
            try {
                routingId = metadata.routingIdExtractor().apply(event);
            } catch (Exception e) {
                MaingraphforMC.LOGGER.error("MGMC: Error extracting routing ID for node " + def.id(), e);
            }
            
            if (routingId == null) continue;

            // 收集所有可能的 ID
            List<String> ids = new ArrayList<>();
            ids.add(BlueprintRouter.GLOBAL_ID);
            ids.add(routingId);
            
            // 获取 Player (通过 ContextProvider)
            Player player = metadata.contextProvider().getPlayer(event);
            if (player != null) {
                ids.add(BlueprintRouter.PLAYERS_ID);
                ids.add(player.getUUID().toString());
            }

            // 获取绑定的蓝图
            for (String id : ids) {
                Set<String> blueprintNames = MaingraphforMC.getServerManager().getRouter().getMappedBlueprints(id);
                for (String name : blueprintNames) {
                    JsonObject blueprint = MaingraphforMC.getServerManager().getBlueprint(serverLevel.getServer(), name);
                    if (blueprint != null) {
                        BlueprintEngine.triggerEvent(blueprint, def.id(), event, metadata);
                    }
                }
            }
        }
    }
}
