package fr.akiramc.bukkit.server.cosmetic;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.server.cosmetic.data.ItemStackData;
import fr.akiramc.bukkit.server.cosmetic.menu.CosmeticMenu;
import fr.akiramc.bukkit.server.cosmetic.player.CosmeticPlayer;
import fr.akiramc.bukkit.server.cosmetic.type.CosmeticType;
import fr.akiramc.bukkit.server.cosmetic.type.mount.MountCosmetic;
import fr.akiramc.bukkit.server.cosmetic.type.mount.creator.MountEntity;
import fr.akiramc.bukkit.server.cosmetic.type.mount.human.HumanMountCosmetic;
import fr.akiramc.bukkit.server.cosmetic.type.pet.PetCosmetic;
import fr.akiramc.bukkit.server.cosmetic.type.pet.PetCosmeticConfig;
import fr.akiramc.bukkit.server.lootbox.placed.PlacedLootBox;
import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.bukkit.util.YmlSerializable;
import fr.akiramc.bukkit.util.hastebin.HasteBin;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.lootbox.ClientLootBox;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxRarity;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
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

import java.util.Collection;
import java.util.Map;
import java.util.Set;

class CosmeticListener implements Listener {

    private final CosmeticHandler cosmeticHandler;

    CosmeticListener(CosmeticHandler cosmeticManager) {
        this.cosmeticHandler = cosmeticManager;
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
                cosmeticHandler.plugin,
                cosmeticPlayer,
                1L, 1L
        );
        cosmeticPlayer.setTask(new CosmeticPlayer.Task(task));
        cosmeticHandler.players.put(player.getUniqueId(), cosmeticPlayer);

        cosmeticPlayer.edit((p, pc) -> {
            pc.addCosmetic("mount-human-zombie");
        });

        /*PetCosmeticConfig petConfig = new PetCosmeticConfig(EntityType.PIG, PetCosmeticConfig.squid());
        PetCosmetic pet = new PetCosmetic(
                new CosmeticItem("test", "Test", new ItemStackData(Material.BONE), CosmeticCategory.PET, CosmeticType.PET_ANIMATED, petConfig)
        );

        HumanMountCosmetic.Config mountConfig = new HumanMountCosmetic.Config(
                new MountEntity.Config(),
                new Skin(
                        "ewogICJ0aW1lc3RhbXAiIDogMTc1MzE4OTYzMDE3MCwKICAicHJvZmlsZUlkIiA6ICJmOWQ0YzBkNDY2OWY0YTVkODg1MGZjYTNkMzQ0YjY2NSIsCiAgInByb2ZpbGVOYW1lIiA6ICJQYWRhbmdHYXMiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWM1MGY1ZGUzMTIxOWM0YTJhOTg1YTJmM2MxZjM1ZjA0NjkzMmQ3OWZlZDQyY2VhMGYzMGFjNmJjZTNjMDk4ZSIKICAgIH0KICB9Cn0=",
                        "xSllgy4d1tbMsYDyKkm3V8BhmbUGXbpsWMYe9WKfcn7Aotu3fUFKm3y62q5pHAmeL2sYHSUJcBV5c+gigB2NHYwZSGXb/7dD9ZChMawcWvpEYwvuAMHOg/aZ8ITcc9kJxjRm0jsc3v9BxwUy3BdYi81ZT6UQpyQR2iozcPeaB2Cwl3BRj0iEjfwNzSu8SEvL7MaS4TeOEKE5KG5PgZMhW97oeB/2Fuu8uPLv4wxPrV9018arR5P1bqWz7S/HOUp/K3eICu9qG+RcOzDH7BBtBwsipJq8RVBIW8/+t/LX/iFOdwO81qrr2/3120xRRtNEfgQyeTaoYl8KNUQjiKLpT+qWVcYPvn5TZBWd+SgiB5bEbjQemtLoZQ6dGq4l2pfjYN+tfff4Pmbv69IYhpCQSoVgwZBrB91XJS9l94o+i8X4XG0bR9LiS/JBeYvHM9nkgKjcX3XrLN+yTTLr02gqiW775rgSLePYVP/wVhJOJBSa3UsQdnexrbD76/g/Rq0jyQ6gyaZWXkznvjGl8n4SD28Q810jJvdCaiIQV4iG8lt9U80tcWtx7qpAP+9h1QwNGN7wbdK/Sb/I16SLGPaB0viyprDwjYuMuLveHh7LZCk+L35/0MJ+8q0UYuaRL5ORlbcspnbbW5VCFOy8p6AAcJ2JFWElKyQ5ML+Wq5j88nY="
                )
        );
        mountConfig.getControls().setFlyable(false);

        HumanMountCosmetic mount = new HumanMountCosmetic(
                new CosmeticItem("test", "Test", new ItemStackData(Material.SADDLE), CosmeticCategory.MOUNT, CosmeticType.MOUNT_HUMAN, mountConfig)
        );

        Collection<Cosmetic<?>> cosmetics = Set.of(
            pet,
            mount
        );

        for (Cosmetic<?> cosmetic : cosmetics) {
            Cosmetic<?> spawned = cosmeticHandler.spawn(cosmeticPlayer, cosmetic);
            cosmeticPlayer.setCurrent(
                    cosmetic.getItem().getCategory(),
                    spawned
            );
        }*/

    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {

        Player player = event.getPlayer();
        CosmeticPlayer cosmeticPlayer = cosmeticHandler.players.remove(player.getUniqueId());
        if (cosmeticPlayer == null)
            return;

        Map<CosmeticCategory, Cosmetic<?>> current = cosmeticPlayer.getCurrent();
        cosmeticPlayer.destroy();

        for (Cosmetic<?> cosmetic : current.values())
            cosmeticHandler.destroy(cosmetic);

    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {

        Player player = event.getPlayer();
        if(!event.isSneaking())
            return;

        if(!player.getName().equals("Super_Crafting") &&
                !player.getName().equals("Karaam_"))
            return;

        CosmeticMenu cosmeticMenu = new CosmeticMenu(cosmeticHandler);
        BukkitAPI.getMenuHandler().openMenu(player, cosmeticMenu);

    }

}
