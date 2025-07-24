package fr.akiramc.bukkit.server.lootbox.placed;

import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.akiramc.bukkit.hologram.Hologram;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Set;

public class IndividualPlacedLootBox extends PlacedLootBox{

    private final Player player;
    private final PlacedLootBox original;

    public IndividualPlacedLootBox(Location location, Player player, PlacedLootBox original) {
        super(location);
        this.player = player;
        this.original = original;
    }

    @Override
    public void onInteract(FakeEntity fakeEntity, Player player, boolean leftClick) {

    }

    @Override
    public void spawn() {
        super.spawn();

        original.addForbiddenViewer(player);
    }

    @Override
    protected void createHolograms() {

    }

    @Override
    public Hologram createHologram(Player player) {
        return null;
    }

    @Override
    public void reset() {
        destroy();

        original.removeForbiddenViewer(player);
    }

    @Override
    public Collection<Player> getViewers() {
        return Set.of(player);
    }

    @Override
    protected FakeEntityVisibilityHandler createVisibilityHandle() {
        return new FakeEntityVisibilityHandler() {
            @Override
            public boolean isVisibleFor(Player otherPlayer) {
                return otherPlayer == player;
            }
        };
    }

}
