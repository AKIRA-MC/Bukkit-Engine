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
import java.util.List;

public class PotionType implements PType<PotionEffectType> {
    @Override
    public PotionEffectType transform(CommandSender sender, String string) {
        MobEffectList type = MobEffectList.b(string);
        if (type == null) {
            if (sender instanceof Player player) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_potion_effect", string));
            }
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
