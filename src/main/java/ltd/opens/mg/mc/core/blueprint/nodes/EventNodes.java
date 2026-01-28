package ltd.opens.mg.mc.core.blueprint.nodes;

import ltd.opens.mg.mc.core.blueprint.NodeDefinition;
import ltd.opens.mg.mc.core.blueprint.NodeHelper;
import ltd.opens.mg.mc.core.blueprint.NodePorts;
import ltd.opens.mg.mc.core.blueprint.NodeThemes;
import ltd.opens.mg.mc.core.blueprint.data.XYZ;
import ltd.opens.mg.mc.core.blueprint.engine.NodeContext;
import ltd.opens.mg.mc.core.blueprint.engine.NodeLogicRegistry;
import com.google.gson.JsonObject;
import ltd.opens.mg.mc.core.blueprint.routing.BlueprintRouter;
import ltd.opens.mg.mc.core.blueprint.events.RegisterMGMCNodesEvent;
import ltd.opens.mg.mc.core.blueprint.events.fabric.MGMCFabricEvents;
import net.minecraft.world.entity.player.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 事件类节点注册
 * 包含节点定义及其对应的数据提取逻辑
 */
public class EventNodes {

    private static final Map<UUID, XYZ> lastPlayerPositions = new ConcurrentHashMap<>();
    private static final Map<MGMCFabricEvents.PlayerTick, XYZ> eventOldPosCache = Collections.synchronizedMap(new WeakHashMap<>());

    private static XYZ getOldPos(MGMCFabricEvents.PlayerTick event) {
        Player player = event.player();
        return eventOldPosCache.computeIfAbsent(event, e -> {
            XYZ old = lastPlayerPositions.get(player.getUUID());
            if (old == null) {
                old = new XYZ(player.getX(), player.getY(), player.getZ());
            }
            lastPlayerPositions.put(player.getUUID(), new XYZ(player.getX(), player.getY(), player.getZ()));
            return old;
        });
    }

