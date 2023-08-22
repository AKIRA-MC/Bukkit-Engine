package fr.rhodless.bukkit.menu.button;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class GlassButton extends Button {
    private final int durability;

    public GlassButton(int durability) {
        this.durability = durability;
    }

    public GlassButton() {
        this(7);
    }

    @Override
    public ItemStack getItem(final Player player) {
        final ItemBuilder item = new ItemBuilder(Material.STAINED_GLASS_PANE);
        item.setDurability(durability);
        item.setName("§7");
        return item.toItemStack();
    }

}
