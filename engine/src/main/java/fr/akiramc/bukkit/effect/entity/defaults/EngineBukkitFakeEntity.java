package fr.akiramc.bukkit.effect.entity.defaults;

import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.*;
import fr.akiramc.bukkit.effect.entity.EngineFakeEntity;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityWrapper;
import fr.akiramc.bukkit.util.BukkitDataWatcherConverter;
import fr.akiramc.bukkit.util.nms.access.NMS;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@Getter
public class EngineBukkitFakeEntity extends EngineFakeEntity implements BukkitFakeEntity {
    protected final EntityType entityType;
    protected final Entity bukkitEntity;

    protected final boolean living;

    protected final Map<Integer, EntityData<?>> dataWatcher = new HashMap<>();

    protected final Set<Integer> dataWatcherUpdateIndex = new HashSet<>();
    protected final Set<UUID> dataWatcherUpdateViewers = new HashSet<>();
    protected Set<EquipmentSlot> equipmentSlots;
    protected int dataWatcherUpdated;

    public EngineBukkitFakeEntity(int entityId, Location location, EntityType entityType) {
        super(entityId, location);
        this.entityType = entityType;
        living = entityType.isAlive();
        setEntityHandler(new FakeBukkitEntityHandler());
        bukkitEntity = NMS.getEntityAccess().createEntityInstance(entityType);
        updateDataWatcher();
    }

    @Override
    public EntityType getEntityType() {
        return entityType;
    }

    @Override
    public <T> T getBukkitEntity() {
        return (T) bukkitEntity;
    }

    @Override
    public EntityData<?> getDataWatcher(int i) {
        return dataWatcher.get(i);
    }

    /*
    https://wiki.vg/index.php?title=Entity_metadata&oldid=7415#Entity // 1.8+
    https://wiki.vg/index.php?title=Entity_metadata&oldid=14048#Entity // 1.12+
    https://wiki.vg/index.php?title=Entity_metadata&oldid=16539#Entity // 1.16.5+
     */
    @Override
    public void setDataWatcher(EntityData<?> value) {
        dataWatcher.put(value.getIndex(), value);
        if (!getViewers().isEmpty()) {
            WrapperPlayServerEntityMetadata packet = new WrapperPlayServerEntityMetadata(getEntityId(), Collections.singletonList(value));
            for (Player viewer : getViewers()) {
                NMS.getPlayerAccess().sendPacket(viewer, packet);
            }
        }
    }

    @Override
    public void updateDataWatcher() {
        updateDataWatcherFromEntity();
        updateDataWatcher0(null, null);
    }

    @Override
    public void updateDataWatcher(int id) {
        updateDataWatcher0(id, null);
    }

    @Override
    public void updateDataWatcher(int id, Collection<Player> viewers) {
        updateDataWatcher0(id, viewers);
    }

    public void updateDataWatcher0(Integer id, Collection<Player> viewers) {
        if (dataWatcherUpdated == 3) {
            return;
        }
        if (id != null) {
            if (dataWatcherUpdated == 2) {
                return;
            }
            dataWatcherUpdateIndex.add(id);
            if (viewers != null) {
                for (Player viewer : viewers) {
                    dataWatcherUpdateViewers.add(viewer.getUniqueId());
                }
                dataWatcherUpdated = 1;
            } else {
                dataWatcherUpdateViewers.clear();
                dataWatcherUpdated = 2;
            }
        } else {
            dataWatcherUpdateIndex.clear();
            dataWatcherUpdateViewers.clear();
            dataWatcherUpdated = 3;
        }
    }

    public void sendDataWatcher() {
        if (dataWatcherUpdated == 0) {
            return;
        }

        dataWatcherUpdated = 0;
        if (!getViewers().isEmpty()) {
            List<EntityData<?>> dataWatcherToUpdate;
            if (dataWatcherUpdateIndex.isEmpty()) {
                dataWatcherToUpdate = new ArrayList<>(dataWatcher.values());
            } else {
                dataWatcherToUpdate = new ArrayList<>(dataWatcherUpdateIndex.size());
                for (int index : dataWatcherUpdateIndex) {
                    dataWatcherToUpdate.add(dataWatcher.get(index));
                }
            }

            WrapperPlayServerEntityMetadata packet = new WrapperPlayServerEntityMetadata(getEntityId(), dataWatcherToUpdate);
            for (Player viewer : getViewers()) {
                if (dataWatcherUpdateViewers.isEmpty() || dataWatcherUpdateViewers.contains(viewer.getUniqueId())) {
                    NMS.getPlayerAccess().sendPacket(viewer, packet);
                }
            }
        }
        dataWatcherUpdateIndex.clear();
        dataWatcherUpdateViewers.clear();
    }

