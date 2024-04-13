package fr.akiramc.bukkit.player.disguise;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.bukkit.util.nms.Reflection;
import lombok.SneakyThrows;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EngineBukkitDisguiseHandler {
    private final BukkitEngine bukkitEngine;

    private final Map<UUID, GameProfile> originalProfiles = new HashMap<>();

    public EngineBukkitDisguiseHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
    }

    public void removeExecute(final Player player) {
        final PacketPlayOutPlayerInfo packetPlayOutPlayerInfo =
                new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER,
                        ((CraftPlayer) player).getHandle());
        MinecraftServer.getServer().getPlayerList().sendAll(packetPlayOutPlayerInfo);
    }

    public void addExecute(final Player player) {
        final PacketPlayOutPlayerInfo packetPlayOutPlayerInfo =
                new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER,
                        ((CraftPlayer) player).getHandle());
        MinecraftServer.getServer().getPlayerList().sendAll(packetPlayOutPlayerInfo);
    }

    public void respawnPlayer(Player player) {
        Location previousLocation = player.getLocation().clone();
        final EntityPlayer entityPlayer = ((CraftPlayer) player).getHandle();

        entityPlayer.playerConnection.sendPacket(
                new PacketPlayOutRespawn(entityPlayer.getWorld().worldProvider.getDimension(),
                        entityPlayer.getWorld().worldData.getDifficulty(),
                        entityPlayer.getWorld().worldData.getType(),
                        WorldSettings.EnumGamemode.valueOf(entityPlayer.getBukkitEntity().getGameMode().name())));
        player.teleport(previousLocation);
    }

    public void updatePlayer(final Player player) {
        player.updateInventory();
        player.setGameMode(player.getGameMode());

        PlayerInventory inventory = player.getInventory();
        inventory.setHeldItemSlot(inventory.getHeldItemSlot());

        double oldHealth = player.getHealth();

        int oldFood = player.getFoodLevel();
        float oldSat = player.getSaturation();
        player.setFoodLevel(20);
        player.setFoodLevel(oldFood);
        player.setSaturation(5.0F);
        player.setSaturation(oldSat);

        player.setMaxHealth(player.getMaxHealth());

        player.setHealth(20.0F);
        player.setHealth(oldHealth);

        float experience = player.getExp();
        int totalExperience = player.getTotalExperience();
        player.setExp(experience);
        player.setTotalExperience(totalExperience);

        player.setWalkSpeed(player.getWalkSpeed());

    }

    @SneakyThrows
    public void disguise(Disguise disguise) {
        Player player = Bukkit.getPlayer(disguise.getUser());
        if (player == null)
            return;

        GameProfile gameProfile = new GameProfile(disguise.getUuid(), disguise.getDisplayName());
        Skin skin = disguise.getSkin();
        gameProfile.getProperties().put("textures", new Property("textures", skin.getValue(), skin.getSignature()));

        EntityPlayer entityPlayer = ((CraftPlayer) player).getHandle();
        GameProfile oldProfile = new GameProfile(entityPlayer.getProfile().getId(), entityPlayer.getProfile().getName());
        entityPlayer.getProfile().getProperties().entries().forEach(entry -> oldProfile.getProperties().put(entry.getKey(), entry.getValue()));
        originalProfiles.put(disguise.getUuid(), oldProfile);

        this.setName(player, gameProfile, disguise.getDisplayName());
    }

    public void unDisguise(Disguise player) {
        GameProfile gameProfile = originalProfiles.remove(player.getUuid());
        setName(Bukkit.getPlayer(player.getUuid()), gameProfile, gameProfile.getName());
    }

    @SneakyThrows
    private void setName(Player player, GameProfile profile, String name) {
        final EntityPlayer entityPlayer = ((CraftPlayer) player).getHandle();
        Field field = EntityHuman.class.getDeclaredField("bH");
        field.setAccessible(true);
        GameProfile currentProfile = (GameProfile) field.get(entityPlayer);

        currentProfile.getProperties().clear();
        for (Property property : profile.getProperties().values()) {
            currentProfile.getProperties().put(property.getName(), property);
        }
        Field modifiersField = Reflection.getModifiersField();

        modifiersField.setAccessible(true);

        Field nameField = GameProfile.class.getDeclaredField("name");
        modifiersField.setInt(nameField, nameField.getModifiers() & ~Modifier.FINAL);
        nameField.setAccessible(true);
        nameField.set(profile, name);

        Field uuidField = GameProfile.class.getDeclaredField("id");
        modifiersField.setInt(uuidField, uuidField.getModifiers() & ~Modifier.FINAL);
        uuidField.setAccessible(true);
        uuidField.set(profile, profile.getId());

        field.set(entityPlayer, profile);
        this.sendPlayerUpdate(player, name);
    }

    private void sendPlayerUpdate(Player player, String name) {
        Bukkit.getScheduler().runTask(bukkitEngine, () -> {
            final org.bukkit.entity.Entity vehicle = player.getVehicle();
            if (vehicle != null) {
                vehicle.eject();
            }

            this.removeExecute(player);
            this.addExecute(player);
            this.respawnPlayer(player);
            this.updatePlayer(player);

            player.setDisplayName(name);

            Bukkit.getOnlinePlayers().stream()
                    .filter(other -> !other.equals(player))
                    .filter(other -> other.canSee(player))
                    .forEach(other -> {
                        other.hidePlayer(player);
                        other.showPlayer(player);
                    });
        });
    }
}

