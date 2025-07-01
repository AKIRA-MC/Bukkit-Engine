package fr.akiramc.bukkit.server.cosmetic.animation.holder;

import fr.akiramc.bukkit.server.cosmetic.animation.part.ArmorStandPart;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityTeleport;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.lang.reflect.Method;

@Deprecated
class BukkitAnimationFactory implements AnimationHolderFactory {

    public static final BukkitAnimationFactory INSTANCE = new BukkitAnimationFactory();

    private BukkitAnimationFactory() {
    }

    @Override
    public AnimationHolder createAnimationHolder(Location location) {

        ArmorStand stand = location.getWorld().spawn(location, ArmorStand.class);
        stand.setGravity(false);

        return new BukkitAnimationHolder(stand);
    }

    private static class BukkitAnimationHolder implements AnimationHolder {

        private final ArmorStand stand;

        BukkitAnimationHolder(ArmorStand stand) {
            this.stand = stand;
        }

        @Override
        public Vector getVector(ArmorStandPart part) {
            return part.getVector(this.stand);
        }

        @Override
        public void setVector(ArmorStandPart part, Vector vector) {
            part.setVector(this.stand, vector);
        }

        @Override
        public void teleport(Location location) {
            ((CraftEntity) stand).getHandle().setPositionRotation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
            Packet<?> packet = new PacketPlayOutEntityTeleport(((CraftEntity) stand).getHandle());
            for (Player player : stand.getWorld().getPlayers())
                ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
        }

        @Override
        public Location getLocation() {
            return this.stand.getLocation();
        }

        @Override
        public void setEquipment(EquipmentSlot slot, ItemStack stack) {

            try {
                EntityEquipment equipment = stand.getEquipment();

                Method method = equipment.getClass().getDeclaredMethod("setEquipment", int.class, ItemStack.class);
                method.setAccessible(true);

                method.invoke(equipment, slot.ordinal(), stack);

            } catch (Exception e){
                e.printStackTrace();
            }

        }

        @Override
        public void setSmall(boolean small) {
            this.stand.setSmall(small);
        }

        @Override
        public void setArms(boolean arms) {
            this.stand.setArms(arms);
        }

        @Override
        public void setBasePlate(boolean basePlate) {
            this.stand.setBasePlate(basePlate);
        }

        @Override
        public void setVisible(boolean visible) {
            this.stand.setVisible(visible);
        }

        @Override
        public void updateMetaData() {

        }

        @Override
        public void remove() {
            this.stand.remove();
        }

    }

}
