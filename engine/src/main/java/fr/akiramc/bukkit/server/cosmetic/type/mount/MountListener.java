package fr.akiramc.bukkit.server.cosmetic.type.mount;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientSteerVehicle;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerAttachEntity;
import fr.akiramc.bukkit.server.cosmetic.Cosmetic;
import fr.akiramc.bukkit.server.cosmetic.CosmeticCategory;
import fr.akiramc.bukkit.server.cosmetic.CosmeticHandler;
import fr.akiramc.bukkit.server.cosmetic.player.CosmeticPlayer;
import fr.akiramc.bukkit.server.cosmetic.type.mount.creator.MountEntity;
import fr.akiramc.bukkit.server.cosmetic.type.mount.creator.MountInterceptor;
import fr.akiramc.bukkit.server.cosmetic.type.mount.human.HumanMountCosmetic;
import fr.akiramc.bukkit.util.LocationUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class MountListener extends PacketListenerAbstract {

    private final CosmeticHandler cosmeticHandler;

    public MountListener(CosmeticHandler cosmeticManager) {
        this.cosmeticHandler = cosmeticManager;
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {

        if(event.getPacketType() == PacketType.Play.Client.STEER_VEHICLE)
            handleSteer(event);

    }

    @Override
    public void onPacketSend(PacketSendEvent event) {

        if(event.getPacketType() == PacketType.Play.Server.ATTACH_ENTITY)
            handleAttach(event);

    }

    private void handleSteer(PacketReceiveEvent event) {

        Player player = event.getPlayer();
        if(!player.isInsideVehicle())
            return;

        Entity entity = player.getVehicle();
        if(!(((CraftEntity) entity).getHandle() instanceof MountEntity mountEntity))
            return;

        event.setCancelled(true);

        WrapperPlayClientSteerVehicle steer = new WrapperPlayClientSteerVehicle(event);
        if(steer.isUnmount() && entity.isOnGround()) {

            CosmeticPlayer cosmeticPlayer = cosmeticHandler.getPlayer(player);
            Cosmetic<?> mountCosmetic = cosmeticPlayer.getCurrent(CosmeticCategory.MOUNT);
            if(mountCosmetic != null) {
                cosmeticHandler.destroy(mountCosmetic);
                cosmeticPlayer.setCurrent(CosmeticCategory.MOUNT, null);
            }

            return;
        }

       //if(!mountEntity.isFlyable())
       //    return;

        Location targetLocation = player.getLocation();
        targetLocation.setY(entity.getLocation().getY());

        if(steer.getSideways() > 0) {
            targetLocation = LocationUtil.getLeftSide(targetLocation.clone(), 0.4);
        } if(steer.getSideways() < 0){
            targetLocation = LocationUtil.getRightSide(targetLocation.clone(), 0.4);
        } if(steer.getForward() > 0) {
            targetLocation = LocationUtil.getFixedLocation(targetLocation.clone(), 0.4);
        } if(steer.getForward() < 0){
            targetLocation = LocationUtil.getFixedLocation(targetLocation.clone(), -0.4);
        }

        if(steer.isUnmount()) {
            mountEntity.setSneaking(true);
        }

        try {
            MountInterceptor.JUMP_FIELD.set(((CraftPlayer) player).getHandle(), steer.isJump());
        } catch (Exception ignored){
        }

        pushEntityToLocation(entity, targetLocation, player.isSprinting() ? 0.2 : 0.15);

    }

    private void handleAttach(PacketSendEvent event) {

        Player receptor = event.getPlayer();
        WrapperPlayServerAttachEntity packet = new WrapperPlayServerAttachEntity(event);

        int attachedId = packet.getAttachedId();
        Player rider = null;
        for (Player player : receptor.getWorld().getPlayers()) {
            if (player.getEntityId() == attachedId) {
                rider = player;
                break;
            }
        }

        if(rider == null || !rider.isOnline())
            return;

        CosmeticPlayer cosmeticRider = cosmeticHandler.getPlayer(rider);
        if(!(cosmeticRider.getCurrent(CosmeticCategory.MOUNT) instanceof HumanMountCosmetic mountCosmetic))
            return;

        if(mountCosmetic.getHuman() == null || !mountCosmetic.getHuman().isAlive())
            return;

        packet.setHoldingId(mountCosmetic.getHuman().getEntityId());
        event.markForReEncode(true);

    }

    private static void pushEntityToLocation(Entity entity, Location to, double speed) {
        Location entityLocation = entity.getLocation();
        double x = entityLocation.getX() - to.getX();
        double y = entityLocation.getY() - to.getY();
        double z = entityLocation.getZ() - to.getZ();
        Vector editedVelocity = (new Vector(x, y + 0.25, z)).normalize().multiply(-speed);
        editedVelocity.setY(0);

        net.minecraft.server.v1_8_R3.Entity nmsEntity = ((CraftEntity) entity).getHandle();
        nmsEntity.motX += editedVelocity.getX();
        nmsEntity.motY += editedVelocity.getY();
        nmsEntity.motZ += editedVelocity.getZ();
        nmsEntity.velocityChanged = true;
    }

}
