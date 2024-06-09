package fr.akiramc.bukkit.util;

import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;

/**
 * Contains utility classes for potion effects.
 */
public class EffectUtils {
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
}
