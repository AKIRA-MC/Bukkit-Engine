package fr.akiramc.bukkit.server.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.item.enchantment.Enchantment;
import com.github.retrooper.packetevents.protocol.item.enchantment.type.EnchantmentTypes;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.protocol.potion.PotionTypes;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEffect;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import fr.akiramc.bukkit.BukkitEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class AntiCheatListener extends PacketListenerAbstract implements Listener {
    public static final Enchantment DEFAULT_ENCHANTMENT = Enchantment.builder().type(EnchantmentTypes.UNBREAKING).level(5).build();

    private final BukkitEngine bukkitEngine;

    private final Map<Integer, Player> onlinePlayers = new HashMap<>();

    @EventHandler
    public void onPlayerJoin(PlayerLoginEvent event) {
        Player player = event.getPlayer();
        onlinePlayers.put(player.getEntityId(), player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        onlinePlayers.remove(player.getEntityId());
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        Player player = event.getPlayer();

        if (event.getPacketType() == PacketType.Play.Server.ENTITY_EQUIPMENT) {
            WrapperPlayServerEntityEquipment packet = new WrapperPlayServerEntityEquipment(event);
            if ((player == null || player.getEntityId() == packet.getEntityId()) || !onlinePlayers.containsKey(packet.getEntityId())) {
                return;
            }

            for (Equipment equipment : packet.getEquipment()) {
                if (equipment == null || equipment.getItem() == null) {
                    continue;
                }

                if (player.getEntityId() == packet.getEntityId()) {
                    continue;
                }

                ItemStack itemStack = equipment.getItem();
                if (itemStack != null && !itemStack.getEnchantments(ClientVersion.V_1_8).isEmpty()) {
                    itemStack.setEnchantments(Collections.singletonList(DEFAULT_ENCHANTMENT), ClientVersion.V_1_8);
                }
            }
        }

        if (event.getPacketType() == PacketType.Play.Server.ENTITY_EFFECT) {
            WrapperPlayServerEntityEffect packet = new WrapperPlayServerEntityEffect(event);
            if ((player == null || player.getEntityId() == packet.getEntityID()) || !onlinePlayers.containsKey(packet.getEntityID())) {
                return;
            }

            if (packet.getPotionType() == PotionTypes.INVISIBILITY) {
                return;
            }

            event.setCancelled(true);
        }

        if (event.getPacketType() == PacketType.Play.Server.ENTITY_METADATA) {
            WrapperPlayServerEntityMetadata packet = new WrapperPlayServerEntityMetadata(event);
            if ((player == null || player.getEntityId() == packet.getEntityId()) || !onlinePlayers.containsKey(packet.getEntityId())) {
                return;
            }

            for (EntityData<?> entityData : packet.getEntityMetadata()) {
                if (entityData.getIndex() == 6 && entityData.getValue() instanceof Float value) {
                    if (value > 0) {
                        @SuppressWarnings("unchecked")
                        EntityData<Float> floatData = (EntityData<Float>) entityData;
                        floatData.setValue(6.9f);
                    }
                }

                if (entityData.getIndex() == 17 && entityData.getValue() instanceof Float value) {
                    if (value > 0) {
                        @SuppressWarnings("unchecked")
                        EntityData<Float> floatData = (EntityData<Float>) entityData;
                        floatData.setValue(6.9f);
                    }
                }
            }
        }
    }
}
