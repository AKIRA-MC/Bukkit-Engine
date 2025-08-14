package fr.akiramc.bukkit.server.cosmetic.animation.holder;

import fr.akiramc.bukkit.server.cosmetic.animation.part.ArmorStandPart;
import org.bukkit.Location;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public interface AnimationHolder {

    Vector getVector(ArmorStandPart part);
    void setVector(ArmorStandPart part, Vector vector);

    void teleport(Location location);
    Location getLocation();

    void setEquipment(EquipmentSlot slot, ItemStack stack);

    void setSmall(boolean small);
    void setArms(boolean arms);
    void setBasePlate(boolean basePlate);
    void setVisible(boolean visible);

    void updateMetaData();
    void remove();

}
