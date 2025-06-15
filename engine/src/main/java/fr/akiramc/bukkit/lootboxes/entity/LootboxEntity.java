package fr.akiramc.bukkit.lootboxes.entity;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.lootboxes.LootboxHandler;
import fr.akiramc.bukkit.lootboxes.entity.layer.HeadData;
import fr.akiramc.bukkit.lootboxes.entity.layer.LootboxLayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import javax.annotation.Nullable;
import java.util.*;

@Getter @Setter
public class LootboxEntity {

    public static final List<LootboxLayer> LOOTBOX_LAYERS = List.of(
            new LootboxLayer(new HeadData[][]{
                    {new HeadData(LootboxSkulls.BOTTOM_LEFT.headValue(), BlockFace.NORTH), new HeadData(LootboxSkulls.BACK_LEFT_BOTTOM.headValue(), BlockFace.SOUTH)},
                    {new HeadData(LootboxSkulls.BOTTOM_CENTER.headValue(), BlockFace.NORTH), new HeadData(LootboxSkulls.BACK_BOTTOM_CENTER.headValue(), BlockFace.SOUTH)},
                    {new HeadData(LootboxSkulls.BOTTOM_RIGHT.headValue(), BlockFace.NORTH), new HeadData(LootboxSkulls.BACK_RIGHT_BOTTOM.headValue(), BlockFace.SOUTH)}
            }),
            new LootboxLayer(new HeadData[][]{
                    {new HeadData(LootboxSkulls.LEFT_UP.headValue(), BlockFace.WEST), new HeadData(LootboxSkulls.BACK_LEFT_UP.headValue(), BlockFace.SOUTH)},
                    {new HeadData(LootboxSkulls.CENTER_UP.headValue(), BlockFace.NORTH), new HeadData(LootboxSkulls.BACK_CENTER_UP.headValue(), BlockFace.SOUTH)},
                    {new HeadData(LootboxSkulls.RIGHT_UP.headValue(), BlockFace.EAST), new HeadData(LootboxSkulls.BACK_RIGHT_UP.headValue(), BlockFace.SOUTH)}
            })
    );

    private final Location center;
    private final Multimap<Integer, LootboxPart> parts = HashMultimap.create();

    private Hologram hologram = null;
    private @Nullable Player opener = null;

    public LootboxEntity(Location center) {
        this.center = center;
    }

    public Collection<LootboxPart> getParts() {
        return parts.values();
    }

    public Collection<LootboxPart> getUpperParts() {
        return parts.get(1);
    }

    public void setParts(Multimap<Integer, LootboxPart> parts) {
        this.parts.clear();
        this.parts.putAll(parts);
    }

    public void spawn(LootboxHandler handler){
        handler.getEntityHandler().placeLootbox(this, center, LOOTBOX_LAYERS);
    }

    public void kill(){
        for (LootboxPart part : this.parts.values()) {
            part.fakeEntity().remove();
        }
    }

    public void open(Player player){
        //LootboxesPlugin.get().getAnimationHandler().startAnimation(this);
        this.opener = player;
    }
}
