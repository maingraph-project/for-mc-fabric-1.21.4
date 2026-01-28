package ltd.opens.mg.mc.core.blueprint;

import ltd.opens.mg.mc.core.blueprint.events.fabric.MGMCFabricEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 事件上下文提供者注册表
 */
public class ContextProviders {
    private static final Map<Class<?>, EventContextProvider<?>> PROVIDERS = new ConcurrentHashMap<>();

    /**
     * 注册一个新的事件上下文提供者
     */
    public static <T> void register(Class<T> eventClass, EventContextProvider<T> provider) {
        PROVIDERS.put(eventClass, provider);
    }

    /**
     * 获取指定事件的上下文提供者
     */
    @SuppressWarnings("unchecked")
    public static <T> EventContextProvider<T> getProvider(Class<T> eventClass) {
        // 首先尝试直接匹配
        EventContextProvider<T> provider = (EventContextProvider<T>) PROVIDERS.get(eventClass);
        if (provider != null) return provider;

        // 尝试匹配父类
        for (Map.Entry<Class<?>, EventContextProvider<?>> entry : PROVIDERS.entrySet()) {
            if (entry.getKey().isAssignableFrom(eventClass)) {
                return (EventContextProvider<T>) entry.getValue();
            }
        }

        // 默认兜底逻辑
        return (EventContextProvider<T>) DEFAULT_PROVIDER;
    }

    private static final EventContextProvider<Object> DEFAULT_PROVIDER = new EventContextProvider<>() {
        @Override
        public Level getLevel(Object event) {
            if (event instanceof MGMCFabricEvents.BreakBlock e) return e.level();
            if (event instanceof MGMCFabricEvents.PlaceBlock e) return e.level();
            if (event instanceof MGMCFabricEvents.InteractBlock e) return e.level();
            if (event instanceof MGMCFabricEvents.PlayerJoin e) return e.player().level();
            if (event instanceof MGMCFabricEvents.PlayerDeath e) return e.entity().level();
            if (event instanceof MGMCFabricEvents.PlayerRespawn e) return e.player().level();
            if (event instanceof MGMCFabricEvents.PlayerHurt e) return e.entity().level();
            if (event instanceof MGMCFabricEvents.UseItem e) return e.level();
            if (event instanceof MGMCFabricEvents.PlayerAttack e) return e.player().level();
            if (event instanceof MGMCFabricEvents.EntityDeath e) return e.entity().level();
            if (event instanceof MGMCFabricEvents.EntityHurt e) return e.entity().level();
            if (event instanceof MGMCFabricEvents.EntitySpawn e) return e.level();
            if (event instanceof MGMCFabricEvents.ItemPickup e) return e.player().level();
            if (event instanceof MGMCFabricEvents.LeftClickBlock e) return e.level();
            if (event instanceof MGMCFabricEvents.PlayerTick e) return e.player().level();
            return null;
        }

        @Override
        public Player getPlayer(Object event) {
            if (event instanceof MGMCFabricEvents.BreakBlock e) return e.player();
            if (event instanceof MGMCFabricEvents.PlaceBlock e) return e.entity() instanceof Player p ? p : null;
            if (event instanceof MGMCFabricEvents.InteractBlock e) return e.player();
            if (event instanceof MGMCFabricEvents.PlayerJoin e) return e.player();
            if (event instanceof MGMCFabricEvents.PlayerDeath e) return e.entity() instanceof Player p ? p : null;
            if (event instanceof MGMCFabricEvents.PlayerRespawn e) return e.player();
            if (event instanceof MGMCFabricEvents.PlayerHurt e) return e.entity() instanceof Player p ? p : null;
            if (event instanceof MGMCFabricEvents.UseItem e) return e.player();
            if (event instanceof MGMCFabricEvents.PlayerAttack e) return e.player();
            if (event instanceof MGMCFabricEvents.EntityDeath e) return e.entity() instanceof Player p ? p : null;
            if (event instanceof MGMCFabricEvents.EntityHurt e) return e.entity() instanceof Player p ? p : null;
            if (event instanceof MGMCFabricEvents.ItemPickup e) return e.player();
            if (event instanceof MGMCFabricEvents.LeftClickBlock e) return e.player();
            if (event instanceof MGMCFabricEvents.PlayerTick e) return e.player();
            return null;
        }
    };
}
