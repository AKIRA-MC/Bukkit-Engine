package fr.akiramc.bukkit.server.lootbox;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.server.lootbox.collection.CollectionCommand;
import fr.akiramc.bukkit.server.lootbox.collection.CollectionMenu;
import fr.akiramc.bukkit.server.lootbox.gain.profile.CardLootBoxGain;
import fr.akiramc.bukkit.server.lootbox.gain.LootBoxGain;
import fr.akiramc.bukkit.server.lootbox.gain.profile.CoinLootBoxGain;
import fr.akiramc.bukkit.server.lootbox.gain.profile.HostLootBoxGain;
import fr.akiramc.bukkit.server.lootbox.gain.profile.XpLootBoxGain;
import fr.akiramc.bukkit.server.lootbox.placed.PlacedLootBox;
import fr.akiramc.shared.profile.modules.lootbox.LootBox;
import fr.akiramc.shared.rank.role.LootBoxRole;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

import java.util.*;
import java.util.stream.Collectors;

public class LootBoxHandler implements Listener {

    private final Collection<PlacedLootBox> placed = new HashSet<>();

    public LootBoxHandler(BukkitEngine plugin) {
        Bukkit.getPluginManager().registerEvents(this, plugin);

        BukkitAPI.getCommandHandler().registerCommands(new CollectionCommand(plugin));
    }

    public List<LootBoxGain> generateGains(Player player, LootBox lootBox) {
        List<LootBoxGain> gains = new ArrayList<>();
        Random random = new Random();

        switch (lootBox.getRarity()) {
            case COMMON -> {
                gains.add(new CoinLootBoxGain(random.nextInt(100, 300)));
                if (random.nextDouble() >= 0.2) {
                    gains.add(new XpLootBoxGain(random.nextInt(1000, 2000)));
                } else {
                    gains.add(new HostLootBoxGain(1));
                }
            }
            case RARE ->  {
                gains.add(new CoinLootBoxGain(random.nextInt(200, 600)));
                if (random.nextDouble() >= 0.2) {
                    gains.add(new XpLootBoxGain(random.nextInt(2000, 4000)));
                } else {
                    gains.add(new HostLootBoxGain(random.nextInt(1, 2)));
                }
            }
            case LEGENDARY ->  {
                gains.add(new CoinLootBoxGain(random.nextInt(500, 1000)));
                if (random.nextDouble() >= 0.3) {
                    gains.add(new XpLootBoxGain(random.nextInt(4000, 8000)));
                } else {
                    gains.add(new HostLootBoxGain(random.nextInt(2, 3)));
                }
            }
        }

        List<LootBoxRole> possibleRoles = Arrays.stream(LootBoxRole.values()).filter(lootBoxRole -> lootBoxRole.getRarity() == lootBox.getRarity())
                .filter(lootBoxRole -> !lootBoxRole.isDefaultUnlocked())
                .collect(Collectors.toList());
        Collections.shuffle(possibleRoles);

        if (possibleRoles.isEmpty()) {
            return gains;
        }

        gains.add(new CardLootBoxGain(possibleRoles.getFirst()));

        return gains;
    }

    public void addLootBox(PlacedLootBox lootBox) {
        if(!this.placed.add(lootBox))
            return;

        lootBox.spawn();

        for (Player player : lootBox.getLocation().getWorld().getPlayers())
            handleJoin(player, lootBox);
    }

    public void removeLootBox(PlacedLootBox lootBox) {
        if(!this.placed.remove(lootBox))
            return;

        lootBox.destroy();
    }

    private void handleJoin(Player player, PlacedLootBox lootBox) {
        lootBox.createHologram(player);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent event) {

        Player player = event.getPlayer();
        for (PlacedLootBox lootBox : this.placed)
            handleJoin(player, lootBox);

    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {

        Player player = event.getPlayer();

        for (PlacedLootBox lootBox : this.placed)
            lootBox.removeHologram(player.getUniqueId());

    }
}
