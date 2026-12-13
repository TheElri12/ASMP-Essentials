package de.theelri12.asmp.commands;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import de.theelri12.asmp.commands.argument_types.ASMPArgumentTypes;
import de.theelri12.asmp.commands.functions.ClanFunctions;
import de.theelri12.asmp.main.ASMP;
import de.theelri12.asmp.main.Database;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ClanCommand {

    public static LiteralCommandNode<CommandSourceStack> create() {
        return Commands.literal("clan")
                .requires( ctx -> ctx.getSender() instanceof Player player && player.hasPermission("asmp.cmd.clan"))
                .then(Commands.literal("invite")
                        .then(Commands.argument("target", ArgumentTypes.player())
                                .suggests((ctx, builder) -> {
                                    Bukkit.getOnlinePlayers().stream()
                                            .map(Player::getName)
                                            .filter(name -> name.toLowerCase().startsWith(builder.getRemainingLowerCase()))
                                            .forEach(builder::suggest);
                                    return builder.buildFuture();
                                })
                                .executes(ClanFunctions::invitePlayer)
                        )
                )
                .then(Commands.literal("remove")
                        .then(Commands.argument("target", ArgumentTypes.player())
                                .suggests( (ctx, builder) -> {
                                    Database database = ASMP.getDatabase();

                                    database.getClanMembers(database.getPlayerClan(((Player) ctx.getSource().getSender()).getUniqueId()))
                                            .stream()
                                            .map(Bukkit::getPlayer).filter(Objects::nonNull)
                                            .map(Player::getName)
                                            .forEach(builder::suggest);
                                    return builder.buildFuture();
                                })
                                .executes(ClanFunctions::removePlayer)
                        )
                )
                .then(Commands.literal("create")
                        .then(Commands.argument("first-color", StringArgumentType.string())
                                .suggests( (ctx, builder) -> {
                                    List.of(
                                            "black",
                                            "dark_gray",
                                            "gray",
                                            "white",
                                            "yellow",
                                            "gold",
                                            "red",
                                            "dark_red",
                                            "green",
                                            "dark_green",
                                            "aqua",
                                            "dark_aqua",
                                            "blue",
                                            "dark_blue",
                                            "light_purple",
                                            "dark_purple",
                                            "'#11FF00'"
                                    ).forEach(builder::suggest);
                                    return builder.buildFuture();
                                })
                                .then(Commands.argument("second-color", StringArgumentType.string())
                                        .suggests( (ctx, builder) -> {
                                            List.of(
                                                    "black",
                                                    "dark_gray",
                                                    "gray",
                                                    "white",
                                                    "yellow",
                                                    "gold",
                                                    "red",
                                                    "dark_red",
                                                    "green",
                                                    "dark_green",
                                                    "aqua",
                                                    "dark_aqua",
                                                    "blue",
                                                    "dark_blue",
                                                    "light_purple",
                                                    "dark_purple",
                                                    "'#11FF00'"
                                            ).forEach(builder::suggest);
                                            return builder.buildFuture();
                                        })
                                        .then(Commands.argument("clan-name", StringArgumentType.greedyString())
                                                .executes(ClanFunctions::createClan)
                                        )
                                )
                        )
                )
                .then(Commands.literal("delete")
                        .executes(ClanFunctions::deleteClan)
                )
                .then(Commands.literal("rename")
                        .then(Commands.argument("first-color", StringArgumentType.string())
                                .suggests( (ctx, builder) -> {
                                    List<String> colors = List.of(
                                            "black",
                                            "dark_gray",
                                            "gray",
                                            "white",
                                            "yellow",
                                            "gold",
                                            "red",
                                            "dark_red",
                                            "green",
                                            "dark_green",
                                            "aqua",
                                            "dark_aqua",
                                            "blue",
                                            "dark_blue",
                                            "light_purple",
                                            "dark_purple",
                                            "'#11FF00'"
                                    );
                                    for (String currentColor : colors) {
                                        builder.suggest(currentColor);
                                    }
                                    return builder.buildFuture();
                                })
                                .then(Commands.argument("second-color", StringArgumentType.string())
                                        .suggests( (ctx, builder) -> {
                                            List<String> colors = List.of(
                                                    "black",
                                                    "dark_gray",
                                                    "gray",
                                                    "white",
                                                    "yellow",
                                                    "gold",
                                                    "red",
                                                    "dark_red",
                                                    "green",
                                                    "dark_green",
                                                    "aqua",
                                                    "dark_aqua",
                                                    "blue",
                                                    "dark_blue",
                                                    "light_purple",
                                                    "dark_purple",
                                                    "#11FF00"
                                            );
                                            for (String currentColor : colors) {
                                                builder.suggest(currentColor);
                                            }
                                            return builder.buildFuture();
                                        })
                                        .then(Commands.argument("clan-name", StringArgumentType.greedyString())
                                                .executes(ClanFunctions::renameClan)
                                        )
                                )
                        )
                )
                .then(Commands.literal("accept-invite")
                        .executes(ClanFunctions::acceptInvite)
                )
                .then(Commands.literal("deny-invite")
                        .executes(ClanFunctions::denyInvite)
                )
                .then(Commands.literal("leave")
                        .executes(ClanFunctions::leaveClan)
                )
                .build();
    }

}
