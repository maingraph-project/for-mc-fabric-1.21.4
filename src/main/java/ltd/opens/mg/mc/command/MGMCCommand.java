package ltd.opens.mg.mc.command;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import ltd.opens.mg.mc.MaingraphforMC;
import ltd.opens.mg.mc.network.payloads.OpenEditorPayload;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import com.mojang.brigadier.arguments.StringArgumentType;
import ltd.opens.mg.mc.core.blueprint.BlueprintManager;
import ltd.opens.mg.mc.core.blueprint.engine.BlueprintEngine;
import ltd.opens.mg.mc.core.blueprint.engine.NodeContext;
import net.minecraft.server.level.ServerLevel;
import java.util.ArrayList;
import java.util.List;

public class MGMCCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("mgmc")
            .requires(source -> source.hasPermission(2))
            .then(Commands.literal("editor")
                .executes(MGMCCommand::openEditor))
            .then(Commands.literal("log")
                .executes(MGMCCommand::showLog))
            .then(Commands.literal("reload")
                .executes(MGMCCommand::reloadBlueprints))
        );

        // Register /mgrun as a top-level command
        dispatcher.register(Commands.literal("mgrun")
            .requires(source -> source.hasPermission(2))
            .then(Commands.argument("blueprint", StringArgumentType.string())
                .then(Commands.argument("event", StringArgumentType.string())
                    .executes(context -> runBlueprint(context, new String[0]))
                    .then(Commands.argument("args", StringArgumentType.greedyString())
                        .executes(context -> {
                            String argsStr = StringArgumentType.getString(context, "args").trim();
                            String[] args = argsStr.isEmpty() ? new String[0] : argsStr.split("\\s+");
                            return runBlueprint(context, args);
                        }))
                )
            )
        );
    }

    private static int runBlueprint(CommandContext<CommandSourceStack> context, String[] args) {
        String blueprintName = StringArgumentType.getString(context, "blueprint");
        String eventName = StringArgumentType.getString(context, "event");
        CommandSourceStack source = context.getSource();

        BlueprintManager manager = MaingraphforMC.getServerManager();
        if (manager == null) {
            source.sendFailure(Component.literal("Server manager not initialized."));
            return 0;
        }

        var blueprint = manager.getBlueprint(source.getServer(), blueprintName);
        if (blueprint == null) {
            source.sendFailure(Component.literal("Blueprint not found: " + blueprintName));
            return 0;
        }

        ServerLevel level = source.getLevel();
        NodeContext.Builder builder = new NodeContext.Builder(level)
            .blueprintName(blueprintName)
            .eventName(eventName)
            .args(args);

        if (source.getEntity() != null) {
            builder.triggerEntity(source.getEntity())
                   .triggerUuid(source.getEntity().getUUID().toString())
                   .triggerName(source.getEntity().getName().getString())
                   .triggerX(source.getPosition().x)
                   .triggerY(source.getPosition().y)
                   .triggerZ(source.getPosition().z);
        } else {
            builder.triggerX(source.getPosition().x)
                   .triggerY(source.getPosition().y)
                   .triggerZ(source.getPosition().z);
        }

        BlueprintEngine.execute(level, blueprint, "on_mgrun", builder);
        source.sendSystemMessage(Component.literal("Triggered blueprint: " + blueprintName + " with event: " + eventName));
        return 1;
    }

    private static int openEditor(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        if (source.getEntity() instanceof ServerPlayer player) {
            ServerPlayNetworking.send(player, new OpenEditorPayload());
            return 1;
        } else {
            source.sendFailure(Component.literal("Only players can use this command."));
            return 0;
        }
    }

    private static int showLog(CommandContext<CommandSourceStack> context) {
        var manager = MaingraphforMC.getServerManager();
        if (manager == null) {
            context.getSource().sendFailure(Component.literal("Server manager not initialized."));
            return 0;
        }

        var logs = manager.getLogs();
        if (logs.isEmpty()) {
            context.getSource().sendSystemMessage(Component.literal("No recent logs."));
            return 1;
        }

        context.getSource().sendSystemMessage(Component.literal("--- MGMC Recent Logs ---"));
        for (int i = Math.min(logs.size(), 10) - 1; i >= 0; i--) {
            var entry = logs.get(i);
            context.getSource().sendSystemMessage(Component.literal(
                String.format("[%s] [%s] %s: %s", 
                    entry.level(), 
                    entry.blueprintName(), 
                    entry.nodeId(), 
                    entry.message())
            ));
        }
        return 1;
    }

    private static int reloadBlueprints(CommandContext<CommandSourceStack> context) {
        var manager = MaingraphforMC.getServerManager();
        if (manager == null) {
            context.getSource().sendFailure(Component.literal("Server manager not initialized."));
            return 0;
        }

        manager.clearCaches();
        context.getSource().sendSystemMessage(Component.literal("MGMC Blueprints and caches reloaded."));
        return 1;
    }
}
