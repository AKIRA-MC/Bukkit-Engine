package fr.akiramc.bukkit.server.cosmetic.data;

import com.mojang.authlib.GameProfile;
import fr.akiramc.bukkit.util.YmlSerializable;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.lang.reflect.Field;
import java.util.Base64;

public final class ItemStackData implements Cloneable, YmlSerializable {

    private Material material;
    private byte data;
    private boolean glowing;
    private String texture;
    private Color color;

    public ItemStackData() {
        this.material = Material.AIR;
    }

    public ItemStackData(ItemStack itemStack) {

        this.material = itemStack.getType();
        this.data = itemStack.getData().getData();

        if(itemStack.hasItemMeta()) {

            for(Enchantment enchantment : Enchantment.values()) if(itemStack.getItemMeta().hasEnchant(enchantment)) {
                this.glowing = true;
                break;
            }

            if(itemStack.getItemMeta() instanceof LeatherArmorMeta armorMeta)
                this.color = armorMeta.getColor();

            if(itemStack.getItemMeta() instanceof SkullMeta skullMeta) {

                try {

                    Field profileField = skullMeta.getClass().getDeclaredField("profile");
                    profileField.setAccessible(true);

                    GameProfile profile = (GameProfile) profileField.get(skullMeta);
                    if(profile != null)
                        profile.getProperties().get("textures").stream().findAny().ifPresent(property -> this.texture = property.getValue());

                } catch (Exception e){
                    e.printStackTrace();
                }

            }

        }

    }

    public ItemStackData(Material material, byte data) {
        this.material = material;
        this.data = data;
    }

    public ItemStackData(Material material) {
        this.material = material;
    }

    public ItemStack toItemStack(){
        ItemBuilder builder;
        if(this.material == null) this.material = Material.AIR;

        if(texture != null && this.material == Material.SKULL_ITEM && this.data == 3)
            builder = new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3).setTexture(texture);
        else
            builder = new ItemBuilder(material, 1, data);

        if(this.color != null) {
            Color bukkitColor = Color.fromRGB(this.color.getRed(), this.color.getGreen(), this.color.getBlue());
            builder.setLeatherArmorColor(bukkitColor);
        }


        if(this.glowing) {
            builder.addEnchant(Enchantment.ARROW_DAMAGE, 1)
                    .hideItemFlags();
        }

        return builder.toItemStack();
    }

    public Material getMaterial() {
        return material;
    }

    public ItemStackData setMaterial(Material material) {
        this.material = material;
        return this;
    }

    public byte getData() {
        return data;
    }

    public ItemStackData setData(byte data) {
        this.data = data;
        return this;
    }

    public String getTexture() {
        return texture;
    }

    public ItemStackData setTexture(String texture) {
        this.texture = texture;
        return this;
    }

    public ItemStackData setTextureUrl(String url) {

        final String base = "http://textures.minecraft.net/texture/";
        if(!url.startsWith(base))
            url = base + url;

        byte[] encodedData = Base64.getEncoder().encode(String.format("{textures:{SKIN:{url:\"%s\"}}}", url).getBytes());
        this.texture = new String(encodedData);

        return this;
    }

    public Color getColor() {
        return color;
    }

    public ItemStackData setColor(Color color) {
        this.color = color;
        return this;
    }

    public boolean isGlowing() {
        return glowing;
    }

    public ItemStackData setGlowing(boolean glowing) {
        this.glowing = glowing;
        return this;
    }

    @Override
    public String toString() {
        return "ItemStackData{" +
                "material=" + material +
                ", data=" + data +
                ", glowing=" + glowing +
                ", skullURL='" + texture + '\'' +
                ", color=" + color +
                '}';
    }

    @Override
    public ItemStackData clone() {

        ItemStackData clone = new ItemStackData();
        clone.material = this.material;
        clone.data = this.data;
        clone.glowing = this.glowing;
        clone.color = this.color != null ? Color.fromRGB(this.color.asRGB()) : null;
        clone.texture = this.texture;

        return clone;
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        this.material = Material.matchMaterial(section.getString("material", "AIR"));
        this.data = (byte) section.getInt("data", 0);
        this.glowing = section.getBoolean("glowing", false);
        this.texture = section.getString("texture");
        this.color = section.contains("color") ? Color.fromRGB(section.getInt("color", 0)) : null;
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        section.set("material", material.name());
        section.set("data", data);
        section.set("glowing", glowing);
        section.set("texture", texture);
        if(color != null) {
            section.set("color", color.asRGB());
        } else {
            section.set("color", null);
        }
    }
}
