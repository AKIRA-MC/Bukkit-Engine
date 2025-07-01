package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import org.bukkit.Location;

public class TeleportAction extends PositionalAction {

    public TeleportAction() {
        super(AnimationActionType.TELEPORT);
    }

    @Override
    public void apply(AnimationEventContext context) {
        if (context.isIndepedant()) return;

        AnimationHolder holder = context.holder();
        Location location = this.position(context);

        holder.teleport(location);

        // stand.teleport(location);

        /*((CraftEntity) stand).getHandle().setPositionRotation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        Packet<?> packet = new PacketPlayOutEntityTeleport(((CraftEntity) stand).getHandle());
        for (Player player : stand.getWorld().getPlayers())
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);*/

    }

    @Override
    public TeleportAction setRelativeAs(boolean relativeAs) {
        return (TeleportAction) super.setRelativeAs(relativeAs);
    }

    @Override
    public TeleportAction setDistance(ArmorStandPosition position, double dist) {
        return (TeleportAction) super.setDistance(position, dist);
    }

}
