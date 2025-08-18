package fr.akiramc.bukkit.server.lootbox;

import fr.akiramc.bukkit.server.cosmetic.card.CardGain;
import fr.akiramc.bukkit.server.lootbox.gain.LootBoxGain;
import fr.akiramc.bukkit.server.lootbox.gain.profile.CoinLootBoxGain;
import fr.akiramc.bukkit.server.lootbox.gain.profile.HostLootBoxGain;
import fr.akiramc.bukkit.server.lootbox.placed.PlacedLootBox;
import fr.akiramc.shared.profile.modules.lootbox.LootBox;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;

public class LootBoxHandler implements Listener {

    private final Collection<PlacedLootBox> placed = new HashSet<>();

    public LootBoxHandler(Plugin plugin) {
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public List<LootBoxGain> generateGains(Player player, LootBox lootBox) {
        return List.of(
                new CardGain(),
                new CoinLootBoxGain(500),
                new HostLootBoxGain(1)
        );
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
