package fr.akiramc.bukkit.server.lootbox;

import fr.akiramc.bukkit.effect.entity.defaults.BukkitFakeEntity;
import fr.akiramc.bukkit.util.LocationUtil;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.EulerAngle;

public enum LootBoxPart {

    FRONT_TOP_CENTER(Type.TOP, "a7cc8831316461c429d3f1b9d2439ac2d8f221bab82f6cf02f3df2726da0f593"){
        @Override
        public Location modify(Location base) {
            return LocationUtil.getFixedLocation(base, TOP_FRONT_DISTANCE).add(0, TOP_Y_DISTANCE, 0);
        }
    },
    FRONT_TOP_RIGHT(Type.TOP, "ec507d890b4c02f483ab703b6b16d014cef3c48281b05bb12ce76dc880bed30a") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getRightSide(FRONT_TOP_CENTER.modify(base), TOP_SIDE_DISTANCE);
        }
    },
    FRONT_TOP_LEFT(Type.TOP, "fc1bd3d7d48db6b4fbd1696e837018c248019687b1e918084932a8d58b11452e") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getLeftSide(FRONT_TOP_CENTER.modify(base), TOP_SIDE_DISTANCE);
        }
    },
    FRONT_LOCKER(Type.TOP, "9b61b4221c5e926870e46df1be442179b5a9d45435e83b5fd7c5e58780183cf9") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getFixedLocation(base, 0.26).add(0, 1.01, 0);
        }

        @Override
        public void modify(BukkitFakeEntity fakeEntity, ArmorStand stand) {
            stand.setSmall(true);
            fakeEntity.updateDataWatcher();
        }
    },
    BACK_TOP_CENTER(Type.TOP, "204895f5980310b938aaa689be8c64ba29ac2164e5276400e5121f3c682417a9") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getFixedLocation(base, -TOP_FRONT_DISTANCE).add(0, 0.45, 0);
        }

        @Override
        public void modify(BukkitFakeEntity fakeEntity, ArmorStand stand) {
            stand.setHeadPose(new EulerAngle(0, Math.toRadians(180), 0));
            fakeEntity.updateDataWatcher();
        }
    },
    BACK_TOP_RIGHT(Type.TOP, "fc1bd3d7d48db6b4fbd1696e837018c248019687b1e918084932a8d58b11452e") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getRightSide(BACK_TOP_CENTER.modify(base), TOP_SIDE_DISTANCE);
        }

        @Override
        public void modify(BukkitFakeEntity fakeEntity, ArmorStand stand) {
            BACK_TOP_CENTER.modify(fakeEntity, stand);
        }
    },
    BACK_TOP_LEFT(Type.TOP, "ec507d890b4c02f483ab703b6b16d014cef3c48281b05bb12ce76dc880bed30a") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getLeftSide(BACK_TOP_CENTER.modify(base), TOP_SIDE_DISTANCE);
        }

        @Override
        public void modify(BukkitFakeEntity fakeEntity, ArmorStand stand) {
            BACK_TOP_CENTER.modify(fakeEntity, stand);
        }
    },

    FRONT_BOTTOM_CENTER(Type.BOTTOM, "787e33475798a90e3a304da7327a75ef419830591ad11435f7204164e55c77d2") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getFixedLocation(base, BOTTOM_FRONT_DISTANCE).add(0, BOTTOM_Y_DISTANCE, 0);
        }
    },
    FRONT_BOTTOM_LEFT(Type.BOTTOM, "678e8347228491b329d38e7a8b5665f0e8c85ac369e35ee29e8f98bbade6804f") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getLeftSide(FRONT_BOTTOM_CENTER.modify(base), BOTTOM_SIDE_DISTANCE);
        }
    },
    FRONT_BOTTOM_RIGHT(Type.BOTTOM, "3ea7933d990f48ba340ad7791c0f126a3f54c06d2e3376c30d76eb2a82d07bfe") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getRightSide(FRONT_BOTTOM_CENTER.modify(base), BOTTOM_SIDE_DISTANCE);
        }
    },
    BACK_BOTTOM_CENTER(Type.BOTTOM, "787e33475798a90e3a304da7327a75ef419830591ad11435f7204164e55c77d2") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getFixedLocation(base, -BOTTOM_FRONT_DISTANCE + 0.025).add(0, 0.05, 0);
        }

        @Override
        public void modify(BukkitFakeEntity fakeEntity, ArmorStand stand) {
            stand.setHeadPose(new EulerAngle(0, Math.toRadians(180), 0));
            fakeEntity.updateDataWatcher();
        }
    },
    BACK_BOTTOM_LEFT(Type.BOTTOM, "b82b19de837951b793ad546d847d7fe2b95d8df1bc5b6b1039878f24d7101818") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getLeftSide(BACK_BOTTOM_CENTER.modify(base), BOTTOM_SIDE_DISTANCE);
        }

        @Override
        public void modify(BukkitFakeEntity fakeEntity, ArmorStand stand) {
            BACK_BOTTOM_CENTER.modify(fakeEntity, stand);
        }
    },
    BACK_BOTTOM_RIGHT(Type.BOTTOM, "37dfd2dc3e8bceccdb23d827e2069a2f48940a0c7c8507ddc227eac69ec8307d") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getRightSide(BACK_BOTTOM_CENTER.modify(base), BOTTOM_SIDE_DISTANCE);
        }

        @Override
        public void modify(BukkitFakeEntity fakeEntity, ArmorStand stand) {
            BACK_BOTTOM_CENTER.modify(fakeEntity, stand);
        }
    },

    PILLAR_FRONT(Type.PILLAR, "7dce1cfd8e0b42b188a221a883441673c5ac7544462fd3c9ee727d00c4b1e5b") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getFixedLocation(base, 1.25).subtract(0, 1, 0);
        }
    },
    PILLAR_LEFT(Type.PILLAR, "7dce1cfd8e0b42b188a221a883441673c5ac7544462fd3c9ee727d00c4b1e5b") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getLeftSide(LocationUtil.getFixedLocation(base, 1), 0.75).subtract(0, 1, 0);
        }
    },
    PILLAR_RIGHT(Type.PILLAR, "7dce1cfd8e0b42b188a221a883441673c5ac7544462fd3c9ee727d00c4b1e5b") {
        @Override
        public Location modify(Location base) {
            return LocationUtil.getRightSide(LocationUtil.getFixedLocation(base, 1), 0.75).subtract(0, 1, 0);
        }
    }

    ;

    private static final double TOP_FRONT_DISTANCE = 0.15;
    private static final double BOTTOM_FRONT_DISTANCE = 0.125;

    private static final double TOP_SIDE_DISTANCE = 0.28;
    private static final double BOTTOM_SIDE_DISTANCE = TOP_SIDE_DISTANCE - 0.05;

    private static final double TOP_Y_DISTANCE = 0.45;
    private static final double BOTTOM_Y_DISTANCE = 0.05;

    @Getter
    private final Type type;

    @Getter
    private final ItemStack texture;

    LootBoxPart(Type type, String texture) {
        this.type = type;
        this.texture = new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3)
                .setTextureUrl(texture)
                .toItemStack();
    }

    public abstract Location modify(Location base);

    public void modify(BukkitFakeEntity fakeEntity, ArmorStand stand) {
    }

    public enum Type {
        TOP,
        BOTTOM,
        PILLAR,
    }

}