package fr.akiramc.bukkit.lootboxes;

import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.lootboxes.entity.LootboxEntity;
import org.bukkit.entity.Player;

public class TestCommand {

    private final LootboxHandler handler;

    public TestCommand(LootboxHandler handler) {
        this.handler = handler;
    }

    @Command(names = {"lootbox"})
    public void lootboxCommand(Player sender) {
        handler.getEntityHandler().spawn(new LootboxEntity(sender.getLocation()));
    }

}
