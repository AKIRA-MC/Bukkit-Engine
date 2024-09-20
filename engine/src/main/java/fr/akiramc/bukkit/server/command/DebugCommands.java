package fr.akiramc.bukkit.server.command;

import com.google.gson.JsonObject;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.injector.gson.reflect.TypeToken;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.history.ClientHistory;
import fr.akiramc.shared.history.ClientHistoryHandler;
import fr.akiramc.shared.history.HistoryType;
import fr.akiramc.shared.history.data.ClientHistoryData;
import fr.akiramc.shared.history.impl.ClientHistoryAllStars;
import fr.akiramc.shared.history.profile.defaults.HistoryAllStarsProfile;
import fr.akiramc.shared.mongo.MongoCollection;
import fr.akiramc.shared.mongo.MongoHandler;
import fr.akiramc.shared.mongo.collections.HistoryCollection;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.statistics.ClientStatisticsHandler;
import fr.akiramc.shared.statistics.defaults.list.ClientAllStarsStatisticData;
import fr.akiramc.shared.statistics.model.ClientStatisticModel;
import fr.akiramc.shared.statistics.model.StatisticModel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bson.json.JsonWriterSettings;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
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

    @Command(names = "forceupdateprofile", weight = RankWeight.ADMIN)
    public void forceUpdateProfile(Player sender) {
        ClientProfileHandler profileHandler = ClientAPI.getInstance().getProfileHandler();
        MongoHandler mongoHandler = ClientAPI.getInstance().getMongoHandler();

        AtomicInteger i = new AtomicInteger();
        profileHandler.getPlayersCache().forEach((uuid, profile) -> {
            mongoHandler.getProfileCollection().saveProfile(profile).subscribe();
            Title.sendActionBar(sender, "Saved Profile " + i.incrementAndGet());
        });

        sender.sendMessage("Saved a total of " + i.get() + " profiles.");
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
        String skinValue = clientProfile.getTextureValue();
        String skinSignature = clientProfile.getTextureSignature();
        if (skinValue != null && skinSignature != null) {
            return;
        }
        String url = "https://sessionserver.mojang.com/session/minecraft/profile/" + clientProfile.getUniqueId() + "?unsigned=false";
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);
        connection.setDoInput(true);
        connection.connect();

        String body = new String(connection.getInputStream().readAllBytes());
        JsonObject object = MongoCollection.GSON.fromJson(body, JsonObject.class);
        String value = object.get("properties").getAsJsonArray().get(0).getAsJsonObject().get("value").getAsString();
        String signature = object.get("properties").getAsJsonArray().get(0).getAsJsonObject().get("signature").getAsString();
        clientProfile.setTextureValue(value);
        clientProfile.setTextureSignature(signature);
        profileHandler.saveProfile(clientProfile);
    }

    @Command(names = "clearallstarshistory", weight = RankWeight.ADMIN)
    public void clearAllStarsHistory(CommandSender sender) {
        MongoHandler mongoHandler = bukkitEngine.getClientAPI().getMongoHandler();
        HistoryCollection historyCollection = mongoHandler.getHistoryCollection();
        ClientHistoryHandler historyHandler = bukkitEngine.getClientAPI().getHistoryHandler();

        JsonWriterSettings settings = JsonWriterSettings.builder().objectIdConverter((objectId, strictJsonWriter) -> {
            strictJsonWriter.writeString(objectId.toHexString());
        }).int64Converter((value, writer) -> {
            writer.writeNumber(value.toString());
        }).build();

        API.getExecutorService().execute(() -> {
            historyCollection.findAll().subscribe(document -> {
                HistoryType historyType = HistoryType.valueOf(document.getString("type"));

                if (historyType != HistoryType.ALL_STARS) {
                    return;
                }

                Class<? extends ClientHistory> clientHistoryClass = historyType.getClientHistoryClass();
                Type type = TypeToken.getParameterized(ClientHistoryData.class, new Type[]{clientHistoryClass}).getType();
                ClientHistoryData<?> allstartHistory = HistoryCollection.GSON.fromJson(document.toJson(settings), type);

                if (allstartHistory.getHistory() instanceof ClientHistoryAllStars clientHistoryAllStars) {
                    for (HistoryAllStarsProfile allStarsProfile : clientHistoryAllStars.getProfiles()) {
                        Profile profile = bukkitEngine.getClientAPI().getProfileHandler().loadProfile(allStarsProfile.getUniqueId());
                        if (profile == null) {
                            continue;
                        }

                        profile.getHistory().removeHistoryId(allstartHistory.getId());
                        bukkitEngine.getClientAPI().getProfileHandler().saveProfile(profile);

                        ClientStatisticsHandler statisticsHandler = bukkitEngine.getClientAPI().getStatisticsHandler();
                        statisticsHandler.loadModel(profile.getUniqueId(), statisticModel -> {
                            if (statisticModel instanceof ClientStatisticModel clientStatisticModel) {
                                clientStatisticModel.getRoleAllStarsSeasonData().put(StatisticModel.SEASON_CURRENT, new ClientAllStarsStatisticData());
                                statisticsHandler.updateModel(profile.getUniqueId(), clientStatisticModel);
                            }
                        });
                    }
                    historyCollection.deleteHistory(allstartHistory.getId()).subscribe();
                    historyHandler.getHistoryCache().remove(allstartHistory.getId());
                }
                sender.sendMessage("All Stars history cleared.");
            });
        });
    }

    @Command(names = "ashost", weight = RankWeight.ADMIN)
    public void asHost(Player sender, @Param(name = "pseudo", completePlayers = true) String name, @Param(name = "host") int host) {
        ProfileHandler profileHandler = bukkitEngine.getClientAPI().getProfileHandler();

        API.getExecutorService().execute(() -> {
            Profile profile = profileHandler.loadProfile(name);
            if (profile == null) {
                sender.sendMessage(CC.prefix("Ce profile n'existe pas."));
                return;
            }

            profile.setAsHosts(host);
            profileHandler.saveProfile(profile);
            sender.sendMessage(CC.prefix("Vous avez mis §a" + host + "§f hosts à §a" + name + "§f."));
        });
    }
}
