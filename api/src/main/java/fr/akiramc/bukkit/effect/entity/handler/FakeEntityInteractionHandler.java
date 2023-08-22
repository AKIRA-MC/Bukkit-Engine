package fr.akiramc.bukkit.effect.entity.handler;

import fr.akiramc.bukkit.effect.entity.FakeEntity;
import org.bukkit.entity.Player;

public abstract class FakeEntityInteractionHandler {

    public abstract void onInteract(FakeEntity fakeEntity, Player player, boolean leftClick);
}
