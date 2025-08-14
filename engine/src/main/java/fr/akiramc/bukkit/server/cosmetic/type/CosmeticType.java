package fr.akiramc.bukkit.server.cosmetic.type;

import fr.akiramc.bukkit.server.cosmetic.Cosmetic;
import fr.akiramc.bukkit.server.cosmetic.CosmeticCategory;
import fr.akiramc.bukkit.server.cosmetic.CosmeticItem;
import fr.akiramc.bukkit.server.cosmetic.holder.CosmeticHolder;
import fr.akiramc.bukkit.server.cosmetic.type.mount.MountCosmetic;
import fr.akiramc.bukkit.server.cosmetic.type.mount.human.HumanMountCosmetic;
import fr.akiramc.bukkit.server.cosmetic.type.pet.PetCosmetic;
import lombok.Getter;

import java.util.function.BiFunction;

public enum CosmeticType {

    MOUNT_SIMPLE(CosmeticCategory.MOUNT, "simple", MountCosmetic.Simple::new),
    MOUNT_HUMAN(CosmeticCategory.MOUNT, "human", HumanMountCosmetic::new),

    PET_ANIMATED(CosmeticCategory.PET, "animated", PetCosmetic::new),
    ;

    @Getter
    private final CosmeticCategory parent;

    @Getter
    private final String id;

    private final BiFunction<CosmeticItem, CosmeticHolder, Cosmetic<?>> factory;

    CosmeticType(CosmeticCategory parent, String id, BiFunction<CosmeticItem, CosmeticHolder, Cosmetic<?>> factory) {
        this.parent = parent;
        this.factory = factory;
        this.parent.getTypes().add(this);
        this.id = id;
    }

    public Cosmetic<?> create(CosmeticItem item) {
        return create(item, null);
    }

    public Cosmetic<?> create(CosmeticItem item, CosmeticHolder holder) {
        return factory.apply(item, holder);
    }

    public static CosmeticType getById(String id) {
        for (CosmeticType type : values())
            if (type.getId().equalsIgnoreCase(id))
                return type;
        return null;
    }

}
