package fr.rhodless.bukkit.util.nms.access;

import fr.rhodless.bukkit.util.nms.access.util.BoundingBox;
import net.minecraft.server.v1_8_R3.AxisAlignedBB;
import net.minecraft.server.v1_8_R3.EntityArrow;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftLivingEntity;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.util.Vector;

import java.lang.reflect.Field;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class EntityAccess {

    private static final Field entityCountStaticField;
    private static final Field invulnerableField;

    static {
        try {
            entityCountStaticField = net.minecraft.server.v1_8_R3.Entity.class.getDeclaredField("entityCount");
            entityCountStaticField.setAccessible(true);

            invulnerableField = net.minecraft.server.v1_8_R3.Entity.class.getDeclaredField("invulnerable");
            invulnerableField.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    public int getNextEntityId() {
        try {
            int entityId = entityCountStaticField.getInt(null);
            entityCountStaticField.setInt(null, entityId + 1);
            return entityId;
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public Entity createEntityInstance(EntityType entityType) {
        CraftWorld craftWorld = (CraftWorld) Bukkit.getServer().getWorlds().get(0);
        return craftWorld.createEntity(new Location(craftWorld, 0.0, 0.0, 0.0), entityType.getEntityClass()).getBukkitEntity();
    }

    public BoundingBox getBoundingBox(Entity entity) {
        AxisAlignedBB bb = ((CraftEntity) entity).getHandle().getBoundingBox();
        return BoundingBox.of(new Vector(bb.a, bb.b, bb.c), new Vector(bb.d, bb.e, bb.f));
    }

    public void moveEntity(Entity entity, double dx, double dy, double dz) {
        ((CraftEntity) entity).getHandle().move(dx, dy, dz);
    }

    public void checkMovement(HumanEntity entity, double dx, double dy, double dz) {
        ((CraftHumanEntity) entity).getHandle().checkMovement(dx, dy, dz);
    }

    public void setInvulnerable(Entity entity, boolean invulnerable) {
        // ToDo: this is too heavy, find a new solution
        net.minecraft.server.v1_8_R3.Entity nmsEntity = ((CraftEntity) entity).getHandle();
        try {
            invulnerableField.set(nmsEntity, invulnerable);
        } catch (IllegalAccessException exception) {
            throw new RuntimeException(exception);
        }
    }

    public void setSilent(Entity entity, boolean silent) {
        net.minecraft.server.v1_8_R3.Entity nmsEntity = ((CraftEntity) entity).getHandle();
        nmsEntity.b(silent);
    }

    public Arrow respawnArrow(EntityShootBowEvent event) {
        Arrow oldArrow = (Arrow) event.getProjectile();
        EntityArrow entityArrow = new EntityArrow(((CraftWorld) oldArrow.getWorld()).getHandle(),
                oldArrow.getLocation().getX(), oldArrow.getLocation().getY(), oldArrow.getLocation().getZ());
        entityArrow.projectileSource = event.getEntity();
        entityArrow.shooter = ((CraftLivingEntity) event.getEntity()).getHandle();
        entityArrow.fromPlayer = (event.getBow().containsEnchantment(Enchantment.ARROW_INFINITE)
                || ((Player) event.getEntity()).getGameMode().equals(GameMode.CREATIVE)) ? 0 : 1;

        ((CraftWorld) event.getEntity().getWorld()).getHandle().addEntity(entityArrow);

        Arrow arrow = (Arrow) entityArrow.getBukkitEntity();
        arrow.setShooter(oldArrow.getShooter());
        arrow.setCritical(oldArrow.isCritical());
        arrow.setVelocity(oldArrow.getVelocity());
        arrow.setFireTicks(oldArrow.getFireTicks());
        arrow.setKnockbackStrength(oldArrow.getKnockbackStrength());
        return arrow;
    }
}
