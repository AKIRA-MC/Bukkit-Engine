package fr.akiramc.bukkit.server.cosmetic.menu;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.server.cosmetic.Cosmetic;
import fr.akiramc.bukkit.server.cosmetic.CosmeticCategory;
import fr.akiramc.bukkit.server.cosmetic.CosmeticHandler;
import fr.akiramc.bukkit.server.cosmetic.CosmeticItem;
import fr.akiramc.bukkit.server.cosmetic.player.CosmeticPlayer;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.cosmetic.ProfileCosmetics;
import lombok.AllArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@AllArgsConstructor
public abstract class CosmeticListMenu extends PaginatedMenu {

    private final List<CosmeticItem> items;

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        for (int i = 0; i < items.size(); i++) {
            CosmeticItem item = items.get(i);
            buttons.put(i, new CosmeticButton(item));
        }
        return buttons;
    }

    @AllArgsConstructor
    private static class CosmeticButton extends Button {

        private final CosmeticItem item;

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {

            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            ProfileCosmetics cosmetics = profile.getCosmetics();
            if(!cosmetics.hasCosmetic(item.getId()))
                return;

            CosmeticHandler cosmeticHandler = BukkitEngine.getInstance().getCosmeticHandler();
            CosmeticPlayer cosmeticPlayer = cosmeticHandler.getPlayer(player);

            Cosmetic<?> cosmetic = cosmeticPlayer.getCurrent(item.getCategory());
            boolean spawn = cosmetic == null || !Objects.equals(cosmetic.getItem().getId(), item.getId());
            boolean removed = false;

            if(cosmetic != null) {
                cosmeticHandler.destroy(cosmetic);
                cosmeticPlayer.setCurrent(item.getCategory(), null);
                removed = true;
            }

            if(spawn) {
                Cosmetic<?> newCosmetic = item.getType().create(this.item, cosmeticPlayer);
                if(newCosmetic != null) {
                    newCosmetic = cosmeticHandler.spawn(cosmeticPlayer, newCosmetic);
                    cosmeticPlayer.setCurrent(item.getCategory(), newCosmetic);
                } else {
                    spawn = false;
                }
            }

            if(spawn || removed) {
                player.closeInventory();
                Button.playSuccess(player);
            }

        }

        @Override
        public ItemStack getItem(Player player) {

            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            ProfileCosmetics cosmetics = profile.getCosmetics();
            boolean unlocked = cosmetics.hasCosmetic(item.getId());

            CosmeticCategory category = item.getCategory();
            CosmeticPlayer cosmeticPlayer = BukkitEngine.getInstance().getCosmeticHandler().getPlayer(player);
            Cosmetic<?> cosmetic = cosmeticPlayer.getCurrent(category);

            String line = "§4§l» §cDéblocable dans la lootbox";
            if(unlocked) {
                if(cosmetic != null && Objects.equals(cosmetic.getItem().getId(), item.getId()))
                    line = "§6§l» §eÉquipé";
                else
                    line = "§6§l» §eCliquez pour équiper";
            }

            ItemBuilder builder = new ItemBuilder(item.getIcon().toItemStack())
                    .setName((unlocked ? "§a" : "§c") + "§l" + item.getName())
                    .setLore(
                        "",
                        line
                    );
            return builder.toItemStack();
        }

    }

}
