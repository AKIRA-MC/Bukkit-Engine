package fr.akiramc.bukkit.util.nms;

import lombok.experimental.UtilityClass;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

@UtilityClass
public class SitUtil {

    private static final Map<UUID, Integer> entityIds = new HashMap<>();

    public void sit(Player player, boolean sit) {
        if (sit) {
            EntityPlayer ep = ((CraftPlayer) player).getHandle();
            Location loc = player.getLocation();

            EntityBat bat = new EntityBat(((CraftWorld) player.getWorld()).getHandle());
            bat.setPosition(loc.getX(), loc.getY(), loc.getZ());
            bat.setInvisible(true);
            bat.setHealth(6F);

            entityIds.put(player.getUniqueId(), bat.getId());

            ep.playerConnection.sendPacket(new PacketPlayOutSpawnEntityLiving(bat));
            ep.playerConnection.sendPacket(new PacketPlayOutAttachEntity(0, ep, bat));
        } else {
            if (entityIds.containsKey(player.getUniqueId())) {
                ((CraftPlayer) player).getHandle().playerConnection.sendPacket(new PacketPlayOutEntityDestroy(entityIds.get(player.getUniqueId())));
            }
        }
    }

}
