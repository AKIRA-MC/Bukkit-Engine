package fr.akiramc.bukkit.effect.entity;

import com.github.retrooper.packetevents.PacketEvents;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.effect.entity.defaults.*;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityWrapper;
import fr.akiramc.bukkit.effect.entity.handler.TickingFakeEntityHandler;
import fr.akiramc.bukkit.event.ServerTickEvent;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.server.ClientServerHandler;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.WorldUnloadEvent;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class EngineFakeEntityHandler implements FakeEntityHandler, Listener {

    private final static double BUKKIT_RANGE = Bukkit.getViewDistance() << 4;
    private final static double BUKKIT_VIEW_DISTANCE = BUKKIT_RANGE * BUKKIT_RANGE;

    private final BukkitEngine bukkitEngine;
    private final Object fakeEntitiesLock = new Object();
    private List<EngineFakeEntity> fakeEntities;

    public EngineFakeEntityHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
    }

    public int getNextEntityId() {
        return NMS.getEntityAccess().getNextEntityId();
    }

    @Override
    public FakeEntity spawnEntity(FakeEntityWrapper entityHandler, Location at) {
        EngineFakeEntity fakeEntity = new EngineFakeEntity(getNextEntityId(), entityHandler, at);
        addFakeEntity(fakeEntity);
        return fakeEntity;
    }

    @Override
    public BukkitFakeEntity spawnBukkitEntity(EntityType entityType, Location at) {
        EngineBukkitFakeEntity fakeEntity = new EngineBukkitFakeEntity(getNextEntityId(), at, entityType);
        addFakeEntity(fakeEntity);
        return fakeEntity;
    }

    @Override
    public EngineHologramFakeEntity spawnHologram(Location at, String text) {
        EngineHologramFakeEntity fakeEntity = new EngineHologramFakeEntity(getNextEntityId(), at, text);
        addFakeEntity(fakeEntity);
        return fakeEntity;
    }

    @Override
    public HumanFakeEntity spawnHumanEntity(Location at) {
        EngineHumanFakeEntity fakeEntity = new EngineHumanFakeEntity(getNextEntityId(), at);
        addFakeEntity(fakeEntity);
        return fakeEntity;
    }

    @Override
    public PictureFakeEntity spawnPictureEntity(Location at, BlockFace facing, BufferedImage image, int x, int y,
                                                FakeEntityVisibilityHandler visibilityHandler) {
        ClientServerHandler serverHandler = ClientAPI.getInstance().getServerHandler();
        int nextId = serverHandler.getCurrentPictureEntityId();
        EnginePictureFakeEntity fakeEntity = new EnginePictureFakeEntity(nextId, image, at, facing, x, y, visibilityHandler);
        serverHandler.handleNewPictureEntityId(nextId + 1 >= 32700 ? 5_000 : nextId + 1);
        addFakeEntity(fakeEntity);
        return fakeEntity;
    }

    private void addFakeEntity(EngineFakeEntity fakeEntity) {
        synchronized (fakeEntitiesLock) {
            if (fakeEntities == null) {
                bukkitEngine.getServer().getPluginManager().registerEvents(this, bukkitEngine);
                PacketEvents.getAPI().getEventManager().registerListener(new EngineEntityPacketAdapter(bukkitEngine, this));
                fakeEntities = new ArrayList<>();
            }

            fakeEntities.add(fakeEntity);
        }

        fakeEntity.locationUpdated = false;

        if (fakeEntity instanceof EngineBukkitFakeEntity) {
            ((EngineBukkitFakeEntity) fakeEntity).sendDataWatcher();
        }
    }

    public void tick(int ticks) {
        synchronized (fakeEntitiesLock) {
            Iterator<EngineFakeEntity> it = fakeEntities.iterator();

            while (it.hasNext()) {
                EngineFakeEntity fakeEntity = it.next();

                if (!fakeEntity.isAlive()) {
                    it.remove();
                    fakeEntity.getEntityHandler().onHide(fakeEntity, fakeEntity.getViewers());
                } else {
                    ++fakeEntity.livingTicks;

                    if (fakeEntity.getMoveHandler() != null && fakeEntity.getMoveHandler().onTick()) {
                        fakeEntity.setMoveHandler(null);
                    }

                    if (fakeEntity.locationUpdated) {
                        fakeEntity.locationUpdated = false;
                        if (fakeEntity.needToMove) {
                            fakeEntity.needToMove = false;
                            fakeEntity.getEntityHandler().onMove(fakeEntity, fakeEntity.getViewers(), fakeEntity.prevLocation);
                        } else {
                            fakeEntity.getEntityHandler().onTeleport(fakeEntity, fakeEntity.getViewers(), fakeEntity.prevLocation);
                        }
                        fakeEntity.prevLocation = fakeEntity.getRealLocation();
                    }

                    if (fakeEntity instanceof EngineBukkitFakeEntity) {
                        ((EngineBukkitFakeEntity) fakeEntity).sendDataWatcher();
                    }

                    int visibilityTicks = fakeEntity.getTrackerProperties().getVisibilityTicks();

                    if (fakeEntity.livingTicks == 1) {
                        fakeEntity.getTrackerProperties().setRandTicks(visibilityTicks - ticks % visibilityTicks);
                    }

                    if ((ticks + fakeEntity.getTrackerProperties().getRandTicks()) % visibilityTicks == 0) {
                        int entityViewDistance = fakeEntity.getTrackerProperties().getViewDistance() *
                                fakeEntity.getTrackerProperties().getViewDistance();

                        for (Player player : bukkitEngine.getServer().getOnlinePlayers()) {
                            boolean sameWorld = player.getWorld().equals(fakeEntity.getLocation().getWorld());
                            double distanceSquared = sameWorld ? player.getLocation().distanceSquared(fakeEntity.getLocation()) : Integer.MAX_VALUE;
                            boolean visible = sameWorld && distanceSquared <= entityViewDistance && distanceSquared <= BUKKIT_VIEW_DISTANCE;

                            if (visible) {
                                if (!fakeEntity.isVisibleFor(player) || !fakeEntity.getViewers().add(player)) {
                                    continue;
                                }

                                fakeEntity.getEntityHandler().onShow(fakeEntity, Collections.singletonList(player));
                            } else {
                                if (!fakeEntity.getViewers().remove(player)) {
                                    continue;
                                }

                                fakeEntity.getEntityHandler().onHide(fakeEntity, Collections.singletonList(player));
                            }
                        }
                    }
                }

                if (fakeEntity.getEntityHandler() instanceof TickingFakeEntityHandler) {
                    ((TickingFakeEntityHandler) fakeEntity.getEntityHandler()).onTick(fakeEntity, fakeEntity.getViewers());
                }

                if (fakeEntity.getTickers() != null) {
                    for (FakeEntityTicker ticker : fakeEntity.getTickers()) {
                        ticker.onTick(fakeEntity, fakeEntity.getViewers());
                    }
                }
            }
        }
    }

    protected List<EngineFakeEntity> getFakeEntities() {
        return Collections.unmodifiableList(fakeEntities);
    }

    protected Object getFakeEntitiesLock() {
        return fakeEntitiesLock;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onServerTick(ServerTickEvent event) {
        // Async ticking
        BukkitAPI.getExecutorService().execute(() -> tick(event.getTicks()));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerQuit(PlayerQuitEvent event) {
        synchronized (fakeEntitiesLock) {
            for (EngineFakeEntity fakeEntity : fakeEntities) {
                fakeEntity.getViewers().remove(event.getPlayer());
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        synchronized (fakeEntitiesLock) {
            for (EngineFakeEntity fakeEntity : fakeEntities) {
                if (fakeEntity instanceof EnginePictureFakeEntity pictureFakeEntity) {
                    NMS.getPlayerAccess().sendPacket(event.getPlayer(), pictureFakeEntity.getMapDataPacket());
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (event.getEntity().getHealth() > 0.0) {
            return;
        }

        synchronized (fakeEntitiesLock) {
            for (EngineFakeEntity fakeEntity : fakeEntities) {
                fakeEntity.getViewers().remove(event.getEntity());
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onWorldUnload(WorldUnloadEvent event) {
        synchronized (fakeEntitiesLock) {
            fakeEntities.removeIf(fakeEntity -> fakeEntity.getLocation().getWorld() == event.getWorld());
        }
    }
}
