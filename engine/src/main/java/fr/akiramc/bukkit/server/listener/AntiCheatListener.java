package fr.akiramc.bukkit.server.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.item.enchantment.Enchantment;
import com.github.retrooper.packetevents.protocol.item.enchantment.type.EnchantmentTypes;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.protocol.potion.PotionTypes;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEffect;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.event.Listen;
import com.lunarclient.apollo.event.packetenrichment.melee.ApolloPlayerAttackEvent;
import com.lunarclient.apollo.module.packetenrichment.PlayerInfo;
import fr.akiramc.bukkit.BukkitEngine;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class AntiCheatListener extends PacketListenerAbstract implements Listener {
    public static final Enchantment DEFAULT_ENCHANTMENT = Enchantment.builder().type(EnchantmentTypes.UNBREAKING).level(-1).build();

    private final BukkitEngine bukkitEngine;

    private final Map<Integer, Player> onlinePlayers = new HashMap<>();

    private final Map<String, Long> lastLunarPackets = new HashMap<>();
    private final Object testLunarPacketLock = new Object();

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

    @Listen
    public void onApolloReach(ApolloPlayerAttackEvent event) {
        PlayerInfo playerInfo = event.getAttackerInfo();
        Player player = Bukkit.getPlayer(playerInfo.getPlayerUuid());
        if (player == null) {
            return;
        }

        synchronized (testLunarPacketLock) {
            lastLunarPackets.put(player.getUniqueId().toString(), System.currentTimeMillis());
        }
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() == PacketType.Play.Client.INTERACT_ENTITY) {
            WrapperPlayClientInteractEntity packet = new WrapperPlayClientInteractEntity(event);
            Player player = (Player) event.getPlayer();

            if (packet.getAction() == WrapperPlayClientInteractEntity.InteractAction.ATTACK) {
                Player target = Bukkit.getOnlinePlayers().stream()
                        .filter(onlinePlayer -> onlinePlayer.getEntityId() == packet.getEntityId())
                        .findFirst().orElse(null);
                if (target == null) {
                    return;
                }

                if (!Apollo.getPlayerManager().hasSupport(target.getUniqueId())) {
                    return;
                }


                bukkitEngine.getExecutorService().schedule(() -> {
                    synchronized (testLunarPacketLock) {
                        long latestVanillaPacket = lastLunarPackets.getOrDefault(player.getUniqueId().toString(), System.currentTimeMillis());
                        if (System.currentTimeMillis() - latestVanillaPacket > 200) {

                            Bukkit.getScheduler().runTaskLater(bukkitEngine, new Runnable() {
                                @Override
                                @SneakyThrows
                                public void run() {
                                    //MinecraftServer.RollingAverage tps = MinecraftServer.getServer().tps1s;

                                    //System.out.println("Detected " + player.getName() + " for using Reach " + tps.getAverage());
                                }
                            }, 18);

                        }
                    }
                }, 100, TimeUnit.MILLISECONDS);

            }
        }
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        Player player = (Player) event.getPlayer();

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

            if (packet.isHideParticles()) {
                packet.setPotionType(PotionTypes.WATER_BREATHING);
                packet.setEffectAmplifier(0);
            }
        }

        if (event.getPacketType() == PacketType.Play.Server.ENTITY_METADATA) {
            WrapperPlayServerEntityMetadata packet = new WrapperPlayServerEntityMetadata(event);
            if ((player == null || player.getEntityId() == packet.getEntityId()) || !onlinePlayers.containsKey(packet.getEntityId())) {
                return;
            }

            for (EntityData entityData : packet.getEntityMetadata()) {
                if (entityData.getIndex() == 6 && entityData.getValue() instanceof Float value) {
                    if (value > 0) {
                        entityData.setValue(Float.MAX_VALUE);
                    }
                }

                if (entityData.getIndex() == 17 && entityData.getValue() instanceof Float value) {
                    if (value > 0) {
                        entityData.setValue(Float.MAX_VALUE);
                    }
                }
            }
        }
    }
}
