package fr.akiramc.bukkit.effect.entity.defaults;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities;
import fr.akiramc.bukkit.effect.entity.EngineFakeEntity;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureAttribute;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityWrapper;
import fr.akiramc.bukkit.util.nms.Reflection;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.bukkit.util.nms.util.BoundingBox;
import fr.akiramc.bukkit.util.nms.util.RayTraceResult;
import lombok.Getter;
import lombok.SneakyThrows;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.block.CraftBlock;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.map.MapPalette;
import org.bukkit.util.Vector;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Getter
public class EnginePictureFakeEntity extends EngineFakeEntity implements PictureFakeEntity {
    private static final int PIXELS_PER_FRAME = 128;

    private BufferedImage image;
    private final BlockFace facing;

    private final EntityItemFrame bukkitEntity;

    private final List<PictureAttribute> attributes = new ArrayList<>();

    @SneakyThrows
    public EnginePictureFakeEntity(int entityId, BufferedImage image, Location location, BlockFace facing) {
        super(entityId, location);
        this.image = image;
        this.facing = facing;
        this.bukkitEntity = new EntityItemFrame(((CraftWorld) location.getWorld()).getHandle(), new BlockPosition(0, 0, 0), CraftBlock.blockFaceToNotch(facing));
        Reflection.setValue(bukkitEntity, Entity.class, true, "id", this.getEntityId());
        setEntityHandler(new FakePictureEntityHandler());
        setInteractionHandler(new FakePictureInteractHandler());
    }

    @Override
    public boolean hasBoundingBox() {
        return false;
    }

    public Location getExactLocation() {
        return getLocation().getBlock().getRelative(facing).getLocation();
    }

    private byte[] getPixels() {
        int numberOfPixels = image.getWidth() * image.getHeight();
        int[] pixels = new int[numberOfPixels];
        image.getRGB(0, 0, image.getWidth(), image.getHeight(), pixels, 0, image.getWidth());

        byte[] pixelColors = new byte[numberOfPixels];
        for (int i = 0; i < numberOfPixels; i++) {
            pixelColors[i] = MapPalette.matchColor(new Color(pixels[i], true));
        }
        return pixelColors;
    }

    @Override
    public void setImage(BufferedImage image) {
        this.image = image;
        this.resize();

        if (getViewers().isEmpty()) {
            return;
        }

        for (PictureAttribute attribute : attributes) {
            attribute.apply(image);
        }

        PacketPlayOutMap mapPacket = new PacketPlayOutMap(getEntityId(), (byte) 3, Collections.emptyList(), getPixels(), 0, 0, 128, 128);

        for (Player viewer : getViewers()) {
            PlayerConnection connection = (((CraftPlayer) viewer).getHandle()).playerConnection;
            connection.sendPacket(mapPacket);
        }
    }

    @Override
    public void setAttributes(Collection<PictureAttribute> attributes) {
        this.attributes.clear();
        this.attributes.addAll(attributes);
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

    public class FakePictureInteractHandler extends FakeEntityInteractionHandler {

        @Override
        public void onInteract(FakeEntity fakeEntity, Player player, boolean leftClick) {
            BoundingBox boundingBox = NMS.getEntityAccess().getBoundingBox(bukkitEntity.getBukkitEntity());
            RayTraceResult result = boundingBox.rayTrace(player.getEyeLocation().toVector(), player.getEyeLocation().getDirection(), 10);

            if (result == null || result.getHitPosition() == null) {
                return;
            }

            Vector hitPosition = result.getHitPosition();

            double hitX = hitPosition.getX();
            double hitY = hitPosition.getY();

            int pixelX = (int) Math.abs(hitX * 128) % 128;
            int pixelY = (int) Math.abs(hitY * 128) % 128;

            getAttributes().stream()
                    .filter(a -> a.isInteractable(pixelX, pixelY))
                    .findFirst().ifPresent(attribute -> attribute.onInteract(EnginePictureFakeEntity.this, player, leftClick));

            player.sendMessage("Pixel: " + pixelX + ", " + pixelY);
        }
    }

    public class FakePictureEntityHandler extends FakeEntityWrapper {
        @Override
        public void onShow(FakeEntity entity, Collection<Player> viewers) {
            Location location = getExactLocation();

            ItemStack itemStack = new ItemStack(Items.FILLED_MAP);
            itemStack.setData(getEntityId());

            bukkitEntity.setItem(itemStack);
            bukkitEntity.setLocation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
            bukkitEntity.setDirection(CraftBlock.blockFaceToNotch(facing));

            PacketPlayOutSpawnEntity spawnPacket = new PacketPlayOutSpawnEntity(bukkitEntity, 71, bukkitEntity.direction.b());
            BlockPosition position = bukkitEntity.getBlockPosition();
            spawnPacket.a(MathHelper.d((position.getX() * 32)));
            spawnPacket.b(MathHelper.d((position.getY() * 32)));
            spawnPacket.c(MathHelper.d((position.getZ() * 32)));

            PacketPlayOutEntityMetadata metadataPacket = new PacketPlayOutEntityMetadata(bukkitEntity.getId(), bukkitEntity.getDataWatcher(), true);
            PacketPlayOutMap mapPacket = new PacketPlayOutMap(getEntityId(), (byte) 3, Collections.emptyList(), getPixels(), 0, 0, 128, 128);

            for (Player viewer : viewers) {
                PlayerConnection connection = (((CraftPlayer) viewer).getHandle()).playerConnection;
                connection.sendPacket(spawnPacket);
                connection.sendPacket(metadataPacket);
                connection.sendPacket(mapPacket);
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
