package fr.akiramc.bukkit.server.cosmetic.util.data;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.CraftSound;
import org.bukkit.entity.Player;

import java.util.Collection;

public class SoundData {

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

    public void play(Location location){
        play(location, Bukkit.getOnlinePlayers());
    }

    public void play(Location location, Collection<? extends Player> players){
        players.forEach(lplayer -> lplayer.playSound(location, this.sound, this.volume, this.pitch));
    }

    public String getSound() {
        return sound;
    }

    public SoundData setSound(String sound) {
        this.sound = sound;
        return this;
    }

    public float getVolume() {
        return volume;
    }

    public SoundData setVolume(float volume) {
        this.volume = volume;
        return this;
    }

    public float getPitch() {
        return pitch;
    }

    public SoundData setPitch(float pitch) {
        this.pitch = pitch;
        return this;
    }

}
