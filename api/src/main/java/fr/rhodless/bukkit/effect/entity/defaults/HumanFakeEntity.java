package fr.rhodless.bukkit.effect.entity.defaults;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityAnimation.EntityAnimationType;
import fr.rhodless.bukkit.effect.entity.FakeEntity;
import fr.rhodless.bukkit.effect.entity.human.HumanEntityState;
import fr.rhodless.bukkit.effect.entity.human.HumanEntityStatus;
import fr.rhodless.bukkit.util.Skin;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface HumanFakeEntity extends FakeEntity {

    UUID getUniqueId();

    /*
    Body alignment
     */
    boolean isBodyAlignment();

    void setBodyAlignment(boolean bodyAlignment);

    /*
    Equipment
     */
    void setEquipment(EquipmentSlot slot, ItemStack itemStack);

    ItemStack getEquipment(EquipmentSlot slot);

    /*
    Skin
     */
    void setSkin(Skin skin);

    void setSkin(int mineSkinId);

    /*
    States
     */
    void toggleState(HumanEntityState state);

    boolean hasState(HumanEntityState state);

    /*
    Animations
     */
    void playAnimation(EntityAnimationType animationType);

    /*
    Status
     */
    void playStatus(HumanEntityStatus status);

    /*
    Bed
     */
    void setSleeping(boolean sleeping);
}
