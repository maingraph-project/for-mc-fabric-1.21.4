package ltd.opens.mg.mc;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;

import ltd.opens.mg.mc.core.blueprint.BlueprintManager;
import ltd.opens.mg.mc.core.blueprint.EntityVariableManager;
import ltd.opens.mg.mc.core.blueprint.GlobalVariableManager;
import ltd.opens.mg.mc.core.blueprint.routing.BlueprintRouter;
import ltd.opens.mg.mc.network.MGMCNetwork;
import ltd.opens.mg.mc.core.registry.MGMCRegistries;

public class MaingraphforMC implements ModInitializer {
    public static final String MODID = "mgmc";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static BlueprintManager serverManager;
    private static GlobalVariableManager globalVariableManager;
    private static EntityVariableManager entityVariableManager;
    private static BlueprintRouter clientRouter;

    @Override
    public void onInitialize() {
        Config.load();
        MGMCRegistries.register();
        MGMCNetwork.register();
        ltd.opens.mg.mc.core.blueprint.events.fabric.MGMCFabricEventListener.register();
        
        ltd.opens.mg.mc.core.blueprint.NodeInitializer.init();
        ltd.opens.mg.mc.core.blueprint.engine.TickScheduler.init();
        ltd.opens.mg.mc.core.blueprint.EventDispatcher.init();
        
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            ltd.opens.mg.mc.command.MGMCCommand.register(dispatcher);
        });
        
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            serverManager = new BlueprintManager();
            serverManager.getRouter().load(server.overworld());
            
            globalVariableManager = new GlobalVariableManager();
            globalVariableManager.load(server.overworld());
            
            entityVariableManager = new EntityVariableManager();
            entityVariableManager.load(server.overworld());
            
            LOGGER.info("MGMC: Blueprint manager, global and entity variables initialized for world.");
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (serverManager != null) {
                serverManager.clearCaches();
            }
            if (globalVariableManager != null) {
                globalVariableManager.save();
                globalVariableManager.clear();
            }
            if (entityVariableManager != null) {
                entityVariableManager.save();
                entityVariableManager.clear();
            }
            ltd.opens.mg.mc.core.blueprint.engine.BlueprintEngine.clearCaches();
            ltd.opens.mg.mc.core.blueprint.EventDispatcher.clear();
            
            serverManager = null;
            globalVariableManager = null;
            entityVariableManager = null;
        });

        if (FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.CLIENT) {
            clientRouter = new BlueprintRouter();
        }

        LOGGER.info("Maingraph for MC initialized.");
    }

    public static BlueprintRouter getClientRouter() {
        return clientRouter;
    }

    public static BlueprintManager getServerManager() {
        return serverManager;
    }

    public static GlobalVariableManager getGlobalVariableManager() {
        return globalVariableManager;
    }

    public static EntityVariableManager getEntityVariableManager() {
        return entityVariableManager;
    }
}
