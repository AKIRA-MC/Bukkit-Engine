package fr.akiramc.bukkit.util;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.*;
import lombok.SneakyThrows;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EntityHider implements Listener {
    private static final Map<PacketTypeCommon, Class<? extends PacketWrapper<?>>> ENTITY_PACKETS = new HashMap<>() {{
        put(PacketType.Play.Server.ENTITY_METADATA, WrapperPlayServerEntityMetadata.class);
        put(PacketType.Play.Server.ENTITY_EQUIPMENT, WrapperPlayServerEntityEquipment.class);
        put(PacketType.Play.Server.ENTITY_TELEPORT, WrapperPlayServerEntityTeleport.class);
        put(PacketType.Play.Server.ENTITY_HEAD_LOOK, WrapperPlayServerEntityHeadLook.class);
        put(PacketType.Play.Server.ENTITY_VELOCITY, WrapperPlayServerEntityVelocity.class);
        put(PacketType.Play.Server.ENTITY_RELATIVE_MOVE, WrapperPlayServerEntityRelativeMove.class);
        put(PacketType.Play.Server.ENTITY_RELATIVE_MOVE_AND_ROTATION, WrapperPlayServerEntityRelativeMoveAndRotation.class);
        put(PacketType.Play.Server.ENTITY_ROTATION, WrapperPlayServerEntityRotation.class);
        put(PacketType.Play.Server.ENTITY_MOVEMENT, WrapperPlayServerEntityMovement.class);
        put(PacketType.Play.Server.ENTITY_EFFECT, WrapperPlayServerEntityEffect.class);
        put(PacketType.Play.Server.REMOVE_ENTITY_EFFECT, WrapperPlayServerRemoveEntityEffect.class);
        put(PacketType.Play.Server.ENTITY_ANIMATION, WrapperPlayServerEntityAnimation.class);
        put(PacketType.Play.Server.ENTITY_SOUND_EFFECT, WrapperPlayServerEntitySoundEffect.class);
        put(PacketType.Play.Server.ENTITY_STATUS, WrapperPlayServerEntityStatus.class);
        put(PacketType.Play.Server.SPAWN_ENTITY, WrapperPlayServerSpawnEntity.class);
        put(PacketType.Play.Server.SPAWN_LIVING_ENTITY, WrapperPlayServerSpawnLivingEntity.class);
        put(PacketType.Play.Server.SPAWN_PLAYER, WrapperPlayServerSpawnPlayer.class);
        put(PacketType.Play.Server.UPDATE_ATTRIBUTES, WrapperPlayServerUpdateAttributes.class);
    }};

    private final JavaPlugin plugin;

    private final Map<Entity, List<Player>> hiddenEntities = new HashMap<>();

    public EntityHider(JavaPlugin plugin) {
        this.plugin = plugin;

        PacketEvents.getAPI().getEventManager().registerListener(new PacketListener());
    }

    public void hideEntity(Player player, Entity entity) {
        if (!hiddenEntities.containsKey(entity)) {
            hiddenEntities.put(entity, new ArrayList<>(List.of(player)));
        } else {
            List<Player> players = hiddenEntities.get(entity);
            players.add(player);
            hiddenEntities.put(entity, players);
        }
    }

    public void showEntity(Player player, Entity entity) {
        if (hiddenEntities.containsKey(entity)) {
            List<Player> players = hiddenEntities.get(entity);
            players.remove(player);
            hiddenEntities.put(entity, players);
        }
    }

    public boolean isEntityHidden(Player player, Entity entity) {
        return hiddenEntities.containsKey(entity) && hiddenEntities.get(entity).contains(player);
    }

    public class PacketListener extends PacketListenerAbstract {
        @Override
        @SneakyThrows
        public void onPacketSend(PacketSendEvent event) {
            if (ENTITY_PACKETS.containsKey(event.getPacketType())) {
                Player player = (Player) event.getPlayer();
                PacketWrapper<?> packet = ENTITY_PACKETS.get(event.getPacketType()).getDeclaredConstructor(PacketSendEvent.class).newInstance(event);
                Field entityIDField;
                try {
                    entityIDField = packet.getClass().getDeclaredField("entityID");
                } catch (Exception e) {
                    entityIDField = packet.getClass().getDeclaredField("entityId");
                }

                entityIDField.setAccessible(true);
                int entityID = entityIDField.getInt(packet);

                for (Map.Entry<Entity, List<Player>> entry : hiddenEntities.entrySet()) {
                    Entity entity = entry.getKey();
                    List<Player> players = entry.getValue();
                    if (entity.getEntityId() == entityID && players.contains(player)) {
                        event.setCancelled(true);
                        continue;
                    }
                }
            }
        }
    }
}