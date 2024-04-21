package fr.akiramc.bukkit.server.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.ProtocolPacketEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.world.BlockFace;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.BukkitPlayer;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Fish;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.inventory.ItemStack;

@RequiredArgsConstructor
public class FixListener extends PacketListenerAbstract {
    private long lastCall = -1;
    private final BukkitEngine bukkitEngine;

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
            return;
        }

        WrapperPlayClientPlayerBlockPlacement wrapper = new WrapperPlayClientPlayerBlockPlacement(event);
        Player player = (Player) event.getPlayer();

        Material holdingItemType = player.getItemInHand().getType();
        if (holdingItemType == Material.FISHING_ROD) {
            event.setCancelled(true);
            Bukkit.getScheduler().runTask(bukkitEngine, () -> {
                CraftPlayer craftPlayer = (CraftPlayer) player;
                EntityPlayer entityHuman = craftPlayer.getHandle();
                if (entityHuman.hookedFish != null) {
                    net.minecraft.server.v1_8_R3.ItemStack itemstack = entityHuman.bA();
                    int i = entityHuman.hookedFish.l();
                    itemstack.damage(i, entityHuman);
                    entityHuman.bw();
                } else {
                    player.getWorld().playSound(player.getLocation(), Sound.SHOOT_ARROW, 0.5F, 0.4F);
                    player.launchProjectile(Fish.class, player.getLocation().getDirection().multiply(1.2));
                }
            });
            return;
        }

        if (holdingItemType.name().contains("BUCKET")) {
            if ((System.currentTimeMillis() - lastCall) <= 10) {
                event.setCancelled(true);
                player.updateInventory();
                return;
            }
            lastCall = System.currentTimeMillis();
            if (wrapper.getBlockPosition().getY() >= 255) {
                CraftWorld craftWorld = (CraftWorld) player.getWorld();
                WorldServer world = craftWorld.getHandle();
                EntityPlayer human = ((CraftPlayer) player).getHandle();
                MovingObjectPosition movingObjectPosition = getBucketMovingObject(world, human, false);

                if (movingObjectPosition != null && movingObjectPosition.type == MovingObjectPosition.EnumMovingObjectType.BLOCK) {
                    BlockPosition blockPosition = movingObjectPosition.a();
                    BlockPosition facePosition = blockPosition.shift(movingObjectPosition.direction);

                    int x = facePosition.getX();
                    int y = facePosition.getY();
                    int z = facePosition.getZ();

                    handleLiquidPlace(event, player, holdingItemType, x, y, z, blockPosition.getX(), blockPosition.getY(), blockPosition.getZ());
                } else if (movingObjectPosition == null) {
                    player.updateInventory();
                }
                return;
            }

            BlockFace blockFace = wrapper.getFace();
            Vector3i blockPosition = wrapper.getBlockPosition();
            int x = blockPosition.getX();
            int y = blockPosition.getY();
            int z = blockPosition.getZ();
            org.bukkit.block.BlockFace bukkitBlockFace = blockFace == BlockFace.OTHER ?
                    org.bukkit.block.BlockFace.SELF : org.bukkit.block.BlockFace.valueOf(blockFace.name());
            Block block = player.getWorld().getBlockAt(x, y, z);
            if (block.getType().isSolid()) {
                block = block.getRelative(bukkitBlockFace);
            }
            handleLiquidPlace(event, player, holdingItemType, block.getX(), block.getY(), block.getZ(), x, y, z);
        }
    }

    private void handleLiquidPlace(ProtocolPacketEvent<?> event, Player player, Material holdingItemType, int x, int y, int z,
                                   int originalX, int originalY, int originalZ) {
        org.bukkit.World bukkitWorld = player.getWorld();
        BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);

        if (holdingItemType == Material.WATER_BUCKET || holdingItemType == Material.LAVA_BUCKET) {
            PlayerBucketEmptyEvent bucketEmptyEvent = new PlayerBucketEmptyEvent(player, new Location(bukkitWorld, x, y, z).getBlock(),
                    org.bukkit.block.BlockFace.SELF, holdingItemType, new ItemStack(holdingItemType));
            Bukkit.getPluginManager().callEvent(bucketEmptyEvent);
            if (bucketEmptyEvent.isCancelled()) {
                Block block = bukkitWorld.getBlockAt(x, y, z);
                player.sendBlockChange(new Location(bukkitWorld, x, y, z), block.getType(), block.getData());
                player.sendBlockChange(new Location(bukkitWorld, originalX, originalY, originalZ), block.getType(), block.getData());
                bukkitPlayer.getClientSideBlocks().removeIf(location -> location.equals(new Location(bukkitWorld, x, y, z)));
                player.updateInventory();
                event.setCancelled(true);
                return;
            }

            if (holdingItemType == Material.WATER_BUCKET) {
                event.setCancelled(true);
                updateNearbyBlocks(player, bukkitWorld, x, y, z);
                int slot = player.getInventory().getHeldItemSlot();
                Bukkit.getScheduler().runTask(bukkitEngine, () -> {
                    bukkitWorld.getBlockAt(x, y, z).setType(Material.WATER);
                    player.getInventory().setItem(slot, new ItemStack(Material.BUCKET));
                });
            } else {
                event.setCancelled(true);
                updateNearbyBlocks(player, bukkitWorld, x, y, z);
                int slot = player.getInventory().getHeldItemSlot();
                Bukkit.getScheduler().runTask(bukkitEngine, () -> {
                    bukkitWorld.getBlockAt(x, y, z).setType(Material.LAVA);
                    player.getInventory().setItem(slot, new ItemStack(Material.BUCKET));
                });
            }
            return;
        }

        if (holdingItemType == Material.BUCKET) {
            PlayerBucketFillEvent bucketFillEvent = new PlayerBucketFillEvent(player, new Location(bukkitWorld, x, y, z).getBlock(),
                    org.bukkit.block.BlockFace.SELF, holdingItemType, new ItemStack(holdingItemType));
            Bukkit.getPluginManager().callEvent(bucketFillEvent);
            if (bucketFillEvent.isCancelled()) {
                Block block = bukkitWorld.getBlockAt(x, y, z);
                player.sendBlockChange(new Location(bukkitWorld, x, y, z), block.getType(), block.getData());
                player.updateInventory();
                event.setCancelled(true);
                return;
            }

            Block block = bukkitWorld.getBlockAt(x, y, z);
            IBlockData iblockdata = ((CraftWorld) bukkitWorld).getHandle().getType(new BlockPosition(x, y, z));
            if ((block.getType() == Material.WATER || block.getType() == Material.STATIONARY_WATER) && iblockdata.get(BlockFluids.LEVEL) == 0) {
                event.setCancelled(true);
                updateNearbyBlocks(player, bukkitWorld, x, y, z);
                int slot = player.getInventory().getHeldItemSlot();
                Bukkit.getScheduler().runTask(bukkitEngine, () -> {
                    bukkitWorld.getBlockAt(x, y, z).setType(Material.AIR);
                    player.getInventory().setItem(slot, new ItemStack(Material.WATER_BUCKET));
                });
            } else if ((block.getType() == Material.LAVA || block.getType() == Material.STATIONARY_LAVA) && iblockdata.get(BlockFluids.LEVEL) == 0) {
                event.setCancelled(true);
                updateNearbyBlocks(player, bukkitWorld, x, y, z);
                int slot = player.getInventory().getHeldItemSlot();
                Bukkit.getScheduler().runTask(bukkitEngine, () -> {
                    bukkitWorld.getBlockAt(x, y, z).setType(Material.AIR);
                    player.getInventory().setItem(slot, new ItemStack(Material.LAVA_BUCKET));
                });
            } else {
                lastCall = -1;
            }
        }
    }

    private void updateNearbyBlocks(Player player, org.bukkit.World world, int x, int y, int z) {
        BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);

        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                for (int k = -2; k <= 2; k++) {
                    IBlockData blockData = ((CraftWorld) world).getHandle().getType(new BlockPosition(x + i, y + j, z + k));
                    if (blockData.getBlock().getBukkitMaterial().isSolid()) {
                        continue;
                    }

                    if (bukkitPlayer.getClientSideBlocks().contains(new Location(world, x + i, y + j, z + k))) {
                        continue;
                    }

                    int finalI = i;
                    int finalJ = j;
                    int finalK = k;
                    Bukkit.getScheduler().runTask(bukkitEngine, () -> {
                        Block block = world.getBlockAt(x + finalI, y + finalJ, z + finalK);
                        player.sendBlockChange(new Location(world, x + finalI, y + finalJ, z + finalK), block.getType(), block.getData());
                    });
                }
            }
        }
    }

    public MovingObjectPosition getBucketMovingObject(World var1, EntityPlayer var2, boolean var3) {
        float var4 = var2.pitch;
        float var5 = var2.yaw;
        double var6 = var2.locX;
        double var8 = var2.locY + (double) var2.getHeadHeight();
        double var10 = var2.locZ;
        Vec3D var12 = new Vec3D(var6, var8, var10);
        float var13 = MathHelper.cos(-var5 * 0.017453292F - 3.1415927F);
        float var14 = MathHelper.sin(-var5 * 0.017453292F - 3.1415927F);
        float var15 = -MathHelper.cos(-var4 * 0.017453292F);
        float var16 = MathHelper.sin(-var4 * 0.017453292F);
        float var17 = var14 * var15;
        float var19 = var13 * var15;
        double var20 = 5.5;
        Vec3D var22 = var12.add((double) var17 * var20, (double) var16 * var20, (double) var19 * var20);
        return var1.rayTrace(var12, var22, var3, !var3, false);
    }
}
