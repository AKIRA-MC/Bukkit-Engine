package fr.akiramc.bukkit.util;

import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.shared.mode.Mode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

public class ModeUtil {
    public static ItemStack getDisplayItem(Player player, Mode mode) {
        String displayItem = mode.getDisplayItem();

        Heads head = Heads.fromName(displayItem);
        if (head != null) {
            return head.createItemStack(player);
        }

        Material material = Material.matchMaterial(displayItem);
        return new ItemStack(Objects.requireNonNullElse(material, Material.BARRIER));
    }
}
