package fr.rhodless.bukkit.util.nms.access;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerHeldItemChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetSlot;
import com.google.common.base.Preconditions;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.lang.reflect.Field;
import java.util.Base64;
import java.util.UUID;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class ItemAccess {

    public ItemStack copyRealStack(ItemStack itemStack) {
        return CraftItemStack.asCraftMirror(CraftItemStack.asNMSCopy(itemStack));
    }

    public ItemStack getCustomHead(ItemStack itemStack, String textureUrl) {
        SkullMeta meta = (SkullMeta) itemStack.getItemMeta();
        GameProfile profile = new GameProfile(UUID.randomUUID(), null);

        byte[] encodedData = Base64.getEncoder().encode(String.format("{textures:{SKIN:{url:\"%s\"}}}", textureUrl).getBytes());
        profile.getProperties().put("textures", new Property("textures", new String(encodedData)));

        Field profileField;
        try {
            profileField = meta.getClass().getDeclaredField("profile");
            profileField.setAccessible(true);
            profileField.set(meta, profile);
        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException exception) {
            exception.printStackTrace();
        }

        itemStack.setItemMeta(meta);
        return itemStack;
    }

    public ItemStack getPlayerSkull(Player player) {
        net.minecraft.server.v1_8_R3.ItemStack nmsItemStack = new net.minecraft.server.v1_8_R3.ItemStack(Items.SKULL, 1, 3);

        if (player != null) {
            GameProfile gameProfile = ((CraftPlayer) player).getProfile();
            for (Property property : gameProfile.getProperties().get("textures")) {
                if (property.getName().equals("textures")) {
                    NBTTagCompound isTag = nmsItemStack.hasTag() ? nmsItemStack.getTag() : null;
                    if (isTag == null) {
                        nmsItemStack.setTag(isTag = new NBTTagCompound());
                    }

                    NBTTagCompound skullOwner;
                    isTag.set("SkullOwner", skullOwner = new NBTTagCompound());
                    skullOwner.setString("Id", player.getUniqueId().toString());

                    NBTTagCompound properties;
                    skullOwner.set("Properties", properties = new NBTTagCompound());

                    NBTTagList textures;
                    properties.set("textures", textures = new NBTTagList());

                    NBTTagCompound texture;
                    textures.add(texture = new NBTTagCompound());
                    texture.setString("Value", property.getValue());

                    if (property.hasSignature()) {
                        texture.setString("Signature", property.getSignature());
                        break;
                    }

                    break;
                }
            }
        }

        return CraftItemStack.asCraftMirror(nmsItemStack);
    }

    public void openBook(Player player, ItemStack bookItem) {
        Preconditions.checkNotNull(bookItem, "bookItem cannot be null");
        Preconditions.checkArgument(bookItem.getType() == Material.WRITTEN_BOOK, "bookItem must be a WRITTEN_BOOK");

        EntityPlayer handle = ((CraftPlayer) player).getHandle();
        int handSlotIndex = handle.inventory.itemInHandIndex;

        WrapperPlayServerSetSlot setSlotPacket = new WrapperPlayServerSetSlot(0, -1,
                handSlotIndex + 36, SpigotConversionUtil.fromBukkitItemStack(bookItem));
        WrapperPlayServerHeldItemChange heldItemChangePacket = new WrapperPlayServerHeldItemChange(handSlotIndex);

        NMS.getPlayerAccess().sendPacket(player, setSlotPacket);
        NMS.getPlayerAccess().sendPacket(player, heldItemChangePacket);

        NMS.getPlayerAccess().sendCustomPayload(player, "MC|BOpen", buf -> {
            buf.setByte(0, (byte) 0);
            buf.writerIndex(1);
        });

        /*ByteBuf buf = Unpooled.buffer(256);
        buf.setByte(0, (byte) 0);
        buf.writerIndex(1);*/

        //PacketDataSerializer buf = new PacketDataSerializer(Unpooled.buffer());
        //buf.a(EnumHand.MAIN_HAND);

        //handle.playerConnection.sendPacket(new PacketPlayOutCustomPayload("MC|BOpen", new PacketDataSerializer(buf)));

        handle.playerConnection.sendPacket(new PacketPlayOutSetSlot(0, handSlotIndex + 36, handle.inventory.getItem(handSlotIndex)));
    }

    public ItemStack createBook(BaseComponent[]... pages) {
        net.minecraft.server.v1_8_R3.ItemStack nmsIs = new net.minecraft.server.v1_8_R3.ItemStack(Items.WRITTEN_BOOK);

        NBTTagCompound tag = new NBTTagCompound();
        nmsIs.setTag(tag);

        NBTTagList nbtPages = new NBTTagList();
        for (BaseComponent[] page : pages) {
            nbtPages.add(new NBTTagString(ComponentSerializer.toString(page)));
        }

        tag.set("pages", nbtPages);
        tag.set("title", new NBTTagString(""));
        tag.set("author", new NBTTagString(""));
        tag.set("resolved", new NBTTagByte((byte) 1));

        return CraftItemStack.asCraftMirror(nmsIs);
    }
}
