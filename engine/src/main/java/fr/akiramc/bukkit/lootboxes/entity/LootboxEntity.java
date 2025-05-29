package fr.akiramc.bukkit.lootboxes.entity;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.lootboxes.LootboxHandler;
import fr.akiramc.bukkit.lootboxes.entity.layer.HeadData;
import fr.akiramc.bukkit.lootboxes.entity.layer.LootboxLayer;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import javax.annotation.Nullable;
import java.util.*;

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
    private final Multimap<Integer, FakeEntity> layers = HashMultimap.create();

    private Hologram hologram = null;
    private @Nullable Player opener = null;

    public LootboxEntity(Location center) {
        this.center = center;
    }

    public Collection<FakeEntity> getLayers() {
        return layers.values();
    }

    public Collection<FakeEntity> getUpperLayer() {
        return layers.get(1);
    }

    public void setLayers(Multimap<Integer, FakeEntity> layers) {
        this.layers.clear();
        this.layers.putAll(layers);
    }

    public Location getCenter() {
        return center;
    }

    @Nullable
    public Player getOpener() {
        return opener;
    }

    public void setOpener(@Nullable Player opener) {
        this.opener = opener;
    }

    public Hologram getHologram() {
        return hologram;
    }

    public void setHologram(Hologram hologram) {
        this.hologram = hologram;
    }

    public void spawn(LootboxHandler handler){
        handler.getEntityHandler().placeLootbox(this, center, LOOTBOX_LAYERS);
    }

    public void kill(){
        for (FakeEntity layer : this.layers.values()) {
            layer.remove();
        }
    }

    public void open(Player player){
        //LootboxesPlugin.get().getAnimationHandler().startAnimation(this);
        this.opener = player;
    }
}
