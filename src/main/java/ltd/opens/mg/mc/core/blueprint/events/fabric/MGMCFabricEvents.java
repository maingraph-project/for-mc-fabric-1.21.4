package ltd.opens.mg.mc.core.blueprint.events.fabric;

import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fabric 平台特定的事件封装类。
 */
public class MGMCFabricEvents {

    public record BreakBlock(Player player, Level level, BlockPos pos, BlockState state) {}
    
    public record PlaceBlock(Entity entity, Level level, BlockPos pos, BlockState state) {}
    
    public record InteractBlock(Player player, Level level, BlockPos pos, BlockState state) {}
    
    public record PlayerJoin(Player player) {}
    
    public record PlayerDeath(LivingEntity entity, DamageSource source) {}
    
    public record PlayerRespawn(Player player) {}
    
    public record PlayerHurt(LivingEntity entity, DamageSource source, float amount) {}
    
    public record UseItem(Player player, Level level, ItemStack stack) {}
    
    public record PlayerAttack(Player player, Entity target) {}
    
    public record EntityDeath(LivingEntity entity, DamageSource source) {}
    
    public record EntityHurt(LivingEntity entity, DamageSource source, float amount) {}
    
    public record EntitySpawn(Entity entity, Level level) {}
    
    public record ItemPickup(Player player, ItemEntity itemEntity) {}
    
    public record LeftClickBlock(Player player, Level level, BlockPos pos) {}
    
    public record PlayerTick(Player player) {}
    
    public record PlayerLeave(Player player) {}
}
