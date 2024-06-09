package fr.akiramc.bukkit.effect.entity.handler;

import fr.akiramc.bukkit.effect.entity.FakeEntity;
import org.bukkit.entity.Player;

/**
 * Represents a fake entity interaction handler.
 */
public abstract class FakeEntityInteractionHandler {
    /**
     * Called when a player interacts with a fake entity.
     *
     * @param fakeEntity The fake entity.
     * @param player     The player that interacted with the fake entity.
     * @param leftClick  If the player left clicked the fake entity.
     */
    public abstract void onInteract(FakeEntity fakeEntity, Player player, boolean leftClick);
}
