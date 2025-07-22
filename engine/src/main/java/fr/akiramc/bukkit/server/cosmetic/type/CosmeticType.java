package fr.akiramc.bukkit.server.cosmetic.type;

import fr.akiramc.bukkit.server.cosmetic.CosmeticCategory;
import lombok.Getter;

@Getter
public enum CosmeticType {

    MOUNT_SIMPLE(CosmeticCategory.MOUNT, "simple"),
    MOUNT_HUMAN(CosmeticCategory.MOUNT, "human"),

    PET_ANIMATED(CosmeticCategory.PET, "animated"),
    ;

    private final CosmeticCategory parent;
    private final String id;

    CosmeticType(CosmeticCategory parent, String id) {
        this.parent = parent;
        this.parent.getTypes().add(this);
        this.id = id;
    }

    public static CosmeticType getById(String id) {
        for (CosmeticType type : values())
            if (type.getId().equalsIgnoreCase(id))
                return type;
        return null;
    }

}
