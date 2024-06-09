package fr.akiramc.bukkit.hologram;

import com.google.common.base.Preconditions;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.akiramc.bukkit.hologram.line.Line;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ListIterator;

/**
 * Represents a hologram.
 */
public class Hologram {
    private Location location;

    private List<Line<?>> lines = new ArrayList<>();

    private FakeEntityVisibilityHandler globalVisibilityHandler;

    private FakeEntityInteractionHandler globalInteractionHandler;

    /**
     * Creates a new hologram.
     *
     * @param location Location
     */
    protected Hologram(Location location) {
        this.location = location;
    }

    /**
     * Adds a new line to the hologram.
     *
     * @param line Line
     */
    protected void addLine(Line<?> line) {
        lines.add(line);
    }

    /**
     * Returns the Line at the specified index
     *
     * @param index Line index
     * @return Line
     */
    public Line<?> getLine(int index) {
        Preconditions.checkArgument(lines != null, "Lines null");
        Preconditions.checkArgument(index >= 0 && index <= lines.size(), "Invalid line number");
        return lines.get(index);
    }

    /**
     * Replace an existing line with a new line.
     *
     * @param index Index
     * @param line  New line
     * @return Old line
     */
    public Line<?> replaceLine(int index, Line<?> line) {
        Location location = this.location.clone();
        Line<?> oldLine = getLine(index);

        // Find the line position
        ListIterator<Line<?>> it = lines.listIterator(lines.size());
        while (it.hasPrevious()) {
            Line<?> otherLine = it.previous();
            if (otherLine == oldLine) {
                break;
            }
            location.add(0, line.getLineHeight(), 0);
        }

        // Replace the line
        oldLine.remove();
        lines.set(index, line);

        // Create the line
        line.create(this, location);

        return oldLine;
    }

    /**
     * Returns an unmodifiable list of hologram lines.
     *
     * @return Line list
     */
    public List<Line<?>> getLines() {
        return Collections.unmodifiableList(lines);
    }

    /**
     * Teleport the hologram to a new location.
     *
     * @param location Location
     */
    public void teleport(Location location) {
        this.location = location;
        render(true);
    }

    /**
     * Returns the fake entity interaction handler.
     *
     * @return The fake entity interaction handler
     */
    public FakeEntityInteractionHandler getGlobalInteractionHandler() {
        return globalInteractionHandler;
    }

    /**
     * Sets the fake entity interaction handler.
     *
     * @param globalInteractionHandler The fake entity interaction handler
     */
    public void setGlobalInteractionHandler(FakeEntityInteractionHandler globalInteractionHandler) {
        this.globalInteractionHandler = globalInteractionHandler;
        for (Line<?> line : lines) {
            line.setInteractionHandler(globalInteractionHandler, false);
        }
    }

    /**
     * Returns the global visibility handler.
     *
     * @return The global visibility handler
     */
    public FakeEntityVisibilityHandler getGlobalVisibilityHandler() {
        return globalVisibilityHandler;
    }

    public void setGlobalVisibilityHandler(FakeEntityVisibilityHandler globalVisibilityHandler) {
        this.globalVisibilityHandler = globalVisibilityHandler;
        for (Line<?> line : lines) {
            line.setVisibilityHandler(globalVisibilityHandler, false);
        }
    }

    /**
     * Remove this hologram.
     * <p>
     * Once this method is called no further hologram
     * actions should be invoked.
     */
    public void remove() {
        if (this.lines != null) {
            for (Line<?> line : lines) {
                line.remove();
            }
        }
        location = null;
        lines = null;
        globalVisibilityHandler = null;
    }

    /**
     * Returns the height of this hologram
     *
     * @return double
     */
    public double getHeight() {
        double height = 0.3;
        for (Line<?> line : lines) {
            height += line.getLineHeight();
        }
        return height;
    }

    /**
     * Setup each hologram line.
     *
     * @param teleport Indicates if the holograms should be teleported
     */
    protected void render(boolean teleport) {
        Location location = this.location.clone();
        ListIterator<Line<?>> it = lines.listIterator(lines.size());
        while (it.hasPrevious()) {
            Line<?> line = it.previous();
            if (teleport) {
                line.teleport(location);
            } else {
                line.create(this, location);
            }
            location.add(0, line.getLineHeight(), 0);
        }
    }
}
