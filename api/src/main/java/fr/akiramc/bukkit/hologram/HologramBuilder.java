package fr.akiramc.bukkit.hologram;

import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.akiramc.bukkit.hologram.line.Line;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collection;

/**
 * Builder for Holograms to simplify the creation process.
 */
public class HologramBuilder {
    private final Hologram hologram;

    /**
     * @param location Location of the hologram
     */
    public HologramBuilder(Location location) {
        hologram = new Hologram(location);
    }

    /**
     * Add a line to the hologram.
     *
     * @param line Line to add
     * @return The hologram builder
     */
    public HologramBuilder line(Line<?> line) {
        hologram.addLine(line);
        return this;
    }

    /**
     * Set the visibility handler for the hologram.
     *
     * @param visibilityHandler Visibility handler to set
     * @return The hologram builder
     */
    public HologramBuilder visibility(FakeEntityVisibilityHandler visibilityHandler) {
        hologram.setGlobalVisibilityHandler(visibilityHandler);
        return this;
    }

    /**
     * Set the interaction handler for the hologram.
     *
     * @param interactionHandler Interaction handler to set
     * @return The hologram builder
     */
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

    /**
     * Get the hologram without rendering it.
     *
     * @return The hologram without rendering it
     */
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
