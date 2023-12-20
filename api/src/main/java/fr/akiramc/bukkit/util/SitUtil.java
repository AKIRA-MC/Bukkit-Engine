package fr.akiramc.bukkit.util;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SitUtil {
    private static final Map<UUID, Integer> ENTITY_IDS = new HashMap<>();

    public static void sit(Player player, boolean sit) {
        if (sit) {
            EntityPlayer ep = ((CraftPlayer) player).getHandle();
            Location loc = player.getLocation();

            EntityBat bat = new EntityBat(((CraftWorld) player.getWorld()).getHandle());
            bat.setPosition(loc.getX(), loc.getY(), loc.getZ());
            bat.setInvisible(true);
            bat.setHealth(6F);

            ENTITY_IDS.put(player.getUniqueId(), bat.getId());

            ep.playerConnection.sendPacket(new PacketPlayOutSpawnEntityLiving(bat));
            ep.playerConnection.sendPacket(new PacketPlayOutAttachEntity(0, ep, bat));
        } else {
            if (ENTITY_IDS.containsKey(player.getUniqueId())) {
                ((CraftPlayer) player).getHandle().playerConnection.sendPacket(
                        new PacketPlayOutEntityDestroy(ENTITY_IDS.get(player.getUniqueId())));
            }
        }
    }
}
