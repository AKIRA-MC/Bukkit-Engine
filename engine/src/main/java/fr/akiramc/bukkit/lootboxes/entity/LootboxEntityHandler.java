package fr.akiramc.bukkit.lootboxes.entity;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.BukkitFakeEntity;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.hologram.HologramBuilder;
import fr.akiramc.bukkit.hologram.line.TextLine;
import fr.akiramc.bukkit.lootboxes.LootboxHandler;
import fr.akiramc.bukkit.lootboxes.entity.interaction.LootBoxInteraction;
import fr.akiramc.bukkit.lootboxes.entity.layer.LootboxLayer;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LootboxEntityHandler {

    public static final double HEAD_SIZE = 0.5; // taille d'une tête, 8 pixels = 0.5 blocs
    public static final double LAYER_SPACING = 0.6; // espacement vertical entre les couches (ajusté pour plus de place)

    private final LootboxHandler handler;
    private final Set<LootboxEntity> lootboxEntities = new HashSet<>(2);

    public LootboxEntityHandler(LootboxHandler handler) {
        this.handler = handler;
    }

    public void spawn(LootboxEntity entity) {
        this.placeLootbox(entity, entity.getCenter(), LootboxEntity.LOOTBOX_LAYERS);
        this.lootboxEntities.add(entity);
    }

    public void kill(){
        for (LootboxEntity lootboxEntity : this.lootboxEntities) {
            lootboxEntity.kill();
        }
    }

    public void add(LootboxEntity lootboxEntity){
        this.lootboxEntities.add(lootboxEntity);
    }

    public void placeLootbox(LootboxEntity lootboxEntity, Location center, List<LootboxLayer> layers) {
        if (layers == null || layers.isEmpty()) {
            throw new IllegalArgumentException("layers cannot be empty empty");
        }

        Multimap<Integer, LootboxPart> lootboxParts = HashMultimap.create();

        int width = layers.getFirst().getWidth();
        int depth = layers.getFirst().getDepth();
        for (LootboxLayer layer : layers) {
            if (layer.getWidth() != width || layer.getDepth() != depth) {
                throw new IllegalArgumentException("layer width and depth do not match");
            }
        }

        double offsetX = -(width * HEAD_SIZE) / 2.0;
        double offsetY = 0;
        double offsetZ = -(depth * HEAD_SIZE) / 2.0;

        float centerYaw = center.getYaw();

        for (int y = 0; y < layers.size(); y++) {
            LootboxLayer layer = layers.get(y);
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < depth; z++) {
                    ItemStack skull = layer.getSkullAt(x, z);
                    if (skull == null) continue;

                    double relativeX = offsetX + (x * HEAD_SIZE);
                    double relativeY = offsetY + (y * LAYER_SPACING);
                    double relativeZ = offsetZ + (z * HEAD_SIZE);

                    double rotatedX = center.getX() + (relativeX * Math.cos(Math.toRadians(centerYaw)) - relativeZ * Math.sin(Math.toRadians(centerYaw)));
                    double rotatedZ = center.getZ() + (relativeX * Math.sin(Math.toRadians(centerYaw)) + relativeZ * Math.cos(Math.toRadians(centerYaw)));
                    double posY = center.getY() + relativeY;

                    BlockFace blockFace = layer.getBlockFaceAt(x, z);
                    float localYaw = blockFace != null ? getYawFromBlockFace(blockFace) : 0.0f;

                    float finalYaw = (centerYaw + localYaw) % 360.0f;

                    Location armorStandLocation = new Location(center.getWorld(), rotatedX, posY, rotatedZ, finalYaw, 0);
                    armorStandLocation.getChunk().load();

                    LootboxPart fakeEntity = this.spawnArmorStand(armorStandLocation, skull, lootboxEntity, blockFace);

                    lootboxParts.put(y, fakeEntity);
                }
            }
        }

        double avgX = 0, avgZ = 0;
        int count = lootboxParts.size();
        for (LootboxPart part : lootboxParts.values()) {
            Location loc = part.fakeEntity().getLocation();
            avgX += loc.getX();
            avgZ += loc.getZ();
        }
        avgX /= count;
        avgZ /= count;

        Location hologramLocation = new Location(center.getWorld(), avgX, center.getY() + 3.0, avgZ);
        this.spawnHologram(hologramLocation, lootboxEntity);

        lootboxEntity.setParts(lootboxParts);
    }

    private LootboxPart spawnArmorStand(Location location, ItemStack skull, LootboxEntity lootboxEntity, BlockFace face) {
        BukkitFakeEntity fakeEntity = BukkitAPI.getEffectHandler()
                .getFakeEntityHandler()
                .spawnBukkitEntity(EntityType.ARMOR_STAND, location);

        ArmorStand bukkitEntity = fakeEntity.getBukkitEntity();
        bukkitEntity.setHelmet(skull);
        bukkitEntity.setGravity(false);
        bukkitEntity.setVisible(false);
        bukkitEntity.setSmall(false);
        bukkitEntity.setBasePlate(false);

        fakeEntity.updateEquipment(EquipmentSlot.HELMET);
        fakeEntity.updateDataWatcher();

        fakeEntity.setInteractionHandler(new LootBoxInteraction(lootboxEntity));
        return new LootboxPart(fakeEntity, face);
    }

    private void spawnHologram(Location location, LootboxEntity lootboxEntity){
        HologramBuilder line = new HologramBuilder(location)
                .line(new TextLine("§a3 disponible(s) !"))
                .line(new TextLine("§6§lLootboxes"))
                .line(new TextLine("§f§l» §e§lClique §f§l«"));

        Hologram build = line.build();
        lootboxEntity.setHologram(build);
    }

    private float getYawFromBlockFace(BlockFace face) {
        return switch (face) {
            case NORTH -> 180.0f;
            case EAST -> 270.0f;
            case SOUTH -> 0.0f;
            case WEST -> 90.0f;
            case NORTH_EAST -> 225.0f;
            case NORTH_WEST -> 135.0f;
            case SOUTH_EAST -> 315.0f;
            case SOUTH_WEST -> 45.0f;
            default -> 0.0f;
        };
    }


}