package fr.akiramc.bukkit.server.cosmetic;

import fr.akiramc.bukkit.server.cosmetic.player.CosmeticPlayer;
import fr.akiramc.bukkit.server.cosmetic.type.CosmeticType;
import fr.akiramc.bukkit.server.cosmetic.type.pet.PetCosmetic;
import fr.akiramc.bukkit.server.cosmetic.type.pet.PetCosmeticConfig;
import org.bukkit.Bukkit;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;

class CosmeticListener implements Listener {

    private final CosmeticManager cosmeticManager;

    CosmeticListener(CosmeticManager cosmeticManager) {
        this.cosmeticManager = cosmeticManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent event) {

        Player player = event.getPlayer();

        boolean should = player.getName().equals("Super_Crafting") ||
                player.getName().equals("Karaam_");
        if(!should)
            return;

        CosmeticPlayer cosmeticPlayer = new CosmeticPlayer(player);
        BukkitTask task = Bukkit.getScheduler().runTaskTimerAsynchronously(
                cosmeticManager.plugin,
                cosmeticPlayer,
                1L, 1L
        );
        cosmeticPlayer.setTask(new CosmeticPlayer.Task(task));

        //MountCosmeticConfig.Simple config = new MountCosmeticConfig.Simple(EntityType.PIG);
        //config.getControls().setFlyable(true);
        //MountCosmetic.Simple mount = new MountCosmetic.Simple(
        //        new CosmeticItem("test", "Test", CosmeticCategory.MOUNT, CosmeticType.MOUNT_SIMPLE, config)
        //);
        //this.cosmeticManager.spawn(cosmeticPlayer, mount);

        PetCosmeticConfig config = new PetCosmeticConfig(EntityType.PIG, null);
        PetCosmetic pet = new PetCosmetic(
                new CosmeticItem("test", "Test", CosmeticCategory.PET, CosmeticType.PET_ANIMATED, config)
        );

        Cosmetic<?> spawned = this.cosmeticManager.spawn(cosmeticPlayer, pet);

        cosmeticPlayer.setCurrent(CosmeticCategory.PET, spawned);

    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {

        Player player = event.getPlayer();
        CosmeticPlayer cosmeticPlayer = cosmeticManager.players.remove(player.getUniqueId());
        if (cosmeticPlayer == null)
            return;

        Map<CosmeticCategory, Cosmetic<?>> current = cosmeticPlayer.getCurrent();
        cosmeticPlayer.destroy();

        for (Cosmetic<?> cosmetic : current.values())
            cosmeticManager.destroy(cosmetic);

    }

}
