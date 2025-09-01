package fr.akiramc.bukkit.server.lootbox.collection;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxRarity;
import fr.akiramc.shared.rank.role.LootBoxRole;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class CollectionMenu extends PaginatedMenu {
    private final BukkitEngine bukkitEngine;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Collection de Cartes";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<LootBoxRole> orderedRoles = Arrays.stream(LootBoxRole.values())
                .filter(lootBoxRole -> !lootBoxRole.isDefaultUnlocked())
                .sorted((o1, o2) -> {
                    if (o1.getRarity() == o2.getRarity()) {
                        return Long.compare(o1.getRarity().ordinal(), o2.getRarity().ordinal());
                    }
                    return o2.getRarity().ordinal() - o1.getRarity().ordinal();
                }).toList();

        for (LootBoxRole orderedRole : orderedRoles) {
            buttons.put(buttons.size(), new CollectionButton(orderedRole));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class CollectionButton extends Button {
        private final LootBoxRole orderedRole;

        @Override
        public ItemStack getItem(Player player) {
            int durability = orderedRole.getRarity() == LootBoxRarity.LEGENDARY ? 14 : orderedRole.getRarity() == LootBoxRarity.RARE ? 13 : 10;
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            boolean unlocked = profile.getUnlockedRoles().contains(orderedRole.getName());

            ItemBuilder itemBuilder = new ItemBuilder(Material.INK_SACK).setDurability(unlocked ? durability : 8)
                    .setName((!unlocked ? ChatColor.GRAY : orderedRole.getRarity().getColor()) + "§l" + orderedRole.getName());
            if (unlocked) {
                itemBuilder.addLoreLine("§7Vous avez §adébloqué§7");
                itemBuilder.addLoreLine("§7cette carte.");
            } else {
                itemBuilder.addLoreLine("§7Vous n'avez pas débloqué");
                itemBuilder.addLoreLine("§7cette carte.");
            }

            itemBuilder.addLoreLine(" ");
            itemBuilder.addLoreLine(" " + orderedRole.getRarity().getColor() + "▪ §fRareté: " + orderedRole.getRarity().getColor() + orderedRole.getRarity().getName());
            itemBuilder.addLoreLine(" ");

            if (unlocked) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
            }

            return itemBuilder.hideItemFlags().toItemStack();
        }
    }
}
