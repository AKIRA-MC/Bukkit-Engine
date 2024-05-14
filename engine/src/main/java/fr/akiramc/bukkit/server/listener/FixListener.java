package fr.akiramc.bukkit.server.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerPositionAndRotation;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerRotation;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.BukkitPlayer;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor
public class FixListener extends PacketListenerAbstract {
    private final BukkitEngine bukkitEngine;

    private final Map<CraftPlayer, Integer> toPlace = new ConcurrentHashMap<>();

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPlayer() == null) {
            return;
        }

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION || event.getPacketType() == PacketType.Play.Client.PLAYER_ROTATION) {
            CraftPlayer player = (CraftPlayer) event.getPlayer();
            double x = player.getHandle().locX;
            double y = player.getHandle().locY;
            double z = player.getHandle().locZ;

            float yaw;
            float pitch;
            if (event.getPacketType() == PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION) {
                WrapperPlayClientPlayerPositionAndRotation wrapper = new WrapperPlayClientPlayerPositionAndRotation(event);
                yaw = wrapper.getYaw();
                pitch = wrapper.getPitch();
                x = wrapper.getPosition().getX();
                y = wrapper.getPosition().getY();
                z = wrapper.getPosition().getZ();
            } else {
                WrapperPlayClientPlayerRotation wrapper = new WrapperPlayClientPlayerRotation(event);
                yaw = wrapper.getYaw();
                pitch = wrapper.getPitch();
            }


            if (toPlace.containsKey(player)) {
                int slot = toPlace.get(player);
                placeLiquid(player.getHandle(), player.getHandle().getWorld(), player, slot, yaw, pitch, x, y, z);
                toPlace.remove(player);
            }
        }

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
            WrapperPlayClientPlayerBlockPlacement wrapper = new WrapperPlayClientPlayerBlockPlacement(event);
            CraftPlayer player = (CraftPlayer) event.getPlayer();

            int slot = player.getHandle().inventory.itemInHandIndex;
            Material holdingItemType = player.getItemInHand().getType();
            if (holdingItemType.name().contains("BUCKET") && wrapper.getBlockPosition().getY() >= 255) {
                toPlace.put(player, slot);
                Bukkit.getScheduler().runTaskLater(bukkitEngine, () -> {
                    if (!toPlace.containsKey(player)) {
                        return;
                    }

                    BukkitAPI.getExecutorService().execute(() -> placeLiquid(player.getHandle(), player.getHandle().getWorld(), player, slot,
                            player.getHandle().yaw, player.getHandle().pitch, player.getHandle().locX, player.getHandle().locY, player.getHandle().locZ));
                    toPlace.remove(player);
                }, 1);
            }
        }
    }

    private void placeLiquid(EntityPlayer human, WorldServer world, Player player, int slot, float yaw, float pitch, double x, double y, double z) {
        Material holdingItemType = player.getInventory().getItem(slot).getType();
        boolean air = holdingItemType == Material.BUCKET;

        MovingObjectPosition movingObjectPosition = getBucketMovingObject(world, human, air, pitch, yaw, x, y, z);
        handleMovingObject(movingObjectPosition, world, player, slot, air);
    }

    private boolean handleMovingObject(MovingObjectPosition movingObjectPosition, WorldServer world, Player player, int slot, boolean simpleBucket) {
        if (movingObjectPosition != null && movingObjectPosition.type == MovingObjectPosition.EnumMovingObjectType.BLOCK) {
            BlockPosition blockPosition2 = movingObjectPosition.a();
            BlockPosition facePosition2;
            if (simpleBucket) {
                facePosition2 = blockPosition2;
            } else {
                facePosition2 = blockPosition2.shift(movingObjectPosition.direction);
            }

            int x2 = facePosition2.getX();
            int y2 = facePosition2.getY();
            int z2 = facePosition2.getZ();

            Material material = world.getWorld().getBlockAt(x2, y2, z2).getType();
            if (material.isSolid()) {
                return false;
            }

            return handleLiquidPlace(player, x2, y2, z2, slot);
        }
        return false;
    }

    private boolean handleLiquidPlace(Player player, int x, int y, int z, int slot) {
        org.bukkit.World bukkitWorld = player.getWorld();
        BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);

        Material holdingItemType = player.getInventory().getItem(slot).getType();
        if (holdingItemType == Material.WATER_BUCKET || holdingItemType == Material.LAVA_BUCKET) {
            PlayerBucketEmptyEvent bucketEmptyEvent = new PlayerBucketEmptyEvent(player, new Location(bukkitWorld, x, y, z).getBlock(),
                    org.bukkit.block.BlockFace.SELF, holdingItemType, new ItemStack(holdingItemType));
            Bukkit.getPluginManager().callEvent(bucketEmptyEvent);
            if (bucketEmptyEvent.isCancelled()) {
                Block block = bukkitWorld.getBlockAt(x, y, z);
                player.sendBlockChange(new Location(bukkitWorld, x, y, z), block.getType(), block.getData());
                bukkitPlayer.getClientSideBlocks().removeIf(location -> location.equals(new Location(bukkitWorld, x, y, z)));
                player.updateInventory();
                return true;
            }

            if (holdingItemType == Material.WATER_BUCKET) {
                this.updatePhysicsAndUpdateItem(player, Material.WATER, bukkitWorld, x, y, z, slot, Material.BUCKET);
            } else {
                this.updatePhysicsAndUpdateItem(player, Material.LAVA, bukkitWorld, x, y, z, slot, Material.BUCKET);
            }
            return true;
        }

        if (holdingItemType == Material.BUCKET) {
            PlayerBucketFillEvent bucketFillEvent = new PlayerBucketFillEvent(player, new Location(bukkitWorld, x, y, z).getBlock(),
                    org.bukkit.block.BlockFace.SELF, holdingItemType, new ItemStack(holdingItemType));
            Bukkit.getPluginManager().callEvent(bucketFillEvent);
            if (bucketFillEvent.isCancelled()) {
                Block block = bukkitWorld.getBlockAt(x, y, z);
                player.sendBlockChange(new Location(bukkitWorld, x, y, z), block.getType(), block.getData());
                player.updateInventory();
                return true;
            }

            Block block = bukkitWorld.getBlockAt(x, y, z);
            IBlockData iblockdata = ((CraftWorld) bukkitWorld).getHandle().getType(new BlockPosition(x, y, z));
            if ((block.getType() == Material.WATER || block.getType() == Material.STATIONARY_WATER) && iblockdata.get(BlockFluids.LEVEL) == 0) {
                this.updatePhysicsAndUpdateItem(player, Material.AIR, bukkitWorld, x, y, z, slot, Material.WATER_BUCKET);
            } else if ((block.getType() == Material.LAVA || block.getType() == Material.STATIONARY_LAVA) && iblockdata.get(BlockFluids.LEVEL) == 0) {
                this.updatePhysicsAndUpdateItem(player, Material.AIR, bukkitWorld, x, y, z, slot, Material.LAVA_BUCKET);
            }
            return true;
        }
        return false;
    }

    private void updatePhysicsAndUpdateItem(Player player, Material material, org.bukkit.World world, int x, int y, int z, int slot, Material slotMaterial) {
        Bukkit.getScheduler().runTask(bukkitEngine, () -> {
            ItemStack currentItem = player.getInventory().getItem(slot);
            if (currentItem != null && currentItem.getType().name().contains("BUCKET")) {
                player.getInventory().setItem(slot, new ItemStack(slotMaterial));
            }

            Block block = world.getBlockAt(x, y, z);
            block.setType(material, true);
        });
    }

    public MovingObjectPosition getBucketMovingObject(World var1, EntityPlayer var2, boolean air, float pitch, float yaw, double x, double y, double z) {
        y += var2.getHeadHeight();
        Vec3D var12 = new Vec3D(x, y, z);
        float var13 = MathHelper.cos(-yaw * 0.017453292F - 3.1415927F);
        float var14 = MathHelper.sin(-yaw * 0.017453292F - 3.1415927F);
        float var15 = -MathHelper.cos(-pitch * 0.017453292F);
        float var16 = MathHelper.sin(-pitch * 0.017453292F);
        float var17 = var14 * var15;
        float var19 = var13 * var15;
        double var20 = 5.3D;
        Vec3D var22 = var12.add((double) var17 * var20, (double) var16 * var20, (double) var19 * var20);
        return var1.rayTrace(var12, var22, air, !air, false);
    }
}
