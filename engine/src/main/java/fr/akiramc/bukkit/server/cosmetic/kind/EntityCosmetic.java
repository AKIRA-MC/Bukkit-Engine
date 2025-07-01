package fr.akiramc.bukkit.server.cosmetic.kind;

import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.BukkitFakeEntity;
import org.bukkit.entity.Entity;

import java.util.Collection;

public interface EntityCosmetic extends SpawnCosmetic {

    Collection<EntityWrapper> getEntities();

    sealed interface EntityWrapper permits Fake, Bukkit {
        Entity asEntity();
        void remove();
    }

    record Fake(FakeEntity entity) implements EntityWrapper {

        @Override
        public Entity asEntity() {
            return entity instanceof BukkitFakeEntity bukkitFakeEntity ? bukkitFakeEntity.getBukkitEntity() : null;
        }

        @Override
        public void remove() {
            entity.remove();
        }
    }

    record Bukkit(Entity entity) implements EntityWrapper {

        @Override
        public Entity asEntity() {
            return entity;
        }

        @Override
        public void remove() {
            entity.remove();
        }
    }

}