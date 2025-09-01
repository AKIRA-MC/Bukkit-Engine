package fr.akiramc.bukkit.server.lootbox.placed;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import fr.akiramc.bukkit.BukkitAPI;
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
import org.bukkit.util.Vector;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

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
    private int particleAnimationTick = 0;
    private final Random random = new Random();

    public LootBoxAnimation(PlacedLootBox lootBox, Player player, List<LootBoxGain> gains) {
        this.lootBox = lootBox;
        this.center = lootBox.getLocation().clone();

        this.gains = gains;
        this.player = player;
        this.message = new GainHandler(player, gains);
        Bukkit.getScheduler().runTaskLater(BukkitAPI.getPlugin(), this.message::give, 5 * 20);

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
                // Effets de fumée subtils pendant l'attente
                if (ticks % 4 == 0) {
                    Player[] viewers = animation.lootBox.getViewers().toArray(Player[]::new);
                    Location loc = animation.center.clone();
                    
                    // Fumée qui monte doucement depuis la base
                    for (int i = 0; i < 3; i++) {
                        double offsetX = animation.random.nextGaussian() * 0.1;
                        double offsetZ = animation.random.nextGaussian() * 0.1;
                        Location smokeLoc = loc.clone().add(offsetX, 0.1, offsetZ);
                        ParticleEffect.SMOKE_NORMAL.display(0.05f, 0.1f, 0.05f, 0.01f, 1, smokeLoc, viewers);
                    }
                }
            }

            @Override
            public void onEnd(LootBoxAnimation animation) {

            }
        },
        UNLOCK(){
            @Override
            public int onStart(LootBoxAnimation animation) {
                Player[] viewers = animation.lootBox.getViewers().toArray(Player[]::new);
                
                for (Player viewer : viewers)
                    viewer.playSound(animation.center, Sound.ZOMBIE_METAL, 1, 1);
                
                // Explosion de particules lors du déverrouillage
                Location center = animation.center.clone();
                
                // Cercle de feu autour de la lootbox
                for (double angle = 0; angle < Math.PI * 2; angle += Math.PI / 8) {
                    double x = Math.cos(angle) * 0.5;
                    double z = Math.sin(angle) * 0.5;
                    Location flameLoc = center.clone().add(x, 0.2, z);
                    ParticleEffect.FLAME.display(0, 0.1f, 0, 0.02f, 2, flameLoc, viewers);
                }
                
                // Fumée épaisse
                ParticleEffect.SMOKE_LARGE.display(0.3f, 0.2f, 0.3f, 0.05f, 15, center, viewers);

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
                
                // Traînée de particules pendant l'ascension
                Player[] viewers = animation.lootBox.getViewers().toArray(Player[]::new);
                
                // Spirale de feu autour de la lootbox qui monte
                double angle = ticks * 0.5;
                double radius = 0.4;
                double x = Math.cos(angle) * radius;
                double z = Math.sin(angle) * radius;
                Location spiralLoc = center.clone().add(x, -0.2, z);
                
                // Flammes spiralées
                ParticleEffect.FLAME.display(0, 0, 0, 0.01f, 1, spiralLoc, viewers);
                
                // Fumée qui suit le mouvement
                if (ticks % 2 == 0) {
                    ParticleEffect.SMOKE_NORMAL.display(0.1f, 0.05f, 0.1f, 0.02f, 3, center.clone().add(0, -0.3, 0), viewers);
                }
                
                // Étincelles occasionnelles
                if (ticks % 5 == 0) {
                    ParticleEffect.FIREWORKS_SPARK.display(0.2f, 0.2f, 0.2f, 0.05f, 2, center, viewers);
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

                Player[] viewers = animation.lootBox.getViewers().toArray(Player[]::new);
                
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
                
                // Effet de fumée intense pendant le shake
                if (ticks % 2 == 0) {
                    Location center = animation.center.clone();
                    
                    // Fumée épaisse qui s'échappe
                    for (int i = 0; i < 4; i++) {
                        double offsetX = animation.random.nextGaussian() * 0.3;
                        double offsetZ = animation.random.nextGaussian() * 0.3;
                        Location smokeLoc = center.clone().add(offsetX, 0.5, offsetZ);
                        ParticleEffect.SMOKE_LARGE.display(0.1f, 0.2f, 0.1f, 0.03f, 2, smokeLoc, viewers);
                    }
                    
                    // Particules de lave pour l'intensité
                    if (ticks % 6 == 0) {
                        ParticleEffect.LAVA.display(0.5f, 0.5f, 0.5f, 0, 3, center, viewers);
                    }
                }
                
                // Cercles de feu pulsants
                if (ticks % 3 == 0) {
                    double pulseRadius = 0.3 + (Math.sin(ticks * 0.3) * 0.2);
                    for (double angle = 0; angle < Math.PI * 2; angle += Math.PI / 6) {
                        double x = Math.cos(angle) * pulseRadius;
                        double z = Math.sin(angle) * pulseRadius;
                        Location flameLoc = animation.center.clone().add(x, 0.3, z);
                        ParticleEffect.FLAME.display(0, 0.05f, 0, 0.01f, 1, flameLoc, viewers);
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

                // Explosion massive avec effets combinés
                Location explosionCenter = animation.center.clone();
                
                // Explosion principale
                ParticleEffect.EXPLOSION_LARGE.display(0, 0, 0, 0, 1, explosionCenter, viewers);
                
                // Onde de choc de feu
                for (double radius = 0.2; radius <= 1.5; radius += 0.3) {
                    for (double angle = 0; angle < Math.PI * 2; angle += Math.PI / 12) {
                        double x = Math.cos(angle) * radius;
                        double z = Math.sin(angle) * radius;
                        Location shockwaveLoc = explosionCenter.clone().add(x, 0.2, z);
                        ParticleEffect.FLAME.display(0.1f, 0.1f, 0.1f, 0.05f, 2, shockwaveLoc, viewers);
                    }
                }
                
                // Nuage de fumée épaisse après l'explosion
                ParticleEffect.SMOKE_LARGE.display(0.5f, 0.5f, 0.5f, 0.1f, 30, explosionCenter, viewers);
                
                // Étincelles qui volent
                ParticleEffect.FIREWORKS_SPARK.display(0.8f, 0.8f, 0.8f, 0.2f, 20, explosionCenter, viewers);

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
                Player[] viewers = animation.lootBox.getViewers().toArray(Player[]::new);
                animation.particleAnimationTick++;
                
                double goal = animation.center.getY() + 5;
                if(animation.top.getY() < goal) {
                    animation.teleportAll(animation.top.add(0, 0.25, 0), animation.partsPerType.get(LootBoxPart.Type.TOP));
                    
                    // Traînée de feu dorée
                    Location topLoc = animation.top.clone().add(0, 1, 0);
                    ParticleEffect.REDSTONE.display(new ParticleEffect.OrdinaryColor(Color.YELLOW), topLoc, viewers);
                    
                    // Double hélice de feu autour du couvercle qui monte
                    for (int helix = 0; helix < 2; helix++) {
                        double angle = (animation.particleAnimationTick * 0.3) + (helix * Math.PI);
                        double radius = 0.5;
                        double x = Math.cos(angle) * radius;
                        double z = Math.sin(angle) * radius;
                        
                        Location helixLoc = topLoc.clone().add(x, -0.5, z);
                        ParticleEffect.FLAME.display(0, 0, 0, 0.02f, 2, helixLoc, viewers);
                        
                        // Traînée de fumée dorée
                        if (animation.particleAnimationTick % 2 == 0) {
                            ParticleEffect.SMOKE_NORMAL.display(0.05f, 0.05f, 0.05f, 0.01f, 1, helixLoc, viewers);
                        }
                    }
                    
                    // Étincelles magiques
                    if (animation.particleAnimationTick % 3 == 0) {
                        ParticleEffect.FIREWORKS_SPARK.display(0.3f, 0.3f, 0.3f, 0.1f, 3, topLoc, viewers);
                    }
                } else if(animation.top.getY() == goal) {
                    for (BukkitFakeEntity stand : animation.partsPerType.get(LootBoxPart.Type.TOP).values()) {
                        ((ArmorStand) stand.getBukkitEntity()).setHelmet(null);
                        stand.updateEquipment(EquipmentSlot.HELMET);
                    }
                    
                    // Explosion de particules quand le couvercle disparaît
                    if (animation.top.getY() == goal && animation.particleAnimationTick % 30 == 0) {
                        Location topLoc = animation.top.clone();
                        ParticleEffect.EXPLOSION_HUGE.display(0, 0, 0, 0, 1, topLoc, viewers);
                        
                        // Pluie d'étincelles
                        for (int i = 0; i < 20; i++) {
                            double x = animation.random.nextGaussian() * 0.5;
                            double z = animation.random.nextGaussian() * 0.5;
                            Location sparkLoc = topLoc.clone().add(x, 0, z);
                            ParticleEffect.FIREWORKS_SPARK.display(0, -0.3f, 0, 0.2f, 1, sparkLoc, viewers);
                        }
                    }
                }


                if(animation.bottom.getY() > animation.lootBox.getLocation().getY()) {
                    animation.teleportAll(animation.bottom.add(0, -0.1, 0), animation.partsPerType.get(LootBoxPart.Type.BOTTOM));
                    
                    // Fumée qui s'échappe du bas
                    if (animation.particleAnimationTick % 2 == 0) {
                        Location bottomLoc = animation.bottom.clone();
                        for (int i = 0; i < 3; i++) {
                            float offsetX = (float) (animation.random.nextGaussian() * 0.2f);
                            float offsetZ = (float) (animation.random.nextGaussian() * 0.2f);
                            ParticleEffect.SMOKE_LARGE.display(offsetX, 0.1f, offsetZ, 0.02f, 1, bottomLoc, viewers);
                        }
                    }
                }

                if(animation.pillar.getY() < animation.lootBox.getLocation().getY() + 0.8) {
                    animation.teleportAll(animation.pillar.add(0, 0.1, 0), animation.partsPerType.get(LootBoxPart.Type.PILLAR));
                    
                    // Aura de feu autour des piliers
                    if (animation.particleAnimationTick % 3 == 0) {
                        for (BukkitFakeEntity pillar : animation.partsPerType.get(LootBoxPart.Type.PILLAR).values()) {
                            Location pillarLoc = pillar.getLocation();
                            
                            // Cercle de feu autour de chaque pilier
                            for (double angle = 0; angle < Math.PI * 2; angle += Math.PI / 4) {
                                double x = Math.cos(angle) * 0.3;
                                double z = Math.sin(angle) * 0.3;
                                Location flameLoc = pillarLoc.clone().add(x, 0.5, z);
                                ParticleEffect.FLAME.display(0, 0.05f, 0, 0.01f, 1, flameLoc, viewers);
                            }
                        }
                    }
                }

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

                    // Explosion spectaculaire pour chaque gain
                    Location explosionLoc = location.clone().add(0, 0.25, 0);
                    ParticleEffect.EXPLOSION_LARGE.display(0, 0, 0, 0, 1, explosionLoc, viewers);
                    
                    // Fontaine de feu dorée
                    for (int i = 0; i < 10; i++) {
                        double velocityX = animation.random.nextGaussian() * 0.1;
                        double velocityY = 0.3 + animation.random.nextDouble() * 0.2;
                        double velocityZ = animation.random.nextGaussian() * 0.1;
                        ParticleEffect.FLAME.display((float)velocityX, (float)velocityY, (float)velocityZ, 0.05f, 1, location, viewers);
                    }
                    
                    // Cercle d'étincelles
                    for (double angle = 0; angle < Math.PI * 2; angle += Math.PI / 8) {
                        double x = Math.cos(angle) * 0.4;
                        double z = Math.sin(angle) * 0.4;
                        Location sparkLoc = location.clone().add(x, 0, z);
                        ParticleEffect.FIREWORKS_SPARK.display(0, 0.1f, 0, 0.03f, 1, sparkLoc, viewers);
                    }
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
                // Effets continus pendant l'affichage des gains
                if (ticks % 10 == 0) {
                    Player[] viewers = animation.lootBox.getViewers().toArray(Player[]::new);
                    
                    for (BukkitFakeEntity gainEntity : animation.displayedGains) {
                        Location gainLoc = gainEntity.getLocation();
                        
                        // Aura dorée autour de chaque gain
                        for (int i = 0; i < 3; i++) {
                            double angle = animation.random.nextDouble() * Math.PI * 2;
                            double radius = 0.2 + animation.random.nextDouble() * 0.1;
                            double x = Math.cos(angle) * radius;
                            double z = Math.sin(angle) * radius;
                            
                            Location particleLoc = gainLoc.clone().add(x, 0.3, z);
                            ParticleEffect.REDSTONE.display(new ParticleEffect.OrdinaryColor(Color.ORANGE), particleLoc, viewers);
                        }
                        
                        // Étincelles montantes occasionnelles
                        if (ticks % 20 == 0) {
                            ParticleEffect.FIREWORKS_SPARK.display(0, 0.2f, 0, 0.05f, 2, gainLoc.clone().add(0, 0.5, 0), viewers);
                        }
                    }
                    
                    // Fumée ambiante légère
                    Location centerLoc = animation.lootBox.getLocation();
                    for (int i = 0; i < 2; i++) {
                        double offsetX = animation.random.nextGaussian() * 0.5;
                        double offsetZ = animation.random.nextGaussian() * 0.5;
                        ParticleEffect.SMOKE_NORMAL.display(0.05f, 0.05f, 0.05f, 0.01f, 1, 
                            centerLoc.clone().add(offsetX, 0.5, offsetZ), viewers);
                    }
                }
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