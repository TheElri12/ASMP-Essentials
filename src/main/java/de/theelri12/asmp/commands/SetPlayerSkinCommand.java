package de.theelri12.asmp.commands;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.LiteralCommandNode;
import de.theelri12.asmp.main.ASMP;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.profile.PlayerTextures;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

public class SetPlayerSkinCommand {

    public static LiteralCommandNode<CommandSourceStack> create() {
        return Commands.literal("edit-player")
                .requires( ctx -> ctx.getSender() instanceof Player player && player.hasPermission("asmp.cmd.edit-player"))
                .then(Commands.argument("target", ArgumentTypes.player())
                        .then(Commands.literal("remove-skin")
                                .executes(SetPlayerSkinCommand::removePlayerSkin)
                        )
                        .then(Commands.literal("copy-skin")
                                .then(Commands.argument("copy-cape", BoolArgumentType.bool())
                                        .then(Commands.argument("player-to-copy-from", ArgumentTypes.player())
                                                .executes(SetPlayerSkinCommand::copyPlayerSkin)
                                        )
                                )
                        )
                )
                .build();
    }

    private static int removePlayerSkin(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("target", PlayerSelectorArgumentResolver.class);
        Player target = targetResolver.resolve(ctx.getSource()).getFirst();

        PlayerProfile targetProfile = target.getPlayerProfile();
        targetProfile.getTextures().clear();
        targetProfile.removeProperty("textures");
        target.setPlayerProfile(targetProfile);

        for (Player other : Bukkit.getOnlinePlayers()) {
            if (other.equals(target)) continue;
            other.hidePlayer(ASMP.getPlugin(), target);
        }
        Bukkit.getScheduler().runTaskLater(ASMP.getPlugin(), () -> {
            for (Player other : Bukkit.getOnlinePlayers()) {
                if (other.equals(target)) continue;
                other.showPlayer(ASMP.getPlugin(), target);
            }
        }, 1L);

        return 1;
    }

    private static int copyPlayerSkin(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        List<Player> targets = ctx.getArgument("target", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource());
        List<Player> sources = ctx.getArgument("player-to-copy-from", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource());
        if (targets.isEmpty() || sources.isEmpty()) return 0;

        Player target = targets.getFirst();
        Player source = sources.getFirst();
        boolean copyCape = ctx.getArgument("copy-cape", Boolean.class);

        ProfileProperty textures = source.getPlayerProfile().getProperties().stream()
                .filter(p -> p.getName().equals("textures"))
                .findFirst()
                .orElse(null);

        if (textures == null) {
            ctx.getSource().getSender().sendMessage("Quelle hat keine textures-Property!");
            return 0;
        }

        String value = textures.getValue();
        String signature = textures.getSignature(); // kann null sein

        if (!copyCape) {
            // Cape aus dem Base64-JSON entfernen (Signatur ist dann ungültig -> weglassen)
            JsonObject json = JsonParser.parseString(
                    new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8)).getAsJsonObject();
            json.getAsJsonObject("textures").remove("CAPE");
            value = Base64.getEncoder().encodeToString(json.toString().getBytes(StandardCharsets.UTF_8));
            signature = null;
        }

        PlayerProfile profile = target.getPlayerProfile();
        profile.setProperty(signature != null
                ? new ProfileProperty("textures", value, signature)
                : new ProfileProperty("textures", value));
        target.setPlayerProfile(profile);

        for (Player other : Bukkit.getOnlinePlayers()) {
            if (!other.equals(target)) other.hidePlayer(ASMP.getPlugin(), target);
        }
        Bukkit.getScheduler().runTaskLater(ASMP.getPlugin(), () -> {
            for (Player other : Bukkit.getOnlinePlayers()) {
                if (!other.equals(target)) other.showPlayer(ASMP.getPlugin(), target);
            }
        }, 5L);

        return 1;
    }
}
