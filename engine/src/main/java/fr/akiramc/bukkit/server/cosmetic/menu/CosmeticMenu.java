package fr.akiramc.bukkit.server.cosmetic.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.server.cosmetic.CosmeticCategory;
import fr.akiramc.bukkit.server.cosmetic.CosmeticHandler;
import fr.akiramc.bukkit.server.cosmetic.CosmeticItem;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.cosmetic.ProfileCosmetics;
import lombok.AllArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class CosmeticMenu extends Menu {

    private final CosmeticHandler cosmeticHandler;

    public CosmeticMenu(CosmeticHandler cosmeticHandler) {
        setBordered(true);
        this.cosmeticHandler = cosmeticHandler;
    }

    @Override
    public String getTitle(Player player) {
        return "Cosmétiques";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        return new HashMap<>(Map.of(
                12, new CategoryButton(CosmeticCategory.PET),
                14, new CategoryButton(CosmeticCategory.MOUNT)
        ));
    }

    @AllArgsConstructor
    private class CategoryButton extends Button {

        private final CosmeticCategory category;

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {

            CosmeticCategoryMenu categoryMenu = new CosmeticCategoryMenu(cosmeticHandler, category);
            BukkitAPI.getMenuHandler().openMenu(player, categoryMenu);

        }

        @Override
        public ItemStack getItem(Player player) {

            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            ProfileCosmetics cosmetics = profile.getCosmetics();

            Collection<CosmeticItem> items = cosmeticHandler.getCosmetics(category);
            List<CosmeticItem> owned = new ArrayList<>(items.size());
            for (CosmeticItem item : items)
                if(cosmetics.hasCosmetic(item.getId()))
                    owned.add(item);

            float percentage = BigDecimal.valueOf((float) owned.size() / Math.max(1, items.size()) * 100)
                    .setScale(2, RoundingMode.HALF_UP)
                    .floatValue();

            return new ItemBuilder(category.getIcon())
                    .setName("§e§l" + category.getName())
                    .setLore(
                        "",
                        "§7" + category.getDescription(),
                        "",
                        "§a▪ §fCollection: §a" + owned.size() + "§7/§2" + items.size() + " §7(" + percentage + "%)",
                        "",
                        "§6§l» §eCliquez pour ouvrir"
                )
                    .toItemStack();
        }

    }

}
