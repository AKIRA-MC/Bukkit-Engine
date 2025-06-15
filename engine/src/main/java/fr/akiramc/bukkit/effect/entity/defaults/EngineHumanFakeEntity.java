package fr.akiramc.bukkit.effect.entity.defaults;

import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.player.*;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.*;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityAnimation.EntityAnimationType;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.EngineFakeEntity;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntitySpawnHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityWrapper;
import fr.akiramc.bukkit.effect.entity.human.HumanEntityState;
import fr.akiramc.bukkit.effect.entity.human.HumanEntityStatus;
import fr.akiramc.bukkit.util.MineSkinFetcher;
import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.bukkit.util.nms.access.NMS;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo.Action;
import static com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo.PlayerData;

public class EngineHumanFakeEntity extends EngineFakeEntity implements HumanFakeEntity {
    public static final Random RANDOM = new Random();

    private final static String NPC_NAME_PREFIX = ChatColor.DARK_GRAY + "NPC ";
    private final static String REPLAY_NAME_PREFIX = ChatColor.DARK_GRAY + "Replay ┃";

    private final UUID uniqueId;

    private final String name;
    private final Map<EquipmentSlot, ItemStack> equipment = new HashMap<>();
    private final Set<HumanEntityState> activeStates = EnumSet.noneOf(HumanEntityState.class);
    private boolean bodyAlignment = true;
    private UserProfile gameProfile;
    private String teamPrefix;
    private boolean fetchingSkin = false;
    private Location sleepingBedLocation = null;
    private boolean hideNameTag = true;
    private boolean showHealth = false;
    private double health = 20.0D;
    private boolean keepOnTab = false;

    public EngineHumanFakeEntity(int entityId, Location location) {
        super(entityId, location);
        setEntityHandler(new FakeNpcEntityHandler());

        uniqueId = new UUID(RANDOM.nextLong(), 0);
        String name = uniqueId.toString().replace("-", "").substring(0, 10);

        String reducedName = name.substring(0, 8);
        StringBuilder sb = new StringBuilder();
        for (char c : reducedName.toCharArray()) {
            sb.append("§").append(c);
        }

        this.name = sb.toString();
        this.gameProfile = new UserProfile(uniqueId, sb.toString());

        // Hide entity for 1.7.x players
        createHideEntity(location);
    }

    @Override
    public UUID getUniqueId() {
        return uniqueId;
    }

    @Override
    public boolean isBodyAlignment() {
        return bodyAlignment;
    }

    @Override
    public void setBodyAlignment(boolean bodyAlignment) {
        this.bodyAlignment = bodyAlignment;
        if (bodyAlignment) {
            playAnimation(EntityAnimationType.SWING_MAIN_ARM);
        }
    }

    @Override
    public void setHideNameTag(boolean hideNameTag) {
        this.hideNameTag = hideNameTag;
    }

    @Override
    public boolean isHideNameTag() {
        return hideNameTag;
    }

    @Override
    public void setGameProfile(UserProfile gameProfile) {
        this.gameProfile = gameProfile;
    }

    @Override
    public UserProfile getGameProfile() {
        return gameProfile;
    }

    @Override
    public boolean isShowHealth() {
        return showHealth;
    }

    @Override
    public void setShowHealth(boolean showHealth) {
        this.showHealth = showHealth;
    }

    @Override
    public double getHealth() {
        return health;
    }

    @Override
    public void setHealth(double health) {
        this.health = health;

        if (showHealth) {
            WrapperPlayServerUpdateScore updateScorePacket = new WrapperPlayServerUpdateScore(gameProfile.getName(),
                    WrapperPlayServerUpdateScore.Action.CREATE_OR_UPDATE_ITEM, "showhealth", Optional.of((int) health));
            for (Player viewer : getViewers()) {
                NMS.getPlayerAccess().sendPacket(viewer, updateScorePacket);
            }
        }
    }

    @Override
    public String getTeamPrefix() {
        return teamPrefix;
    }

    @Override
    public void setTeamPrefix(String teamPrefix) {
        this.teamPrefix = teamPrefix;
    }

    @Override
    public boolean isKeepOnTab() {
        return keepOnTab;
    }

    @Override
    public void setKeepOnTab(boolean keepOnTab) {
        this.keepOnTab = keepOnTab;
    }

