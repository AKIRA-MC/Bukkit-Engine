package fr.rhodless.bukkit.hologram.line;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.effect.entity.defaults.HologramFakeEntity;
import fr.rhodless.bukkit.hologram.Hologram;
import org.bukkit.Location;

public class TextLine extends Line<HologramFakeEntity> {

    private String text;

    public TextLine(String text) {
        this.text = text;
    }

    public void setText(String text) {
        this.text = text;
        fakeEntity.setText(text);
    }

    @Override
    public void create(Hologram hologram, Location location) {
        fakeEntity = BukkitAPI.getEffectHandler().getFakeEntityHandler().spawnHologram(location, text);
        super.create(hologram, location);
    }

    @Override
    public void remove() {
        super.remove();
        text = null;
    }

    @Override
    public void teleport(Location location) {
        fakeEntity.teleport(location);
    }

    public String getText() {
        return text;
    }
}
