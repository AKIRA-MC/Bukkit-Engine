package fr.akiramc.bukkit.server.cosmetic.menu;

import fr.akiramc.bukkit.server.cosmetic.CosmeticCategory;
import fr.akiramc.bukkit.server.cosmetic.CosmeticHandler;
import fr.akiramc.bukkit.server.cosmetic.CosmeticItem;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class CosmeticCategoryMenu extends CosmeticListMenu {

    private final CosmeticCategory category;

    public CosmeticCategoryMenu(CosmeticHandler cosmeticHandler, CosmeticCategory category) {
        super(create(cosmeticHandler, category));
        this.category = category;
    }

    private static List<CosmeticItem> create(CosmeticHandler cosmeticHandler, CosmeticCategory category) {
        List<CosmeticItem> items = new ArrayList<>(cosmeticHandler.getCosmetics(category));
        return items;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return category.getName();
    }

}
