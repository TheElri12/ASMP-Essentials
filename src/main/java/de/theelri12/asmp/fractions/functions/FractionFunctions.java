package de.theelri12.asmp.fractions.functions;

import de.theelri12.asmp.fractions.Fraction;
import de.theelri12.asmp.hooks.LuckPermsHook;
import de.theelri12.asmp.main.ASMP;
import de.theelri12.asmp.main.Database;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class FractionFunctions {

    public static void sendFractionDialog(Player player) {
        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(Component.text("Fraktions Menü"))
                        .canCloseWithEscape(false)
                        .body(List.of(
                                DialogBody.plainMessage(MiniMessage.miniMessage().deserialize("<gold>Wähle deine Fraktion!</gold><br>Du kannst deine Fraktion später auch wieder ändern."))
                        ))
                        .build())
                .type(DialogType.multiAction(List.of(
                        ActionButton.create(
                                Component.text("Grün", NamedTextColor.GREEN),
                                null, 100,
                                DialogAction.customClick(
                                        (view, audience) -> {
                                            Bukkit.getServer().sendActionBar(MiniMessage.miniMessage().deserialize("<gold><b>" + player.getName() + "</b> hat die Fraktion zu <b>" + Fraction.GREEN.getName() + "</b> geändert</gold>"));
                                            setPlayerFraction(player, Fraction.GREEN);
                                            },
                                        ClickCallback.Options.builder().build()
                                )
                        ),
                        ActionButton.create(
                                Component.text("Rot", NamedTextColor.RED),
                                null, 100,
                                DialogAction.customClick(
                                        (view, audience) -> {
                                            Bukkit.getServer().sendActionBar(MiniMessage.miniMessage().deserialize("<gold><b>" + player.getName() + "</b> hat die Fraktion zu <b>" + Fraction.RED.getName() + "</b> geändert</gold>"));
                                            setPlayerFraction(player, Fraction.RED);
                                        },
                                        ClickCallback.Options.builder().build()
                                )
                        ),
                        ActionButton.create(
                                Component.text("Blau", NamedTextColor.BLUE),
                                null, 100,
                                DialogAction.customClick(
                                        (view, audience) -> {
                                            Bukkit.getServer().sendActionBar(MiniMessage.miniMessage().deserialize("<gold><b>" + player.getName() + "</b> hat die Fraktion zu <b>" + Fraction.BLUE.getName() + "</b> geändert</gold>"));
                                            setPlayerFraction(player, Fraction.BLUE);
                                        },
                                        ClickCallback.Options.builder().build()
                                )
                        ),
                        ActionButton.create(
                                Component.text("Gelb", NamedTextColor.YELLOW),
                                null, 100,
                                DialogAction.customClick(
                                        (view, audience) -> {
                                            Bukkit.getServer().sendActionBar(MiniMessage.miniMessage().deserialize("<gold><b>" + player.getName() + "</b> hat die Fraktion zu <b>" + Fraction.YELLOW.getName() + "</b> geändert</gold>"));
                                            setPlayerFraction(player, Fraction.YELLOW);
                                        },
                                        ClickCallback.Options.builder().build()
                                )
                        )
                ), null, 2))
        );
        player.showDialog(dialog);
    }

    public static void setPlayerFraction(Player target, Fraction newFraction) { //sets a players fraction and handles the Clan
        Database database = ASMP.getDatabase();
        UUID targetUUID = target.getUniqueId();
        UUID clanID = database.getPlayerClan(targetUUID);

        if (database.getPlayerFraction(target.getUniqueId()) == newFraction) return;
        if (clanID != null) {
            if (targetUUID.equals(database.getClanAdmin(clanID))) {

                LuckPermsHook.changeClanGroupFraction(clanID.toString(), newFraction).join();
                database.setClanFraction(clanID, newFraction);

                for (UUID uuid : database.getClanMembers(clanID)) {
                    if (!uuid.equals(targetUUID)) {
                        LuckPermsHook.removeParentGroup(uuid, clanID.toString()).join();
                        database.removePlayerFromClan(uuid);
                        Player affectedPlayer = Bukkit.getPlayer(uuid);
                        if (affectedPlayer != null) {
                            affectedPlayer.sendMessage(MiniMessage.miniMessage().deserialize(ASMP.getPrefix() + "Die Fraktion des Clans in dem du warst wurde zu " + newFraction.getName() + " geändert, wodurch du aus dem Clan entfernt wurdest."));
                        }
                    }
                }

            } else {
                LuckPermsHook.removeParentGroup(targetUUID, clanID.toString());
                database.removePlayerFromClan(targetUUID);
            }
        }
        if (database.getPlayerFraction(targetUUID) != null) {
            Fraction currentFraction = database.getPlayerFraction(targetUUID);
            LuckPermsHook.removeParentGroup(targetUUID, currentFraction.getLPGroupName()).join();
            database.removePlayerFromFraction(targetUUID);
        }

        LuckPermsHook.addParentGroup(targetUUID, newFraction.getLPGroupName()).join();
        database.setPlayerFraction(targetUUID, newFraction);
    }

    public static void removePlayerFromFraction(Player target) {
        UUID targetUUID = target.getUniqueId();
        Database database = ASMP.getDatabase();
        UUID clanID = database.getPlayerClan(targetUUID);

        if (clanID != null) {
            if (targetUUID.equals(database.getClanAdmin(clanID))) {
                for (UUID uuid : database.getClanMembers(clanID)) {
                    LuckPermsHook.removeParentGroup(uuid, clanID.toString()).join();
                    database.removePlayerFromClan(uuid);

                    Player affectedPlayer = Bukkit.getPlayer(uuid);
                    if (affectedPlayer != null) {
                        affectedPlayer.sendMessage(MiniMessage.miniMessage().deserialize(
                                ASMP.getPrefix() + "Der Clan in dem du warst wurde gelöscht, da der Admin des Clans in keiner Fraktion mehr ist."
                        ));
                    }
                }
                database.removeClan(clanID);
            } else {
                LuckPermsHook.removeParentGroup(targetUUID, clanID.toString()).join();
                database.removePlayerFromClan(targetUUID);
            }
        }

        Fraction fraction = database.getPlayerFraction(targetUUID);
        if (fraction != null) {
            LuckPermsHook.removeParentGroup(targetUUID, fraction.getLPGroupName()).join();
            database.removePlayerFromFraction(targetUUID);
        }
    }

}
