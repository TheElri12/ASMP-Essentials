package de.theelri12.asmp.commands.functions;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import de.theelri12.asmp.fractions.Fraction;
import de.theelri12.asmp.hooks.LuckPermsHook;
import de.theelri12.asmp.main.ASMP;
import de.theelri12.asmp.main.Database;
import de.theelri12.asmp.pdc.PDCKeys;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.ParsingException;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ClanFunctions {

    public static int createClan(CommandContext<CommandSourceStack> ctx) { //creates a new clan and adds the executer/player to the clan as the clan admin
        Player player = ((Player) ctx.getSource().getSender()); //set player to the sender
        UUID playerUUID = player.getUniqueId();
        Database database = ASMP.getDatabase(ASMP.getPlugin()); //get the ASMP Database

        if (database.getPlayerFraction(playerUUID) != null) { //check if the player is in a fraction
            if (database.getPlayerClan(playerUUID) == null) { //check if the player is already in a clan
                String clanName = ctx.getArgument("clan-name", String.class).replaceAll("[^\\p{L}0-9 ]", "").trim(); //set clanName to the string argument "clan-name" and remove non-alphanumerical characters
                UUID clanID = UUID.randomUUID(); //generate a random UUID for the LuckPerms group
                if (clanName.isEmpty()) { //if clanID is empty an error will be sent
                    ASMP.sendWarning("Player " + player.getName() + " tried to create a Clan but the name was empty.");
                    ASMP.sendErrorMiniMessage(player, ASMP.getMessage("createClan.error.invalidName"));
                    return 0;
                }
                String firstColor = ctx.getArgument("first-color", String.class); //set firstColor to the argument "first-color"
                String secondColor = ctx.getArgument("second-color", String.class); //set secondColor to the argument "second-color"

                if (!database.isClanNameTaken(clanName)) { //check if a clan with the current clanID already exists
                    String unformattedClanName;
                    if (clanName.length() <= 10) { //check if clanName is shorter than or equal to 10
                        unformattedClanName = "<b> " + "<gradient:" + firstColor + ":" + secondColor + ">" + "[" + clanName + "]</gradient></b>"; //build the unformatted clan name for names shorter than or equal to 10

                    } else if (clanName.length() <= 20) { //check if the clanName is longer than 10
                        unformattedClanName = "<b> " + "<gradient:" + firstColor + ":" + secondColor + ":" + firstColor + ":" + secondColor + ">" + "[" + clanName + "]</gradient></b>"; //build the unformatted clan name for names longer than 10

                    } else { //if clanName is longer then 20 an error will be sent
                        ASMP.sendWarning("Player " + player.getName() + " tried to create a Clan but the length of the name is more than 20 characters.");
                        ASMP.sendErrorMiniMessage(player, ASMP.getMessage("createClan.error.toLongName"));
                        return 0;
                    }

                    if (!ASMP.isValidMiniMessage(unformattedClanName)) {
                        ASMP.sendWarning("Player " + player.getName() + " tried to create a Clan but the clan name wasn'tvalid MiniMessage.");
                        ASMP.sendErrorMiniMessage(player, ASMP.getMessage("createClan.error.invalidColors"));
                        return 0;
                    }

                    Fraction playerFraction = database.getPlayerFraction(playerUUID); //set playerFraction to the players fraction saved in the Database
                    try { //try to create the clan
                        LuckPermsHook.createClanGroup(clanID.toString(), unformattedClanName, playerFraction).join(); //create the LuckPerms group
                        LuckPermsHook.setClanGroupFraction(clanID.toString(), playerFraction).join();
                        database.setClanName(clanID, clanName); //add the clan name
                        database.setClanFirstColor(clanID, firstColor);
                        database.setClanSecondColor(clanID, secondColor);
                        database.setClanFraction(clanID, playerFraction); //add the fraction of the player to the Database clan entry
                        database.setPlayerClan(playerUUID, clanID); //add the clan to the players Database entry
                        database.setClanAdmin(clanID, playerUUID); //set admin of the clan to the player/executer
                        LuckPermsHook.addParentGroup(playerUUID, clanID.toString()).join(); //add the LuckPerms group to the players parent groups
                    } catch (Exception e) { //catch exception while creating the clan and rollback the actions
                        ASMP.getPlugin().getLogger().severe("Clan creation failed for " + player.getName() + ": " + e.getMessage()); //get the ASMP logger and send a severe error
                        ASMP.sendErrorMiniMessage(player, ASMP.getMessage("createClan.error.creationFailed"));

                        try { LuckPermsHook.removeParentGroup(playerUUID, clanID.toString()).join(); } catch (Exception ignored) {} //remove the parent group
                        try { database.removePlayerFromClan(playerUUID); } catch (Exception ignored) {} //remove the player clan Database entry
                        try { database.removeClan(clanID); } catch (Exception ignored) {} //remove the clan Database entry
                        try { LuckPermsHook.removeGroup(clanID.toString()).join(); } catch (Exception ignored) {} //remove the LuckPerms group

                        return 0;
                    }

                    ASMP.sendMiniMessage(player, ASMP.getMessage("createClan.success.firstPart") + unformattedClanName + ASMP.getMessage("createClan.success.secondPart"));

                    return 1;
                } else { //if there is already a clan with the same clanID an error will be sent
                    ASMP.sendWarning("Player " + player.getName() + " tried to create a Clan but another Clan with that same ID already exists.");
                    ASMP.sendErrorMiniMessage(player, ASMP.getMessage("createClan.error.clanAlreayExists"));
                    return 0;
                }
            } else { //if the player is already in a clan an error will be sent
                ASMP.sendWarning("Player " + player.getName() + " tried to create a Clan but the player is already in a clan.");
                ASMP.sendErrorMiniMessage(player, ASMP.getMessage("createClan.error.playerIsAlreadyInAClan"));
                return 0;
            }
        } else { //if the player is not in a fraction an error will be sent
            ASMP.sendWarning("Player " + player.getName() + " tried to create a Clan but the player is not in a fraction.");
            ASMP.sendErrorMiniMessage(player, ASMP.getMessage("createClan.error.playerIsNotInAFraction"));
            return 0;
        }
    }

    public static int deleteClan(CommandContext<CommandSourceStack> ctx) { //deletes a clan if the sender is the clan admin
        Player player = (Player) ctx.getSource().getSender();
        UUID playerUUID = player.getUniqueId();
        Database database = ASMP.getDatabase(ASMP.getPlugin());
        UUID clanID = database.getPlayerClan(playerUUID);

        if (clanID == null) {
            ASMP.sendErrorMiniMessage(player, ASMP.getMessage("deleteClan.error.playerIsNotInAClan"));
            return 0;
        }
        if (!playerUUID.equals(database.getClanAdmin(clanID))) {
            ASMP.sendErrorMiniMessage(player, ASMP.getMessage("deleteClan.error.playerIsNotAdmin"));
            return 0;
        }

        String clanName = database.getFullClanName(clanID);

        for (UUID memberUUID : List.copyOf(database.getClanMembers(clanID))) {
            LuckPermsHook.removeParentGroup(memberUUID, clanID.toString()).join();
            database.removePlayerFromClan(memberUUID);

            Player member = Bukkit.getPlayer(memberUUID);
            if (member != null && !memberUUID.equals(playerUUID)) {
                ASMP.sendMiniMessage(member, ASMP.getMessage("deleteClan.success.clanMember.firstPart") + clanName + ASMP.getMessage("deleteClan.success.clanMember.secondPart"));
            }
        }

        LuckPermsHook.removeGroup(clanID.toString()).join();
        database.removeClan(clanID);

        ASMP.sendMiniMessage(player, ASMP.getMessage("deleteClan.success.sender.firstPart") + clanName + ASMP.getMessage("deleteClan.success.sender.secondPart"));
        return 1;
    }

    public static int removePlayer(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        Player player = (Player) ctx.getSource().getSender();
        UUID playerUUID = player.getUniqueId();
        Database database = ASMP.getDatabase(ASMP.getPlugin());
        UUID clanID = database.getPlayerClan(playerUUID);
        Player target = ctx.getArgument("target", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource()).getFirst(); //resolve the target argument to the target
        UUID targetUUID = target.getUniqueId();

        if (clanID == null) {
            ASMP.sendWarning("Player " + player.getName() + " tried to remove a player from thier clan but they weren't a clan.");
            ASMP.sendErrorMiniMessage(player, "Du bist in keinem Clan.");
            return 0;
        }
        if (!playerUUID.equals(database.getClanAdmin(clanID))) {
            ASMP.sendWarning("Player " + player.getName() + " tried to remove a player from thier clan but they weren't the clan admin.");
            ASMP.sendErrorMiniMessage(player, "Du bist nicht der Admin dieses Clans!");
            return 0;
        }
        if (!database.getClanMembers(clanID).contains(targetUUID)) {
            ASMP.sendWarning("Player " + player.getName() + " tried to remove a player from thier clan but the target wasn't in the clan.");
            ASMP.sendErrorMiniMessage(player, "Der ausgewählte Spieler ist nicht in deinem Clan!");
            return 0;
        }
        if (playerUUID.equals(targetUUID)) {
            ASMP.sendWarning("Player " + player.getName() + " tried to remove a player from thier clan but the target was themselves.");
            ASMP.sendErrorMiniMessage(player, "Du kannst dich selbst nicht aus einem Clan entfernen!");
            return 0;
        }

        LuckPermsHook.removeParentGroup(targetUUID, clanID.toString()).join();
        database.removePlayerFromClan(targetUUID);
        ASMP.sendMiniMessage(player, "Du hast <gold>" + target.getName() + "</gold> erfolgreich aus dem Clan entfernt.");
        ASMP.sendMiniMessage(target, "Du wurdest vom Clan Admin aus dem Clan " + database.getFullClanName(clanID) + " entfernt.");
        return 1;
    }

    public static int invitePlayer(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException { //invite a player to a Clan
        Player player = ((Player) ctx.getSource().getSender()); //set player to the sender
        UUID playerUUID = player.getUniqueId();
        Database database = ASMP.getDatabase(ASMP.getPlugin()); //get the ASMP Database

        if (database.getPlayerClan(playerUUID) != null) { //check if the player is in a clan
            UUID clanID = database.getPlayerClan(playerUUID); //set clanID to the players Clan

            if (playerUUID.equals(database.getClanAdmin(clanID))) { //check if the player is the clans admin
                Player target = ctx.getArgument("target", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource()).getFirst(); //resolve the target argument to the target
                UUID targetUUID = target.getUniqueId();
                PersistentDataContainer targetPDC = target.getPersistentDataContainer(); //set targetPDC to the targets PDC

                if (database.getPlayerClan(targetUUID) == null) {
                    if (database.getPlayerFraction(playerUUID) == database.getPlayerFraction(targetUUID) && database.getPlayerFraction(targetUUID) != null) {

                        targetPDC.set(PDCKeys.CLAN_INVITE, PersistentDataType.STRING, clanID.toString());
                        ASMP.sendMiniMessage(target,
                                "Du wurdest von <gold>" + player.getName() + "</gold> eingeladen dem Clan " + database.getFullClanName(clanID) + " beizutreten." +
                                        "<br><b><green><click:run_command:'/asmp-essentials:clan accept-invite'>[Annehmen]</click></green> <red><click:run_command:'/asmp-essentials:clan deny-invite'>[Ablehnen]</click></red>"
                        );
                        ASMP.sendMiniMessage(player, "Du hast <gold>" + target.getName() + "</gold> erfolgreich eingeladen!");

                        return 1;

                    } else { //if the target is not in the same fraction as the player an error will be sent
                        ASMP.sendWarning("Player " + player.getName() + " tried to invite a player into their clan but the player wasn't in the same fraction.");
                        ASMP.sendErrorMiniMessage(player, "Du musst in der selben Fraktion sein wie die des Spieler den du einladen willst!");
                        return 0;
                    }
                } else { //if the target is already in a clan an error will be sent
                    ASMP.sendWarning("Player " + player.getName() + " tried to invite a player into their clan but the player was already in a clan.");
                    ASMP.sendErrorMiniMessage(player, "Der Spieler den du einladen willst ist bereits in einem Clan!");
                    return 0;
                }
            } else { //if the player is not the clan admin an error will be sent
                ASMP.sendWarning("Player " + player.getName() + " tried to invite another player into their clan but the player wasn't the clan admin.");
                ASMP.sendErrorMiniMessage(player, "Du musst der Clan Admin sein um jemanden in deinen Clan einzuladen!");
                return 0;
            }
        } else { //if the player is not in a clan an error will be sent
            ASMP.sendWarning("Player " + player.getName() + " tried to invite a player into their clan but the player wasn't in a clan.");
            ASMP.sendErrorMiniMessage(player, "Du musst in einem Clan sein um jemanden in deinen Clan einzuladen!");
            return 0;
        }
    }

    public static int renameClan(CommandContext<CommandSourceStack> ctx) {
        Player player = ((Player) ctx.getSource().getSender()); //set player to the sender
        UUID playerUUID = player.getUniqueId(); //get the players uuid
        Database database = ASMP.getDatabase(ASMP.getPlugin()); //get the ASMP Database

        if (database.getPlayerClan(playerUUID) != null) { //check if the player is in a clan
            UUID clanID = database.getPlayerClan(playerUUID);

            if (playerUUID.equals(database.getClanAdmin(clanID))) {
                String clanName = ctx.getArgument("clan-name", String.class).replaceAll("[^\\p{L}0-9 ]", "").trim(); //set clanName to the string argument "clan-name" and remove non-alphanumerical characters
                String firstColor = ctx.getArgument("first-color", String.class); //set firstColor to the argument "first-color"
                String secondColor = ctx.getArgument("second-color", String.class); //set secondColor to the argument "second-color"
                if (clanName.isEmpty()) { //if clanID is empty an error will be sent
                    ASMP.sendWarning("Player " + player.getName() + " tried to rename a Clan but the name was empty.");
                    ASMP.sendErrorMiniMessage(player, "Der Name deines Clans ist ungültig, bitte wähle einen anderen!");
                    return 0;
                }

                if (clanName.equalsIgnoreCase(database.getClanName(clanID)) || !database.isClanNameTaken(clanName)) { //check if a clan with the new clan name already exists or if clanName is the current clan name
                    String unformattedClanName;
                    if (clanName.length() <= 10) { //check if clanName is shorter than or equal to 10
                        unformattedClanName = "<b> " + "<gradient:" + firstColor + ":" + secondColor + ">" + "[" + clanName + "]</gradient></b>"; //build the unformatted clan name for names shorter than or equal to 10

                    } else if (clanName.length() <= 20) { //check if the clanName is longer than 10
                        unformattedClanName = "<b> " + "<gradient:" + firstColor + ":" + secondColor + ":" + firstColor + ":" + secondColor + ">" + "[" + clanName + "]</gradient></b>"; //build the unformatted clan name for names longer than 10

                    } else { //if clanName is longer then 20 an error will be sent
                        ASMP.sendWarning("Player " + player.getName() + " tried to rename a Clan but the length of the name is more than 20 characters.");
                        ASMP.sendErrorMiniMessage(player, "Der Name deines Clans darf nicht länger als 20 Zeichen sein!");
                        return 0;
                    }

                    MiniMessage strictBuilder = MiniMessage.builder().strict(true).build(); //create an instance of a strict MiniMessage component builder
                    try { //try to format unformattedClanName using the MiniMessage component buidler
                        strictBuilder.deserialize(unformattedClanName); //format the unformatted clan name using strictBuilder, to assure that the tags are correct
                    } catch (ParsingException e) { //catch mistakes in the MiniMessage tags
                        ASMP.sendWarning("Player " + player.getName() + " tried to rename a Clan but an error occurred while formatting the Name: " + e.getMessage());
                        ASMP.sendErrorMiniMessage(player, "Die Farben deines neuen Clan Names sind ungültig. Bitte wähle Farben die gültig sind!");
                        return 0;
                    }

                    try { //try to rename the clan
                        LuckPermsHook.setClanGroupSuffix(clanID.toString(), unformattedClanName).join(); //edit the LuckPerms group suffix
                        database.setClanName(clanID, clanName);
                        database.setClanFirstColor(clanID, firstColor);
                        database.setClanSecondColor(clanID, secondColor);
                    } catch (Exception e) { //catch exception while creating the clan and rollback the actions
                        ASMP.getPlugin().getLogger().severe("Clan rename failed for " + player.getName() + ": " + e.getMessage()); //get the ASMP logger and send a severe error
                        ASMP.sendErrorMiniMessage(player, "Beim Umbenennen deines Clans ist ein Fehler aufgetreten! Bitte versuche es Später erneut oder erstelle ein Ticket im Discord.");

                        return 0;
                    }

                    ASMP.sendMiniMessage(player, "Du hast den Clan erfolgreich umbenannt!");

                    return 1;
                } else { //if there is already a clan with the same clanID an error will be sent
                    ASMP.sendWarning("Player " + player.getName() + " tried to create a Clan but another Clan with that same ID already exists.");
                    ASMP.sendErrorMiniMessage(player, "Der Name deines Clans ist bereits vergeben, bitte wähle einen anderen!");
                    return 0;
                }
            } else { //if there is already a clan with the same clanID an error will be sent
                ASMP.sendWarning("Player " + player.getName() + " tried to create a Clan but the player wasn't the Clan Admin.");
                ASMP.sendErrorMiniMessage(player, "Du kannst diesen Clan nicht umbenennen! Du bist nicht der Admin dieses Clans!");
                return 0;
            }
        } else { //if the player is not in a clan an error will be sent
            ASMP.sendWarning("Player " + player.getName() + " tried to rename a Clan but the player wasn't in a clan.");
            ASMP.sendErrorMiniMessage(player, "Du musst in einem Clan sein um den Clan Namen zu ändern");
            return 0;
        }
    }

    public static int acceptInvite(CommandContext<CommandSourceStack> ctx) {
        Player player = ((Player) ctx.getSource().getSender());
        UUID playerUUID = player.getUniqueId();
        PersistentDataContainer playerPDC = player.getPersistentDataContainer();
        Database database = ASMP.getDatabase(ASMP.getPlugin());

        if (playerPDC.has(PDCKeys.CLAN_INVITE)) {
            UUID clanID = UUID.fromString(Objects.requireNonNull(playerPDC.get(PDCKeys.CLAN_INVITE, PersistentDataType.STRING)));

            if (database.getPlayerClan(playerUUID) == null) {
                if (database.getClanName(clanID) != null) {
                    if (database.getClanFraction(clanID) == database.getPlayerFraction(playerUUID)) {
                        LuckPermsHook.addParentGroup(playerUUID, clanID.toString()).join();
                        database.setPlayerClan(playerUUID, clanID);

                        playerPDC.remove(PDCKeys.CLAN_INVITE);

                        ASMP.sendMiniMessage(player, "Du bist erfolgreich dem Clan " + database.getFullClanName(clanID) + " beigetreten.");

                        return 1;
                    } else {
                        ASMP.sendErrorMiniMessage(player, "Der Clan dem du beitreten willst ist nicht teil der gleichen Fraktion wie du.");
                        return 0;
                    }
                } else {
                    ASMP.sendErrorMiniMessage(player, "Der Clan dem du beitreten willst existiert nicht mehr.");
                    return 0;
                }
            } else {
                ASMP.sendErrorMiniMessage(player, "Du bist bereits in einem Clan.");
                return 0;
            }
        } else {
            ASMP.sendErrorMiniMessage(player, "Du hast keine Clan Einladung.");
            return 0;
        }
    }

    public static int denyInvite(CommandContext<CommandSourceStack> ctx) {
        Player player = ((Player) ctx.getSource().getSender());
        PersistentDataContainer playerPDC = player.getPersistentDataContainer();

        if (playerPDC.has(PDCKeys.CLAN_INVITE)) {
            playerPDC.remove(PDCKeys.CLAN_INVITE);
            ASMP.sendMiniMessage(player, "Du hast die Clan Einladung abgelehnt.");
            return 1;
        } else {
            ASMP.sendErrorMiniMessage(player, "Du hast keine Clan Einladung.");
            return 0;
        }
    }

    public static int leaveClan(CommandContext<CommandSourceStack> ctx) {
        Player player = (Player) ctx.getSource().getSender();
        UUID playerUUID = player.getUniqueId();
        Database database = ASMP.getDatabase(ASMP.getPlugin());
        UUID clanID = database.getPlayerClan(playerUUID);

        if (clanID == null) {
            ASMP.sendErrorMiniMessage(player, "Du bist in keinem Clan.");
            return 0;
        }
        if (playerUUID.equals(database.getClanAdmin(clanID))) {
            ASMP.sendErrorMiniMessage(player, "Als Admin kannst du den Clan nicht verlassen. Wenn du nicht mehr in diesem Clan sein willst benutze bitte <gold>/clan delete</gold>");
            return 0;
        }

        LuckPermsHook.removeParentGroup(playerUUID, clanID.toString());
        database.removePlayerFromClan(playerUUID);
        ASMP.sendMiniMessage(player, "Du hast den Clan " + database.getFullClanName(clanID) + " erfolgreich verlassen.");
        return 1;
    }

}