package ltd.opens.mg.mc.core.blueprint.events.fabric;

import ltd.opens.mg.mc.core.blueprint.EventDispatcher;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

/**
 * Fabric 平台事件监听器实现。
 * 将 Fabric API 的原生事件转换为 MGMCFabricEvents 并通过 EventDispatcher 分发。
 */
public class MGMCFabricEventListener {

    public static void register() {
        // 破坏方块
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, entity) -> {
            EventDispatcher.handleEvent(new MGMCFabricEvents.BreakBlock(player, level, pos, state));
        });

        // 交互方块（右键）
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (hand == InteractionHand.MAIN_HAND) {
                EventDispatcher.handleEvent(new MGMCFabricEvents.InteractBlock(player, level, hitResult.getBlockPos(), level.getBlockState(hitResult.getBlockPos())));
            }
            return InteractionResult.PASS;
        });

        // 左键方块（攻击方块）
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (hand == InteractionHand.MAIN_HAND) {
                EventDispatcher.handleEvent(new MGMCFabricEvents.LeftClickBlock(player, level, pos));
            }
            return InteractionResult.PASS;
        });

        // 玩家加入
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            EventDispatcher.handleEvent(new MGMCFabricEvents.PlayerJoin(handler.player));
        });

        // 玩家离开
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            EventDispatcher.handleEvent(new MGMCFabricEvents.PlayerLeave(handler.player));
        });

        // 玩家/实体死亡
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof Player p) {
                EventDispatcher.handleEvent(new MGMCFabricEvents.PlayerDeath(p, source));
            }
            EventDispatcher.handleEvent(new MGMCFabricEvents.EntityDeath(entity, source));
        });

        // 玩家重生
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            EventDispatcher.handleEvent(new MGMCFabricEvents.PlayerRespawn(newPlayer));
        });

        // 玩家/实体受伤
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof Player p) {
                EventDispatcher.handleEvent(new MGMCFabricEvents.PlayerHurt(p, source, amount));
            }
            EventDispatcher.handleEvent(new MGMCFabricEvents.EntityHurt(entity, source, amount));
            return true;
        });

        // 使用物品
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (hand == InteractionHand.MAIN_HAND) {
                EventDispatcher.handleEvent(new MGMCFabricEvents.UseItem(player, level, player.getItemInHand(hand)));
            }
            return InteractionResult.PASS;
        });

        // 玩家攻击实体
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (hand == InteractionHand.MAIN_HAND) {
                EventDispatcher.handleEvent(new MGMCFabricEvents.PlayerAttack(player, entity));
            }
            return InteractionResult.PASS;
        });

        // 实体生成
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            EventDispatcher.handleEvent(new MGMCFabricEvents.EntitySpawn(entity, level));
        });

        // 玩家 Tick (用于移动检测等)
        ServerTickEvents.START_SERVER_TICK.register(server -> {
            for (Player player : server.getPlayerList().getPlayers()) {
                EventDispatcher.handleEvent(new MGMCFabricEvents.PlayerTick(player));
            }
        });
    }
}
