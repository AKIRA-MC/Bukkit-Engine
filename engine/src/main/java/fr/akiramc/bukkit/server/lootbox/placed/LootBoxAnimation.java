package fr.akiramc.bukkit.server.lootbox.placed;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.effect.entity.FakeEntityHandler;
import fr.akiramc.bukkit.effect.entity.defaults.BukkitFakeEntity;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.server.lootbox.LootBoxPart;
import fr.akiramc.bukkit.server.lootbox.gain.LootBoxGain;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

class LootBoxAnimation implements Runnable {

    private final PlacedLootBox lootBox;
    private final Location center;

    private final List<LootBoxGain> gains;

    @Getter
    private final Player player;
    private final GainHandler message;

    private Phase phase;
    private int ticks;

    private BukkitTask task;
    @Getter
    private boolean finished;

    private final Map<LootBoxPart.Type, Map<LootBoxPart, BukkitFakeEntity>> partsPerType = new HashMap<>();
    private final List<BukkitFakeEntity> displayedGains = new ArrayList<>(3);

    private Location top, bottom, pillar;

    public LootBoxAnimation(PlacedLootBox lootBox, Player player, List<LootBoxGain> gains) {
        this.lootBox = lootBox;
        this.center = lootBox.getLocation().clone();

        this.gains = gains;
        this.player = player;
        this.message = new GainHandler(player, gains);
        this.message.give();

        this.phase = Phase.values()[0];

        for (Map.Entry<LootBoxPart, BukkitFakeEntity> entry : this.lootBox.parts.entrySet()) {

            Map<LootBoxPart, BukkitFakeEntity> parts = this.partsPerType.computeIfAbsent(entry.getKey().getType(), k -> new HashMap<>());
            parts.put(entry.getKey(), entry.getValue());

        }

    }

    @Override
    public void run() {

        if(this.phase == null)
            return;

        if(this.ticks-- <= 0) {

            this.phase.onEnd(this);

            int current = this.phase.ordinal();
            if(current + 1 >= Phase.values().length) {
                this.phase = null;
                this.finished = true;
                return;
            }

            this.phase = Phase.values()[current + 1];
            this.ticks = this.phase.onStart(this);

        } else {
            this.phase.onTick(this, ticks);
        }

    }

    public void start() {
        this.ticks = this.phase.onStart(this);
        this.lootBox.reset();

        this.task = Bukkit.getScheduler().runTaskTimerAsynchronously(BukkitEngine.getInstance(), this, 0, 1);
    }

    public void end() {
        this.lootBox.reset();

        if(this.task != null) {
            this.task.cancel();
            this.task = null;
        }

        for (BukkitFakeEntity gain : this.displayedGains)
            gain.remove();
        this.displayedGains.clear();

        for (BukkitFakeEntity pillar : this.partsPerType.get(LootBoxPart.Type.PILLAR).values()) {
            ((ArmorStand) pillar.getBukkitEntity()).setHelmet(null);
            pillar.updateEquipment(EquipmentSlot.HELMET);
        }

        this.partsPerType.clear();

    }

    private void teleportAll(Location center, Map<LootBoxPart, BukkitFakeEntity> map) {

        for (Map.Entry<LootBoxPart, BukkitFakeEntity> entry : map.entrySet()) {

            BukkitFakeEntity entity = entry.getValue();
            Location location = entry.getKey().modify(center);

            entity.teleport(location);
        }

    }

    private enum Phase {

