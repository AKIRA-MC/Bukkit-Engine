package fr.akiramc.bukkit.util;

import fr.akiramc.bukkit.BukkitAPI;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * This class is used to make a player sit.
 */
public class SitUtil {
    public static final Map<UUID, Integer> ENTITY_IDS = new HashMap<>();
    public static final Map<UUID, Long> LAST_SIT = new HashMap<>();

    public static void sit(Player player, boolean sit) {
        if (sit) {
            if (player.getVehicle() != null) {
                player.getVehicle().eject();
            }

            EntityPlayer ep = ((CraftPlayer) player).getHandle();
            Location loc = player.getLocation();

            if (BukkitAPI.isLegacyVersion(player)) {
                EntityBat bat = new EntityBat(((CraftWorld) player.getWorld()).getHandle());
                bat.setPosition(loc.getX(), loc.getY(), loc.getZ());
                bat.setInvisible(true);
                bat.setHealth(6F);

                ENTITY_IDS.put(player.getUniqueId(), bat.getId());

                ep.playerConnection.sendPacket(new PacketPlayOutSpawnEntityLiving(bat));
                ep.playerConnection.sendPacket(new PacketPlayOutAttachEntity(0, ep, bat));
            } else {
                EntityArmorStand armorStand = new EntityArmorStand(((CraftWorld) player.getWorld()).getHandle());
                armorStand.setPosition(loc.getX(), loc.getY() + 0.37625f, loc.getZ());
                armorStand.setInvisible(true);
                armorStand.setGravity(false);
                armorStand.setSmall(true);
                armorStand.n(true);

                ENTITY_IDS.put(player.getUniqueId(), armorStand.getId());

                ep.playerConnection.sendPacket(new PacketPlayOutSpawnEntityLiving(armorStand));
                ep.playerConnection.sendPacket(new PacketPlayOutAttachEntity(0, ep, armorStand));
            }
        } else {
            if (ENTITY_IDS.containsKey(player.getUniqueId())) {
                ((CraftPlayer) player).getHandle().playerConnection.sendPacket(new PacketPlayOutEntityDestroy(ENTITY_IDS.get(player.getUniqueId())));
                ENTITY_IDS.remove(player.getUniqueId());
                LAST_SIT.put(player.getUniqueId(), System.currentTimeMillis());
            }
        }
    }
}
