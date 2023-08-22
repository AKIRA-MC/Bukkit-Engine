package fr.rhodless.bukkit.command.parameter.defaults;

import fr.rhodless.bukkit.command.parameter.PType;
import fr.rhodless.bukkit.util.chat.CC;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class MaterialType implements PType<Material> {
    @Override
    public Material transform(CommandSender sender, String string) {
        Material material = Material.matchMaterial(string);
        if (material == null) {
            material = Bukkit.getUnsafe().getMaterialFromInternalName(string);
        }

        if (material == null) {
            sender.sendMessage(CC.error("§cL'item §4" + string + "§c n'existe pas."));
            return null;
        }

        return material;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> possibleValues = Arrays.stream(Material.values())
                .map(Enum::name)
                .filter(name -> name.toLowerCase().startsWith(string.toLowerCase()))
                .toList();

        return Bukkit.getUnsafe().tabCompleteInternalMaterialName(string, possibleValues);
    }
}
