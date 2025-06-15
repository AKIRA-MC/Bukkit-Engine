package fr.akiramc.bukkit.lootboxes;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.lootboxes.data.LootboxType;
import fr.akiramc.bukkit.lootboxes.data.OwnedLootbox;
import fr.akiramc.bukkit.lootboxes.entity.LootboxEntity;
import fr.akiramc.bukkit.lootboxes.entity.LootboxEntityHandler;
import fr.akiramc.bukkit.lootboxes.entity.animation.LootboxAnimation;
import fr.akiramc.bukkit.lootboxes.prize.LootboxPrize;
import fr.akiramc.bukkit.lootboxes.prize.PrizeRarity;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import org.bukkit.entity.Player;

@Getter
public class LootboxHandler {

    private final BukkitEngine engine;

    private final LootboxEntityHandler entityHandler;
    private final LootboxAnimation animationHandler;

    private final Multimap<PrizeRarity, LootboxPrize> prizes = HashMultimap.create();

    public LootboxHandler(BukkitEngine engine) {
        this.engine = engine;
        this.entityHandler = new LootboxEntityHandler(this);
        this.animationHandler = new LootboxAnimation(this);

        CommandHandler commandHandler = engine.getCommandHandler();
        commandHandler.registerCommands(new TestCommand(this));

        /*World world = Bukkit.getWorld("world");
        this.entityHandler.spawn(new LootboxEntity(new Location(world, 152.5,67,245.5, 45, 0)));
        this.entityHandler.spawn(new LootboxEntity(new Location(world, 151.5,67,258.5, 135, 0)));*/
    }

    public void giveLootbox(Player player, LootboxType type) {
        OwnedLootbox owned = new OwnedLootbox(type, System.currentTimeMillis());

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        //TODO
    }

    public void openLootbox(LootboxEntity entity, LootboxType type, Player opener) {
        this.animationHandler.startAnimation(entity);
    }



}