    @Override
    public void updateEquipment(EquipmentSlot slot) {
        if (equipmentSlots == null) {
            equipmentSlots = EnumSet.noneOf(EquipmentSlot.class);
        }

        equipmentSlots.add(slot);

        if (!getViewers().isEmpty()) {
            WrapperPlayServerEntityEquipment packet = getEquipmentPacket(slot);
            if (packet == null) {
                return;
            }
            for (Player viewer : getViewers()) {
                NMS.getPlayerAccess().sendPacket(viewer, packet);
            }
        }
    }

    private void updateDataWatcherFromEntity() {
        for (EntityData<?> entityData : BukkitDataWatcherConverter.convert(bukkitEntity)) {
            dataWatcher.put(entityData.getIndex(), entityData);
        }
    }

    private WrapperPlayServerEntityEquipment getEquipmentPacket(EquipmentSlot slot) {
        ItemStack itemStack = getEquipmentItemStack(slot);
        if (itemStack == null) {
            return null;
        }
        return new WrapperPlayServerEntityEquipment(getEntityId(), List.of(new Equipment(slot, SpigotConversionUtil.fromBukkitItemStack(itemStack))));
    }

    private ItemStack getEquipmentItemStack(EquipmentSlot slot) {
        if (bukkitEntity instanceof ArmorStand armorStand) {
            return switch (slot) {
                case HELMET -> armorStand.getHelmet();
                case CHEST_PLATE -> armorStand.getChestplate();
                case LEGGINGS -> armorStand.getLeggings();
                case BOOTS -> armorStand.getBoots();
                case MAIN_HAND -> armorStand.getItemInHand();
                default -> null;
            };
        }
        return null;
    }

    public class FakeBukkitEntityHandler extends FakeEntityWrapper {

        @Override
        public void onShow(FakeEntity entity, Collection<Player> viewers) {
            PacketWrapper<?> spawnPacket;

            Location location = entity.getRealLocation();
            if (living) {
                spawnPacket = new WrapperPlayServerSpawnLivingEntity(getEntityId(), bukkitEntity.getUniqueId(),
                        SpigotConversionUtil.fromBukkitEntityType(entityType), new Vector3d(location.getX(),
                        location.getY(), location.getZ()), location.getYaw(), location.getPitch(),
                        0.0f, new Vector3d(), new ArrayList<>(dataWatcher.values()));
            } else {
                spawnPacket = new WrapperPlayServerSpawnEntity(getEntityId(), Optional.of(bukkitEntity.getUniqueId()),
                        SpigotConversionUtil.fromBukkitEntityType(entityType), new Vector3d(location.getX(),
                        location.getY(), location.getZ()), location.getYaw(), location.getPitch(),
                        0.0f, 0, Optional.empty());
            }

            for (Player viewer : viewers) {
                if (EngineBukkitFakeEntity.this.spawnHandler != null) {
                    EngineBukkitFakeEntity.this.spawnHandler.onSpawn(entity, viewer);
                }
                NMS.getPlayerAccess().sendPacket(viewer, spawnPacket);
            }

            if (equipmentSlots != null) {
                for (EquipmentSlot slot : equipmentSlots) {
                    WrapperPlayServerEntityEquipment packet = getEquipmentPacket(slot);
                    if (packet == null) {
                        return;
                    }
                    for (Player viewer : getViewers()) {
                        NMS.getPlayerAccess().sendPacket(viewer, packet);
                    }
                }
            }
        }

        @Override
        public void onTeleport(FakeEntity entity, Collection<Player> viewers, Location from) {
            Location location = entity.getRealLocation();
            WrapperPlayServerEntityTeleport teleportPacket = new WrapperPlayServerEntityTeleport(getEntityId(),
                    new Vector3d(location.getX(), location.getY(), location.getZ()),
                    location.getYaw(), location.getPitch(), true);
            for (Player viewer : viewers) {
                NMS.getPlayerAccess().sendPacket(viewer, teleportPacket);
            }
        }

        @Override
        public void onMove(FakeEntity entity, Collection<Player> viewers, Location from) {
            onTeleport(entity, viewers, from);
        }

        @Override
        public void onHide(FakeEntity entity, Collection<Player> viewers) {
            WrapperPlayServerDestroyEntities packet = new WrapperPlayServerDestroyEntities(entity.getEntityId());
            for (Player viewer : viewers) {
                NMS.getPlayerAccess().sendPacket(viewer, packet);
            }
        }
    }
}