    @Override
    public void setEquipment(EquipmentSlot slot, ItemStack itemStack) {
        if (itemStack == null) {
            return;
        }

        if (getViewers().size() > 0) {
            WrapperPlayServerEntityEquipment packet = getEquipmentPacket(slot, itemStack);

            for (Player viewer : getViewers()) {
                NMS.getPlayerAccess().sendPacket(viewer, packet);
            }
        }

        equipment.put(slot, itemStack);
    }

    @Override
    public ItemStack getEquipment(EquipmentSlot slot) {
        return equipment.get(slot);
    }

    @Override
    public void setSkin(Skin skin) {

        UserProfile newGameProfile = new UserProfile(uniqueId, name);

        if (skin != null) {
            newGameProfile.getTextureProperties().add(new TextureProperty("textures", skin.getValue(), skin.getSignature()));
        }

        if (!getViewers().isEmpty()) {
            // Remove player info packet
            WrapperPlayServerPlayerInfo removePacket = getRemovePlayerInfoPacket(new PlayerData(Component.text(
                    NPC_NAME_PREFIX + name), gameProfile, GameMode.SURVIVAL, 0));

            // Destroy entity packet
            WrapperPlayServerDestroyEntities destroyPacket = getDestroyPacket();

            // Add player info packet
            String content = keepOnTab ? REPLAY_NAME_PREFIX + gameProfile.getName() : NPC_NAME_PREFIX + name;
            WrapperPlayServerPlayerInfo addPacket = getAddPlayerInfoPacket(new PlayerData(Component.text(
                    content), newGameProfile, GameMode.SURVIVAL, 0));

            // Named entity spawn packet
            WrapperPlayServerSpawnPlayer entitySpawnPacket = getNamedEntitySpawnPacket();

            for (Player viewer : getViewers()) {
                NMS.getPlayerAccess().sendPacket(viewer, removePacket);
                NMS.getPlayerAccess().sendPacket(viewer, destroyPacket);
                NMS.getPlayerAccess().sendPacket(viewer, addPacket);
                NMS.getPlayerAccess().sendPacket(viewer, entitySpawnPacket);
            }
        }

        gameProfile = newGameProfile;
    }

    @Override
    public void setSkin(int mineSkinId) {
        fetchingSkin = true;
        MineSkinFetcher.fetchSkinFromIdAsync(mineSkinId, new MineSkinFetcher.Callback() {

            @Override
            public void call(Skin skinData) {
                setSkin(skinData);
                fetchingSkin = false;
            }

            @Override
            public void failed() {
                fetchingSkin = false;
            }
        });
    }

    @Override
    public void toggleState(HumanEntityState state) {
        if (activeStates.contains(state)) {
            activeStates.remove(state);
        } else {
            activeStates.add(state);
        }

        if (getViewers().size() > 0) {
            WrapperPlayServerEntityMetadata metadataPacket = getMetadataPacket();
            for (Player viewer : getViewers()) {
                NMS.getPlayerAccess().sendPacket(viewer, metadataPacket);
            }
        }
    }

    @Override
    public boolean hasState(HumanEntityState state) {
        return activeStates.contains(state);
    }

    @Override
    public void playAnimation(EntityAnimationType animationType) {
        WrapperPlayServerEntityAnimation animationPacket = getAnimationPacket(animationType);
        for (Player viewer : getViewers()) {
            NMS.getPlayerAccess().sendPacket(viewer, animationPacket);
        }
    }

    @Override
    public void playStatus(HumanEntityStatus status) {
        // ToDo
    }

    public void setSleeping(boolean sleeping) {
        if (sleeping) {
            this.sleepingBedLocation = getLocation().clone();
            this.sleepingBedLocation.setY(1.0D);
            sendSleepPackets();
        } else {
            sendWakeUpPackets();
        }
    }