    public static void onRegister(RegisterMGMCNodesEvent event) {
        // --- 世界事件 ---
        NodeHelper.setup("on_mgrun", "node.mgmc.on_mgrun.name")
            .category("node_category.mgmc.events.world")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/world/on_mgrun")
            .execOut()
            .output(NodePorts.NAME, "node.mgmc.port.name", NodeDefinition.PortType.STRING, NodeThemes.COLOR_PORT_STRING)
            .output(NodePorts.PARAMETERS, "node.mgmc.on_mgrun.port.parameters", NodeDefinition.PortType.LIST, NodeThemes.COLOR_PORT_LIST)
            .output(NodePorts.TRIGGER_ENTITY, "node.mgmc.port.trigger_entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .output(NodePorts.TRIGGER_NAME, "node.mgmc.port.trigger_name", NodeDefinition.PortType.STRING, NodeThemes.COLOR_PORT_STRING)
            .output(NodePorts.XYZ, "node.mgmc.port.xyz", NodeDefinition.PortType.XYZ, NodeThemes.COLOR_PORT_XYZ)
            .registerValue((node, portId, ctx) -> switch (portId) {
                case NodePorts.NAME -> ctx.eventName;
                case NodePorts.PARAMETERS -> Arrays.asList(ctx.args);
                case NodePorts.TRIGGER_ENTITY -> ctx.triggerEntity;
                case NodePorts.TRIGGER_NAME -> ctx.triggerName != null ? ctx.triggerName : "";
                case NodePorts.XYZ -> ctx.triggerXYZ;
                default -> null;
            });

        // --- 玩家事件 ---
        NodeHelper.setup("on_break_block", "node.mgmc.on_break_block.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_break_block")
            .execOut()
            .output(NodePorts.XYZ, "node.mgmc.port.xyz", NodeDefinition.PortType.XYZ, NodeThemes.COLOR_PORT_XYZ)
            .output(NodePorts.BLOCK_ID, "node.mgmc.port.block_id", NodeDefinition.PortType.STRING, NodeThemes.COLOR_PORT_STRING)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.BreakBlock.class, (e, b) -> {
                b.triggerUuid(e.player().getUUID().toString())
                 .triggerName(e.player().getName().getString())
                 .triggerEntity(e.player())
                 .triggerX(e.pos().getX()).triggerY(e.pos().getY()).triggerZ(e.pos().getZ())
                 .triggerBlockId(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.state().getBlock()).toString());
            }, e -> net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.state().getBlock()).toString(),
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.XYZ -> ctx.triggerXYZ;
                case NodePorts.BLOCK_ID -> ctx.triggerBlockId;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                default -> null;
            });

        NodeHelper.setup("on_place_block", "node.mgmc.on_place_block.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_place_block")
            .execOut()
            .output(NodePorts.XYZ, "node.mgmc.port.xyz", NodeDefinition.PortType.XYZ, NodeThemes.COLOR_PORT_XYZ)
            .output(NodePorts.BLOCK_ID, "node.mgmc.port.block_id", NodeDefinition.PortType.STRING, NodeThemes.COLOR_PORT_STRING)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.PlaceBlock.class, (e, b) -> {
                if (e.entity() instanceof Player p) {
                    b.triggerUuid(p.getUUID().toString())
                     .triggerName(p.getName().getString())
                     .triggerEntity(p)
                     .triggerX(e.pos().getX()).triggerY(e.pos().getY()).triggerZ(e.pos().getZ())
                     .triggerBlockId(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.state().getBlock()).toString());
                }
            }, e -> net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.state().getBlock()).toString(),
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.XYZ -> ctx.triggerXYZ;
                case NodePorts.BLOCK_ID -> ctx.triggerBlockId;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                default -> null;
            });

        NodeHelper.setup("on_interact_block", "node.mgmc.on_interact_block.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_interact_block")
            .execOut()
            .output(NodePorts.XYZ, "node.mgmc.port.xyz", NodeDefinition.PortType.XYZ, NodeThemes.COLOR_PORT_XYZ)
            .output(NodePorts.BLOCK_ID, "node.mgmc.port.block_id", NodeDefinition.PortType.STRING, NodeThemes.COLOR_PORT_STRING)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.InteractBlock.class, (e, b) -> {
                b.triggerUuid(e.player().getUUID().toString())
                 .triggerName(e.player().getName().getString())
                 .triggerEntity(e.player())
                 .triggerX(e.pos().getX()).triggerY(e.pos().getY()).triggerZ(e.pos().getZ())
                 .triggerBlockId(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.state().getBlock()).toString());
            }, e -> net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.state().getBlock()).toString(),
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.XYZ -> ctx.triggerXYZ;
                case NodePorts.BLOCK_ID -> ctx.triggerBlockId;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                default -> null;
            });

        NodeHelper.setup("on_player_join", "node.mgmc.on_player_join.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_player_join")
            .execOut()
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .output(NodePorts.NAME, "node.mgmc.port.name", NodeDefinition.PortType.STRING, NodeThemes.COLOR_PORT_STRING)
            .registerEvent(MGMCFabricEvents.PlayerJoin.class, (e, b) -> {
                b.triggerUuid(e.player().getUUID().toString())
                 .triggerName(e.player().getName().getString())
                 .triggerEntity(e.player());
            }, e -> BlueprintRouter.PLAYERS_ID,
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.ENTITY -> ctx.triggerEntity;
                case NodePorts.NAME -> ctx.triggerName;
                default -> null;
            });

        NodeHelper.setup("on_player_death", "node.mgmc.on_player_death.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_player_death")
            .execOut()
            .output(NodePorts.XYZ, "node.mgmc.port.xyz", NodeDefinition.PortType.XYZ, NodeThemes.COLOR_PORT_XYZ)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .output(NodePorts.ATTACKER_ENTITY, "node.mgmc.port.attacker_entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.PlayerDeath.class, (e, b) -> {
                if (e.entity() instanceof Player p) {
                    b.triggerUuid(p.getUUID().toString())
                     .triggerName(p.getName().getString())
                     .triggerEntity(p)
                     .triggerX(p.getX()).triggerY(p.getY()).triggerZ(p.getZ())
                     .triggerExtraUuid(e.source().getEntity() != null ? e.source().getEntity().getUUID().toString() : "")
                     .triggerExtraEntity(e.source().getEntity());
                }
            }, e -> e.entity() instanceof Player ? BlueprintRouter.PLAYERS_ID : null,
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.XYZ -> ctx.triggerXYZ;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                case NodePorts.ATTACKER_ENTITY -> ctx.triggerExtraEntity;
                default -> null;
            });

        NodeHelper.setup("on_player_respawn", "node.mgmc.on_player_respawn.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_player_respawn")
            .execOut()
            .output(NodePorts.XYZ, "node.mgmc.port.xyz", NodeDefinition.PortType.XYZ, NodeThemes.COLOR_PORT_XYZ)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.PlayerRespawn.class, (e, b) -> {
                b.triggerUuid(e.player().getUUID().toString())
                 .triggerName(e.player().getName().getString())
                 .triggerEntity(e.player())
                 .triggerX(e.player().getX()).triggerY(e.player().getY()).triggerZ(e.player().getZ());
            }, e -> BlueprintRouter.PLAYERS_ID,
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.XYZ -> ctx.triggerXYZ;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                default -> null;
            });

        NodeHelper.setup("on_player_hurt", "node.mgmc.on_player_hurt.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_player_hurt")
            .execOut()
            .output(NodePorts.DAMAGE_AMOUNT, "node.mgmc.port.damage_amount", NodeDefinition.PortType.FLOAT, NodeThemes.COLOR_PORT_FLOAT)
            .output(NodePorts.ATTACKER_ENTITY, "node.mgmc.port.attacker_entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.PlayerHurt.class, (e, b) -> {
                if (e.entity() instanceof Player p) {
                    b.triggerUuid(p.getUUID().toString())
                     .triggerName(p.getName().getString())
                     .triggerEntity(p)
                     .triggerValue(e.amount())
                     .triggerExtraUuid(e.source().getEntity() != null ? e.source().getEntity().getUUID().toString() : "")
                     .triggerExtraEntity(e.source().getEntity());
                }
            }, e -> e.entity() instanceof Player ? BlueprintRouter.PLAYERS_ID : null,
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.DAMAGE_AMOUNT -> ctx.triggerValue;
                case NodePorts.ATTACKER_ENTITY -> ctx.triggerExtraEntity;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                default -> null;
            });

        NodeHelper.setup("on_use_item", "node.mgmc.on_use_item.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_use_item")
            .execOut()
            .output(NodePorts.ITEM_ID, "node.mgmc.port.item_id", NodeDefinition.PortType.STRING, NodeThemes.COLOR_PORT_STRING)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.UseItem.class, (e, b) -> {
                b.triggerUuid(e.player().getUUID().toString())
                 .triggerName(e.player().getName().getString())
                 .triggerEntity(e.player())
                 .triggerItemId(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.stack().getItem()).toString());
            }, e -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.stack().getItem()).toString(),
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.ITEM_ID -> ctx.triggerItemId;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                default -> null;
            });

        NodeHelper.setup("on_player_attack", "node.mgmc.on_player_attack.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_player_attack")
            .execOut()
            .output(NodePorts.VICTIM_ENTITY, "node.mgmc.port.victim_entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.PlayerAttack.class, (e, b) -> {
                b.triggerUuid(e.player().getUUID().toString())
                 .triggerName(e.player().getName().getString())
                 .triggerEntity(e.player())
                 .triggerExtraUuid(e.target().getUUID().toString())
                 .triggerExtraEntity(e.target());
            }, e -> BlueprintRouter.PLAYERS_ID,
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.VICTIM_ENTITY -> ctx.triggerExtraEntity;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                default -> null;
            });

        // --- 实体事件 ---
        NodeHelper.setup("on_entity_death", "node.mgmc.on_entity_death.name")
            .category("node_category.mgmc.events.entity")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/entity/on_entity_death")
            .execOut()
            .output(NodePorts.XYZ, "node.mgmc.port.xyz", NodeDefinition.PortType.XYZ, NodeThemes.COLOR_PORT_XYZ)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .output(NodePorts.ATTACKER_ENTITY, "node.mgmc.port.attacker_entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.EntityDeath.class, (e, b) -> {
                b.triggerUuid(e.entity().getUUID().toString())
                 .triggerName(e.entity().getName().getString())
                 .triggerEntity(e.entity())
                 .triggerX(e.entity().getX()).triggerY(e.entity().getY()).triggerZ(e.entity().getZ())
                 .triggerExtraUuid(e.source().getEntity() != null ? e.source().getEntity().getUUID().toString() : "")
                 .triggerExtraEntity(e.source().getEntity());
            }, e -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.entity().getType()).toString(),
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.XYZ -> ctx.triggerXYZ;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                case NodePorts.ATTACKER_ENTITY -> ctx.triggerExtraEntity;
                default -> null;
            });

        NodeHelper.setup("on_entity_hurt", "node.mgmc.on_entity_hurt.name")
            .category("node_category.mgmc.events.entity")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/entity/on_entity_hurt")
            .execOut()
            .output(NodePorts.DAMAGE_AMOUNT, "node.mgmc.port.damage_amount", NodeDefinition.PortType.FLOAT, NodeThemes.COLOR_PORT_FLOAT)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .output(NodePorts.ATTACKER_ENTITY, "node.mgmc.port.attacker_entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.EntityHurt.class, (e, b) -> {
                b.triggerUuid(e.entity().getUUID().toString())
                 .triggerName(e.entity().getName().getString())
                 .triggerEntity(e.entity())
                 .triggerValue(e.amount())
                 .triggerExtraUuid(e.source().getEntity() != null ? e.source().getEntity().getUUID().toString() : "")
                 .triggerExtraEntity(e.source().getEntity());
            }, e -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.entity().getType()).toString(),
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.DAMAGE_AMOUNT -> ctx.triggerValue;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                case NodePorts.ATTACKER_ENTITY -> ctx.triggerExtraEntity;
                default -> null;
            });

        NodeHelper.setup("on_entity_spawn", "node.mgmc.on_entity_spawn.name")
            .category("node_category.mgmc.events.entity")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/entity/on_entity_spawn")
            .execOut()
            .output(NodePorts.XYZ, "node.mgmc.port.xyz", NodeDefinition.PortType.XYZ, NodeThemes.COLOR_PORT_XYZ)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.EntitySpawn.class, (e, b) -> {
                b.triggerUuid(e.entity().getUUID().toString())
                 .triggerName(e.entity().getName().getString())
                 .triggerEntity(e.entity())
                 .triggerX(e.entity().getX()).triggerY(e.entity().getY()).triggerZ(e.entity().getZ());
            }, e -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.entity().getType()).toString(),
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.XYZ -> ctx.triggerXYZ;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                default -> null;
            });

        NodeHelper.setup("on_item_pickup", "node.mgmc.on_item_pickup.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_item_pickup")
            .execOut()
            .output(NodePorts.ITEM_ID, "node.mgmc.port.item_id", NodeDefinition.PortType.STRING, NodeThemes.COLOR_PORT_STRING)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.ItemPickup.class, (e, b) -> {
                b.triggerUuid(e.player().getUUID().toString())
                 .triggerName(e.player().getName().getString())
                 .triggerEntity(e.player())
                 .triggerItemId(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.itemEntity().getItem().getItem()).toString());
            }, e -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.itemEntity().getItem().getItem()).toString(),
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.ITEM_ID -> ctx.triggerItemId;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                default -> null;
            });

        NodeHelper.setup("on_left_click_block", "node.mgmc.on_left_click_block.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_left_click_block")
            .execOut()
            .output(NodePorts.XYZ, "node.mgmc.port.xyz", NodeDefinition.PortType.XYZ, NodeThemes.COLOR_PORT_XYZ)
            .output(NodePorts.BLOCK_ID, "node.mgmc.port.block_id", NodeDefinition.PortType.STRING, NodeThemes.COLOR_PORT_STRING)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.LeftClickBlock.class, (e, b) -> {
                b.triggerUuid(e.player().getUUID().toString())
                 .triggerName(e.player().getName().getString())
                 .triggerEntity(e.player())
                 .triggerX(e.pos().getX()).triggerY(e.pos().getY()).triggerZ(e.pos().getZ())
                 .triggerBlockId(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.level().getBlockState(e.pos()).getBlock()).toString());
            }, e -> net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.level().getBlockState(e.pos()).getBlock()).toString(),
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.XYZ -> ctx.triggerXYZ;
                case NodePorts.BLOCK_ID -> ctx.triggerBlockId;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                default -> null;
            });

        NodeHelper.setup("on_player_move", "node.mgmc.on_player_move.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_player_move")
            .execOut()
            .output(NodePorts.XYZ, "node.mgmc.port.xyz", NodeDefinition.PortType.XYZ, NodeThemes.COLOR_PORT_XYZ)
            .output(NodePorts.SPEED, "node.mgmc.port.speed", NodeDefinition.PortType.FLOAT, NodeThemes.COLOR_PORT_FLOAT)
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .registerEvent(MGMCFabricEvents.PlayerTick.class, (e, b) -> {
                Player player = e.player();
                XYZ oldPos = getOldPos(e);
                double dx = player.getX() - oldPos.x();
                double dy = player.getY() - oldPos.y();
                double dz = player.getZ() - oldPos.z();
                double distanceSq = dx * dx + dy * dy + dz * dz;

                if (distanceSq > 1E-6) {
                    b.triggerUuid(player.getUUID().toString())
                     .triggerName(player.getName().getString())
                     .triggerEntity(player)
                     .triggerX(player.getX()).triggerY(player.getY()).triggerZ(player.getZ())
                     .triggerSpeed((float) Math.sqrt(distanceSq));
                }
            }, e -> {
                Player player = e.player();
                XYZ oldPos = getOldPos(e);
                double dx = player.getX() - oldPos.x();
                double dy = player.getY() - oldPos.y();
                double dz = player.getZ() - oldPos.z();
                return (dx * dx + dy * dy + dz * dz > 1E-6) ? BlueprintRouter.PLAYERS_ID : null;
            },
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.XYZ -> ctx.triggerXYZ;
                case NodePorts.SPEED -> ctx.triggerSpeed;
                case NodePorts.ENTITY -> ctx.triggerEntity;
                default -> null;
            });

        NodeHelper.setup("on_player_leave", "node.mgmc.on_player_leave.name")
            .category("node_category.mgmc.events.player")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/player/on_player_leave")
            .execOut()
            .output(NodePorts.ENTITY, "node.mgmc.port.entity", NodeDefinition.PortType.ENTITY, NodeThemes.COLOR_PORT_ENTITY)
            .output(NodePorts.NAME, "node.mgmc.port.name", NodeDefinition.PortType.STRING, NodeThemes.COLOR_PORT_STRING)
            .registerEvent(MGMCFabricEvents.PlayerLeave.class, (e, b) -> {
                lastPlayerPositions.remove(e.player().getUUID());
                b.triggerUuid(e.player().getUUID().toString())
                 .triggerName(e.player().getName().getString())
                 .triggerEntity(e.player());
            }, e -> BlueprintRouter.PLAYERS_ID,
            (node, portId, ctx) -> switch (portId) {
                case NodePorts.ENTITY -> ctx.triggerEntity;
                case NodePorts.NAME -> ctx.triggerName;
                default -> null;
            });

        // --- 蓝图事件 ---
        NodeHelper.setup("on_blueprint_called", "node.mgmc.on_blueprint_called.name")
            .category("node_category.mgmc.events.blueprint")
            .color(NodeThemes.COLOR_NODE_EVENT)
            .property("web_url", "http://zhcn-docs.mc.maingraph.nb6.ltd/nodes/events/blueprint/on_blueprint_called")
            .output(NodePorts.EXEC, "node.mgmc.port.exec_out", NodeDefinition.PortType.EXEC, NodeThemes.COLOR_PORT_EXEC)
            .output(NodePorts.LIST, "node.mgmc.port.args_list", NodeDefinition.PortType.LIST, NodeThemes.COLOR_PORT_LIST)
            .register(new NodeHelper.NodeHandlerAdapter() {
                @Override
                public void execute(JsonObject node, NodeContext ctx) {
                    NodeLogicRegistry.triggerExec(node, NodePorts.EXEC, ctx);
                }

                @Override
                public Object getValue(JsonObject node, String portId, NodeContext ctx) {
                    if (NodePorts.LIST.equals(portId)) {
                        List<Object> list = new ArrayList<>();
                        if (ctx.args != null) {
                            for (String arg : ctx.args) {
                                list.add(arg);
                            }
                        }
                        return list;
                    }
                    return null;
                }
            });
    }
}
