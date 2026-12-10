package de.theelri12.asmp.main;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ConfigManager {

    public static final String PRISON_INVS_CONFIG = "prison_invs.yml";
    public static final String MESSAGES_CONFIG = "messages.yml";


    private final JavaPlugin plugin;
    private final HashMap<String, File> fileHashMap = new HashMap<String, File>();
    private final HashMap<String, YamlConfiguration> configHashMap = new HashMap<String, YamlConfiguration>();

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void setup() {
        List<String> configs = new ArrayList<>();
        configs.add(PRISON_INVS_CONFIG);
        configs.add(MESSAGES_CONFIG);

        for (String configFileName : configs) {
            File file = new File(plugin.getDataFolder(), configFileName);
            plugin.saveResource(configFileName, false);
            if (!file.exists()) {
                try {
                    plugin.getDataFolder().mkdirs();
                    file.createNewFile();
                } catch (IOException e) {
                    plugin.getLogger().severe("Konnte " + configFileName +" nicht erstellen: " + e.getMessage());
                }
            }
            fileHashMap.put(configFileName, file);
            configHashMap.put(configFileName, YamlConfiguration.loadConfiguration(file));
        }
    }

    public YamlConfiguration get(String config) {
        return configHashMap.get(config);
    }

    public void save(String config) {
        try {
            configHashMap.get(config).save(fileHashMap.get(config));
        } catch (IOException e) {
            plugin.getLogger().severe("Couldn't save " + config +" : " + e.getMessage());
        }
    }
}
