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
import com.lunarclient.apollo.event.EventBus;
import com.lunarclient.apollo.event.Listen;
import com.lunarclient.apollo.event.packetenrichment.melee.ApolloPlayerAttackEvent;
import fr.akiramc.bukkit.BukkitEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Collections;

@RequiredArgsConstructor
public class AntiCheatListener extends PacketListenerAbstract {
    public static final Enchantment DEFAULT_ENCHANTMENT = Enchantment.builder().type(EnchantmentTypes.UNBREAKING).level(-1).build();

    private final BukkitEngine bukkitEngine;

    @Override
    public void onPacketSend(PacketSendEvent event) {
        Player player = (Player) event.getPlayer();

        if (event.getPacketType() == PacketType.Play.Server.ENTITY_EQUIPMENT) {
            WrapperPlayServerEntityEquipment packet = new WrapperPlayServerEntityEquipment(event);
            if (player.getEntityId() == packet.getEntityId()) {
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
            if (player.getEntityId() == packet.getEntityId()) {
                return;
            }

            if (packet.getPotionType() == PotionTypes.INVISIBILITY) {
                return;
            }

            if (!packet.isVisible()) {
                packet.setPotionType(PotionTypes.WATER_BREATHING);
                packet.setEffectAmplifier(0);
                packet.setAmbient(false);
            }
        }

        if (event.getPacketType() == PacketType.Play.Server.ENTITY_METADATA) {
            WrapperPlayServerEntityMetadata packet = new WrapperPlayServerEntityMetadata(event);
            if (player.getEntityId() == packet.getEntityId()) {
                return;
            }

            for (EntityData entityData : packet.getEntityMetadata()) {
                if (entityData.getIndex() == 6) {
                    float value = (float) entityData.getValue();
                    if (value > 0) {
                        entityData.setValue(Float.MAX_VALUE);
                    }
                }

                if (entityData.getIndex() == 17) {
                    float value = (float) entityData.getValue();
                    if (value > 0) {
                        entityData.setValue(Float.MAX_VALUE);
                    }
                }
            }
        }
    }
}
