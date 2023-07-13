package fr.rhodless.bukkit.util.item;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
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
    private final ItemStack is;

    /**
     * Créez un nouvel ItemBuilder à partir de zéro.
     *
     * @param m Le matériau avec lequel créer l'ItemBuilder.
     */
    public ItemBuilder(Material m) {
        this(m, 1);
    }

    /**
     * Créer un nouvel ItemBuilder sur un itemstack existant.
     *
     * @param is La pile d'éléments sur laquelle créer l'ItemBuilder.
     */
    public ItemBuilder(ItemStack is) {
        this.is = is;
    }

    /**
     * Créez un nouvel ItemBuilder à partir de zéro.
     *
     * @param m      Le matériau de l'article.
     * @param amount Le montant de l'article.
     */
    public ItemBuilder(Material m, int amount) {
        is = new ItemStack(m, amount);
    }

    /**
     * Créez un nouvel ItemBuilder à partir de zéro.
     *
     * @param m          Le matériau de l'article.
     * @param amount     Le montant de l'article.
     * @param durability La durabilité de l'article.
     */
    public ItemBuilder(Material m, int amount, byte durability) {
        is = new ItemStack(m, amount, durability);
    }

    /**
     * Clonez l'ItemBuilder dans un nouveau.
     *
     * @return L'instance clonée.
     */
    public ItemBuilder clone() {
        return new ItemBuilder(is);
    }

    /**
     * Modifier la durabilité de l'article.
     *
     * @param dur La durabilité à laquelle il faut le fixer.
     */
    public ItemBuilder setDurability(short dur) {
        is.setDurability(dur);
        return this;
    }

    /**
     * Modifier la durabilité de l'article.
     *
     * @param dur La durabilité à laquelle il faut le fixer.
     */
    public ItemBuilder setDurability(int dur) {
        setDurability((short) dur);
        return this;
    }

    /**
     * Modifier la texture d'un élément
     *
     * @param hash le hachage de la tête
     */
    public ItemBuilder setTexture(String hash) {
        GameProfile profile = new GameProfile(UUID.randomUUID(), null);
        PropertyMap propertyMap = profile.getProperties();
        propertyMap.put("textures", new Property("textures", hash));
        SkullMeta skullMeta = (SkullMeta) this.is.getItemMeta();
        Class<?> c_skullMeta = skullMeta.getClass();
        try {
            Field f_profile = c_skullMeta.getDeclaredField("profile");
            f_profile.setAccessible(true);
            f_profile.set(skullMeta, profile);
            f_profile.setAccessible(false);
            this.is.setItemMeta(skullMeta);
            return this;
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        return this;
    }

    /**
     * Définit le nom d'affichage de l'élément.
     *
     * @param name Le nom à changer.
     */
    public ItemBuilder setName(String name) {
        ItemMeta im = is.getItemMeta();
        im.setDisplayName(name);
        is.setItemMeta(im);
        return this;
    }

    /**
     * Permet de définir le nom d'un item avec un suffixe
     *
     * @param name Le nom à changer.
     */
    public ItemBuilder setCoolName(String name) {
        ItemMeta im = is.getItemMeta();
        im.setDisplayName(name + " §f▪ §fClic-droit");
        is.setItemMeta(im);
        return this;
    }

    /**
     * Permet de cacher tous les flags d'un item
     */
    public ItemBuilder hideItemFlags() {
        ItemMeta im = is.getItemMeta();
        for (ItemFlag value : ItemFlag.values()) {
            im.addItemFlags(value);
        }
        is.setItemMeta(im);
        return this;
    }

    /**
     * Permet de changer l'amount d'un item
     *
     * @param amount Le montant à changer.
     */
    public ItemBuilder setAmount(int amount) {
        is.setAmount(amount);
        return this;
    }

    /**
     * Ajouter un enchantement non sécurisé.
     *
     * @param ench  L'enchantement à ajouter.
     * @param level Le niveau auquel l'enchantement doit être appliqué.
     */
    public ItemBuilder addUnsafeEnchantment(Enchantment ench, int level) {
        is.addUnsafeEnchantment(ench, level);
        return this;
    }

    /**
     * Retirer un certain enchantement de l'objet.
     *
     * @param ench L'enchantement à supprimer
     */
    public ItemBuilder removeEnchantment(Enchantment ench) {
        is.removeEnchantment(ench);
        return this;
    }

    /**
     * Définit le propriétaire du crâne pour l'article. Ne fonctionne que sur les crânes.
     *
     * @param owner Le nom du propriétaire du crâne.
     */
    public ItemBuilder setSkullOwner(String owner) {
        try {
            SkullMeta im = (SkullMeta) is.getItemMeta();
            im.setOwner(owner);
            is.setItemMeta(im);
        } catch (ClassCastException ignored) {
        }
        return this;
    }

    /**
     * Ajoute un enchantement à l'objet.
     *
     * @param ench  L'enchantement à ajouter
     * @param level Le niveau
     */
    public ItemBuilder addEnchant(Enchantment ench, int level) {
        ItemMeta im = is.getItemMeta();
        im.addEnchant(ench, level, true);
        is.setItemMeta(im);
        return this;
    }

    /**
     * Ajouter plusieurs enchantements à la fois.
     *
     * @param enchantments Les enchantements à ajouter.
     */
    public ItemBuilder addEnchantments(Map<Enchantment, Integer> enchantments) {
        is.addEnchantments(enchantments);
        return this;
    }

    /**
     * Définit une durabilité infinie sur l'élément en définissant la durabilité à Short.MAX_VALUE.
     */
    public ItemBuilder setInfinityDurability() {
        ItemMeta meta = is.getItemMeta();
        meta.spigot().setUnbreakable(true);
        is.setItemMeta(meta);
        return this;
    }

    /**
     * Réinitialise le lore.
     *
     * @param lore La lore à définir.
     */
    public ItemBuilder setLore(String... lore) {
        ItemMeta im = is.getItemMeta();
        List<String> list = new ArrayList<>(Arrays.asList(lore));
        im.setLore(list);
        is.setItemMeta(im);
        return this;
    }

    /**
     * Réinitialise le lore.
     *
     * @param lore La lore à définir.
     */
    public ItemBuilder setLore(List<String> lore) {
        ItemMeta im = is.getItemMeta();
        List<String> list = new ArrayList<>(lore);
        im.setLore(list);
        is.setItemMeta(im);
        return this;
    }

    /**
     * Supprimer une ligne de lore.
     *
     * @param line La ligne de données à supprimer.
     */
    public ItemBuilder removeLoreLine(String line) {
        ItemMeta im = is.getItemMeta();
        List<String> lore = new ArrayList<>(im.getLore());
        if (!lore.contains(line)) return this;
        lore.remove(line);
        im.setLore(lore);
        is.setItemMeta(im);
        return this;
    }

    /**
     * Supprimer une ligne de lore.
     *
     * @param index L'index de la ligne de texte à supprimer.
     */
    public ItemBuilder removeLoreLine(int index) {
        ItemMeta im = is.getItemMeta();
        List<String> lore = new ArrayList<>(im.getLore());
        if (index < 0 || index > lore.size()) return this;
        lore.remove(index);
        im.setLore(lore);
        is.setItemMeta(im);
        return this;
    }

    /**
     * Ajouter une ligne de lore.
     *
     * @param line La ligne de texte à ajouter.
     */
    public ItemBuilder addLoreLine(String line) {
        ItemMeta im = is.getItemMeta();
        List<String> lore = new ArrayList<>();
        if (im.hasLore()) lore = new ArrayList<>(im.getLore());
        lore.add(line);
        im.setLore(lore);
        is.setItemMeta(im);
        return this;
    }

    /**
     * Ajouter une ligne de lore.
     *
     * @param line La ligne de texte à ajouter.
     * @param pos  L'index de l'endroit où la mettre.
     */
    public ItemBuilder addLoreLine(String line, int pos) {
        ItemMeta im = is.getItemMeta();
        List<String> lore = new ArrayList<>(im.getLore());
        lore.set(pos, line);
        im.setLore(lore);
        is.setItemMeta(im);
        return this;
    }

    /**
     * Définit la couleur de la teinture sur un élément.
     * <b>* Notez que cela ne vérifie pas le type d'élément, mais définit les données littérales de la couleur de teinture comme durabilité.</b>
     *
     * @param color La couleur à mettre.
     */
    @SuppressWarnings("deprecation")
    public ItemBuilder setDyeColor(DyeColor color) {
        this.is.setDurability(color.getData());
        return this;
    }

    /**
     * Définit la couleur de la teinture d'un article en laine. Ne fonctionne que sur la laine.
     *
     * @param color La DyeColor à définir pour l'article en laine.
     * @déprécié Depuis la version 1.2, remplacé par setDyeColor.
     * @see ItemBuilder#setDyeColor(DyeColor)
     */
    @Deprecated
    public ItemBuilder setWoolColor(DyeColor color) {
        if (!is.getType().equals(Material.WOOL)) return this;
        this.is.setDurability(color.getData());
        return this;
    }

    /**
     * Définit la couleur d'armure d'une pièce d'armure en cuir. Ne fonctionne que sur les pièces d'armure en cuir.
     *
     * @param color La couleur à définir.
     */
    public ItemBuilder setLeatherArmorColor(Color color) {
        try {
            LeatherArmorMeta im = (LeatherArmorMeta) is.getItemMeta();
            im.setColor(color);
            is.setItemMeta(im);
        } catch (ClassCastException expected) {
        }
        return this;
    }

    /**
     * Définit la couleur de la bannière.
     *
     * @param color La couleur de la banne à définir.
     */
    public ItemBuilder setBannerColor(DyeColor color) {
        try {
            BannerMeta im = (BannerMeta) is.getItemMeta();
            im.setBaseColor(color);
            is.setItemMeta(im);
        } catch (ClassCastException expected) {
        }
        return this;
    }

    /**
     * Ajoute un motif à la bannière.
     *
     * @param pattern Ajoute un motif à la bannière.
     */
    public ItemBuilder addBannerPattern(Pattern pattern) {
        try {
            BannerMeta im = (BannerMeta) is.getItemMeta();
            im.addPattern(pattern);
            is.setItemMeta(im);
        } catch (ClassCastException ignored) {
        }
        return this;
    }

    /**
     * Récupère la pile d'éléments de l'ItemBuilder.
     *
     * @return La pile d'éléments créée/modifiée par l'instance ItemBuilder.
     */
    public ItemStack toItemStack() {
        return is;
    }
}