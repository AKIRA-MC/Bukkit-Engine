package fr.akiramc.bukkit.server.cosmetic.type.pet;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.server.cosmetic.Cosmetic;
import fr.akiramc.bukkit.server.cosmetic.CosmeticItem;
import fr.akiramc.bukkit.server.cosmetic.animation.AnimationTemplate;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolderFactory;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationPlayer;
import fr.akiramc.bukkit.server.cosmetic.holder.CosmeticHolder;
import fr.akiramc.bukkit.server.cosmetic.kind.EntityCosmetic;
import fr.akiramc.bukkit.server.cosmetic.kind.UpdatableCosmetic;
import fr.akiramc.bukkit.server.cosmetic.player.CosmeticPlayer;
import fr.akiramc.bukkit.server.cosmetic.type.mount.creator.MountCreator;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.PathfinderGoalSelector;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Collection;
import java.util.List;

public class PetCosmetic extends Cosmetic<PetCosmeticConfig> implements EntityCosmetic, UpdatableCosmetic {

    private AnimationPlayer player;
    private LivingEntity base;

    public PetCosmetic(CosmeticItem item) {
        super(item);
    }

    public PetCosmetic(CosmeticItem item, CosmeticHolder owner) {
        super(item, owner);
    }

    @Override
    public void update(long tick) {

        if(this.player != null && this.player.isPlaying())
            this.player.run();

    }

    @Override
    public void spawn() {

        Location location = this.owner.getLocation();
        EntityInsentient nms = (EntityInsentient) ((CraftWorld) location.getWorld()).createEntity(location, config.getBase().getEntityClass());

        this.base = (LivingEntity) nms.getBukkitEntity();
        EntityCosmetic.makeSilent(this.base);

        small(this.base);
        this.base.setMetadata("BYPASS_SPAWN", new FixedMetadataValue(BukkitEngine.getInstance(), true));
        this.base.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 1, false, false));

        if(owner instanceof CosmeticPlayer cosmeticPlayer) {

            nms.setPositionRotation(
                    location.getX(),
                    location.getY(),
                    location.getZ(),
                    location.getYaw(),
                    location.getPitch()
            );
            ((CraftWorld) location.getWorld()).getHandle().addEntity(nms, CreatureSpawnEvent.SpawnReason.CUSTOM);

            MountCreator.clearPathfinders(nms);
            PathfinderGoalSelector goalSelector = nms.goalSelector;
            goalSelector.a(0, new PathfinderFollowOwner(nms, ((CraftPlayer) cosmeticPlayer.asBukkit()).getHandle(), config.getSpeed(), 5, 3));

        }

        this.base.setAi(true);

        AnimationTemplate template = config.getTemplate();
        if(template != null) {
            this.player = new AnimationPlayer(() -> {

                Location loc = this.base.getLocation();
                return loc;

            }, AnimationHolderFactory.fake(), template);
            this.player.start();
        }

    }

    @Override
    public void destroy() {
        if(this.player != null) {
            this.player.stop();
            this.player.destroy();
        }
    }

    @Override
    protected Class<PetCosmeticConfig> configClass() {
        return PetCosmeticConfig.class;
    }

    @Override
    protected PetCosmeticConfig createConfig() {
        return new PetCosmeticConfig(EntityType.PIG, null);
    }

    @Override
    public Cosmetic<PetCosmeticConfig> copy(CosmeticHolder holder) {
        return new PetCosmetic(this.getItem(), holder);
    }

    @Override
    public Collection<EntityWrapper> getEntities() {
        if(this.base == null)
            return List.of();
        return List.of(new Bukkit(this.base));
    }

    private static void small(LivingEntity entity) {

        switch (entity) {
            case Slime slime -> slime.setSize(1);
            case Ageable ageable -> {
                ageable.setBaby();
                ageable.setAgeLock(true);
            }
            case Zombie zombie -> zombie.setBaby(true);
            default -> {
            }
        }

    }

}
