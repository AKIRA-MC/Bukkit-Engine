package fr.akiramc.bukkit.server.cosmetic.type.mount;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerAttachEntity;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.server.cosmetic.Cosmetic;
import fr.akiramc.bukkit.server.cosmetic.CosmeticItem;
import fr.akiramc.bukkit.server.cosmetic.holder.CosmeticHolder;
import fr.akiramc.bukkit.server.cosmetic.kind.EntityCosmetic;
import fr.akiramc.bukkit.server.cosmetic.player.CosmeticPlayer;
import fr.akiramc.bukkit.server.cosmetic.type.mount.creator.MountCreator;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

public abstract class MountCosmetic<C extends MountCosmeticConfig> extends Cosmetic<C> implements EntityCosmetic {

    public MountCosmetic(CosmeticItem item) {
        super(item);
    }

    public MountCosmetic(CosmeticItem item, CosmeticHolder owner) {
        super(item, owner);
    }

    public static class Simple extends MountCosmetic<MountCosmeticConfig.Simple> {

        private Entity entity;

        public Simple(CosmeticItem item) {
            super(item);
        }

        public Simple(CosmeticItem item, CosmeticHolder owner) {
            super(item, owner);
        }

        @Override
        protected Class<MountCosmeticConfig.Simple> configClass() {
            return MountCosmeticConfig.Simple.class;
        }

        @Override
        protected MountCosmeticConfig.Simple createConfig() {
            return new MountCosmeticConfig.Simple();
        }

        @Override
        public Cosmetic<MountCosmeticConfig.Simple> copy(CosmeticHolder holder) {
            return new Simple(this.getItem(), holder);
        }

        @Override
        public void spawn() {

            Location location = this.owner.getLocation();
            this.entity = MountCreator.createEntity(location, this.config.getType(), this.config.getControls(), true);
            EntityCosmetic.makeSilent(this.entity);

            BukkitEngine.getInstance().getServer().getScheduler().runTaskLaterAsynchronously(BukkitEngine.getInstance(), () -> {

                if(!this.entity.isValid())
                    return;

                if(this.owner instanceof CosmeticPlayer player) {

                    Player bukkitPlayer = player.asBukkit();
                    this.entity.setPassenger(bukkitPlayer);
                    //BukkitAPI.sendPacket(bukkitPlayer, new WrapperPlayServerAttachEntity(bukkitPlayer.getEntityId(), this.entity.getEntityId(), false));
                }
            }, 15);

        }

        @Override
        public void destroy() {

        }

        @Override
        public Collection<EntityWrapper> getEntities() {
            return List.of(new Bukkit(this.entity));
        }

    }

}
