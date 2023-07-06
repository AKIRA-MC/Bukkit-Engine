package fr.rhodless.bukkit.util.nms.access;

import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import net.minecraft.server.v1_8_R3.ChatComponentText;
import net.minecraft.server.v1_8_R3.EntityItem;
import net.minecraft.server.v1_8_R3.EntityPotion;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class ProtocolAccess {

    protected void init() {
        try {
            Class.forName(EntityItem.class.getName());
            Class.forName(EntityPotion.class.getName());
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private IChatBaseComponent bungeeComponentToServerComponent(BaseComponent[] components) {
        if (components == null || components.length == 0) {
            return new ChatComponentText("");
        }

        return (components.length == 1) ? IChatBaseComponent.ChatSerializer
                .a(ComponentSerializer.toString(components[0]))
                : IChatBaseComponent.ChatSerializer.a(ComponentSerializer.toString(components));
    }
}
