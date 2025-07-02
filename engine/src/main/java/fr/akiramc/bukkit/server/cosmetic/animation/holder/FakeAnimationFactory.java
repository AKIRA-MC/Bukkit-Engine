package fr.akiramc.bukkit.server.cosmetic.animation.holder;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.FakeEntityHandler;
import fr.akiramc.bukkit.effect.entity.defaults.BukkitFakeEntity;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;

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

        @Override
        public void teleport(Location location) {
            this.fakeEntity.setLocation(location);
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
