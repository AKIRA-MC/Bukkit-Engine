package fr.akiramc.bukkit.util.nms.access;

import lombok.Getter;

public class NMS {
    @Getter
    private static PlayerAccess playerAccess;

    @Getter
    private static EntityAccess entityAccess;

    @Getter
    private static ItemAccess itemAccess;

    public static void init() {
        playerAccess = new PlayerAccess();
        entityAccess = new EntityAccess();
        itemAccess = new ItemAccess();
    }
}
