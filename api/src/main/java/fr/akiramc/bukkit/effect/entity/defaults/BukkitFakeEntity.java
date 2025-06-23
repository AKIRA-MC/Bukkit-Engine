package fr.akiramc.bukkit.effect.entity.defaults;

import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.Collection;

/**
 * Represents a bukkit fake entity.
 */
public interface BukkitFakeEntity extends FakeEntity {
    /**
     * Gets the entity type of the fake entity.
     *
     * @return The entity type of the fake entity.
     */
    EntityType getEntityType();

    /**
     * Gets the bukkit entity that can be casted to the entity type.
     *
     * @param <T> The type of the bukkit entity.
     * @return The bukkit entity.
     */
    <T> T getBukkitEntity();

    /**
     * Gets the data watcher value of the fake entity.
     *
     * @param i The data watcher id.
     * @return The data watcher value.
     */
    EntityData<?> getDataWatcher(int i);

    /**
     * Gets the data watcher of the fake entity.
     *
     * @param value The data watcher to set.
     */
    void setDataWatcher(EntityData<?> value);

    /**
     * Updates the data watcher of the fake entity.
     */
    void updateDataWatcher();

    /**
     * Updates the data watcher of the fake entity.
     *
     * @param id The id of the data watcher.
     */
    void updateDataWatcher(int id);

    /**
     * Updates the data watcher of the fake entity.
     *
     * @param id      The id of the data watcher.
     * @param viewers The viewers to update the data watcher for.
     */
    void updateDataWatcher(int id, Collection<Player> viewers);

    /**
     * Updates the equipment of the fake entity.
     *
     * @param slot The equipment slot to update.
     */
    void updateEquipment(EquipmentSlot slot);
}
