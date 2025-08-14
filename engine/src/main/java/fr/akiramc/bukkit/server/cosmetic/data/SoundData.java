package fr.akiramc.bukkit.server.cosmetic.data;

import fr.akiramc.bukkit.util.YmlSerializable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.craftbukkit.v1_8_R3.CraftSound;
import org.bukkit.entity.Player;

import java.util.Collection;

@Accessors(chain = true)
@Setter
@Getter
@NoArgsConstructor
public final class SoundData implements YmlSerializable {

    private String sound;
    private float volume, pitch;

    public SoundData(Sound sound) {
        this(CraftSound.getSound(sound));
    }

    public SoundData(String sound) {
        this(sound, 1, 1);
    }

    public SoundData(String sound, float volume, float pitch) {
        this.sound = sound;
        this.volume = volume;
        this.pitch = pitch;
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        this.sound = section.getString("sound");
        this.volume = (float) section.getDouble("volume", 1.0);
        this.pitch = (float) section.getDouble("pitch", 1.0);
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        section.set("sound", sound);
        section.set("volume", volume);
        section.set("pitch", pitch);
    }

    public void play(Location location){
        play(location, location.getWorld().getPlayers());
    }

    public void play(Location location, Collection<? extends Player> players){
        players.forEach(lplayer -> lplayer.playSound(location, this.sound, this.volume, this.pitch));
    }

}
