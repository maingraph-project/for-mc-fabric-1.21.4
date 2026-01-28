package ltd.opens.mg.mc.core.registry;

import ltd.opens.mg.mc.MaingraphforMC;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import ltd.opens.mg.mc.core.blueprint.inventory.BlueprintWorkbenchMenu;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import java.util.List;

public class MGMCRegistries {

    // 存储蓝图路径列表的组件
    public static final DataComponentType<List<String>> BLUEPRINT_SCRIPTS = DataComponentType.<List<String>>builder()
            .persistent(Codec.STRING.listOf())
            .networkSynchronized(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()))
            .build();

    // 蓝图工作台菜单类型
    public static final MenuType<BlueprintWorkbenchMenu> BLUEPRINT_WORKBENCH_MENU = new MenuType<>(BlueprintWorkbenchMenu::new, FeatureFlags.DEFAULT_FLAGS);

    public static void register() {
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, ResourceLocation.fromNamespaceAndPath(MaingraphforMC.MODID, "scripts"), BLUEPRINT_SCRIPTS);
        Registry.register(BuiltInRegistries.MENU, ResourceLocation.fromNamespaceAndPath(MaingraphforMC.MODID, "blueprint_workbench"), BLUEPRINT_WORKBENCH_MENU);
    }
}
