package fr.akiramc.bukkit.server.cosmetic.util.data;

import fr.akiramc.bukkit.util.particle.ParticleEffect;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@Accessors(chain = true)
public final class ParticleData {

    private ParticleEffect effect;

    private int amount = 1;
    private float speed;

    private float offsetX, offsetY, offsetZ;

    private ItemStackData itemData;
    private Color color;
    private byte note;

    public ParticleData() {
    }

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
