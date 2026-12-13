package de.theelri12.asmp.main;

import de.theelri12.asmp.commands.*;
import de.theelri12.asmp.hooks.VaultHook;
import de.theelri12.asmp.listener.DeathListener;
import de.theelri12.asmp.listener.JoinListener;
import de.theelri12.asmp.listener.LeaveListener;
import de.theelri12.asmp.listener.TotemPopListener;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.ParsingException;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public class ASMP extends JavaPlugin {

    private static ASMP plugin;

    private static ConfigManager configManager;

    private static Database database;

    @Override
    public void onEnable() {
        plugin = this;

        database = new Database(this);

        try {
            database.connect();
            database.createTables();
        } catch (SQLException e) {
            plugin.getLogger().warning("Datenbank konnte nicht gestartet werden: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
        }

        saveDefaultConfig();
        saveConfig();

        configManager = new ConfigManager(this);
        configManager.setup();

        VaultHook.setupEconomy(this);

        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new LeaveListener(), this);
        pluginManager.registerEvents(new JoinListener(), this);
        pluginManager.registerEvents(new DeathListener(), this);
        pluginManager.registerEvents(new TotemPopListener(), this);


        //Commands
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands -> {
            Commands registrar = commands.registrar();
            registrar.register(ContinueCommand.create(), "Teleportiert dich zu deiner letzten Logout Position", List.of("c", "back", "weiter", "b"));
            registrar.register(DepositCommand.create(), "Zahlt Shards auf dein Konto ein", List.of("d", "dep"));
            registrar.register(WithdrawCommand.create(), "Zahlt Shards aus", List.of("w", "with", "draw"));
            registrar.register(ASMPCommand.create());
            registrar.register(SetItemModelCommands.create());
            registrar.register(SetPlayerSkinCommand.create(), "Ändert den Skin und das Cape eines Spielers");
            registrar.register(ClanCommand.create(), "Managed den Clan eines Spielers");
        });


    }

    @Override
    public void onDisable() {
        if (database != null) database.close();
    }

    public static void reloadPlugin() {
        plugin.reloadConfig();
    }

    public static ASMP getPlugin() {
        return plugin;
    }

    public static String getPrefix() {
        return getPlugin().getConfig().getString("prefix", "[ASMP] ");
    }
    public static Location getLocation(String locationName) {
        Location location = ASMP.getPlugin().getConfig().getLocation("locations." + locationName);
        return Objects.requireNonNullElseGet(location, () -> new Location(Bukkit.getWorld("world"), -144.5d, 197.0d, -293.5d, 90L, 0L));
    }

    public static ConfigManager getConfigManager() {
        return configManager;
    }

    public static Database getDatabase() {
         return database;
    }

    public static void sendMiniMessage(Player player, String message) {
        player.sendMessage(MiniMessage.miniMessage().deserialize(ASMP.getPrefix() + message));
    }

    public static void sendErrorMiniMessage(Player player, String message) {
        player.sendMessage(MiniMessage.miniMessage().deserialize(ASMP.getPrefix() + "<red>" + message));
    }

    public static void sendWarning(String message) {
        ASMP.getPlugin().getLogger().warning(message);
    }

    public static boolean isValidMiniMessage(String textToValidate) {
        MiniMessage componentBuilder = MiniMessage.builder().strict(true).build();
        try {
            Component deserialized = componentBuilder.deserialize(textToValidate);
            String plain = PlainTextComponentSerializer.plainText().serialize(deserialized);
            return !Pattern.compile("<[^<>]+>").matcher(plain).find();
        } catch (ParsingException e) {
            return false;
        }
    }

    public static String getMessage(String messageID) {
        YamlConfiguration messages = configManager.get(ConfigManager.MESSAGES_CONFIG);
        return messages.getString("messages." + messageID);
    }

}
