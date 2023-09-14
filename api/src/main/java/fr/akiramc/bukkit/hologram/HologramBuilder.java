package fr.akiramc.bukkit.hologram;

import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.akiramc.bukkit.hologram.line.Line;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collection;

public class HologramBuilder {

    private final Hologram hologram;

    public HologramBuilder(Location location) {
        hologram = new Hologram(location);
    }

    public HologramBuilder line(Line<?> line) {
        hologram.addLine(line);
        return this;
    }

    public HologramBuilder visibility(FakeEntityVisibilityHandler visibilityHandler) {
        hologram.setGlobalVisibilityHandler(visibilityHandler);
        return this;
    }

    public HologramBuilder interaction(FakeEntityInteractionHandler interactionHandler) {
        hologram.setGlobalInteractionHandler(interactionHandler);
        return this;
    }

    /**
     * Build the Hologram and render it in the world.
     *
     * @return Hologram
     */
    public Hologram build() {
        // Render all lines
        hologram.render(false);
        return hologram;
    }

    public Hologram getNonRenderedHologram() {
        return hologram;
    }

    /**
     * Build the hologram and add the given players to it.
     *
     * @param players Players
     * @return Hologram
     */
    public Hologram buildFor(Collection<Player> players) {
        Hologram hologram = build();
        hologram.setGlobalVisibilityHandler(new FakeEntityVisibilityHandler() {

            @Override
            public boolean isVisibleFor(Player otherPlayer) {
                return players.contains(otherPlayer);
            }
        });
        return hologram;
    }
}