        START_WAIT() {
            @Override
            public int onStart(LootBoxAnimation animation) {

                for (Map.Entry<UUID, Hologram> entry : new HashSet<>(animation.lootBox.holograms.entrySet())) {
                    UUID uuid = entry.getKey();
                    Hologram hologram = entry.getValue();

                    hologram.remove();
                    animation.lootBox.holograms.remove(uuid);
                }

                return 20;
            }

            @Override
            public void onTick(LootBoxAnimation animation, int ticks) {

            }

            @Override
            public void onEnd(LootBoxAnimation animation) {

            }
        },
        UNLOCK(){
            @Override
            public int onStart(LootBoxAnimation animation) {

                for (Player viewer : animation.lootBox.getViewers())
                    viewer.playSound(animation.center, Sound.ZOMBIE_METAL, 1, 1);

                Map<LootBoxPart, BukkitFakeEntity> parts = animation.lootBox.parts;

                ((ArmorStand) parts.get(LootBoxPart.FRONT_BOTTOM_LEFT).getBukkitEntity()).setHelmet(LootBoxPart.BACK_BOTTOM_RIGHT.getTexture());
                ((ArmorStand) parts.get(LootBoxPart.FRONT_BOTTOM_RIGHT).getBukkitEntity()).setHelmet(LootBoxPart.BACK_BOTTOM_LEFT.getTexture());

                parts.get(LootBoxPart.FRONT_BOTTOM_LEFT).updateEquipment(EquipmentSlot.HELMET);
                parts.get(LootBoxPart.FRONT_BOTTOM_RIGHT).updateEquipment(EquipmentSlot.HELMET);

                return 5;
            }

            @Override
            public void onTick(LootBoxAnimation animation, int ticks) {

            }

            @Override
            public void onEnd(LootBoxAnimation animation) {

            }

        },
        FLY_UP() {
            @Override
            public int onStart(LootBoxAnimation animation) {
                animation.teleportAll(animation.center, animation.lootBox.parts);
                return 20;
            }

            @Override
            public void onTick(LootBoxAnimation animation, int ticks) {

                Location center = animation.center;
                double y = center.getY() + 0.05;

                center.setY(y);

                for (LootBoxPart.Type type : LootBoxPart.Type.values()) {

                    if(type == LootBoxPart.Type.PILLAR)
                        continue;

                    animation.teleportAll(center, animation.partsPerType.get(type));
                }

            }

            @Override
            public void onEnd(LootBoxAnimation animation) {

            }

        },
        SHAKE() {
            @Override
            public int onStart(LootBoxAnimation animation) {
                return 30;
            }

            @Override
            public void onTick(LootBoxAnimation animation, int ticks) {
                if(ticks % 5 == 0) {
                    for (Player viewer : animation.lootBox.getViewers())
                        viewer.playSound(animation.center, Sound.ZOMBIE_WOOD, 0.65f, 1);
                }

                if(ticks % 4 == 0) {
                    for (LootBoxPart.Type type : LootBoxPart.Type.values()) {

                        if(type == LootBoxPart.Type.PILLAR)
                            continue;

                        double x = Math.random() * 0.2 - 0.1;
                        double z = Math.random() * 0.2 - 0.1;

                        Location location = animation.center.clone().add(x, 0, z);
                        Map<LootBoxPart, BukkitFakeEntity> parts = animation.partsPerType.get(type);
                        animation.teleportAll(location, parts);
                    }
                }

            }

            @Override
            public void onEnd(LootBoxAnimation animation) {

                Player[] viewers = animation.lootBox.getViewers().toArray(Player[]::new);
                for (Player viewer : viewers) {
                    viewer.playSound(animation.center, Sound.EXPLODE, 0.65f, 1);
                    viewer.playSound(animation.center, Sound.FIREWORK_LAUNCH, 0.65f, 1);
                }

                ParticleEffect.EXPLOSION_LARGE.display(0, 0, 0, 0, 1, animation.center, viewers);

                animation.top = animation.center.clone();
                animation.bottom = animation.center.clone();
                animation.pillar = animation.center.clone().subtract(0, 1, 0);
            }

        },
        FLY_HIGH() {
            @Override
            public int onStart(LootBoxAnimation animation) {

                for (Map.Entry<LootBoxPart, BukkitFakeEntity> entry : animation.partsPerType.get(LootBoxPart.Type.PILLAR).entrySet()) {
                    ((ArmorStand) entry.getValue().getBukkitEntity()).setHelmet(LootBoxPart.PILLAR_FRONT.getTexture());
                    entry.getValue().updateEquipment(EquipmentSlot.HELMET);
                }

                return 30;
            }

            @Override
            public void onTick(LootBoxAnimation animation, int ticks) {

                double goal = animation.center.getY() + 5;
                if(animation.top.getY() < goal) {
                    animation.teleportAll(animation.top.add(0, 0.25, 0), animation.partsPerType.get(LootBoxPart.Type.TOP));
                    ParticleEffect.REDSTONE.display(new ParticleEffect.OrdinaryColor(Color.YELLOW), animation.top.clone().add(0, 1, 0), animation.lootBox.getViewers().toArray(Player[]::new));
                } else if(animation.top.getY() == goal) {
                    for (BukkitFakeEntity stand : animation.partsPerType.get(LootBoxPart.Type.TOP).values()) {
                        ((ArmorStand) stand.getBukkitEntity()).setHelmet(null);
                        stand.updateEquipment(EquipmentSlot.HELMET);
                    }
                }


                if(animation.bottom.getY() > animation.lootBox.getLocation().getY())
                    animation.teleportAll(animation.bottom.add(0, -0.1, 0), animation.partsPerType.get(LootBoxPart.Type.BOTTOM));

                if(animation.pillar.getY() < animation.lootBox.getLocation().getY() + 0.8)
                    animation.teleportAll(animation.pillar.add(0, 0.1, 0), animation.partsPerType.get(LootBoxPart.Type.PILLAR));

            }

            @Override
            public void onEnd(LootBoxAnimation animation) {

                animation.message.send();

                Location lootbox = animation.lootBox.getLocation();
                lootbox.getWorld().playSound(lootbox, Sound.ORB_PICKUP, 0.65f, 1);

                FakeEntityHandler entityHandler = BukkitEngine.getInstance().getEffectHandler().getFakeEntityHandler();

                Player[] viewers = animation.lootBox.getViewers().toArray(Player[]::new);

                int index = 0;
                for (BukkitFakeEntity pillar : animation.partsPerType.get(LootBoxPart.Type.PILLAR).values()) {
                    Location location = pillar.getLocation().clone().add(0, 1.35, 0);

                    BukkitFakeEntity gain = entityHandler.spawnBukkitEntity(EntityType.ARMOR_STAND, location);
                    ArmorStand armorStand = gain.getBukkitEntity();
                    armorStand.setVisible(false);
                    armorStand.setSmall(true);

                    if(animation.gains.size() > index) {
                        LootBoxGain lootBoxGain = animation.gains.get(index);
                        armorStand.setHelmet(lootBoxGain.getIcon());

                        index++;

                        gain.updateEquipment(EquipmentSlot.HELMET);
                    }

                    gain.updateDataWatcher();

                    animation.displayedGains.add(gain);

                    ParticleEffect.EXPLOSION_LARGE.display(0, 0, 0, 0, 1, location.clone().add(0, 0.25, 0), viewers);
                }

            }

        },
        GAINS() {

            @Override
            public int onStart(LootBoxAnimation animation) {
                return 20 * 5;
            }

            @Override
            public void onTick(LootBoxAnimation animation, int ticks) {

            }

            @Override
            public void onEnd(LootBoxAnimation animation) {
                animation.end();

                for (Player viewer : animation.lootBox.getViewers())
                    viewer.playSound(animation.lootBox.getLocation(), Sound.CHEST_CLOSE, 0.65f, 1);
            }

        }

        ;

        public abstract int onStart(LootBoxAnimation animation);
        public abstract void onTick(LootBoxAnimation animation, int ticks);
        public abstract void onEnd(LootBoxAnimation animation);

    }

}