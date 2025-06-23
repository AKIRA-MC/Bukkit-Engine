package fr.akiramc.bukkit.effect.entity.defaults;

import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Slime;

public abstract class EngineHologram extends EngineBukkitFakeEntity {

    private EngineBukkitFakeEntity clickEntity;

    public EngineHologram(int entityId, Location location, EntityType entityType) {
        super(entityId, location, entityType);
    }

    @Override
    public void teleport(Location location) {
        super.teleport(location);
        if (clickEntity != null) {
            clickEntity.teleport(location);
        }
    }

    @Override
    public void setInteractionHandler(FakeEntityInteractionHandler interactionHandler) {
        if (interactionHandler == null) {
            return;
        }
        super.setInteractionHandler(interactionHandler);

        // Click entity (slime)
        if (clickEntity == null) {
            clickEntity = (EngineBukkitFakeEntity) BukkitAPI.getEffectHandler().getFakeEntityHandler()
                    .spawnBukkitEntity(EntityType.SLIME, getLocation().clone().add(0, -0.45, 0));
        }

        clickEntity.setVisibilityHandler(getVisibilityHandler());
        clickEntity.setInteractionHandler(interactionHandler);

        Slime slime = clickEntity.getBukkitEntity();
        slime.setSize(4);

        clickEntity.updateDataWatcher();

        // ToDo: change index for different server version (currently support 1.8/1.9)
        clickEntity.setDataWatcher(new EntityData<>(0, EntityDataTypes.BYTE, (byte) 0x20)); // Invisibility
        //clickEntity.setDataWatcher(5, true); // No gravity - does not work
    }

    @Override
    public void setVisibilityHandler(FakeEntityVisibilityHandler visibilityHandler) {
        if (visibilityHandler != null) {
            super.setVisibilityHandler(visibilityHandler);

            if (clickEntity != null) {
                clickEntity.setVisibilityHandler(visibilityHandler);
            }
        }
    }

    @Override
    public void remove() {
        super.remove();
        if (clickEntity != null) {
            clickEntity.remove();
        }
    }
}
