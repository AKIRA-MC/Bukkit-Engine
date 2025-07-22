package fr.akiramc.bukkit.server.cosmetic.type.mount.creator;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.spigot.optimization.pathsearch.AsyncNavigation;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.implementation.FieldAccessor;
import net.bytebuddy.implementation.MethodDelegation;
import net.bytebuddy.matcher.ElementMatchers;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.util.UnsafeList;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.metadata.FixedMetadataValue;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class MountCreator {

    private static final Field PATHFINDER_GOAL_SELECTOR_B;
    private static final Field PATHFINDER_GOAL_SELECTOR_C;

    private static final Field MOVE_CONTROLLER;
    private static final Field NAVIGATION;

    private static final BiMap<EntityType, Class<? extends Entity>> entityTypeMap = HashBiMap.create();
    private static final Map<Class<? extends Entity>, Class<? extends Entity>> MOUNTS = new HashMap<>();

    static {

        try {
            PATHFINDER_GOAL_SELECTOR_B = PathfinderGoalSelector.class.getDeclaredField("b");
            PATHFINDER_GOAL_SELECTOR_B.setAccessible(true);
            PATHFINDER_GOAL_SELECTOR_C = PathfinderGoalSelector.class.getDeclaredField("c");
            PATHFINDER_GOAL_SELECTOR_C.setAccessible(true);

            MOVE_CONTROLLER = EntityInsentient.class.getDeclaredField("moveController");
            MOVE_CONTROLLER.setAccessible(true);

            NAVIGATION = EntityInsentient.class.getDeclaredField("navigation");
            NAVIGATION.setAccessible(true);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        CraftWorld world = (CraftWorld) Bukkit.getWorlds().getFirst();
        Location location = new Location(world, 0, 0, 0);

        for (EntityType type : EntityType.values()) {

            if(type != EntityType.ARMOR_STAND) {
                if(!type.isSpawnable() || !type.isAlive())
                    continue;
            }

            try {
                Entity entity = world.createEntity(location, type.getEntityClass());
                if(entity == null)
                    continue;
                Class<? extends Entity> entityClass = entity.getClass();
                entityTypeMap.put(type, entityClass);
            } catch (Exception e) {
                // Some entity types may not be creatable in this way, skip them
                continue;
            }
        }

        MOUNTS.put(EntityMinecartRideable.class, MinecartMount.class);
        registerEntity("minecart-mount", 42, MinecartMount.class);
    }

    public static org.bukkit.entity.Entity createEntity(Location location, EntityType entityType, MountEntity.Config config, boolean addToWorld) {
        return createEntity(location, entityType, null, config, addToWorld);
    }

    public static org.bukkit.entity.Entity createEntity(Location location, EntityType entityType, Consumer<org.bukkit.entity.Entity> consumer, MountEntity.Config config, boolean addToWorld) {
        Class<? extends Entity> entityClass = entityTypeMap.get(entityType);
        if (entityClass == null)
            throw new IllegalArgumentException("Entity type " + entityType + " is not supported or not spawnable.");
        return createEntity(location, entityClass, consumer, config, addToWorld);
    }

    public static org.bukkit.entity.Entity createEntity(Location location, Class<? extends Entity> entityClass, MountEntity.Config config, boolean addToWorld) {
        return createEntity(location, entityClass, null, config, addToWorld);
    }

    public static org.bukkit.entity.Entity createEntity(Location location, Class<? extends Entity> entityClass, Consumer<org.bukkit.entity.Entity> consumer, MountEntity.Config config, boolean addToWorld) {

        try {
            Class<? extends Entity> mountClass = MOUNTS.get(entityClass);
            if (mountClass == null) {
                registerMount(entityClass);
                mountClass = MOUNTS.get(entityClass);
            }

            Constructor<? extends Entity> constructor = mountClass.getConstructor(World.class);
            World nmsWorld = ((CraftWorld) location.getWorld()).getHandle();
            Entity entity = constructor.newInstance(nmsWorld);
            if(entity instanceof MountEntity mount) {
                mount.setFlyable(config.isFlyable());
                mount.setSpeed(config.getSpeed());
                mount.setJump(config.getJump());
                mount.setStepAssist(config.getStepAssist());
                mount.setFollowPitch(config.isFollowPitch());
            }

            if(entity instanceof EntityInsentient insentient) {
                MOVE_CONTROLLER.set(insentient, new ControllerMove(insentient));
                NAVIGATION.set(insentient, new AsyncNavigation(insentient, nmsWorld));
            }

            entity.setPositionRotation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
            clearPathfinders(entity);

            org.bukkit.entity.Entity bukkit = entity.getBukkitEntity();
            bukkit.setMetadata("BYPASS_SPAWN", new FixedMetadataValue(BukkitEngine.getInstance(), true));

            if(consumer != null)
                consumer.accept(bukkit);

            if(addToWorld)
                entity.world.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);

            if(bukkit instanceof LivingEntity living) {
                living.setRemoveWhenFarAway(false);
                living.setMaxHealth(MountEntity.MAX_HEALTH);
                living.setHealth(living.getMaxHealth());
            }

            //if(entity instanceof MountEntity mount && mount.isFlyable()) {
            //    Bukkit.getPluginManager().registerEvents(new MountController(bukkit, mount), BukkitEngine.getInstance());
            //}

            return bukkit;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public static void registerMount(Class<? extends Entity> entityClass) {

        Class<? extends Entity> proxyClass = new ByteBuddy()
                .subclass(entityClass)
                .defineField("flyable", boolean.class, Modifier.PRIVATE)
                .defineField("sneaking", boolean.class, Modifier.PRIVATE)
                .defineField("speed", double.class, Modifier.PRIVATE)
                .defineField("jump", double.class, Modifier.PRIVATE)
                .defineField("stepAssist", float.class, Modifier.PRIVATE)
                .defineField("followPitch", boolean.class, Modifier.PRIVATE)
                .implement(MountEntity.class)

                .method(ElementMatchers.named("setFlyable").and(ElementMatchers.takesArguments(boolean.class)))
                .intercept(FieldAccessor.ofField("flyable"))
                .method(ElementMatchers.named("isFlyable").and(ElementMatchers.takesArguments(0)))
                .intercept(FieldAccessor.ofField("flyable"))

                .method(ElementMatchers.named("setSneaking").and(ElementMatchers.takesArguments(boolean.class)))
                .intercept(FieldAccessor.ofField("sneaking"))
                .method(ElementMatchers.named("isSneaking").and(ElementMatchers.takesArguments(0)))
                .intercept(FieldAccessor.ofField("sneaking"))

                .method(ElementMatchers.named("setSpeed").and(ElementMatchers.takesArguments(double.class)))
                .intercept(FieldAccessor.ofField("speed"))
                .method(ElementMatchers.named("getSpeed").and(ElementMatchers.takesArguments(0)))
                .intercept(FieldAccessor.ofField("speed"))

                .method(ElementMatchers.named("setJump").and(ElementMatchers.takesArguments(double.class)))
                .intercept(FieldAccessor.ofField("jump"))
                .method(ElementMatchers.named("getJump").and(ElementMatchers.takesArguments(0)))
                .intercept(FieldAccessor.ofField("jump"))

                .method(ElementMatchers.named("setStepAssist").and(ElementMatchers.takesArguments(float.class)))
                .intercept(FieldAccessor.ofField("stepAssist"))
                .method(ElementMatchers.named("getStepAssist").and(ElementMatchers.takesArguments(0)))
                .intercept(FieldAccessor.ofField("stepAssist"))

                .method(ElementMatchers.named("setFollowPitch").and(ElementMatchers.takesArguments(boolean.class)))
                .intercept(FieldAccessor.ofField("followPitch"))
                .method(ElementMatchers.named("isFollowPitch").and(ElementMatchers.takesArguments(0)))
                .intercept(FieldAccessor.ofField("followPitch"))

                .method(ElementMatchers.named("g").and(ElementMatchers.takesArguments(float.class, float.class))
                        .or(ElementMatchers.named("E"))
                        .or(ElementMatchers.named("m"))
                )
                .intercept(MethodDelegation.to(new MountInterceptor()))
                .make()
                .load(BukkitEngine.class.getClassLoader())
                .getLoaded();


        registerEntity(entityClass.getSimpleName() + "-mount", getEntityTypeId(entityClass), proxyClass);
        MOUNTS.put(entityClass, proxyClass);
    }

    private static int getEntityTypeId(Class<? extends Entity> entityClass) {
        try {
            Field field = EntityTypes.class.getDeclaredField("f");
            field.setAccessible(true);

            Map<Class<? extends Entity>, Integer> map = (Map<Class<? extends Entity>, Integer>) field.get(null);
            return map.get(entityClass);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    private static void registerEntity(String name, int id, Class<?> customClass) {
        try {
            ArrayList<Map<?, ?>> dataMap = new ArrayList<>();
            for (Field f : EntityTypes.class.getDeclaredFields()) {
                if (!f.getType().getSimpleName().equals(Map.class.getSimpleName())) continue;
                f.setAccessible(true);
                dataMap.add((Map<?, ?>) f.get(null));
            }
            if (dataMap.get(2).containsKey(id)) {
                dataMap.get(0).remove(name);
                dataMap.get(2).remove(id);
            }
            Method method = EntityTypes.class.getDeclaredMethod("a", Class.class, String.class, Integer.TYPE);
            method.setAccessible(true);
            method.invoke(null, customClass, name, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void clearPathfinders(Entity entity) {
        if(!(entity instanceof EntityInsentient insentient)) return;

        try {

            PATHFINDER_GOAL_SELECTOR_B.set(insentient.goalSelector, new UnsafeList<PathfinderGoalSelector>());
            PATHFINDER_GOAL_SELECTOR_B.set(insentient.targetSelector, new UnsafeList<PathfinderGoalSelector>());
            PATHFINDER_GOAL_SELECTOR_C.set(insentient.goalSelector, new UnsafeList<PathfinderGoalSelector>());
            PATHFINDER_GOAL_SELECTOR_C.set(insentient.targetSelector, new UnsafeList<PathfinderGoalSelector>());

        } catch (Exception exc) {
            exc.printStackTrace();
        }

    }

}