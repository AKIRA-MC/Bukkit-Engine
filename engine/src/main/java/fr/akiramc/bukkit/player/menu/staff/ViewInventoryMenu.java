package fr.akiramc.bukkit.player.menu.staff;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.EffectUtils;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;

import java.util.*;

@RequiredArgsConstructor
public class ViewInventoryMenu extends Menu {
    protected final Player target;
    protected final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return CC.translate(player, "invsee_menu_title", target.getName());
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i = 0; i < 18; i++) {
            buttons.put(i, new GlassButton(15));
        }

        PlayerInventory inv = target.getInventory();

        buttons.put(0, new DisplayButton(inv.getHelmet()));
        buttons.put(1, new DisplayButton(inv.getChestplate()));
        buttons.put(2, new DisplayButton(inv.getLeggings()));
        buttons.put(3, new DisplayButton(inv.getBoots()));

        buttons.put(5, new DisplayButton(new ItemBuilder(Material.COOKED_BEEF).setName(CC.translate(player, "invsee_menu_saturation") + (int) target.getSaturation())
                .setLore(CC.translate(player, "invsee_menu_food") + target.getFoodLevel()).toItemStack()));
        buttons.put(6, new DisplayButton(new ItemBuilder(Material.GOLDEN_APPLE)
                .setName(CC.translate(player, "invsee_menu_health") + (int) target.getHealth() + "§r§c ❤").toItemStack()));

        List<String> lore = new ArrayList<>(Arrays.asList(
                " ",
                CC.translate(player, "invsee_menu_effects")
        ));

        HumanEntity holder = inv.getHolder();

        if (holder.getActivePotionEffects().isEmpty()) {
            lore.add(CC.translate(player, "invsee_menu_effects_empty"));
        } else {
            for (PotionEffect potionEffect : holder.getActivePotionEffects()) {
                String duration = potionEffect.getDuration() > 99999 * 20L
                        ? "§a∞" : TimeUtil.niceTimeOM(potionEffect.getDuration() / 20);

                lore.add(" §8» §6" + EffectUtils.TYPE_TO_NAME.get(potionEffect.getType())
                        + " " + (potionEffect.getAmplifier() + 1) +
                        " §8(§e" + duration + "§8)");
            }
        }

        lore.add(" ");
        buttons.put(7, new DisplayButton(new ItemBuilder(Material.BREWING_STAND_ITEM)
                .setName(CC.translate(player, "invsee_menu_effects_item_name")).hideItemFlags().setLore(lore).toItemStack()));

        ItemStack displayItem = getOptionalItemStack();
        if (displayItem != null) {
            buttons.put(8, new DisplayButton(displayItem));
        }

        int i = 18;
        for (ItemStack content : inv.getContents()) {
            if (!isValid(content)) {
                buttons.put(i, new DisplayButton(new ItemBuilder(Heads.SOON.createItemStack(player)).setName(CC.translate(player, "invsee_menu_hidden")).toItemStack()));
                continue;
            }

            buttons.put(i, new DisplayButton(Objects.requireNonNullElseGet(content, () -> new ItemStack(Material.AIR))));
            i++;
        }

        if (oldMenu != null) {
            buttons.put(8, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public boolean isAutoUpdate() {
        return Bukkit.getPlayer(target.getName()) != null;
    }

    protected boolean isValid(ItemStack itemStack) {
        return true;
    }

    protected ItemStack getOptionalItemStack() {
        return null;
    }
}