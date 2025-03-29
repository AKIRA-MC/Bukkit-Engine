package fr.akiramc.bukkit.menu;

import com.lunarclient.apollo.module.inventory.InventoryModule;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/**
 * Button that can be placed in a menu
 */
public abstract class Button {
    public static Button placeholder(Material material, byte data, String... title) {
        return (new Button() {
            public ItemStack getItem(Player player) {
                ItemStack it = new ItemStack(material, 1, data);
                ItemMeta meta = it.getItemMeta();

                meta.setDisplayName(String.join(" ", title));
                it.setItemMeta(meta);

                return it;
            }
        });
    }

    public static Button placeholder(Material material, byte data, String title, List<String> lore) {
        return (new Button() {
            public ItemStack getItem(Player player) {
                ItemStack it = new ItemStack(material, 1, data);
                ItemMeta meta = it.getItemMeta();

                meta.setDisplayName(title);
                meta.setLore(lore);
                it.setItemMeta(meta);

                return it;
            }
        });
    }

    public static Button placeholder() {
        return (new Button() {
            public ItemStack getItem(Player player) {
                return new ItemBuilder(Material.STAINED_GLASS_PANE).setName("§7").setDurability(7).toItemStack();
            }
        });
    }

    public static Button placeholder(ItemStack itemStack) {
        return (new Button() {
            public ItemStack getItem(Player player) {
                return itemStack;
            }
        });
    }

    public static Button placeholder(Material itemStack) {
        return (new Button() {
            public ItemStack getItem(Player player) {
                return new ItemStack(itemStack);
            }
        });
    }

    /**
     * Play a fail sound upon clicking
     *
     * @param player {@link Player} hearing the sound
     */
    public static void playFail(Player player) {
        player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
    }

    /**
     * Play a successful sound upon clicking
     *
     * @param player {@link Player} hearing the sound
     */
    public static void playSuccess(Player player) {
        player.playSound(player.getLocation(), Sound.ORB_PICKUP, 2, 2);
    }

    /**
     * Play a neutral sound upon clicking
     *
     * @param player {@link Player} hearing the sound
     */
    public static void playNeutral(Player player) {
        player.playSound(player.getLocation(), Sound.CLICK, 2f, 2f);
    }

    /**
     * Get itemStack of the Button
     *
     * @param player {@link Player} viewing the menu
     * @return {@link ItemStack}
     */
    public abstract ItemStack getItem(Player player);

    public ItemStack getUnClickableItem(Player player) {
        ItemStack item = getItem(player);
        if (item == null) {
            return null;
        }
        net.minecraft.server.v1_8_R3.ItemStack nmsItem = CraftItemStack.asNMSCopy(item);
        if (nmsItem == null) {
            return item;
        }

        NBTTagCompound tag = (nmsItem.hasTag()) ? nmsItem.getTag() : new NBTTagCompound();

        NBTTagCompound lunarTag = new NBTTagCompound();
        lunarTag.setBoolean("unclickable", true);
        tag.set("lunar", lunarTag);

        nmsItem.setTag(tag);
        return CraftItemStack.asBukkitCopy(nmsItem);

    }

    /**
     * This method is called upon clicking an
     * item on the menu
     *
     * @param player    {@link Player} clicking
     * @param clickType {@link ClickType}
     */
    public void clicked(Player player, ClickType clickType) {
    }

    /**
     * This method is called when the player clicks
     * on an item of a certain slot
     *
     * @param player     {@link Player} clicking
     * @param slot       {@link Integer} slot
     * @param clickType  {@link ClickType} clickType
     * @param hotbarSlot the hotbar slot of the player
     */
    public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
    }

    /**
     * Should the click cancel the event and do nothing
     *
     * @param player    The player clicking
     * @param clickType {@link ClickType}
     * @return {@link Boolean}
     */
    public boolean shouldCancel(Player player, ClickType clickType) {
        return true;
    }

    /**
     * Should the click update the menu
     *
     * @param player    The player clicking
     * @param clickType {@link ClickType}
     * @return {@link Boolean}
     */
    public boolean shouldUpdate(Player player, ClickType clickType) {
        return false;
    }
}