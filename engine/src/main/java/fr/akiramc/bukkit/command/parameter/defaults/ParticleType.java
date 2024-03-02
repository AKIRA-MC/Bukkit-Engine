package fr.akiramc.bukkit.command.parameter.defaults;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class ParticleType implements PType<ParticleEffect> {
    @Override
    public ParticleEffect transform(CommandSender sender, String string) {
        ParticleEffect particleEffect = null;

        try {
            particleEffect = ParticleEffect.valueOf(string.toUpperCase());
        } catch (IllegalArgumentException e) {
            sender.sendMessage("§cLa particule §4" + string + "§c n'existe pas.");
        }
        return particleEffect;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> completions = new java.util.ArrayList<>();

        for (ParticleEffect particleEffect : ParticleEffect.values()) {
            if (particleEffect.name().toLowerCase().startsWith(string.toLowerCase())) {
                completions.add(particleEffect.name().toLowerCase());
            }
        }

        return completions;
    }
}
