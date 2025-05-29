package fr.akiramc.bukkit.lootboxes.entity.layer;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.ItemStack;

public class LootboxLayer {

    private final HeadData[][] skulls;
    private final int width;
    private final int depth;

    public LootboxLayer(HeadData[][] skulls) {
        if (skulls == null || skulls.length == 0 || skulls[0].length == 0) {
            throw new IllegalArgumentException("grid cannot be empty");
        }
        this.width = skulls.length;
        this.depth = skulls[0].length;
        this.skulls = skulls;
    }

    public LootboxLayer(String[][] skullOwners, BlockFace blockFace) {
        if (skullOwners == null || skullOwners.length == 0 || skullOwners[0].length == 0) {
            throw new IllegalArgumentException("grid cannot be empty");
        }
        if (blockFace == null) {
            throw new IllegalArgumentException("blockFace cannot be null");
        }

        this.width = skullOwners.length;
        this.depth = skullOwners[0].length;
        this.skulls = new HeadData[width][depth];
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                if (skullOwners[x][z] != null) {
                    this.skulls[x][z] = new HeadData(skullOwners[x][z], blockFace);
                }
            }
        }
    }

    public int getWidth() {
        return width;
    }

    public int getDepth() {
        return depth;
    }

    public ItemStack getSkullAt(int x, int z) {
        if (x < 0 || x >= width || z < 0 || z >= depth || skulls[x][z] == null) {
            return null;
        }

        ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM, 1, (byte) SkullType.PLAYER.ordinal());
        builder.setTexture(skulls[x][z].url());

        return builder.toItemStack();
    }

    public BlockFace getBlockFaceAt(int x, int z) {
        if (x < 0 || x >= width || z < 0 || z >= depth || skulls[x][z] == null) {
            return null;
        }
        return skulls[x][z].blockFace();
    }
}