package fr.rhodless.bukkit.effect.entity.handler;

import fr.rhodless.bukkit.effect.entity.FakeEntity;
import org.bukkit.entity.Player;

public abstract class FakeEntityInteractionHandler {

    public abstract void onInteract(FakeEntity fakeEntity, Player player, boolean leftClick);
}
