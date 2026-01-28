package ltd.opens.mg.mc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

// Config class for the mod.
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "mgmc.json");

    private static ConfigData data = new ConfigData();

    public static class ConfigData {
        public int max_recursion_depth = 10;
        public int max_node_executions = 5000;
        public boolean allow_server_run_command_node = true;
    }

    public static void load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                data = GSON.fromJson(reader, ConfigData.class);
            } catch (IOException e) {
                ltd.opens.mg.mc.MaingraphforMC.LOGGER.error("Failed to load config", e);
            }
        } else {
            save();
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(data, writer);
        } catch (IOException e) {
            ltd.opens.mg.mc.MaingraphforMC.LOGGER.error("Failed to save config", e);
        }
    }

    public static int getMaxRecursionDepth() {
        return data.max_recursion_depth;
    }

    public static int getMaxNodeExecutions() {
        return data.max_node_executions;
    }

    public static boolean isServerRunCommandNodeAllowed() {
        return data.allow_server_run_command_node;
    }
}
