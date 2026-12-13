package de.theelri12.asmp.commands;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.LiteralCommandNode;
import de.theelri12.asmp.commands.argument_types.ASMPArgumentTypes;
import de.theelri12.asmp.commands.functions.CourtFunctions;
import de.theelri12.asmp.fractions.Fraction;
import de.theelri12.asmp.fractions.functions.FractionFunctions;
import de.theelri12.asmp.main.ASMP;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ASMPCommand {

    public static LiteralCommandNode<CommandSourceStack> create() {
        return Commands.literal("asmp")
                .requires(ctx -> ctx.getSender().hasPermission("asmp.cmd"))

                .then(Commands.literal("reload")
                        .requires(ctx -> ctx.getSender().hasPermission("asmp.cmd.reload"))
                        .executes(ASMPCommand::reload)
                )
                .then(Commands.literal("fake-leave")
                        .requires(ctx -> ctx.getSender() instanceof Player && ctx.getSender().hasPermission("asmp.cmd.fake-leave"))
                        .executes(ASMPCommand::fakeLeave)
                )
                .then(Commands.literal("fake-join")
                        .requires(ctx -> ctx.getSender() instanceof Player && ctx.getSender().hasPermission("asmp.cmd.fake-join"))
                        .executes(ASMPCommand::fakeJoin)
                )
                .then(Commands.literal("fraction")
                        .requires(ctx -> ctx.getSender() instanceof Player && ctx.getSender().hasPermission("asmp.cmd.fraction"))
                        .then(Commands.literal("add-player")
                                .requires(ctx -> ctx.getSender() instanceof Player && ctx.getSender().hasPermission("asmp.cmd.fraction.add-player"))
                                .then(Commands.argument("target", ArgumentTypes.player())
                                        .then(Commands.argument("fraction", ASMPArgumentTypes.fraction())
                                                .executes(ASMPCommand::addPlayerToFraction))
                                )
                        )
                        .then(Commands.literal("remove-player")
                                .requires(ctx -> ctx.getSender() instanceof Player && ctx.getSender().hasPermission("asmp.cmd.fraction.add-player"))
                                .then(Commands.argument("target", ArgumentTypes.player())
                                        .executes(ASMPCommand::removePlayerFromFraction)
                                )
                        )
                        .then(Commands.literal("send-fraction-dialog")
                                .requires(ctx -> ctx.getSender() instanceof Player && ctx.getSender().hasPermission("asmp.cmd.fraction.send-dialog"))
                                .then(Commands.argument("target", ArgumentTypes.player())
                                        .executes(ASMPCommand::sendFractionDialog)
                                )
                        )
                )
                .then(Commands.literal("court")
                        .requires(ctx -> ctx.getSender().hasPermission("asmp.cmd.court"))
                        .then(Commands.literal("prison")
                                .requires(ctx -> ctx.getSender().hasPermission("asmp.cmd.court.prison"))
                                .then(Commands.literal("send")
                                        .then(Commands.argument("target", ArgumentTypes.player())
                                                .requires(ctx -> ctx.getSender().hasPermission("asmp.cmd.court.prison.send"))
                                                .executes(CourtFunctions::sendPlayerToPrison)
                                        )
                                )
                                .then(Commands.literal("remove")
                                        .then(Commands.argument("target", ArgumentTypes.player())
                                                .requires(ctx -> ctx.getSender().hasPermission("asmp.cmd.court.prison.remove"))
                                                .executes(CourtFunctions::removePlayerFromPrison)
                                        )
                                )
                        )
                        .then(Commands.literal("accuse")
                                .requires(ctx -> ctx.getSender() instanceof Player player && player.hasPermission("asmp.cmd.court.accuse"))
                                .then(Commands.argument("target", ArgumentTypes.player())
                                        .executes(CourtFunctions::accusePlayer)
                                )
                        )
                )
                .build();
    }

    private static int reload(CommandContext<CommandSourceStack> ctx) {

        ASMP.reloadPlugin();
        ctx.getSource().getSender().sendMessage(MiniMessage.miniMessage().deserialize(ASMP.getPrefix() + "Das ASMP Plugin wurde neu geladen."));

        return 1;
    }

    private static int fakeJoin(CommandContext<CommandSourceStack> ctx) {
        Player player = ((Player) ctx.getSource().getSender());

        String resolvedPlaceholders = PlaceholderAPI.setPlaceholders(player, "%vault_prefix%%player_name%%vault_suffix%");
        Bukkit.getServer().sendMessage(MiniMessage.miniMessage().deserialize("<gray>[<green>+<gray>] " + resolvedPlaceholders));
        return 1;
    }

    private static int fakeLeave(CommandContext<CommandSourceStack> ctx) {
        Player player = ((Player) ctx.getSource().getSender());

        String resolvedPlaceholders = PlaceholderAPI.setPlaceholders(player, "%vault_prefix%%player_name%%vault_suffix%");
        Bukkit.getServer().sendMessage(MiniMessage.miniMessage().deserialize("<gray>[<red>-<gray>] " + resolvedPlaceholders));
        return 1;
    }

    private static int addPlayerToFraction(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        Player target = ctx.getArgument("target", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource()).getFirst();
        Player sender = ((Player) ctx.getSource().getSender());
        Fraction newFraction = ctx.getArgument("fraction", Fraction.class);

        FractionFunctions.setPlayerFraction(target, newFraction);

        sender.sendMessage(MiniMessage.miniMessage().deserialize(ASMP.getPrefix() + "Die Fraktion von <gold>" + target.getName() + "</gold> wurde erfolgreich zu " + newFraction.getName() + " geändert."));
        target.sendMessage(MiniMessage.miniMessage().deserialize(ASMP.getPrefix() + "Deine Fraktion wurde von einem Server Operator zu " + newFraction.getName() + " geändert."));

        return 1;
    }

    private static int removePlayerFromFraction(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        Player target = ctx.getArgument("target", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource()).getFirst();
        Player sender = ((Player) ctx.getSource().getSender());

        FractionFunctions.removePlayerFromFraction(target);

        sender.sendMessage(MiniMessage.miniMessage().deserialize(ASMP.getPrefix() + "Die Fraktion von <gold>" + target.getName() + "</gold> wurde erfolgreich zurück gesetzt."));
        target.sendMessage(MiniMessage.miniMessage().deserialize(ASMP.getPrefix() + "Deine Fraktion wurde von einem Server Operator zurück gesetzt."));

        return 1;
    }

    private static int sendFractionDialog(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        Player target = ctx.getArgument("target", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource()).getFirst();
        Player sender = ((Player) ctx.getSource().getSender());

        FractionFunctions.sendFractionDialog(target);

        sender.sendMessage(MiniMessage.miniMessage().deserialize(ASMP.getPrefix() + "Du hast den Fraktions Dialog erfolgreich an " + target.getName() + " gesendet."));
        return 1;
    }
}
