package fr.akiramc.bukkit.command.parameter.defaults;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class SoundType implements PType<Sound> {
    @Override
    public Sound transform(CommandSender sender, String string) {
        Sound sound = null;

        try {
            sound = Sound.valueOf(string.toUpperCase());
        } catch (IllegalArgumentException e) {
            if (sender instanceof Player player) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_sound", string));
            }
        }
        return sound;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> completions = new ArrayList<>();

        for (Sound sound : Sound.values()) {
            if (sound.name().toLowerCase().startsWith(string.toLowerCase())) {
                completions.add(sound.name().toLowerCase());
            }
        }

        return completions;
    }
}
