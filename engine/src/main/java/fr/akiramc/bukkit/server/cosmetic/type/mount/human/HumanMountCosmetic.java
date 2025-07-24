package fr.akiramc.bukkit.server.cosmetic.type.mount.human;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerAttachEntity;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.FakeEntityHandler;
import fr.akiramc.bukkit.effect.entity.defaults.EngineHumanFakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.HumanFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityWrapper;
import fr.akiramc.bukkit.server.cosmetic.Cosmetic;
import fr.akiramc.bukkit.server.cosmetic.CosmeticItem;
import fr.akiramc.bukkit.server.cosmetic.holder.CosmeticHolder;
import fr.akiramc.bukkit.server.cosmetic.kind.EntityCosmetic;
import fr.akiramc.bukkit.server.cosmetic.kind.UpdatableCosmetic;
import fr.akiramc.bukkit.server.cosmetic.player.CosmeticPlayer;
import fr.akiramc.bukkit.server.cosmetic.type.mount.MountCosmetic;
import fr.akiramc.bukkit.server.cosmetic.type.mount.MountCosmeticConfig;
import fr.akiramc.bukkit.server.cosmetic.type.mount.creator.MountCreator;
import fr.akiramc.bukkit.server.cosmetic.type.mount.creator.MountEntity;
import fr.akiramc.bukkit.util.Skin;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class HumanMountCosmetic extends MountCosmetic<HumanMountCosmetic.Config> implements UpdatableCosmetic {

    private Entity entity;

    @Getter
    private HumanFakeEntity human;

    public HumanMountCosmetic(CosmeticItem item) {
        super(item);
    }

    public HumanMountCosmetic(CosmeticItem item, CosmeticHolder owner) {
        super(item, owner);
    }

    @Override
    public void update(long tick) {

        if(entity == null || !entity.isValid() || this.human == null || !this.human.isAlive())
            return;

        this.human.teleport(this.entity.getLocation());

    }

    @Override
    protected Class<Config> configClass() {
        return Config.class;
    }

    @Override
    protected Config createConfig() {
        return new Config(
                new MountEntity.Config(),
                new Skin(
                        "ewogICJ0aW1lc3RhbXAiIDogMTc1MzE4OTYzMDE3MCwKICAicHJvZmlsZUlkIiA6ICJmOWQ0YzBkNDY2OWY0YTVkODg1MGZjYTNkMzQ0YjY2NSIsCiAgInByb2ZpbGVOYW1lIiA6ICJQYWRhbmdHYXMiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWM1MGY1ZGUzMTIxOWM0YTJhOTg1YTJmM2MxZjM1ZjA0NjkzMmQ3OWZlZDQyY2VhMGYzMGFjNmJjZTNjMDk4ZSIKICAgIH0KICB9Cn0=",
                        "xSllgy4d1tbMsYDyKkm3V8BhmbUGXbpsWMYe9WKfcn7Aotu3fUFKm3y62q5pHAmeL2sYHSUJcBV5c+gigB2NHYwZSGXb/7dD9ZChMawcWvpEYwvuAMHOg/aZ8ITcc9kJxjRm0jsc3v9BxwUy3BdYi81ZT6UQpyQR2iozcPeaB2Cwl3BRj0iEjfwNzSu8SEvL7MaS4TeOEKE5KG5PgZMhW97oeB/2Fuu8uPLv4wxPrV9018arR5P1bqWz7S/HOUp/K3eICu9qG+RcOzDH7BBtBwsipJq8RVBIW8/+t/LX/iFOdwO81qrr2/3120xRRtNEfgQyeTaoYl8KNUQjiKLpT+qWVcYPvn5TZBWd+SgiB5bEbjQemtLoZQ6dGq4l2pfjYN+tfff4Pmbv69IYhpCQSoVgwZBrB91XJS9l94o+i8X4XG0bR9LiS/JBeYvHM9nkgKjcX3XrLN+yTTLr02gqiW775rgSLePYVP/wVhJOJBSa3UsQdnexrbD76/g/Rq0jyQ6gyaZWXkznvjGl8n4SD28Q810jJvdCaiIQV4iG8lt9U80tcWtx7qpAP+9h1QwNGN7wbdK/Sb/I16SLGPaB0viyprDwjYuMuLveHh7LZCk+L35/0MJ+8q0UYuaRL5ORlbcspnbbW5VCFOy8p6AAcJ2JFWElKyQ5ML+Wq5j88nY="
                )
        );
    }

    @Override
    public Cosmetic<Config> copy(CosmeticHolder holder) {
        return new HumanMountCosmetic(getItem(), holder);
    }

    @Override
    public Collection<EntityWrapper> getEntities() {
        List<EntityWrapper> entities = new ArrayList<>(2);
        if(this.entity != null && this.entity.isValid())
            entities.add(new Bukkit(entity));

        if(this.human != null && this.human.isAlive())
            entities.add(new Fake(this.human));

        return entities;
    }

    @Override
    public void spawn() {

        Location location = this.owner.getLocation();
        this.entity = MountCreator.createEntity(location, EntityType.ARMOR_STAND, e -> {
            if(e instanceof ArmorStand stand)
                stand.setVisible(false);
            if(e instanceof LivingEntity living)
                living.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 1, false, false));
            if(e instanceof Zombie zombie)
                zombie.setBaby(false);
        }, this.config.getControls(), owner instanceof CosmeticPlayer);
        EntityCosmetic.makeSilent(this.entity);

        FakeEntityHandler entityHandler = BukkitAPI.getEffectHandler().getFakeEntityHandler();
        EngineHumanFakeEntity human = (EngineHumanFakeEntity) entityHandler.spawnHumanEntity(location);
        this.human = human;
        this.human.setBodyAlignment(false);
        this.human.setSkin(this.config.getSkin());

        if(owner instanceof CosmeticPlayer cosmeticPlayer) {
            Player player = cosmeticPlayer.asBukkit();
            this.entity.setPassenger(player);
        }

        FakeEntityWrapper baseHandler = human.getEntityHandler();
        human.setEntityHandler(new FakeEntityWrapper() {

            @Override
            public void onShow(FakeEntity entity, Collection<Player> viewers) {
                baseHandler.onShow(entity, viewers);
                updateRide(viewers);
            }

            @Override
            public void onHide(FakeEntity entity, Collection<Player> viewers) {
                baseHandler.onHide(entity, viewers);
            }

            @Override
            public void onMove(FakeEntity entity, Collection<Player> viewers, Location from) {
                baseHandler.onMove(entity, viewers, from);
            }

            @Override
            public void onTeleport(FakeEntity entity, Collection<Player> viewers, Location from) {
                baseHandler.onTeleport(entity, viewers, from);
            }

            private void updateRide(Collection<Player> viewers) {
                WrapperPlayServerAttachEntity attachEntity = new WrapperPlayServerAttachEntity(owner.getEntityId(), human.getEntityId(), false);
                for (Player viewer : viewers)
                    BukkitAPI.sendPacket(viewer, attachEntity);
            }

        });

    }

    @Override
    public void destroy() {

    }

    @Getter
    public static class Config extends MountCosmeticConfig {

        private Skin skin;

        public Config() {
        }

        public Config(MountEntity.Config controls, Skin skin) {
            super(controls);
            controls.setSpeed(MountEntity.SPEED * 2);
            this.skin = skin;
        }

        @Override
        public void loadFromYml(ConfigurationSection section) {
            super.loadFromYml(section);

            ConfigurationSection skinSection = section.getConfigurationSection("skin");
            this.skin = new Skin(
                skinSection.getString("value"),
                skinSection.getString("signature")
            );
        }

        @Override
        public void saveToYml(ConfigurationSection section) {
            super.saveToYml(section);

            ConfigurationSection skinSection = section.createSection("skin");
            skinSection.set("value", skin.getValue());
            skinSection.set("signature", skin.getSignature());
        }

    }

}
