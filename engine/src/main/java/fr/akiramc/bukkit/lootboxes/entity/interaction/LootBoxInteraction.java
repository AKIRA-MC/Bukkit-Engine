package fr.akiramc.bukkit.lootboxes.entity.interaction;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.lootboxes.entity.LootboxEntity;
import fr.akiramc.bukkit.lootboxes.inventory.LootboxInventory;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class LootBoxInteraction extends FakeEntityInteractionHandler {

    private final LootboxEntity parent;

    public LootBoxInteraction(@NotNull LootboxEntity parent) {
        this.parent = parent;
    }

    @Override
    public void onInteract(FakeEntity fakeEntity, Player player, boolean leftClick) {
        Bukkit.broadcastMessage("player " + player.getName() + " clicked at lootbox");
        BukkitAPI.getMenuHandler().openMenu(player, new LootboxInventory(parent));
    }

}
