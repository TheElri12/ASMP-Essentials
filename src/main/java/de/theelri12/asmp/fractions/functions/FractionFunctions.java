package de.theelri12.asmp.fractions.functions;

import de.theelri12.asmp.fractions.Fraction;
import de.theelri12.asmp.hooks.LuckPermsHook;
import de.theelri12.asmp.main.ASMP;
import de.theelri12.asmp.main.Database;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class FractionFunctions {

    public static void setPlayerFraction(Player target, Fraction newFraction) { //sets a players fraction and handles the Clan
        Database database = ASMP.getDatabase(ASMP.getPlugin());
        UUID targetUUID = target.getUniqueId();
        UUID clanID = database.getPlayerClan(targetUUID);

        if (clanID != null) {
            if (targetUUID.equals(database.getClanAdmin(clanID))) {

                LuckPermsHook.changeClanGroupFraction(clanID.toString(), newFraction).join();
                database.setClanFraction(clanID, newFraction);

                for (UUID uuid : database.getClanMembers(clanID)) {
                    if (!uuid.equals(targetUUID)) {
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
            LuckPermsHook.removeParentGroup(targetUUID, currentFraction.getLPGroupName());
        }

        LuckPermsHook.addParentGroup(targetUUID, newFraction.getLPGroupName());
        database.setPlayerFraction(targetUUID, newFraction);
    }

    public static void removePlayerFromFraction(Player target) {
        UUID targetUUID = target.getUniqueId();
        Database database = ASMP.getDatabase(ASMP.getPlugin());
        UUID clanID = database.getPlayerClan(targetUUID);

        if (clanID != null) {
            if (targetUUID.equals(database.getClanAdmin(clanID))) {
                for (UUID uuid : database.getClanMembers(clanID)) {
                    LuckPermsHook.removeParentGroup(uuid, clanID.toString());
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
                LuckPermsHook.removeParentGroup(targetUUID, clanID.toString());
                database.removePlayerFromClan(targetUUID);
            }
        }

        Fraction fraction = database.getPlayerFraction(targetUUID);
        if (fraction != null) {
            LuckPermsHook.removeParentGroup(targetUUID, fraction.getLPGroupName());
            database.removePlayerFromFraction(targetUUID);
        }
    }

}
