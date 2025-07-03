package fr.akiramc.bukkit.server.cosmetic.data;

import fr.akiramc.bukkit.util.YmlSerializable;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@Accessors(chain = true)
@NoArgsConstructor
public final class ParticleData implements YmlSerializable {

    private ParticleEffect effect;

    private int amount = 1;
    private float speed;

    private float offsetX, offsetY, offsetZ;

    private ItemStackData itemData;
    private Color color;
    private byte note;

    public ParticleData(ParticleEffect effect) {
        this(effect, (Color) null);
    }

    public ParticleData(ParticleEffect effect, ItemStackData itemData) {
        this.effect = effect;
        this.itemData = itemData;
    }

    public ParticleData(ParticleEffect effect, Color color) {
        this.effect = effect;
        this.color = color;
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        this.effect = ParticleEffect.valueOf(section.getString("effect", "EXPLOSION_NORMAL").toUpperCase());
        this.amount = section.getInt("amount", 1);
        this.speed = (float) section.getDouble("speed", 0.1);

        ConfigurationSection offsetSection = section.getConfigurationSection("offset");
        if (offsetSection != null) {
            this.offsetX = (float) offsetSection.getDouble("x", 0);
            this.offsetY = (float) offsetSection.getDouble("y", 0);
            this.offsetZ = (float) offsetSection.getDouble("z", 0);
        } else {
            this.offsetX = 0;
            this.offsetY = 0;
            this.offsetZ = 0;
        }

        if (section.contains("item-data")) {
            this.itemData = new ItemStackData();
            this.itemData.loadFromYml(section.getConfigurationSection("item-data"));
        }

        if (section.contains("color")) {
            this.color = Color.fromRGB(section.getInt("color"));
        }

        if (section.contains("note")) {
            this.note = (byte) section.getInt("note");
        }
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        section.set("effect", effect.name());
        section.set("amount", amount);
        section.set("speed", speed);

        ConfigurationSection offsetSection = section.createSection("offset");
        offsetSection.set("x", offsetX);
        offsetSection.set("y", offsetY);
        offsetSection.set("z", offsetZ);
        section.set("offset", offsetSection);

        if (itemData != null) {
            section.set("item-data", YmlSerializable.getSection(section, "item-data"));
        }

        if (color != null) {
            section.set("color", color.asRGB());
        }

        if (note != 0) {
            section.set("note", note);
        }
    }

    public void spawn(Location loc){
        List<Player> players = loc.getWorld().getPlayers().stream().filter(lplayer -> lplayer.getLocation().distance(loc) <= 75).collect(Collectors.toList());
        spawn(loc, players);
    }

    public void spawn(Location loc, Collection<Player> players){ // Todo: add support for players
        if(this.effect == null) return;
        for (int i = 0; i < amount; i++) {
            if(effect == ParticleEffect.REDSTONE || effect == ParticleEffect.SPELL_MOB) effect.display(new ParticleEffect.OrdinaryColor(color.getRed(), color.getGreen(), color.getBlue()), loc);
            else if(effect == ParticleEffect.BLOCK_CRACK) effect.display(new ParticleEffect.BlockData(itemData.getMaterial(), itemData.getData()), offsetX, offsetY, offsetZ, speed, amount, loc);
            else if(effect == ParticleEffect.ITEM_CRACK) effect.display(new ParticleEffect.ItemData(itemData.getMaterial(), itemData.getData()), offsetX, offsetY, offsetZ, speed, amount, loc);
            else if(effect == ParticleEffect.NOTE) effect.display(new ParticleEffect.NoteColor(note), loc);
            else effect.display(offsetX, offsetY, offsetZ, speed, 1, loc);
        }
    }

    @Override
    public String toString() {
        return "ParticleData{" +
                "effect=" + effect +
                ", itemData=" + itemData +
                ", color=" + color +
                ", note=" + note +
                ", amount=" + amount +
                ", speed=" + speed +
                ", offsetX=" + offsetX +
                ", offsetY=" + offsetY +
                ", offsetZ=" + offsetZ +
                '}';
    }

}
