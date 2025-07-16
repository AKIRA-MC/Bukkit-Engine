package fr.akiramc.bukkit.server.cosmetic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import fr.akiramc.bukkit.server.cosmetic.animation.AnimationTemplate;
import fr.akiramc.bukkit.server.cosmetic.player.CosmeticPlayer;
import fr.akiramc.bukkit.server.cosmetic.type.CosmeticType;
import fr.akiramc.bukkit.server.cosmetic.type.mount.MountCosmetic;
import fr.akiramc.bukkit.server.cosmetic.type.mount.MountCosmeticConfig;
import fr.akiramc.bukkit.server.cosmetic.type.pet.PetCosmetic;
import fr.akiramc.bukkit.server.cosmetic.type.pet.PetCosmeticConfig;
import fr.akiramc.bukkit.server.lootbox.LootBox;
import fr.akiramc.bukkit.util.YmlSerializable;
import fr.akiramc.bukkit.util.hastebin.HasteBin;
import org.bukkit.Bukkit;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.scheduler.BukkitTask;

import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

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

        PetCosmeticConfig petConfig = new PetCosmeticConfig(EntityType.PIG, PetCosmeticConfig.squid());
        PetCosmetic pet = new PetCosmetic(
                new CosmeticItem("test", "Test", CosmeticCategory.PET, CosmeticType.PET_ANIMATED, petConfig)
        );

        MountCosmeticConfig.Simple mountConfig = new MountCosmeticConfig.Simple(EntityType.SHEEP);
        mountConfig.getControls().setFlyable(true);

        MountCosmetic.Simple mount = new MountCosmetic.Simple(
                new CosmeticItem("test_mount", "Test Mount", CosmeticCategory.MOUNT, CosmeticType.MOUNT_SIMPLE, mountConfig)
        );

        Collection<Cosmetic<?>> cosmetics = Set.of(
            pet,
            mount
        );

        /*player.sendMessage(
                "Generated Pet Cosmetic: " + generateUrl(petConfig.getTemplate())
        );*/

        //AnimationTemplate generated = new AnimationTemplate();
        //MemoryConfiguration temp = new YamlConfiguration();
        //petConfig.getTemplate().saveToYml(temp);
        //generated.loadFromYml(temp);
        //player.sendMessage(
        //        "Generated Animation Template: " + generateUrl(generated)
        //);

        for (Cosmetic<?> cosmetic : cosmetics) {
            Cosmetic<?> spawned = cosmeticManager.spawn(cosmeticPlayer, cosmetic);
            cosmeticPlayer.setCurrent(
                    cosmetic.getItem().getCategory(),
                    spawned
            );
        }

    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {

        Player player = event.getPlayer();
        if(!event.isSneaking())
            return;

        if(!player.getName().equals("Super_Crafting") &&
           !player.getName().equals("Karaam_"))
            return;

        LootBox lootBox = new LootBox(player.getLocation());
        lootBox.spawn();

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

    private static String generateUrl(YmlSerializable serializable) {

        try {

            YamlConfiguration config = new YamlConfiguration();
            serializable.saveToYml(config);

            String yaml = config.saveToString();
            return HasteBin.paste(yaml);

        } catch (Exception e) {
            e.printStackTrace();
            return "Error generating URL: " + e.getMessage();
        }

    }

}
