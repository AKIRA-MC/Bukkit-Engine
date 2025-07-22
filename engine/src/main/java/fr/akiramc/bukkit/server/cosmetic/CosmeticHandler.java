package fr.akiramc.bukkit.server.cosmetic;

import com.github.retrooper.packetevents.PacketEvents;
import com.google.common.collect.*;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.server.cosmetic.holder.CosmeticHolder;
import fr.akiramc.bukkit.server.cosmetic.kind.EntityCosmetic;
import fr.akiramc.bukkit.server.cosmetic.kind.SpawnCosmetic;
import fr.akiramc.bukkit.server.cosmetic.player.CosmeticPlayer;
import fr.akiramc.bukkit.server.cosmetic.type.mount.MountListener;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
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

    public CosmeticHandler(BukkitEngine plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(new CosmeticListener(this), plugin);
        PacketEvents.getAPI().getEventManager().registerListener(new MountListener(this));
    }

    public CosmeticPlayer getPlayer(Player player) {
        return players.computeIfAbsent(player.getUniqueId(), _ -> new CosmeticPlayer(player));
    }

    public CosmeticItem getCosmetic(CosmeticCategory category, String id) {
        return cosmetics.getOrDefault(category, Collections.emptyMap()).get(id);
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
