package fr.rhodless.bukkit.effect.entity;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity.InteractAction;
import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.util.nms.access.NMS;
import fr.rhodless.bukkit.util.nms.access.util.BoundingBox;
import fr.rhodless.bukkit.util.nms.access.util.RayTraceResult;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.util.Vector;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class EngineEntityPacketAdapter extends PacketListenerAbstract {

    private final EngineFakeEntityHandler fakeEntityHandler;

    public EngineEntityPacketAdapter(EngineFakeEntityHandler fakeEntityHandler) {
        super(PacketListenerPriority.LOW);
        this.fakeEntityHandler = fakeEntityHandler;
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.isCancelled() || event.getPacketType() != PacketType.Play.Client.INTERACT_ENTITY) {
            return;
        }

        Player player = (Player) event.getPlayer();
        WrapperPlayClientInteractEntity packet = new WrapperPlayClientInteractEntity(event);

        int entityId = packet.getEntityId();
        EngineFakeEntity fakeEntity = null;

        synchronized (fakeEntityHandler.getFakeEntitiesLock()) {
            for (EngineFakeEntity otherFakeEntity : fakeEntityHandler.getFakeEntities()) {
                if (otherFakeEntity.getEntityId() == entityId) {
                    fakeEntity = otherFakeEntity;
                    break;
                }
            }
        }

        if (fakeEntity == null) {
            return;
        }

        event.setCancelled(true);

        InteractAction action = packet.getAction();

        // :eyes:
        if (!fakeEntity.hasBoundingBox()) {
            if (action.equals(InteractAction.ATTACK)) {
                Location playerEyes = player.getEyeLocation();

                Vector startVector = playerEyes.toVector();
                Vector direction = playerEyes.getDirection();

                double maxRange = 2.99; // max reach

                Entity target = null;

                for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), maxRange, maxRange, maxRange)) {
                    if (entity instanceof LivingEntity && entity != player && !entity.isDead()
                            && entity.getLocation().distance(playerEyes) <= maxRange * maxRange) {
                        BoundingBox boundingBox = NMS.getEntityAccess().getBoundingBox(entity);
                        RayTraceResult result = boundingBox.rayTrace(startVector, direction, maxRange);

                        if (result != null) {
                            target = entity;
                            break;
                        }
                    }
                }

                if (target != null) {
                    packet.setEntityId(target.getEntityId());
                    event.setCancelled(false);
                }
            } else if (action.equals(InteractAction.INTERACT_AT)) {
                Bukkit.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                        player.getItemInHand(), null, null));
            }
        }

        if (action.equals(InteractAction.INTERACT)) {
            return;
        }

        // INTERACT_AT or ATTACK action only

        if (fakeEntity.getInteractionHandler() != null) {
            EngineFakeEntity finalFakeEntity = fakeEntity;
            Bukkit.getScheduler().runTask(BukkitEngine.getInstance(), () -> finalFakeEntity.getInteractionHandler().onInteract(finalFakeEntity, player, action.equals(InteractAction.ATTACK)));
        }
    }
}
