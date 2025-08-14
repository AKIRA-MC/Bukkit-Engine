package fr.akiramc.bukkit.server.lootbox.placed;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.FakeEntityHandler;
import fr.akiramc.bukkit.effect.entity.defaults.BukkitFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.hologram.HologramBuilder;
import fr.akiramc.bukkit.hologram.line.SpacerLine;
import fr.akiramc.bukkit.hologram.line.TextLine;
import fr.akiramc.bukkit.server.lootbox.LootBoxPart;
import fr.akiramc.bukkit.server.lootbox.gain.LootBoxGain;
import fr.akiramc.bukkit.server.lootbox.menu.LootBoxMenu;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.lootbox.LootBox;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.*;

public class PlacedLootBox extends FakeEntityInteractionHandler {

    @Getter
    private final Location location;
    final Map<LootBoxPart, BukkitFakeEntity> parts = new HashMap<>();

    @Getter
    private final Collection<Player> forbiddenViewers = new HashSet<>();

    final Map<UUID, Hologram> holograms = new HashMap<>();

    private LootBoxAnimation animation;

    public PlacedLootBox(Location location) {
        this.location = location;
    }

    public Hologram removeHologram(UUID uuid) {

        Hologram hologram = this.holograms.remove(uuid);
        if (hologram != null)
            hologram.remove();

        return hologram;

    }

    private static String hologramText(Player player) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return "§fVous avez §a" + profile.getLootBoxes().getLootBoxes().size() + " §dLootBox(s)";
    }

    public Hologram createHologram(Player player) {

        if(this.holograms.containsKey(player.getUniqueId()))
            return this.holograms.get(player.getUniqueId());

        HologramBuilder holoBuilder = new HologramBuilder(this.location.clone().add(0, 2.85, 0))
                .line(new TextLine("§d§lLootBox"))
                .line(SpacerLine.createSmall())
                .line(new TextLine(hologramText(player)))
                .line(SpacerLine.createSmall())
                .line(new TextLine("§f§l» §b§lClique §f§l«"));

        Hologram hologram = holoBuilder.buildFor(Collections.singleton(player));
        this.holograms.put(player.getUniqueId(), hologram);

        return hologram;

    }

    public void open(Player player, LootBox lootBox) {

        List<LootBoxGain> gains = BukkitEngine.getInstance().getLootBoxHandler().generateGains(player, lootBox);

        this.animation = new LootBoxAnimation(this, player, gains);
        this.animation.start();

        for (Map.Entry<UUID, Hologram> entry : new HashSet<>(this.holograms.entrySet())) {
            UUID uuid = entry.getKey();
            Hologram hologram = entry.getValue();

            hologram.remove();
            this.holograms.remove(uuid);
        }

    }

    @Override
    public void onInteract(FakeEntity fakeEntity, Player player, boolean leftClick) {

        if(isUsed() && animation.getPlayer() == player)
            return;

        /*if(isUsed())
            return;*/

        LootBoxMenu lootBoxMenu = new LootBoxMenu(this);
        BukkitAPI.getMenuHandler().openMenu(player, lootBoxMenu);

    }

    public boolean isUsed() {
        return this.animation != null && !this.animation.isFinished();
    }

    public void reset() {

        for (Map.Entry<LootBoxPart, BukkitFakeEntity> entry : this.parts.entrySet()) {

            BukkitFakeEntity part = entry.getValue();
            LootBoxPart boxPart = entry.getKey();

            ((ArmorStand) part.getBukkitEntity()).setHelmet(boxPart.getTexture());
            part.updateEquipment(EquipmentSlot.HELMET);

            part.teleport(boxPart.modify(this.location));

        }

        createHolograms();

    }

    protected void createHolograms() {

        for (Player player : this.location.getWorld().getPlayers()) {

            if(this.forbiddenViewers.contains(player))
                continue;

            if(this.holograms.containsKey(player.getUniqueId()))
                continue;

            createHologram(player);
        }

    }

    public Collection<Player> getViewers() {
        List<Player> viewers = new ArrayList<>(location.getWorld().getPlayers());
        viewers.removeAll(this.forbiddenViewers);
        return viewers;
    }

    public void spawn() {

        FakeEntityHandler entityManager = BukkitAPI.getEffectHandler().getFakeEntityHandler();
        FakeEntityVisibilityHandler visibilityHandler = createVisibilityHandle();
        for (LootBoxPart part : LootBoxPart.values()) {

            Location location = part.modify(this.location);

            BukkitFakeEntity stand = entityManager.spawnBukkitEntity(EntityType.ARMOR_STAND, location);
            stand.setVisibilityHandler(visibilityHandler);

            stand.setInteractionHandler(this);

            ArmorStand armorStand = stand.getBukkitEntity();
            part.modify(stand, armorStand);

            if(part.getType() != LootBoxPart.Type.PILLAR) {
                armorStand.setHelmet(part.getTexture());
                stand.updateEquipment(EquipmentSlot.HELMET);
            }

            armorStand.setVisible(false);
            stand.updateDataWatcher();

            this.parts.put(part, stand);
        }

        createHolograms();

    }

    public void destroy() {
        for (BukkitFakeEntity value : this.parts.values())
            value.remove();
        this.parts.clear();

        for (Hologram hologram : this.holograms.values())
            hologram.remove();
        this.holograms.clear();
    }

    public void addForbiddenViewer(Player player) {
        if(!this.forbiddenViewers.add(player))
            return;
        updateVisibility(player);
    }

    public void removeForbiddenViewer(Player player) {
        if(!this.forbiddenViewers.remove(player))
            return;
        updateVisibility(player);
    }

    private void updateVisibility(Player element) {

        FakeEntityVisibilityHandler visibilityHandler = createVisibilityHandle();

        if(forbiddenViewers.contains(element)) {
            Hologram hologram = this.holograms.remove(element.getUniqueId());
            if(hologram != null)
                hologram.remove();
        } else if(!isUsed() && !forbiddenViewers.contains(element) && !this.holograms.containsKey(element.getUniqueId())) {
            createHologram(element);
        }

        for (BukkitFakeEntity part : this.parts.values())
            part.setVisibilityHandler(visibilityHandler);

    }

    protected FakeEntityVisibilityHandler createVisibilityHandle() {
        return new FakeEntityVisibilityHandler() {
            @Override
            public boolean isVisibleFor(Player otherPlayer) {
                return !forbiddenViewers.contains(otherPlayer);
            }
        };
    }

}