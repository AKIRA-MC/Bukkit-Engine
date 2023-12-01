package fr.akiramc.bukkit.command.parameter.defaults;

import com.google.common.collect.Lists;
import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import net.minecraft.server.v1_8_R3.MinecraftKey;
import net.minecraft.server.v1_8_R3.MobEffectList;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_8_R3.potion.CraftPotionEffectType;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PotionType implements PType<PotionEffectType> {
    public static final Map<PotionEffectType, String> TYPE_TO_NAME = new HashMap<>() {{
        put(PotionEffectType.SPEED, "Speed");
        put(PotionEffectType.SLOW, "Slowness");
        put(PotionEffectType.FAST_DIGGING, "Haste");
        put(PotionEffectType.SLOW_DIGGING, "Mining Fatigue");
        put(PotionEffectType.INCREASE_DAMAGE, "Strength");
        put(PotionEffectType.HEAL, "Instant Health");
        put(PotionEffectType.HARM, "Instant Damage");
        put(PotionEffectType.JUMP, "Jump Boost");
        put(PotionEffectType.CONFUSION, "Nausea");
        put(PotionEffectType.REGENERATION, "Regeneration");
        put(PotionEffectType.DAMAGE_RESISTANCE, "Resistance");
        put(PotionEffectType.FIRE_RESISTANCE, "Fire Resistance");
        put(PotionEffectType.WATER_BREATHING, "Water Breathing");
        put(PotionEffectType.INVISIBILITY, "Invisibility");
        put(PotionEffectType.BLINDNESS, "Blindness");
        put(PotionEffectType.NIGHT_VISION, "Night Vision");
        put(PotionEffectType.HUNGER, "Hunger");
        put(PotionEffectType.WEAKNESS, "Weakness");
        put(PotionEffectType.POISON, "Poison");
        put(PotionEffectType.WITHER, "Wither");
        put(PotionEffectType.HEALTH_BOOST, "Health Boost");
        put(PotionEffectType.ABSORPTION, "Absorption");
        put(PotionEffectType.SATURATION, "Saturation");
    }};

    @Override
    public PotionEffectType transform(CommandSender sender, String string) {
        MobEffectList type = MobEffectList.b(string);
        if (type == null) {
            sender.sendMessage(CC.error("Cet effet de potion n'existe pas."));
            return null;
        }

        return CraftPotionEffectType.getById(type.id);
    }

    @Override
    public List<String> complete(Player sender, String token) {
        ArrayList<String> results = Lists.newArrayList();

        String realToken = token.startsWith("minecraft:") ? token.replaceFirst("minecraft:", "") : token;

        for (MinecraftKey key : MobEffectList.c()) {
            String realKeyToken = key.toString().startsWith("minecraft:") ? key.toString().replaceFirst("minecraft:", "") : key.toString();

            if (StringUtil.startsWithIgnoreCase(realKeyToken, realToken)) {
                results.add(key.toString());
            }
        }

        return results;
    }
}
