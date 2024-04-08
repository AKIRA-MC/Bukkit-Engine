package fr.akiramc.bukkit.server.command;

import com.google.gson.JsonObject;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mongo.MongoCollection;
import fr.akiramc.shared.mongo.MongoHandler;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.statistics.ClientStatisticsHandler;
import fr.akiramc.shared.statistics.model.ClientStatisticModel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.entity.Player;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicInteger;

@RequiredArgsConstructor
public class DebugCommands {
    private final BukkitEngine bukkitEngine;

    @Command(names = "forwardstats", weight = RankWeight.ADMIN)
    public void forwardStats(Player sender) {
        ClientStatisticsHandler clientStatisticsHandler = ClientAPI.getInstance().getStatisticsHandler();

        int i = 0;
        for (ClientStatisticModel value : clientStatisticsHandler.getStatisticsMap().values()) {
            i++;
            clientStatisticsHandler.updateModel(value.getPlayerId(), value);
            sender.sendMessage("Forwaded stats of " + value.getPlayerId() + " to the database.");
        }

        sender.sendMessage("Forwarded a total of " + i + " player stats.");
    }

    @Command(names = "loadplayertextures", weight = RankWeight.ADMIN)
    public void loadPlayerTextures(Player sender) {
        MongoHandler mongoHandler = ClientAPI.getInstance().getMongoHandler();

        AtomicInteger i = new AtomicInteger();
        mongoHandler.getProfileCollection().findAll(ClientProfile.class).subscribe(clientProfile -> {
            try {
                loadTexture(clientProfile);
                i.getAndIncrement();
                Title.sendActionBar(sender, "Loaded " + i.get());
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @SneakyThrows
    private void loadTexture(ClientProfile clientProfile) {
        ClientProfileHandler profileHandler = ClientAPI.getInstance().getProfileHandler();
        String texture = clientProfile.getTextureValue();
        if (texture != null) {
            return;
        }
        String url = "https://sessionserver.mojang.com/session/minecraft/profile/" + clientProfile.getUniqueId();
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);
        connection.setDoInput(true);
        connection.connect();

        String body = new String(connection.getInputStream().readAllBytes());
        JsonObject object = MongoCollection.GSON.fromJson(body, JsonObject.class);
        String value = object.get("properties").getAsJsonArray().get(0).getAsJsonObject().get("value").getAsString();
        String decoded = new String(Base64.getDecoder().decode(value));
        String skin = MongoCollection.GSON.fromJson(decoded, JsonObject.class).get("textures").getAsJsonObject().get("SKIN")
                .getAsJsonObject().get("url").getAsString();
        String fullString = "{\"textures\":{\"SKIN\":{\"url\":\"" + skin + "\"}}}";
        String encoded = Base64.getEncoder().encodeToString(fullString.getBytes());
        clientProfile.setTextureValue(encoded);
        profileHandler.saveProfile(clientProfile);
        profileHandler.getNameToTextureCache().put(clientProfile.getName().toLowerCase(), encoded);
    }
}