    @Override
    public void sendDeathAnimation() {
        WrapperPlayServerEntityStatus deathPacket = getDeathPacket();

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            NMS.getPlayerAccess().sendPacket(viewer, deathPacket);
        }
    }

    private WrapperPlayServerEntityStatus getDeathPacket() {
        return new WrapperPlayServerEntityStatus(getEntityId(), (byte) 3);
    }

    private void sendSleepPackets() {
        Vector3i bedVector = new Vector3i(this.sleepingBedLocation.getBlockX(),
                this.sleepingBedLocation.getBlockY(), this.sleepingBedLocation.getBlockZ());
        WrapperPlayServerUseBed bedPacket = new WrapperPlayServerUseBed(getEntityId(), bedVector);
        WrapperPlayServerEntityTeleport teleportPacket = new WrapperPlayServerEntityTeleport(getEntityId(),
                SpigotConversionUtil.fromBukkitLocation(getLocation().clone().add(0.0D, 0.15D, 0.0D)), true);
        WrapperPlayServerEntityHeadLook headRotationPacket = getHeadRotationPacket();

        for (Player viewer : getViewers()) {
            viewer.sendBlockChange(this.sleepingBedLocation, Material.BED_BLOCK, (byte) 0);

            NMS.getPlayerAccess().sendPacket(viewer, bedPacket);
            NMS.getPlayerAccess().sendPacket(viewer, teleportPacket);
            NMS.getPlayerAccess().sendPacket(viewer, headRotationPacket);
        }
    }

    private void sendWakeUpPackets() {
        playAnimation(EntityAnimationType.WAKE_UP);
        WrapperPlayServerEntityTeleport teleportPacket = new WrapperPlayServerEntityTeleport(getEntityId(),
                SpigotConversionUtil.fromBukkitLocation(getLocation().clone().add(0.0D, 0.15D, 0.0D)), true);
        WrapperPlayServerEntityHeadLook headRotationPacket = getHeadRotationPacket();

        for (Player viewer : getViewers()) {
            NMS.getPlayerAccess().sendPacket(viewer, teleportPacket);
            NMS.getPlayerAccess().sendPacket(viewer, headRotationPacket);
        }
    }

    /*
    Hide entity (1.7.x)
     */
    private void createHideEntity(Location location) {
//        hideEntity = API.getEffectHandler().getFakeEntityManager().spawnBukkitEntity(EntityType.BAT, location.clone().add(0, 0.15, 0));
//        //hideEntity.setDataWatcher(0, (byte) 0x20); // Invisibility
//        //hideEntity.updateDataWatcher();
//        hideEntity.setVisibilityHandler(new FakeEntityVisibilityHandler() {
//
//            @Override
//            public boolean isVisibleFor(Player otherPlayer) {
//                return true;
//            }
//        });
//        hideEntity.setBoundingBox(false);
    }

    /*
    Packets
     */
    private WrapperPlayServerPlayerInfo getAddPlayerInfoPacket(PlayerData... playerData) {
        return new WrapperPlayServerPlayerInfo(Action.ADD_PLAYER, playerData);
    }

    private WrapperPlayServerPlayerInfo getRemovePlayerInfoPacket(PlayerData... playerData) {
        return new WrapperPlayServerPlayerInfo(Action.REMOVE_PLAYER, playerData);
    }

    private WrapperPlayServerSpawnPlayer getNamedEntitySpawnPacket() {
        EntityData entityStateData = new EntityData(0, EntityDataTypes.BYTE, HumanEntityState.getMasked(activeStates));
        EntityData entitySkinData = new EntityData(10, EntityDataTypes.BYTE, (byte) 127); // Skin flags
        return new WrapperPlayServerSpawnPlayer(getEntityId(), uniqueId,
                SpigotConversionUtil.fromBukkitLocation(getRealLocation()),
                Arrays.asList(entityStateData, entitySkinData));
    }

    @Override
    public WrapperPlayServerEntityMetadata getMetadataPacket() {
        EntityData entityStateData = new EntityData(0, EntityDataTypes.BYTE, HumanEntityState.getMasked(activeStates));
        EntityData entitySkinData = new EntityData(10, EntityDataTypes.BYTE, (byte) 127); // Skin flags
        EntityData healthData = new EntityData(6, EntityDataTypes.FLOAT, (float) health);
        return new WrapperPlayServerEntityMetadata(getEntityId(), new ArrayList<>(List.of(entityStateData, entitySkinData, healthData)));
    }

    private WrapperPlayServerEntityEquipment getEquipmentPacket(EquipmentSlot slot, ItemStack itemStack) {
        return new WrapperPlayServerEntityEquipment(getEntityId(), Collections.singletonList(new Equipment(slot,
                SpigotConversionUtil.fromBukkitItemStack(itemStack))));
    }

    private WrapperPlayServerEntityHeadLook getHeadRotationPacket() {
        return new WrapperPlayServerEntityHeadLook(getEntityId(), getRealLocation().getYaw());
    }

    private WrapperPlayServerEntityAnimation getAnimationPacket(EntityAnimationType animationType) {
        return new WrapperPlayServerEntityAnimation(getEntityId(), animationType);
    }

    private WrapperPlayServerDestroyEntities getDestroyPacket() {
        return new WrapperPlayServerDestroyEntities(getEntityId());
    }

    private WrapperPlayServerTeams getScoreboardTeamPacket(boolean register) {
        String teamName = (char) 254 + "_" + name;
        if (register) {
            return new WrapperPlayServerTeams(teamName, WrapperPlayServerTeams.TeamMode.CREATE,
                    new WrapperPlayServerTeams.ScoreBoardTeamInfo(Component.text(name), null, null,
                            hideNameTag ? WrapperPlayServerTeams.NameTagVisibility.NEVER : WrapperPlayServerTeams.NameTagVisibility.ALWAYS,
                            WrapperPlayServerTeams.CollisionRule.NEVER, NamedTextColor.DARK_GRAY, WrapperPlayServerTeams.OptionData.FRIENDLY_FIRE), name);
        } else {
            return new WrapperPlayServerTeams(teamName, WrapperPlayServerTeams.TeamMode.REMOVE,
                    (WrapperPlayServerTeams.ScoreBoardTeamInfo) null);
        }
    }

    /*
    FakeEntityHandler
     */
    public class FakeNpcEntityHandler extends FakeEntityWrapper {
        @Override
        public void onShow(FakeEntity entity, Collection<Player> viewers) {
            if (fetchingSkin) {
                return;
            }

            WrapperPlayServerTeams scoreboardPacket = getScoreboardTeamPacket(true);
            String content = keepOnTab ? REPLAY_NAME_PREFIX + gameProfile.getName() : NPC_NAME_PREFIX + name;
            PlayerData playerData = new PlayerData(Component.text(content), gameProfile, GameMode.SURVIVAL, 0);
            WrapperPlayServerPlayerInfo addPacket = getAddPlayerInfoPacket(playerData);
            WrapperPlayServerSpawnPlayer entitySpawnPacket = getNamedEntitySpawnPacket();
            WrapperPlayServerEntityHeadLook headRotationPacket = getHeadRotationPacket();

            for (Player viewer : viewers) {
                FakeEntitySpawnHandler spawnHandler = EngineHumanFakeEntity.this.getSpawnHandler();
                if (spawnHandler != null) {
                    spawnHandler.onSpawn(entity, viewer);

                    UserProfile profile = spawnHandler.getUserProfile(entity, viewer, playerData.getUserProfile());
                    if (profile != null) {
                        playerData.setUserProfile(profile);
                    }
                }

                NMS.getPlayerAccess().sendPacket(viewer, scoreboardPacket);
                NMS.getPlayerAccess().sendPacket(viewer, addPacket);
                NMS.getPlayerAccess().sendPacket(viewer, entitySpawnPacket);
                NMS.getPlayerAccess().sendPacket(viewer, headRotationPacket);
            }

            if (showHealth) {
                WrapperPlayServerScoreboardObjective deleteObjectivePacket = new WrapperPlayServerScoreboardObjective(
                        "showhealth", WrapperPlayServerScoreboardObjective.ObjectiveMode.REMOVE, null, null);

                WrapperPlayServerScoreboardObjective objectivePacket = new WrapperPlayServerScoreboardObjective(
                        "showhealth", WrapperPlayServerScoreboardObjective.ObjectiveMode.CREATE,
                        LegacyComponentSerializer.legacySection().deserialize("§4❤"), WrapperPlayServerScoreboardObjective.RenderType.HEARTS);
                WrapperPlayServerDisplayScoreboard displayPacket = new WrapperPlayServerDisplayScoreboard(2, "showhealth");

                for (Player viewer : viewers) {
                    NMS.getPlayerAccess().sendPacket(viewer, deleteObjectivePacket);
                    BukkitAPI.getExecutorService().schedule(() -> {
                        NMS.getPlayerAccess().sendPacket(viewer, objectivePacket);
                        NMS.getPlayerAccess().sendPacket(viewer, displayPacket);
                    }, 1, TimeUnit.SECONDS);
                }
            }

            for (EquipmentSlot slot : equipment.keySet()) {
                ItemStack itemStack = equipment.get(slot);
                if (itemStack == null) {
                    continue;
                }

                WrapperPlayServerEntityEquipment packet = getEquipmentPacket(slot, equipment.get(slot));
                for (Player viewer : getViewers()) {
                    NMS.getPlayerAccess().sendPacket(viewer, packet);
                }
            }
            if (isBodyAlignment() && sleepingBedLocation == null) {
                BukkitAPI.getExecutorService().schedule(() -> {
                    WrapperPlayServerEntityAnimation animationPacket = getAnimationPacket(EntityAnimationType.SWING_MAIN_ARM);
                    for (Player viewer : viewers) {
                        NMS.getPlayerAccess().sendPacket(viewer, animationPacket);
                    }
                }, 250, TimeUnit.MILLISECONDS);
            }

            if (sleepingBedLocation != null) {
                sendSleepPackets();
            }


            if (!keepOnTab) {
                BukkitAPI.getExecutorService().schedule(() -> {
                    WrapperPlayServerPlayerInfo removePacket = getRemovePlayerInfoPacket(playerData);
                    for (Player viewer : getViewers()) {
                        NMS.getPlayerAccess().sendPacket(viewer, removePacket);
                    }
                }, 2L, TimeUnit.SECONDS);
            }
        }

        @Override
        public void onTeleport(FakeEntity entity, Collection<Player> viewers, Location from) {
            if (fetchingSkin) {
                return;
            }

            WrapperPlayServerEntityTeleport teleportPacket = new WrapperPlayServerEntityTeleport(getEntityId(),
                    SpigotConversionUtil.fromBukkitLocation(entity.getRealLocation()), true);
            WrapperPlayServerEntityHeadLook headRotationPacket = getHeadRotationPacket();

            for (Player viewer : viewers) {
                NMS.getPlayerAccess().sendPacket(viewer, teleportPacket);
                NMS.getPlayerAccess().sendPacket(viewer, headRotationPacket);
            }

            // Play swing hand animation
            if (isBodyAlignment()) {
                BukkitAPI.getExecutorService().schedule(() -> {
                    WrapperPlayServerEntityAnimation animationPacket = getAnimationPacket(EntityAnimationType.SWING_MAIN_ARM);
                    for (Player viewer : viewers) {
                        NMS.getPlayerAccess().sendPacket(viewer, animationPacket);
                    }
                }, 250, TimeUnit.MILLISECONDS);
            }
        }

        @Override
        public void onMove(FakeEntity entity, Collection<Player> viewers, Location from) {
            if (from == null) {
                from = entity.getRealLocation();
            }

            Location currentLocation = entity.getRealLocation();
            double deltaX = from.getX() - currentLocation.getX();
            double deltaY = from.getY() - currentLocation.getY();
            double deltaZ = from.getZ() - currentLocation.getZ();

            WrapperPlayServerEntityRelativeMoveAndRotation relativeMovePacket = new WrapperPlayServerEntityRelativeMoveAndRotation(getEntityId(),
                    deltaX, deltaY, deltaZ, currentLocation.getYaw(), currentLocation.getPitch(), true);
            WrapperPlayServerEntityHeadLook headRotationPacket = getHeadRotationPacket();

            for (Player viewer : viewers) {
                NMS.getPlayerAccess().sendPacket(viewer, relativeMovePacket);
                NMS.getPlayerAccess().sendPacket(viewer, headRotationPacket);
            }
        }

        @Override
        public void onHide(FakeEntity entity, Collection<Player> viewers) {
            WrapperPlayServerDestroyEntities destroyPacket = getDestroyPacket();

            WrapperPlayServerPlayerInfo removePacket = getRemovePlayerInfoPacket(
                    new PlayerData(Component.text(NPC_NAME_PREFIX + name),
                            gameProfile, GameMode.SURVIVAL, 0));
            WrapperPlayServerTeams scoreboardPacket = getScoreboardTeamPacket(false);

            for (Player viewer : viewers) {
                NMS.getPlayerAccess().sendPacket(viewer, destroyPacket);
                NMS.getPlayerAccess().sendPacket(viewer, removePacket);
                NMS.getPlayerAccess().sendPacket(viewer, scoreboardPacket);
            }

            if (showHealth) {
                WrapperPlayServerScoreboardObjective deleteObjectivePacket = new WrapperPlayServerScoreboardObjective(
                        "showhealth", WrapperPlayServerScoreboardObjective.ObjectiveMode.REMOVE, null, null);
                for (Player viewer : viewers) {
                    NMS.getPlayerAccess().sendPacket(viewer, deleteObjectivePacket);
                }
            }
        }
    }
}
