package fr.akiramc.bukkit.server.cosmetic;

import fr.akiramc.bukkit.server.cosmetic.type.CosmeticType;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.HashSet;

@Getter
public enum CosmeticCategory {

    MOUNT("mount", "Mounts", "Cosmetics that allow you to ride different entities.", new ItemStack(Material.SADDLE)),
    PET("pet", "Pets", "Cosmetics that follow you around like a pet.", new ItemStack(Material.BONE)),
    ;

    private final String id;
    private final String name, description;
    private final ItemStack icon;

    final Collection<CosmeticType> types = new HashSet<>();

    CosmeticCategory(String id, String name, String description, ItemStack icon) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.icon = icon;
    }

    public static CosmeticCategory getById(String id) {
        for (CosmeticCategory category : values())
            if (category.getId().equalsIgnoreCase(id))
                return category;
        return null;
    }

}
