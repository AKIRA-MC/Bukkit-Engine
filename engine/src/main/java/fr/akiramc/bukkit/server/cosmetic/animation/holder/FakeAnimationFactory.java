package fr.akiramc.bukkit.server.cosmetic.animation.holder;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.FakeEntityHandler;
import fr.akiramc.bukkit.effect.entity.defaults.BukkitFakeEntity;
import fr.akiramc.bukkit.server.cosmetic.animation.part.ArmorStandPart;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

class FakeAnimationFactory implements AnimationHolderFactory {

    public static final FakeAnimationFactory INSTANCE = new FakeAnimationFactory();

    private FakeAnimationFactory() {
    }

    @Override
    public AnimationHolder createAnimationHolder(Location location) {

        FakeEntityHandler fakeEntityHandler = BukkitAPI.getEffectHandler().getFakeEntityHandler();
        BukkitFakeEntity bukkitFakeEntity = fakeEntityHandler.spawnBukkitEntity(EntityType.ARMOR_STAND, location);

        return new FakeAnimationHolder(bukkitFakeEntity);
    }

    private static class FakeAnimationHolder extends BukkitAnimationFactory.BukkitAnimationHolder {

        private final BukkitFakeEntity fakeEntity;

        FakeAnimationHolder(BukkitFakeEntity fakeEntity) {
            super(fakeEntity.getBukkitEntity());
            this.fakeEntity = fakeEntity;
        }

        private static com.github.retrooper.packetevents.protocol.player.EquipmentSlot toPE(EquipmentSlot slot) {
            switch (slot) {
                case HEAD -> {
                    return com.github.retrooper.packetevents.protocol.player.EquipmentSlot.HELMET;
                }
                case CHEST -> {
                    return com.github.retrooper.packetevents.protocol.player.EquipmentSlot.CHEST_PLATE;
                }
                case LEGS -> {
                    return com.github.retrooper.packetevents.protocol.player.EquipmentSlot.LEGGINGS;
                }
                case FEET -> {
                    return com.github.retrooper.packetevents.protocol.player.EquipmentSlot.BOOTS;
                }
                case HAND -> {
                    return com.github.retrooper.packetevents.protocol.player.EquipmentSlot.MAIN_HAND;
                }
            }
            throw new IllegalArgumentException("Unknown EquipmentSlot: " + slot);
        }

        @Override
        public void setEquipment(EquipmentSlot slot, ItemStack stack) {
            super.setEquipment(slot, stack);
            this.fakeEntity.updateEquipment(toPE(slot));
        }

        @Override
        public void setVector(ArmorStandPart part, Vector vector) {
            super.setVector(part, vector);
            updateMetaData();
        }

        @Override
        public void teleport(Location location) {
            this.fakeEntity.teleport(location);
        }

        @Override
        public Location getLocation() {
            return this.fakeEntity.getLocation();
        }

        @Override
        public void updateMetaData() {
            this.fakeEntity.updateDataWatcher();
        }

        @Override
        public void remove() {
            this.fakeEntity.remove();
        }

    }

}
