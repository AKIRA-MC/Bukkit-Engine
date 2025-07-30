package fr.akiramc.bukkit.server.cosmetic;

import com.github.retrooper.packetevents.PacketEvents;
import com.google.common.collect.*;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.server.cosmetic.data.ItemStackData;
import fr.akiramc.bukkit.server.cosmetic.holder.CosmeticHolder;
import fr.akiramc.bukkit.server.cosmetic.kind.EntityCosmetic;
import fr.akiramc.bukkit.server.cosmetic.kind.SpawnCosmetic;
import fr.akiramc.bukkit.server.cosmetic.player.CosmeticPlayer;
import fr.akiramc.bukkit.server.cosmetic.type.CosmeticType;
import fr.akiramc.bukkit.server.cosmetic.type.mount.MountListener;
import fr.akiramc.bukkit.server.cosmetic.type.mount.creator.MountEntity;
import fr.akiramc.bukkit.server.cosmetic.type.mount.human.HumanMountCosmetic;
import fr.akiramc.bukkit.server.cosmetic.type.pet.PetAnimations;
import fr.akiramc.bukkit.server.cosmetic.type.pet.PetCosmeticConfig;
import fr.akiramc.bukkit.util.Skin;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.material.Dye;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.metadata.Metadatable;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.util.*;

public class CosmeticHandler {

    private static final String NAMESPACE = "akiramc:cosmetic";

    final Plugin plugin;
    final Map<UUID, CosmeticPlayer> players = new HashMap<>();

    private final Map<CosmeticCategory, Map<String, CosmeticItem>> cosmetics = new EnumMap<>(CosmeticCategory.class);

    private boolean enabled;

    public CosmeticHandler(BukkitEngine plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(new CosmeticListener(this), plugin);
        PacketEvents.getAPI().getEventManager().registerListener(new MountListener(this));

        registerDefaults();
    }

    private void registerDefaults() {

        register(new CosmeticItem("pet-squid", "Poulpe", new ItemStackData(new Dye(DyeColor.BLACK).toItemStack()), CosmeticCategory.PET, CosmeticType.PET_ANIMATED, new PetCosmeticConfig(EntityType.PIG, PetAnimations.squid())));
        register(new CosmeticItem("pet-ghost", "Fantôme",new ItemStackData(Material.SKULL_ITEM, (byte) 3).setTextureUrl("11ebb019a17979aaf9289001021f5f6a4d90ed5faae4d420c52d330b35ac62d9"), CosmeticCategory.PET, CosmeticType.PET_ANIMATED, new PetCosmeticConfig(EntityType.PIG, PetAnimations.ghost())));
        register(new CosmeticItem("mount-human-zombie", "Zombie", new ItemStackData(Material.ROTTEN_FLESH), CosmeticCategory.MOUNT, CosmeticType.MOUNT_HUMAN, new HumanMountCosmetic.Config(
                new MountEntity.Config(),
                new Skin(
                        "ewogICJ0aW1lc3RhbXAiIDogMTc1MzE4OTYzMDE3MCwKICAicHJvZmlsZUlkIiA6ICJmOWQ0YzBkNDY2OWY0YTVkODg1MGZjYTNkMzQ0YjY2NSIsCiAgInByb2ZpbGVOYW1lIiA6ICJQYWRhbmdHYXMiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWM1MGY1ZGUzMTIxOWM0YTJhOTg1YTJmM2MxZjM1ZjA0NjkzMmQ3OWZlZDQyY2VhMGYzMGFjNmJjZTNjMDk4ZSIKICAgIH0KICB9Cn0=",
                        "xSllgy4d1tbMsYDyKkm3V8BhmbUGXbpsWMYe9WKfcn7Aotu3fUFKm3y62q5pHAmeL2sYHSUJcBV5c+gigB2NHYwZSGXb/7dD9ZChMawcWvpEYwvuAMHOg/aZ8ITcc9kJxjRm0jsc3v9BxwUy3BdYi81ZT6UQpyQR2iozcPeaB2Cwl3BRj0iEjfwNzSu8SEvL7MaS4TeOEKE5KG5PgZMhW97oeB/2Fuu8uPLv4wxPrV9018arR5P1bqWz7S/HOUp/K3eICu9qG+RcOzDH7BBtBwsipJq8RVBIW8/+t/LX/iFOdwO81qrr2/3120xRRtNEfgQyeTaoYl8KNUQjiKLpT+qWVcYPvn5TZBWd+SgiB5bEbjQemtLoZQ6dGq4l2pfjYN+tfff4Pmbv69IYhpCQSoVgwZBrB91XJS9l94o+i8X4XG0bR9LiS/JBeYvHM9nkgKjcX3XrLN+yTTLr02gqiW775rgSLePYVP/wVhJOJBSa3UsQdnexrbD76/g/Rq0jyQ6gyaZWXkznvjGl8n4SD28Q810jJvdCaiIQV4iG8lt9U80tcWtx7qpAP+9h1QwNGN7wbdK/Sb/I16SLGPaB0viyprDwjYuMuLveHh7LZCk+L35/0MJ+8q0UYuaRL5ORlbcspnbbW5VCFOy8p6AAcJ2JFWElKyQ5ML+Wq5j88nY="
                )
        )));

    }

