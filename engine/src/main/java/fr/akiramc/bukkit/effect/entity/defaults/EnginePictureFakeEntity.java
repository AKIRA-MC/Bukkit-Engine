package fr.akiramc.bukkit.effect.entity.defaults;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.manager.player.PlayerManager;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMapData;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity;
import fr.akiramc.bukkit.effect.entity.EngineFakeEntity;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureAttribute;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityWrapper;
import fr.akiramc.bukkit.util.BukkitDataWatcherConverter;
import fr.akiramc.bukkit.util.nms.Reflection;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.bukkit.util.nms.util.BoundingBox;
import fr.akiramc.bukkit.util.nms.util.RayTraceResult;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import lombok.Getter;
import lombok.SneakyThrows;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.block.CraftBlock;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.map.MapPalette;
import org.bukkit.util.Vector;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Getter
public class EnginePictureFakeEntity extends EngineFakeEntity implements PictureFakeEntity {
    private static final int PIXELS_PER_FRAME = 128;

    private BufferedImage image;
    private final BlockFace facing;
    private final BoundingBox boundingBox;

    private final EntityItemFrame nmsEntity;

    private final List<PictureAttribute> attributes = new ArrayList<>();

    private final int x;
    private final int y;

    private byte[] pixels = null;

    @SneakyThrows
    public EnginePictureFakeEntity(int entityId, BufferedImage image, Location location, BlockFace facing, int x, int y) {
        super(entityId, location);
        this.image = image;
        this.facing = facing;
        this.x = x;
        this.y = y;
        this.nmsEntity = new EntityItemFrame(((CraftWorld) location.getWorld()).getHandle(), new BlockPosition(0, 0, 0),
                CraftBlock.blockFaceToNotch(facing));
        Reflection.setValue(nmsEntity, Entity.class, true, "id", this.getEntityId());
        setEntityHandler(new FakePictureEntityHandler());
        PacketEvents.getAPI().getEventManager().registerListener(new FakePictureInteractHandler());

        ItemStack itemStack = new ItemStack(Items.FILLED_MAP);
        itemStack.setData(getEntityId());

        Location exactLocation = getExactLocation();

        nmsEntity.setItem(itemStack);
        nmsEntity.setLocation(exactLocation.getX(), exactLocation.getY(), exactLocation.getZ(), exactLocation.getYaw(), exactLocation.getPitch());
        nmsEntity.setDirection(CraftBlock.blockFaceToNotch(facing));

        AxisAlignedBB axis = nmsEntity.getBoundingBox();
        boundingBox = BoundingBox.of(new Vector(axis.a, axis.b, axis.c), new Vector(axis.d, axis.e, axis.f));
        boundingBox.expand(0.125);

        this.getPixels();
    }

    @Override
    public boolean hasBoundingBox() {
        return false;
    }

    public Location getExactLocation() {
        return getLocation().getBlock().getRelative(facing).getLocation();
    }

    private byte[] getPixels() {
        if (pixels != null) {
            return pixels;
        }

        int numberOfPixels = image.getWidth() * image.getHeight();
        int[] pixels = new int[numberOfPixels];
        image.getRGB(0, 0, image.getWidth(), image.getHeight(), pixels, 0, image.getWidth());

        byte[] pixelColors = new byte[numberOfPixels];
        for (int i = 0; i < numberOfPixels; i++) {
            pixelColors[i] = MapPalette.matchColor(new Color(pixels[i], true));
        }
        this.pixels = pixelColors;
        return pixelColors;
    }

    @Override
    public void setImage(BufferedImage image) {
        this.image = image;
        this.resize();

        for (PictureAttribute attribute : attributes) {
            attribute.apply(image);
        }

        if (getViewers().isEmpty()) {
            return;
        }

        WrapperPlayServerMapData mapDataPacket = new WrapperPlayServerMapData(getEntityId(), (byte) 3, false, new ArrayList<>(),
                getPixels(), 0, 0, PIXELS_PER_FRAME, PIXELS_PER_FRAME);

        PlayerManager playerManager = PacketEvents.getAPI().getPlayerManager();
        for (Player viewer : getViewers()) {
            playerManager.sendPacket(viewer, mapDataPacket);
        }
    }

    @Override
    public void setAttributes(Collection<PictureAttribute> attributes) {
        this.attributes.clear();
        this.attributes.addAll(attributes);
    }

    @Override
    public void removeFor(Player player) {
        WrapperPlayServerDestroyEntities packet = new WrapperPlayServerDestroyEntities(getEntityId());
        NMS.getPlayerAccess().sendPacket(player, packet);
        viewers.remove(player);
    }

    private void resize() {
        int width = image.getWidth();
        int height = image.getHeight();

        if (width % PIXELS_PER_FRAME == 0 && height % PIXELS_PER_FRAME == 0) {
            return;
        }

        Image resizedImage = image.getScaledInstance(width, height, BufferedImage.SCALE_DEFAULT);
        BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = bufferedImage.createGraphics();
        graphics.drawImage(resizedImage, 0, 0, null);
        graphics.dispose();
    }

