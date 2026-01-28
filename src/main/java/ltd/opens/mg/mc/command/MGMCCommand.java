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