    public void register(CosmeticItem item) {
        Map<String, CosmeticItem> items = cosmetics.computeIfAbsent(item.getCategory(), _ -> new HashMap<>());
        items.put(item.getId(), item);
    }

    public CosmeticPlayer getPlayer(Player player) {
        return players.computeIfAbsent(player.getUniqueId(), _ -> new CosmeticPlayer(player));
    }

    public CosmeticItem getCosmetic(CosmeticCategory category, String id) {
        return cosmetics.getOrDefault(category, Collections.emptyMap()).get(id);
    }

    public Collection<CosmeticItem> getCosmetics(CosmeticCategory category) {
        return cosmetics.getOrDefault(category, Collections.emptyMap()).values();
    }

    public Multimap<CosmeticCategory, CosmeticItem> getCosmetics() {
        Multimap<CosmeticCategory, CosmeticItem> multimap = HashMultimap.create();
        for (Map.Entry<CosmeticCategory, Map<String, CosmeticItem>> entry : cosmetics.entrySet()) {
            CosmeticCategory category = entry.getKey();
            Map<String, CosmeticItem> items = entry.getValue();
            for (CosmeticItem item : items.values())
                multimap.put(category, item);
        }
        return multimap;
    }

    public int getCosmeticCount(CosmeticCategory category) {
        return cosmetics.getOrDefault(category, Collections.emptyMap()).size();
    }

    public int getCosmeticCount() {
        int count = 0;
        for (CosmeticCategory category : CosmeticCategory.values())
            count += getCosmeticCount(category);
        return count;
    }

    public void reload() {

        this.cosmetics.clear();

        File dataFolder = plugin.getDataFolder();
        if(!dataFolder.exists())
            dataFolder.mkdirs();

        File directory = new File(dataFolder, "cosmetics");
        if(!directory.exists())
            directory.mkdirs();

        for (CosmeticCategory category : CosmeticCategory.values()) {

            File categoryFolder = new File(directory, category.getId());
            if(!categoryFolder.exists())
                categoryFolder.mkdirs();

            File[] files = categoryFolder.listFiles(f -> f.getName().endsWith(".yml") || f.getName().endsWith(".yaml"));
            if(files == null)
                continue;

            for (File file : files) {

                YamlConfiguration configuration = YamlConfiguration.loadConfiguration(file);
                CosmeticItem item = new CosmeticItem();

                try {
                    item.loadFromYml(configuration);

                    Map<String, CosmeticItem> items = cosmetics.computeIfAbsent(category, _ -> new HashMap<>());
                    if(items.containsKey(item.getId())) {
                        plugin.getLogger().warning("Cosmetic with ID '" + item.getId() + "' already exists in category '" + category.getId() + "'. Skipping duplicate.");
                        continue;
                    }
                    items.put(item.getId(), item);

                } catch (Exception e){
                    plugin.getLogger().severe("Failed to load cosmetic from file: " + file.getName());
                    e.printStackTrace();
                    continue;
                }

            }

        }

    }

    public <C extends CosmeticConfig> Cosmetic<C> spawn(CosmeticHolder owner, Cosmetic<C> cosmetic) {

        if (cosmetic.getOwner() != owner)
            cosmetic = cosmetic.copy(owner);

        if (cosmetic.getOwner() != owner)
            throw new IllegalStateException("Cosmetic holder mismatch: " + cosmetic.getOwner() + " != " + owner); // for mistakes

        if (cosmetic instanceof SpawnCosmetic spawnType)
            spawnType.spawn();

        if (cosmetic instanceof EntityCosmetic entityType) {

            Collection<EntityCosmetic.EntityWrapper> entities = entityType.getEntities();
            for (EntityCosmetic.EntityWrapper wrapper : entities) {

                Entity entity = wrapper.asEntity();
                if(entity == null)
                    continue;

                entity.setMetadata(NAMESPACE, new FixedMetadataValue(plugin, cosmetic));
            }

        }

        cosmetic.setActive(true);

        if (cosmetic.getOwner() instanceof CosmeticPlayer cosmeticPlayer)
            cosmeticPlayer.setCurrent(cosmetic.getItem().getCategory(), cosmetic);

        return cosmetic;
    }

    public void destroy(Cosmetic<?> cosmetic) {

        if(cosmetic instanceof SpawnCosmetic spawnType)
            spawnType.destroy();

        if (cosmetic instanceof EntityCosmetic entityType) {
            Collection<EntityCosmetic.EntityWrapper> entities = entityType.getEntities();
            for (EntityCosmetic.EntityWrapper virtualEntity : entities)
                if(virtualEntity != null)
                    virtualEntity.remove();

            try {
                entities.clear();
            } catch (UnsupportedOperationException ignored) {
                // Unmodifiable collection
            }

        }

        if(cosmetic.getOwner() instanceof CosmeticPlayer cosmeticPlayer)
            cosmeticPlayer.setCurrent(cosmetic.getItem().getCategory(), null);

    }

    public Cosmetic<?> from(Metadatable metadatable) {
        if(!metadatable.hasMetadata(NAMESPACE))
            return null;

        for (MetadataValue metadatum : metadatable.getMetadata(NAMESPACE))
            if(metadatum.value() instanceof Cosmetic<?> cosmetic)
                return cosmetic;
        return null;
    }

}
