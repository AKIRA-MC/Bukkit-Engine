package fr.akiramc.bukkit.util.item;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import fr.akiramc.shared.API;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.lang.reflect.Field;
import java.util.*;

public class ItemBuilder {
    private ItemStack is;

    public ItemBuilder(Material m) {
        this(m, 1);
    }

    public ItemBuilder(ItemStack is) {
        this.is = is;
    }

    public ItemBuilder(Material m, int amount) {
        is = new ItemStack(m, amount);
    }

    public ItemBuilder(Material m, int amount, byte durability) {
        is = new ItemStack(m, amount, durability);
    }

    public ItemBuilder clone() {
        return new ItemBuilder(is);
    }

    public ItemBuilder setDurability(short dur) {
        is.setDurability(dur);
        return this;
    }

    public ItemBuilder setDurability(int dur) {
        setDurability((short) dur);
        return this;
    }

    public ItemBuilder setTexture(String hash) {
        GameProfile profile = new GameProfile(UUID.randomUUID(), null);
        PropertyMap propertyMap = profile.getProperties();
        propertyMap.put("textures", new Property("textures", hash));
        SkullMeta skullMeta = (SkullMeta) this.is.getItemMeta();
        Class<?> classSkullMeta = skullMeta.getClass();
        try {
            Field fProfile = classSkullMeta.getDeclaredField("profile");
            fProfile.setAccessible(true);
            fProfile.set(skullMeta, profile);
            fProfile.setAccessible(false);
            this.is.setItemMeta(skullMeta);
            return this;
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        return this;
    }

    public ItemBuilder setName(String name) {
        ItemMeta im = is.getItemMeta();
        im.setDisplayName(name);
        is.setItemMeta(im);
        return this;
    }

    public ItemBuilder setCoolName(String name) {
        ItemMeta im = is.getItemMeta();
        im.setDisplayName(name + " §f▪ §fClic-droit");
        is.setItemMeta(im);
        return this;
    }

    public ItemBuilder hideItemFlags() {
        ItemMeta im = is.getItemMeta();
        for (ItemFlag value : ItemFlag.values()) {
            im.addItemFlags(value);
        }
        is.setItemMeta(im);
        return this;
    }

    public ItemBuilder setAmount(int amount) {
        net.minecraft.server.v1_8_R3.ItemStack nmsItem = CraftItemStack.asNMSCopy(is);
        nmsItem.getItem().c(127);
        this.is = CraftItemStack.asBukkitCopy(nmsItem);
        is.setAmount(amount);
        return this;
    }

    public ItemBuilder addUnsafeEnchantment(Enchantment ench, int level) {
        is.addUnsafeEnchantment(ench, level);
        return this;
    }

    public ItemBuilder removeEnchantment(Enchantment ench) {
        is.removeEnchantment(ench);
        return this;
    }

    public ItemBuilder setSkullOwner(String owner) {
        if (owner == null)
            return this;

        String texture = API.getProfileHandler().getProfileTexture(owner.toLowerCase());
        if (texture != null) {
            setTexture(texture);
        } else {
            SkullMeta im = (SkullMeta) is.getItemMeta();
            im.setOwner(owner);
            is.setItemMeta(im);
        }
        return this;
    }

    public ItemBuilder addEnchant(Enchantment ench, int level) {
        ItemMeta im = is.getItemMeta();
        im.addEnchant(ench, level, true);
        is.setItemMeta(im);
        return this;
    }

    public ItemBuilder addEnchantments(Map<Enchantment, Integer> enchantments) {
        is.addEnchantments(enchantments);
        return this;
    }

    public ItemBuilder setInfinityDurability() {
        ItemMeta meta = is.getItemMeta();
        meta.spigot().setUnbreakable(true);
        is.setItemMeta(meta);
        return this;
    }

    public ItemBuilder setLore(String... lore) {
        ItemMeta im = is.getItemMeta();
        List<String> list = new ArrayList<>(Arrays.asList(lore));
        im.setLore(list);
        is.setItemMeta(im);
        return this;
    }

    public ItemBuilder setLore(List<String> lore) {
        ItemMeta im = is.getItemMeta();
        List<String> list = new ArrayList<>(lore);
        im.setLore(list);
        is.setItemMeta(im);
        return this;
    }

    public ItemBuilder removeLoreLine(String line) {
        ItemMeta im = is.getItemMeta();
        List<String> lore = new ArrayList<>(im.getLore());
        if (!lore.contains(line))
            return this;
        lore.remove(line);
        im.setLore(lore);
        is.setItemMeta(im);
        return this;
    }

    public ItemBuilder removeLoreLine(int index) {
        ItemMeta im = is.getItemMeta();
        List<String> lore = new ArrayList<>(im.getLore());
        if (index < 0 || index > lore.size())
            return this;
        lore.remove(index);
        im.setLore(lore);
        is.setItemMeta(im);
        return this;
    }

    public ItemBuilder addLoreLine(String line) {
        ItemMeta im = is.getItemMeta();
        List<String> lore = new ArrayList<>();
        if (im.hasLore())
            lore = new ArrayList<>(im.getLore());
        lore.add(line);
        im.setLore(lore);
        is.setItemMeta(im);
        return this;
    }

    public ItemBuilder addLoreLine(String line, int pos) {
        ItemMeta im = is.getItemMeta();
        List<String> lore = new ArrayList<>(im.getLore());
        lore.set(pos, line);
        im.setLore(lore);
        is.setItemMeta(im);
        return this;
    }

    @SuppressWarnings("deprecation")
    public ItemBuilder setDyeColor(DyeColor color) {
        this.is.setDurability(color.getData());
        return this;
    }

    @Deprecated
    public ItemBuilder setWoolColor(DyeColor color) {
        if (!is.getType().equals(Material.WOOL))
            return this;
        this.is.setDurability(color.getData());
        return this;
    }

    public ItemBuilder setLeatherArmorColor(Color color) {
        try {
            LeatherArmorMeta im = (LeatherArmorMeta) is.getItemMeta();
            im.setColor(color);
            is.setItemMeta(im);
        } catch (ClassCastException expected) {
        }
        return this;
    }

    public ItemBuilder setBannerColor(DyeColor color) {
        try {
            BannerMeta im = (BannerMeta) is.getItemMeta();
            im.setBaseColor(color);
            is.setItemMeta(im);
        } catch (ClassCastException expected) {
        }
        return this;
    }

    public ItemBuilder addBannerPattern(Pattern pattern) {
        try {
            BannerMeta im = (BannerMeta) is.getItemMeta();
            im.addPattern(pattern);
            is.setItemMeta(im);
        } catch (ClassCastException ignored) {
        }
        return this;
    }

    public ItemStack toItemStack() {
        return is;
    }

    public Unsafe unsafe() {
        return new Unsafe(this);
    }

    public static class Unsafe {
        protected final ItemBuilder builder;

        public Unsafe(ItemBuilder builder) {
            this.builder = builder;
        }

        public Unsafe setString(String key, String value) {
            builder.is = ReflectionUtils.setString(builder.is, key, value);
            return this;
        }

        public String getString(String key) {
            return ReflectionUtils.getString(builder.is, key);
        }

        public Unsafe setInt(String key, int value) {
            builder.is = ReflectionUtils.setInt(builder.is, key, value);
            return this;
        }

        public int getInt(String key) {
            return ReflectionUtils.getInt(builder.is, key);
        }

        public Unsafe setDouble(String key, double value) {
            builder.is = ReflectionUtils.setDouble(builder.is, key, value);
            return this;
        }

        public double getDouble(String key) {
            return ReflectionUtils.getDouble(builder.is, key);
        }

        public Unsafe setBoolean(String key, boolean value) {
            builder.is = ReflectionUtils.setBoolean(builder.is, key, value);
            return this;
        }

        public boolean getBoolean(String key) {
            return ReflectionUtils.getBoolean(builder.is, key);
        }

        public boolean containsKey(String key) {
            return ReflectionUtils.hasKey(builder.is, key);
        }

        public ItemBuilder builder() {
            return builder;
        }

        public static class ReflectionUtils {

            public static String getString(ItemStack item, String key) {
                net.minecraft.server.v1_8_R3.ItemStack nmsStack = CraftItemStack.asNMSCopy(item);
                NBTTagCompound compound = (nmsStack.hasTag()) ? nmsStack.getTag() : new NBTTagCompound();
                return compound.getString(key);
            }

            public static ItemStack setString(ItemStack item, String key, String value) {
                net.minecraft.server.v1_8_R3.ItemStack nmsStack = CraftItemStack.asNMSCopy(item);
                NBTTagCompound compound = (nmsStack.hasTag()) ? nmsStack.getTag() : new NBTTagCompound();
                compound.setString(key, value);
                nmsStack.setTag(compound);
                return CraftItemStack.asCraftMirror(nmsStack);
            }

            public static int getInt(ItemStack item, String key) {
                net.minecraft.server.v1_8_R3.ItemStack nmsStack = CraftItemStack.asNMSCopy(item);
                NBTTagCompound compound = (nmsStack.hasTag()) ? nmsStack.getTag() : new NBTTagCompound();
                return compound.getInt(key);
            }

            public static ItemStack setInt(ItemStack item, String key, int value) {
                net.minecraft.server.v1_8_R3.ItemStack nmsStack = CraftItemStack.asNMSCopy(item);
                NBTTagCompound compound = (nmsStack.hasTag()) ? nmsStack.getTag() : new NBTTagCompound();
                compound.setInt(key, value);
                nmsStack.setTag(compound);
                return CraftItemStack.asCraftMirror(nmsStack);
            }

            public static ItemStack removeKey(ItemStack item, String key) {
                net.minecraft.server.v1_8_R3.ItemStack nmsStack = CraftItemStack.asNMSCopy(item);
                NBTTagCompound compound = (nmsStack.hasTag()) ? nmsStack.getTag() : new NBTTagCompound();
                compound.remove(key);
                nmsStack.setTag(compound);
                return CraftItemStack.asCraftMirror(nmsStack);
            }

            public static double getDouble(ItemStack item, String key) {
                net.minecraft.server.v1_8_R3.ItemStack nmsStack = CraftItemStack.asNMSCopy(item);
                NBTTagCompound compound = (nmsStack.hasTag()) ? nmsStack.getTag() : new NBTTagCompound();
                return compound.getDouble(key);
            }

            public static ItemStack setDouble(ItemStack item, String key, double value) {
                net.minecraft.server.v1_8_R3.ItemStack nmsStack = CraftItemStack.asNMSCopy(item);
                NBTTagCompound compound = (nmsStack.hasTag()) ? nmsStack.getTag() : new NBTTagCompound();
                compound.setDouble(key, value);
                nmsStack.setTag(compound);
                return CraftItemStack.asCraftMirror(nmsStack);
            }

            public static boolean getBoolean(ItemStack item, String key) {
                net.minecraft.server.v1_8_R3.ItemStack nmsStack = CraftItemStack.asNMSCopy(item);
                NBTTagCompound compound = (nmsStack.hasTag()) ? nmsStack.getTag() : new NBTTagCompound();
                return compound.getBoolean(key);
            }

            public static ItemStack setBoolean(ItemStack item, String key, boolean value) {
                net.minecraft.server.v1_8_R3.ItemStack nmsStack = CraftItemStack.asNMSCopy(item);
                NBTTagCompound compound = (nmsStack.hasTag()) ? nmsStack.getTag() : new NBTTagCompound();
                compound.setBoolean(key, value);
                nmsStack.setTag(compound);
                return CraftItemStack.asCraftMirror(nmsStack);
            }

            public static boolean hasKey(ItemStack item, String key) {
                net.minecraft.server.v1_8_R3.ItemStack nmsStack = CraftItemStack.asNMSCopy(item);
                NBTTagCompound compound = (nmsStack.hasTag()) ? nmsStack.getTag() : new NBTTagCompound();
                return compound.hasKey(key);
            }
        }
    }
}