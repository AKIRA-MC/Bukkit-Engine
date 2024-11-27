package fr.akiramc.bukkit.command.parameter.defaults;

import com.google.common.collect.Lists;
import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import net.minecraft.server.v1_8_R3.Item;
import net.minecraft.server.v1_8_R3.MinecraftKey;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.List;

public class MaterialType implements PType<Material> {
    public static String getItemInternalName(Material material) {
        return CraftItemStack.asNMSCopy(new org.bukkit.inventory.ItemStack(material)).getName();
    }

    @Override
    public Material transform(CommandSender sender, String string) {
        Material material = Material.matchMaterial(string);
        if (material == null) {
            material = Bukkit.getUnsafe().getMaterialFromInternalName(string);
        }

        if (material == null) {
            if (sender instanceof Player player) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_material", string));
            }
            return null;
        }

        return material;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        return tabCompleteInternalMaterialName(string);
    }

    public List<String> tabCompleteInternalMaterialName(String token) {
        ArrayList<String> results = Lists.newArrayList();

        String realToken = token.startsWith("minecraft:") ? token.replaceFirst("minecraft:", "") : token;

        for (Object o : Item.REGISTRY.keySet()) {
            MinecraftKey key = (MinecraftKey) o;
            String realKeyToken = key.toString().startsWith("minecraft:") ? key.toString().replaceFirst("minecraft:", "") : key.toString();

            if (StringUtil.startsWithIgnoreCase(realKeyToken, realToken)) {
                results.add(key.toString());
            }
        }

        return results;
    }
}
