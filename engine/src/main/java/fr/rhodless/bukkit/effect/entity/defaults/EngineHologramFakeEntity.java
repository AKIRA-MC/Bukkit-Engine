package fr.rhodless.bukkit.effect.entity.defaults;

import com.google.common.base.Preconditions;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;

public class EngineHologramFakeEntity extends EngineHologram implements HologramFakeEntity {

    public EngineHologramFakeEntity(int entityId, Location location, String text) {
        super(entityId, location, EntityType.ARMOR_STAND);

        Preconditions.checkNotNull(text);

        ArmorStand armorStand = getBukkitEntity();
        armorStand.setGravity(false);
        armorStand.setVisible(false);
        armorStand.setCustomNameVisible(true);
        armorStand.setCustomName(text);
        armorStand.setSmall(false);
        armorStand.setBasePlate(false);
        armorStand.setArms(false);
        armorStand.setMarker(true);

        updateDataWatcher();
    }

    @Override
    public String getText() {
        ArmorStand armorStand = getBukkitEntity();
        return armorStand.getCustomName();
    }

    @Override
    public void setText(String text) {
        Preconditions.checkNotNull(text);
        ArmorStand armorStand = getBukkitEntity();
        armorStand.setCustomName(text);
        updateDataWatcher();
    }

    @Override
    public Location transformLocation(Location old) {
        Location _new = old.clone();
        _new.setYaw(0.0f);
        _new.setPitch(0.0f);
        return _new.add(0.0, -0.23, 0.0);
    }
}
