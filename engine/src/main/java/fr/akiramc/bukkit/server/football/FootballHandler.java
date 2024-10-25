package fr.akiramc.bukkit.server.football;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.effect.entity.defaults.HumanFakeEntity;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.hologram.HologramBuilder;
import fr.akiramc.bukkit.hologram.line.SpacerLine;
import fr.akiramc.bukkit.hologram.line.TextLine;
import fr.akiramc.bukkit.player.EngineBukkitPlayer;
import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;
import fr.akiramc.shared.util.TimeUtil;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Slime;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class FootballHandler implements Listener {
    private final BukkitEngine bukkitEngine;

    private FootballerWrapper wrapper = null;
    private Cuboid territory = null;

    private Hologram hologram = null;
    private HumanFakeEntity fakeEntity = null;

    private final List<EngineBukkitPlayer> playingPlayers = new ArrayList<>();

    private Slime ball = null;
    private Vector lastVelocity = null;
    private EngineBukkitPlayer lastHitter = null;
    private long lastCollision = -1L;

    private long startTime = -1L;
    private long ticksOutside = 0L;

    private int redScore = 0;
    private int blueScore = 0;

    public FootballHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
    }

    public void destroyFootballWrapper() {
        if (wrapper == null) {
            return;
        }

        wrapper = null;
        territory = null;
        hologram.remove();
        hologram = null;
        fakeEntity.remove();
        fakeEntity = null;
        playingPlayers.clear();

        if (ball != null) {
            ball.remove();
            ball = null;
        }
        lastVelocity = null;
        lastHitter = null;
        lastCollision = -1L;
        startTime = -1L;
        redScore = 0;
        blueScore = 0;
    }

    public void setFootballWrapper(FootballerWrapper wrapper) {
        this.bukkitEngine.getServer().getPluginManager().registerEvents(new FootballListener(bukkitEngine, this), bukkitEngine);
        this.wrapper = wrapper;

        this.territory = new Cuboid(wrapper.getCornerFieldA(), wrapper.getCornerFieldB());
        this.hologram = new HologramBuilder(wrapper.getStatsLocation().clone().add(0, 2.2, 0))
                .line(new TextLine("§8» §a§lFootball §8«"))
                .line(SpacerLine.createSmall())
                .line(new TextLine("§7Score: §c" + redScore + " §8- §9" + blueScore))
                .line(new TextLine("§7Durée: §a" + (this.startTime == -1L ? "00:00" :
                        TimeUtil.niceTime(System.currentTimeMillis() - this.startTime))))
                .line(new TextLine("§7Joueurs: §d" + this.playingPlayers.size()))
                .build();

        this.fakeEntity = BukkitAPI.getEffectHandler().getFakeEntityHandler().spawnHumanEntity(wrapper.getStatsLocation());
        this.fakeEntity.setSkin(new Skin(
                "ewogICJ0aW1lc3RhbXAiIDogMTY4OTQ4Mzk2MDQwOCwKICAicHJvZmlsZUlkIiA6ICIxMjFiYWI4NjJlM2Q0NTBjODVlNThlMWJiOGQ0OTNjMSI" +
                        "sCiAgInByb2ZpbGVOYW1lIiA6ICJhU3BvcnQiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAi" +
                        "U0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDFlZTAzOGIyOGI0ZmZhOTE0" +
                        "MjUxNTE3ZjU2MWVhY2Y2ZDEzYzljMDA5MzAxODYxZjQyYTQzZDE3ZmE3OTQiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2Rl" +
                        "bCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "AY8ijy86rXuHmpprqqRrsCe/g0RIV/tyd1FdqH+Lwmyj/nlZziGzlDGyieEjGoB+JutNvby9r9UQhBnrLRIln+t/ynapizvtQjeJcbroR/Yrf" +
                        "c05ZxbUcBagYvd0MJTzPCbhBmzbsT+aXa4v5LMwXqJ+p9RAyTY3zdRxMtO1xUFbas1BjGQxtjzctuKFyfTTVmBgEk39yIwwnASisJXrBSUPGE" +
                        "t62pExADtCj6Ut6xqbEyl4HI6vFyYaslFPIrG1o7aHop6wkFZDoPdSOoWIqIazAoeb++fGOXq2J7tLVo1P970i/uLm2zmalm3rMYG+vpv9aSAE" +
                        "+cUseWfsQjDVYOiYVCKJNc9/XqZqM/ELm4IlszQQDSvuHaTalvkkhNHwB0e390sNb7H0r4od9RSuz79LSmOhhPB2Y3ZjzJjkHNtam4rEkYKpDM" +
                        "28RWjXq12cXC+0edpaVuhOOVLPTJuo9lMMaaHn7dqGG+8+vwSW1siMOMiN4pdmE6OiS1fOiRjTb/UKxxdmGhD5RODn7wxya6UxS5Bn8mHt0xD/g" +
                        "AfI4uvUJ9R53wprQZgxWFi9lM9weC035iKxwKayqVD3ZbOcUOKrYACzqRQOhtPZNkOosWpDhEteHmIcUe7IKx7JA8N8Mfo7rpaP1EVS30e6O4IK" +
                        "e0YnY2SgN/3pEG5/GVA3JkU="));

        this.spawnSlime();
    }

    private void updateHolograms() {
        TextLine score = (TextLine) this.hologram.getLine(2);
        score.setText("§7Score: §c" + redScore + " §8- §9§l" + blueScore);

        TextLine duration = (TextLine) this.hologram.getLine(3);
        duration.setText("§7Durée: §a" + (this.startTime == -1L ? "00:00" : TimeUtil.niceTime(System.currentTimeMillis() - this.startTime)));

        TextLine players = (TextLine) this.hologram.getLine(4);
        players.setText("§7Joueurs: §d" + this.playingPlayers.size());
    }

    private void spawnSlime() {
        if (wrapper == null) {
            return;
        }

        World world = wrapper.getWorld();

        wrapper.getCenterLocation().getChunk().load();
        this.ball = (Slime) world.spawnEntity(wrapper.getCenterLocation().clone().add(0, 5, 0), EntityType.SLIME);
        this.ball.setSize(2);
        this.ball.setAi(false);
        this.ball.setRemoveWhenFarAway(false);
        this.ball.setMetadata("BYPASS_SPAWN", new FixedMetadataValue(bukkitEngine, true));
    }

    public void tick(int ticks) {
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (this.isPlaying(onlinePlayer)) {
                continue;
            }

            if (this.isInTerritory(onlinePlayer)) {
                this.addPlayingPlayer(bukkitEngine.getPlayerHandler().getPlayer(onlinePlayer));
            }
        }

        if (ticks % 20 == 0) {
            this.updateHolograms();
        }

        this.checkBall();

        for (EngineBukkitPlayer player : new ArrayList<>(this.playingPlayers)) {
            FootballTeam team = player.getFootballTeam();
            if (ticks % 20 == 0) {
                Title.sendActionBar(player.getPlayer(), team.getChatColor() + "Équipe " + team.getName() +
                        " §8- §c§l" + redScore + " §8: §9§l" + blueScore);
            }

            if (this.isInTerritory(player.getPlayer())) {
                player.setFootballLeaveTimer(6);

                this.checkCollision(player.getPlayer());
            } else {
                if (ticks % 20 == 0) {
                    player.setFootballLeaveTimer(player.getFootballLeaveTimer() - 1);

                    if (player.getFootballLeaveTimer() <= 0) {
                        Title.sendTitle(player.getPlayer(), 0, 30, 0, "§cExpulsion", "§7Tu as été §cexpulsé§7 du §cterrain");
                        this.removePlayingPlayer(player);
                    } else {
                        Title.sendTitle(player.getPlayer(), 0, 30, 0, "§c" + player.getFootballLeaveTimer(), "§7Revenez sur le §cterrain");
                    }
                }
            }
        }
    }

    private void checkBall() {
        if (this.ball == null || !this.ball.isValid() || this.ball.isDead()) {
            return;
        }

        Location ballLocation = this.ball.getLocation();
        if (wrapper.getRedGoal().isInside(ballLocation)) {
            this.onScore(FootballTeam.BLUE);
        } else if (wrapper.getBlueGoal().isInside(ballLocation)) {
            this.onScore(FootballTeam.RED);
        }

        FootballTeam lastHitterTeam = this.lastHitter == null ? null : this.lastHitter.getFootballTeam();
        if (lastHitterTeam == null) {
            ParticleEffect.REDSTONE.display(new ParticleEffect.OrdinaryColor(Color.GRAY), ballLocation);
        } else {
            ParticleEffect.REDSTONE.display(new ParticleEffect.OrdinaryColor(lastHitterTeam.getColor()), ballLocation);
        }

        if (this.ball == null || !this.ball.isValid() || this.ball.isDead()) {
            return;
        }

        if (this.ball.isOnGround() && this.lastVelocity != null && this.lastVelocity.getY() > 0.1) {
            this.ball.setVelocity(this.lastVelocity.multiply(0.75));
        }

        if (!this.territory.isInside(ballLocation)) {
            this.ticksOutside++;
            if (this.ticksOutside >= 5 * 20L) {
                this.ball.teleport(wrapper.getCenterLocation().clone().add(0, 5, 0));
            }

            if (this.lastCollision != -1 && System.currentTimeMillis() - lastCollision < 300 || this.lastVelocity == null) {
                return;
            }

            this.lastCollision = System.currentTimeMillis();

            double lastY = this.lastVelocity.getY();
            Vector vector = this.lastVelocity.clone().multiply(-1);
            if (this.ball.getLocation().getY() <= (wrapper.getCornerFieldA().getY() + 8)) {
                vector.setY(lastY * 0.60);
            }

            boolean outsidePosX = ballLocation.getX() >= territory.getMaxX();
            boolean outsideNegX = ballLocation.getX() <= territory.getMinX();
            boolean outsidePosZ = ballLocation.getZ() >= territory.getMaxZ();
            boolean outsideNegZ = ballLocation.getZ() <= territory.getMinZ();

            if (outsidePosX || outsideNegX) {
                vector.setZ(vector.getZ() * -1);
            } else if (outsidePosZ || outsideNegZ) {
                vector.setX(vector.getX() * -1);
            }

            Location toLocationVector = ballLocation.clone().add(vector);
            if (!territory.isInside(toLocationVector)) {
                vector = territory.getCenter().toVector().subtract(ballLocation.toVector()).normalize().multiply(1.5);
            }

            this.ball.setVelocity(vector);
            this.lastVelocity = vector.clone();

            this.playingPlayers.forEach(lobbyPlayer -> {
                lobbyPlayer.getPlayer().playSound(ball.getLocation(), Sound.ZOMBIE_WOOD, 0.5f, 1.5f);

                ParticleEffect.EXPLOSION_LARGE.display(0.5F, 0.5F, 0.5F, 0.5F, 10, ballLocation, lobbyPlayer.getPlayer());
            });
        } else {
            this.ticksOutside = 0;
        }
    }

    private void onScore(FootballTeam footballTeam) {
        if (footballTeam == FootballTeam.RED) {
            redScore++;
        } else {
            blueScore++;
        }

        this.playingPlayers.forEach(lobbyPlayer -> {
            Player player = lobbyPlayer.getPlayer();

            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
            String subtitle = lastHitter == null || lastHitter.getFootballTeam() == null ? "L'Équipe " + footballTeam.getDisplayName() +
                    " a marqué !" : lastHitter.getFootballTeam().getChatColor() + lastHitter.getPlayer().getName() +
                    " §7a marqué pour l'équipe " + footballTeam.getDisplayName() + " §7!";
            Title.sendTitle(player, 10, 80, 10, "§6§LBUT ! §c" + redScore + " §8: §9" + blueScore, subtitle);

            sendFireWorks(footballTeam.getColor(), player, this.ball.getLocation());
            sendFireWorks(Color.WHITE, player, this.ball.getLocation());
            sendFireWorks(Color.GRAY, player, this.ball.getLocation());
        });
        this.ball.remove();

        this.ball = null;
        this.lastHitter = null;
        this.lastCollision = -1L;
        this.lastVelocity = null;

        if (this.redScore >= 5 || this.blueScore >= 5) {
            this.playingPlayers.forEach(lobbyPlayer -> {
                Player player = lobbyPlayer.getPlayer();

                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                String subtitle = "L'Équipe " + footballTeam.getDisplayName() + " §fa gagnée !";
                Title.sendTitle(player, 10, 80, 10, "§6§LBUT ! §c" + redScore + " §8: §9" + blueScore, subtitle);
            });

            this.redScore = 0;
            this.blueScore = 0;
            this.startTime = -1L;
        }

        Bukkit.getScheduler().runTaskLater(bukkitEngine, this::spawnSlime, 3 * 20);
    }

    private void sendFireWorks(Color color, Player player, Location loc) {
        ItemStack stackFirework = new ItemStack(Material.FIREWORK);
        FireworkMeta fireworkMeta = (FireworkMeta) stackFirework.getItemMeta();
        FireworkEffect effect = FireworkEffect.builder().flicker(false).withColor(color).with(FireworkEffect.Type.BURST).build();
        fireworkMeta.addEffect(effect);
        fireworkMeta.setPower(2);
        stackFirework.setItemMeta(fireworkMeta);

        EntityFireworks firework = new EntityFireworks(((CraftWorld) loc.getWorld()).getHandle(), loc.getX(), loc.getY(), loc.getZ(),
                CraftItemStack.asNMSCopy(stackFirework));
        PlayerConnection connection = ((CraftPlayer) player).getHandle().playerConnection;

        connection.sendPacket(new PacketPlayOutSpawnEntity(firework, 76));
        connection.sendPacket(new PacketPlayOutNamedSoundEffect("fireworks.launch", loc.getX(), loc.getY(), loc.getZ(), 3.0F, 1.0F));

        firework.expectedLifespan = 0;
        connection.sendPacket(new PacketPlayOutEntityMetadata(firework.getId(), firework.getDataWatcher(), true));
        connection.sendPacket(new PacketPlayOutEntityStatus(firework, (byte) 17));
        connection.sendPacket(new PacketPlayOutEntityDestroy(firework.getId()));
    }

    private void checkCollision(Player player) {
        if (this.ball == null || !this.ball.isValid() || this.ball.isDead()) {
            return;
        }

        if (this.lastCollision != -1 && System.currentTimeMillis() - lastCollision < 300) {
            return;
        }

        if (this.ball.getLocation().distance(player.getLocation()) <= 1.3 || this.ball.getLocation().distance(player.getEyeLocation()) <= 1.3) {
            Vector vector = player.getLocation().getDirection().multiply(1.7);
            vector.setY(vector.getY() + 0.6);
            if (vector.getY() >= 1.1) {
                vector.setY(1.1);
            }
            if (vector.getY() <= 0.4) {
                vector.setY(0.4);
            }

            if (startTime == -1) {
                startTime = System.currentTimeMillis();
            }

            this.lastHitter = bukkitEngine.getPlayerHandler().getPlayer(player);

            this.lastCollision = System.currentTimeMillis();
            this.ball.setVelocity(vector);
            this.lastVelocity = vector;

            this.playingPlayers.forEach(lobbyPlayer -> lobbyPlayer.getPlayer().playSound(ball.getLocation(), Sound.ZOMBIE_WOOD, 1f, 1f));
        }
    }

    public boolean isPlaying(EngineBukkitPlayer player) {
        return this.playingPlayers.contains(player);
    }

    public boolean isPlaying(Player player) {
        return this.playingPlayers.contains(bukkitEngine.getPlayerHandler().getPlayer(player));
    }

    public void addPlayingPlayer(EngineBukkitPlayer bukkitPlayer) {
        Player player = bukkitPlayer.getPlayer();
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        ProfileStaff staff = profile.getStaff();

        if (staff.isStaff()) {
            return;
        }

        if (!wrapper.isValid(player, bukkitPlayer)) {
            return;
        }

        FootballTeam team = this.getLowestTeam();
        bukkitPlayer.setFootballTeam(team);

        this.playingPlayers.add(bukkitPlayer);
        wrapper.updateInventory(true, player);

        PlayerInventory playerInventory = player.getInventory();
        playerInventory.setHelmet(new ItemBuilder(Material.LEATHER_HELMET).setLeatherArmorColor(team.getColor()).toItemStack());
        playerInventory.setChestplate(new ItemBuilder(Material.LEATHER_CHESTPLATE).setLeatherArmorColor(team.getColor()).toItemStack());
        playerInventory.setLeggings(new ItemBuilder(Material.LEATHER_LEGGINGS).setLeatherArmorColor(team.getColor()).toItemStack());
        playerInventory.setBoots(new ItemBuilder(Material.LEATHER_BOOTS).setLeatherArmorColor(team.getColor()).toItemStack());

        Title.sendTitle(player, 10, 30, 10, "§8» §a§lFootball §8«", "§7Tu as rejoint l'équipe " + team.getChatColor() + team.getName());
    }

    private FootballTeam getLowestTeam() {
        int redTeamSize = 0;
        int blueTeamSize = 0;

        for (EngineBukkitPlayer bukkitPlayer : this.playingPlayers) {
            if (bukkitPlayer.getFootballTeam() == FootballTeam.RED) {
                redTeamSize++;
            } else if (bukkitPlayer.getFootballTeam() == FootballTeam.BLUE) {
                blueTeamSize++;
            }
        }

        if (redTeamSize <= blueTeamSize) {
            return FootballTeam.RED;
        } else {
            return FootballTeam.BLUE;
        }
    }

    public void removePlayingPlayer(EngineBukkitPlayer player) {
        this.playingPlayers.remove(player);
        player.setFootballTeam(null);
        wrapper.updateInventory(false, player.getPlayer());

        if (this.playingPlayers.isEmpty()) {
            if (this.ball != null) {
                this.ball.remove();
                this.ball = null;
            }

            this.lastHitter = null;
            this.lastCollision = -1L;
            this.lastVelocity = null;

            this.redScore = 0;
            this.blueScore = 0;
            this.startTime = -1L;

            Bukkit.getScheduler().runTaskLater(bukkitEngine, this::spawnSlime, 3 * 20);
        }
    }

    public boolean isInTerritory(Player player) {
        return this.territory.isInside(player.getLocation());
    }
}