    public class FakePictureInteractHandler extends PacketListenerAbstract {

        @Override
        public void onPacketReceive(PacketReceiveEvent event) {
            if (!isAlive() || event.getPlayer() == null) {
                return;
            }

            Player player = (Player) event.getPlayer();

            if (event.getPacketType() == PacketType.Play.Client.ANIMATION) {
                Vector startVector = player.getEyeLocation().toVector();
                Vector direction = player.getEyeLocation().getDirection();

                boolean visible = isVisibleFor(player);
                if (visible && boundingBox.rayTrace(startVector, direction, 100) != null) {
                    this.onInteract(player, true);
                }
            }

            /*if (event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
                WrapperPlayClientPlayerBlockPlacement packet = new WrapperPlayClientPlayerBlockPlacement(event);
                if (packet.getBlockPosition().getY() < 255) {
                    return;
                }

                boolean visible =

                Vector startVector = player.getEyeLocation().toVector();
                Vector direction = player.getEyeLocation().getDirection();

                if (boundingBox.rayTrace(startVector, direction, 100) != null) {
                    this.onInteract(player, false);
                }
            }*/
        }

        public void onInteract(Player player, boolean leftClick) {
            RayTraceResult result = boundingBox.rayTrace(player.getEyeLocation().toVector(), player.getEyeLocation().getDirection(), 10);

            if (result == null || result.getHitPosition() == null) {
                return;
            }

            Vector hitPosition = result.getHitPosition();

            double hitA;
            double hitB = hitPosition.getY();

            if (facing == BlockFace.NORTH || facing == BlockFace.SOUTH) {
                hitA = hitPosition.getX();
            } else {
                hitA = hitPosition.getZ();
            }

            int pixelA = PIXELS_PER_FRAME - 1 - ((int) Math.abs(hitA * PIXELS_PER_FRAME) % PIXELS_PER_FRAME);
            int pixelB = PIXELS_PER_FRAME - 1 - ((int) Math.abs(hitB * PIXELS_PER_FRAME) % PIXELS_PER_FRAME);

            if ((facing == BlockFace.NORTH || facing == BlockFace.SOUTH) && getLocation().getX() < 0) {
                pixelA = PIXELS_PER_FRAME - pixelA;
            }

            if ((facing == BlockFace.WEST || facing == BlockFace.EAST) && getLocation().getZ() >= 0) {
                pixelA = PIXELS_PER_FRAME - pixelA;
            }

            int realPixelA = PIXELS_PER_FRAME * x + pixelA;
            int realPixelB = PIXELS_PER_FRAME * y + pixelB;

            Location clickLocation = new Location(player.getWorld(), hitPosition.getX(), hitPosition.getY(), hitPosition.getZ());
            attributes.stream().filter(a -> a.isInteractable(realPixelA, realPixelB)).findFirst().ifPresent(attribute ->
                    attribute.onInteract(EnginePictureFakeEntity.this, player, clickLocation, leftClick));
        }
    }

    public class FakePictureEntityHandler extends FakeEntityWrapper {
        @Override
        public void onShow(FakeEntity entity, Collection<Player> viewers) {
            Location location = getExactLocation();

            org.bukkit.entity.Entity bukkitEntity = nmsEntity.getBukkitEntity();
            WrapperPlayServerSpawnEntity spawnPacket = new WrapperPlayServerSpawnEntity(getEntityId(), Optional.of(bukkitEntity.getUniqueId()),
                    SpigotConversionUtil.fromBukkitEntityType(EntityType.ITEM_FRAME), new Vector3d(location.getX(),
                    location.getY(), location.getZ()), nmsEntity.yaw, nmsEntity.pitch, 0, nmsEntity.direction.b(), Optional.empty());

            List<EntityData> entityData = BukkitDataWatcherConverter.convert(nmsEntity.getBukkitEntity());
            WrapperPlayServerEntityMetadata metadataPacket = new WrapperPlayServerEntityMetadata(getEntityId(), entityData);

            WrapperPlayServerMapData mapDataPacket = new WrapperPlayServerMapData(getEntityId(), (byte) 3, false, new ArrayList<>(),
                    getPixels(), 0, 0, PIXELS_PER_FRAME, PIXELS_PER_FRAME);

            PlayerManager playerManager = PacketEvents.getAPI().getPlayerManager();
            for (Player viewer : viewers) {
                playerManager.sendPacket(viewer, spawnPacket);
                playerManager.sendPacket(viewer, metadataPacket);
                playerManager.sendPacket(viewer, mapDataPacket);
            }
        }

        @Override
        public void onHide(FakeEntity entity, Collection<Player> viewers) {
            WrapperPlayServerDestroyEntities packet = new WrapperPlayServerDestroyEntities(entity.getEntityId());
            for (Player viewer : viewers) {
                NMS.getPlayerAccess().sendPacket(viewer, packet);
            }
        }

        @Override
        public void onMove(FakeEntity entity, Collection<Player> viewers, Location from) {

        }

        @Override
        public void onTeleport(FakeEntity entity, Collection<Player> viewers, Location from) {

        }
    }

}
