package fr.akiramc.bukkit.command.parameter.defaults;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import net.minecraft.server.v1_8_R3.Enchantment;
import net.minecraft.server.v1_8_R3.MinecraftKey;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_8_R3.enchantments.CraftEnchantment;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnchantType implements PType<org.bukkit.enchantments.Enchantment> {
    public static final Map<org.bukkit.enchantments.Enchantment, String> TYPE_TO_NAME = new HashMap<>() {{
        put(org.bukkit.enchantments.Enchantment.ARROW_DAMAGE, "Power");
        put(org.bukkit.enchantments.Enchantment.ARROW_FIRE, "Flame");
        put(org.bukkit.enchantments.Enchantment.ARROW_INFINITE, "Infinity");
        put(org.bukkit.enchantments.Enchantment.ARROW_KNOCKBACK, "Punch");
        put(org.bukkit.enchantments.Enchantment.DAMAGE_ALL, "Sharpness");
        put(org.bukkit.enchantments.Enchantment.DAMAGE_ARTHROPODS, "Bane of Arthropods");
        put(org.bukkit.enchantments.Enchantment.DAMAGE_UNDEAD, "Smite");
        put(org.bukkit.enchantments.Enchantment.DIG_SPEED, "Efficiency");
        put(org.bukkit.enchantments.Enchantment.DURABILITY, "Unbreaking");
        put(org.bukkit.enchantments.Enchantment.FIRE_ASPECT, "Fire Aspect");
        put(org.bukkit.enchantments.Enchantment.KNOCKBACK, "Knockback");
        put(org.bukkit.enchantments.Enchantment.LOOT_BONUS_BLOCKS, "Fortune");
        put(org.bukkit.enchantments.Enchantment.LOOT_BONUS_MOBS, "Looting");
        put(org.bukkit.enchantments.Enchantment.LUCK, "Luck of the Sea");
        put(org.bukkit.enchantments.Enchantment.LURE, "Lure");
        put(org.bukkit.enchantments.Enchantment.DEPTH_STRIDER, "Depth Strider");
        put(org.bukkit.enchantments.Enchantment.OXYGEN, "Respiration");
        put(org.bukkit.enchantments.Enchantment.PROTECTION_ENVIRONMENTAL, "Protection");
        put(org.bukkit.enchantments.Enchantment.PROTECTION_EXPLOSIONS, "Blast Protection");
        put(org.bukkit.enchantments.Enchantment.PROTECTION_FALL, "Feather Falling");
        put(org.bukkit.enchantments.Enchantment.PROTECTION_FIRE, "Fire Protection");
        put(org.bukkit.enchantments.Enchantment.PROTECTION_PROJECTILE, "Projectile Protection");
        put(org.bukkit.enchantments.Enchantment.SILK_TOUCH, "Silk Touch");
        put(org.bukkit.enchantments.Enchantment.THORNS, "Thorns");
        put(org.bukkit.enchantments.Enchantment.WATER_WORKER, "Aqua Affinity");
    }};

    @Override
    public org.bukkit.enchantments.Enchantment transform(CommandSender sender, String string) {
        Enchantment enchantment = Enchantment.getByName(string);
        if (enchantment == null) {
            if (sender instanceof Player player) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_enchant"));
            }
            return null;
        }
        return CraftEnchantment.getById(enchantment.id);
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> completions = new ArrayList<>();

        String realToken = string.startsWith("minecraft:") ? string.replaceFirst("minecraft:", "") : string;
        for (MinecraftKey key : Enchantment.getEffects()) {
            String realKeyToken = key.toString().startsWith("minecraft:") ? key.toString().replaceFirst("minecraft:", "") : key.toString();

            if (StringUtil.startsWithIgnoreCase(realKeyToken, realToken)) {
                completions.add(key.toString());
            }
        }

        return completions;
    }
}
