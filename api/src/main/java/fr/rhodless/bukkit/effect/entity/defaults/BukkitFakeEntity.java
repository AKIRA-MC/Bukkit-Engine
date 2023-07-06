package fr.rhodless.bukkit.effect.entity.defaults;

import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import fr.rhodless.bukkit.effect.entity.FakeEntity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.Collection;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface BukkitFakeEntity extends FakeEntity {

    EntityType getEntityType();

    <T> T getBukkitEntity();

    EntityData getDataWatcher(int i);

    void setDataWatcher(EntityData value);

    void updateDataWatcher();

    void updateDataWatcher(int id);

    void updateDataWatcher(int id, Collection<Player> viewers);

    void updateEquipment(EquipmentSlot slot);
}
