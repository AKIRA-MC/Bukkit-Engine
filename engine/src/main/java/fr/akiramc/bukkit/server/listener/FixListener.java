package fr.akiramc.bukkit.server.listener;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerPosition;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerPositionAndRotation;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerRotation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEffect;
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

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_ROTATION || event.getPacketType() == PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION
                || event.getPacketType() == PacketType.Play.Client.PLAYER_POSITION) {
            CraftPlayer player = (CraftPlayer) event.getPlayer();

            float yaw;
            float pitch;
            double x;
            double y;
            double z;
            if (event.getPacketType() == PacketType.Play.Client.PLAYER_ROTATION) {
                WrapperPlayClientPlayerRotation wrapper = new WrapperPlayClientPlayerRotation(event);
                yaw = wrapper.getYaw();
                pitch = wrapper.getPitch();
                x = player.getLocation().getX();
                y = player.getLocation().getY();
                z = player.getLocation().getZ();
            } else if (event.getPacketType() == PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION) {
                WrapperPlayClientPlayerPositionAndRotation wrapper = new WrapperPlayClientPlayerPositionAndRotation(event);
                yaw = wrapper.getYaw();
                pitch = wrapper.getPitch();
                x = player.getLocation().getX();
                y = player.getLocation().getY();
                z = player.getLocation().getZ();
            } else {
                WrapperPlayClientPlayerPosition wrapper = new WrapperPlayClientPlayerPosition(event);
                yaw = player.getLocation().getYaw();
                pitch = player.getLocation().getPitch();
                x = player.getLocation().getX();
                y = player.getLocation().getY();
                z = player.getLocation().getZ();
            }
            EntityPlayer human = player.getHandle();
            WorldServer world = human.getWorld();

            if (toPlace.containsKey(player)) {
                int slot = toPlace.get(player);
                Bukkit.getScheduler().runTask(bukkitEngine, () -> placeLiquid(human, world, player, slot, yaw, pitch, x, y, z));
                toPlace.remove(player);
            }
            return;
        }

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_FLYING) {
            CraftPlayer player = (CraftPlayer) event.getPlayer();
            float yaw = player.getLocation().getYaw();
            float pitch = player.getLocation().getPitch();
            double x = player.getLocation().getX();
            double y = player.getLocation().getY();
            double z = player.getLocation().getZ();
            EntityPlayer human = player.getHandle();
            WorldServer world = human.getWorld();

            if (toPlace.containsKey(player)) {
                int slot = toPlace.get(player);
                Bukkit.getScheduler().runTask(bukkitEngine, () -> placeLiquid(human, world, player, slot, yaw, pitch, x, y, z));
                toPlace.remove(player);
            }
            return;
        }

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
            WrapperPlayClientPlayerBlockPlacement wrapper = new WrapperPlayClientPlayerBlockPlacement(event);
            CraftPlayer player = (CraftPlayer) event.getPlayer();

            int slot = player.getHandle().inventory.itemInHandIndex;
            Material holdingItemType = player.getItemInHand().getType();
            if (holdingItemType.name().contains("BUCKET") && wrapper.getBlockPosition().getY() >= 255) {
                toPlace.put(player, slot);
            }
        }
    }

    private void placeLiquid(EntityPlayer human, WorldServer world, Player player, int slot, float yaw, float pitch, double x, double y, double z) {
        Material holdingItemType = player.getInventory().getItem(slot).getType();
        boolean air = holdingItemType == Material.BUCKET;

        MovingObjectPosition movingObjectPosition = getBucketMovingObject(world, human, air, pitch, yaw, x, y, z);
        handleMovingObject(movingObjectPosition, world, player, slot, air);
    }

    private void handleMovingObject(MovingObjectPosition movingObjectPosition, WorldServer world, Player player, int slot, boolean simpleBucket) {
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
            if (material.isSolid() || material == Material.WEB) {
                player.updateInventory();
                return;
            }

            handleLiquidPlace(player, x2, y2, z2, slot);
        } else {
            player.updateInventory();
        }
    }

    private void handleLiquidPlace(Player player, int x, int y, int z, int slot) {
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
                return;
            }

            if (holdingItemType == Material.WATER_BUCKET) {
                this.updatePhysicsAndUpdateItem(player, Material.WATER, bukkitWorld, x, y, z, slot, Material.BUCKET);
            } else {
                this.updatePhysicsAndUpdateItem(player, Material.LAVA, bukkitWorld, x, y, z, slot, Material.BUCKET);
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
                return;
            }

            Block block = bukkitWorld.getBlockAt(x, y, z);
            IBlockData iblockdata = ((CraftWorld) bukkitWorld).getHandle().getType(new BlockPosition(x, y, z));
            if ((block.getType() == Material.WATER || block.getType() == Material.STATIONARY_WATER) && iblockdata.get(BlockFluids.LEVEL) == 0) {
                this.updatePhysicsAndUpdateItem(player, Material.AIR, bukkitWorld, x, y, z, slot, Material.WATER_BUCKET);
            } else if ((block.getType() == Material.LAVA || block.getType() == Material.STATIONARY_LAVA) && iblockdata.get(BlockFluids.LEVEL) == 0) {
                this.updatePhysicsAndUpdateItem(player, Material.AIR, bukkitWorld, x, y, z, slot, Material.LAVA_BUCKET);
            }
        }
    }

    private void updatePhysicsAndUpdateItem(Player player, Material material, org.bukkit.World world, int x, int y, int z,
                                            int slot, Material slotMaterial) {
        ItemStack currentItem = player.getInventory().getItem(slot);
        if (currentItem != null && currentItem.getType().name().contains("BUCKET")) {
            player.getInventory().setItem(slot, new ItemStack(slotMaterial));
        }

        Block block = world.getBlockAt(x, y, z);

        Material blockType = block.getType();
        if (blockType != Material.AIR && !blockType.name().contains("WATER") && !blockType.name().contains("LAVA")) {
            Vector3i blockPosition = new Vector3i(x, y, z);
            IBlockData iblockdata = ((CraftWorld) world).getHandle().getType(new BlockPosition(x, y, z));
            WrapperPlayServerEffect packet = new WrapperPlayServerEffect(2001, blockPosition,
                    net.minecraft.server.v1_8_R3.Block.getCombinedId(iblockdata), false);
            world.getPlayers().forEach(onlinePlayer -> PacketEvents.getAPI().getPlayerManager().sendPacket(onlinePlayer, packet));
        }

        block.setType(material, true);

        BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
        for (int nearX = -1; nearX <= 1; nearX++) {
            for (int nearZ = -1; nearZ <= 1; nearZ++) {
                for (int nearY = -1; nearY <= 1; nearY++) {
                    if (!(nearX == 0 && nearY == 0 && nearZ == 0)) {
                        Block nearBlock = world.getBlockAt(x + nearX, y + nearY, z + nearZ);
                        if (!bukkitPlayer.getClientSideBlocks().contains(nearBlock.getLocation())) {
                            player.sendBlockChange(nearBlock.getLocation(), nearBlock.getType(), nearBlock.getData());
                        }
                    }
                }
            }
        }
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
