package de.theelri12.asmp.listener;

import de.theelri12.asmp.fractions.functions.FractionFunctions;
import de.theelri12.asmp.main.ASMP;
import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import net.momirealms.craftengine.core.util.Key;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class TotemPopListener implements Listener {

    @EventHandler
    public void onPlayerTotemPop(EntityResurrectEvent event) {
        if (event.getEntity() instanceof Player player) {
            EquipmentSlot hand = event.getHand();
            if (hand != null) {
                ItemStack totemItem = player.getInventory().getItem(hand);
                if (!totemItem.getType().isAir()) {
                    Key customItemId = CraftEngineItems.getCustomItemId(totemItem);
                    if (customItemId != null) {
                        if (customItemId.asString().equals("asmp:fraction_ornament")) {
                            FractionFunctions.sendFractionDialog(player);
                        } else if (customItemId.asString().equals("asmp:amethyst_totem_of_undying")) {
                            ASMP.sendMiniMessage(player, "Dieses Feature ist noch in arbeit");
                        }
                    }
                }
            }

        }
    }

}
