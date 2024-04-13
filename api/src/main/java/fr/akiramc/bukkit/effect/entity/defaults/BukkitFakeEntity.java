package fr.akiramc.bukkit.effect.entity.defaults;

import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.Collection;

public interface BukkitFakeEntity extends FakeEntity {

    EntityType getEntityType();

    <T> T getBukkitEntity();

    EntityData getDataWatcher(int i);

    void setDataWatcher(EntityData value);

    void updateDataWatcher();

    void updateDataWatcher(int id);

    void updateDataWatcher(int id, Collection<Player> viewers);

    void updateEquipment(EquipmentSlot slot);
}
