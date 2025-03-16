package fr.akiramc.bukkit.server.command;

import com.google.gson.JsonObject;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.match.MatchHandler;
import fr.akiramc.shared.match.data.ClientMatchData;
import fr.akiramc.shared.match.impl.ClientMatchUHC;
import fr.akiramc.shared.match.profile.impl.ClientMatchUHCProfile;
import fr.akiramc.shared.mongo.MongoCollection;
import fr.akiramc.shared.mongo.MongoHandler;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.match.ProfileMatch;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.statistics.ClientStatisticsHandler;
import fr.akiramc.shared.statistics.model.ClientStatisticModel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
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

    @Command(names = "syncmatch", weight = RankWeight.ADMIN, async = true)
    public void syncMatch(Player sender, @Param(name = "matchId") String matchId) {
        MatchHandler matchHandler = API.getMatchHandler();
        ClientMatchData<?> matchData = (ClientMatchData<?>) matchHandler.getMatch(UUID.fromString(matchId));

        if (matchData == null) {
            sender.sendMessage(CC.prefix("§cMatch non trouvé.", CC.AKIRA_PREFIX));
            return;
        }

        if (!(matchData.getMatch() instanceof ClientMatchUHC<?, ?> matchUHC)) {
            sender.sendMessage(CC.prefix("§cMatch non UHC.", CC.AKIRA_PREFIX));
            return;
        }

        Collection<ClientMatchUHCProfile> profiles = (Collection<ClientMatchUHCProfile>) matchUHC.getProfiles();

        int i = 0;
        for (ClientMatchUHCProfile profile : profiles) {
            Profile bukkitProfile = bukkitEngine.getClientAPI().getProfileHandler().loadProfile(profile.getUniqueId());
            if (bukkitProfile == null) {
                continue;
            }

            ProfileMatch profileMatch = bukkitProfile.getMatch();
            if (!profileMatch.getMatchIds().contains(matchData.getId())) {
                profileMatch.addMatchId(matchData.getId());
                bukkitEngine.getClientAPI().getProfileHandler().saveProfile(bukkitProfile);
                i++;
            }
        }
        sender.sendMessage(CC.prefix("§a" + i + " profiles synchronisés.", CC.AKIRA_PREFIX));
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

    /*@Command(names = "clearallstarsmatch", weight = RankWeight.ADMIN)
    public void clearAllStarsMatch(CommandSender sender) {
        MongoHandler mongoHandler = bukkitEngine.getClientAPI().getMongoHandler();
        MatchCollection MatchCollection = mongoHandler.getMatchCollection();
        ClientMatchHandler MatchHandler = bukkitEngine.getClientAPI().getMatchHandler();

        JsonWriterSettings settings = JsonWriterSettings.builder().objectIdConverter((objectId, strictJsonWriter) -> {
            strictJsonWriter.writeString(objectId.toHexString());
        }).int64Converter((value, writer) -> {
            writer.writeNumber(value.toString());
        }).build();

        API.getExecutorService().execute(() -> MatchCollection.findAll().subscribe(document -> {
            MatchType matchType = MatchType.valueOf(document.getString("type"));

            if (matchType != MatchType.ALL_STARS) {
                return;
            }

            Class<? extends ClientMatch> clientMatchClass = matchType.getMatchClass();
            Type type = TypeToken.getParameterized(ClientMatchData.class, new Type[]{clientMatchClass}).getType();
            ClientMatchData<?> allstartMatch = MongoCollection.GSON.fromJson(document.toJson(settings), type);

            if (allstartMatch.getMatch() instanceof ClientMatchAS clientMatchAllStars) {
                for (MatchASProfile allStarsProfile : clientMatchAllStars.getProfiles()) {
                    Profile profile = bukkitEngine.getClientAPI().getProfileHandler().loadProfile(allStarsProfile.getUniqueId());
                    if (profile == null) {
                        continue;
                    }

                    profile.getMatch().removeMatchId(allstartMatch.getId());
                    bukkitEngine.getClientAPI().getProfileHandler().saveProfile(profile);

                    ClientStatisticsHandler statisticsHandler = bukkitEngine.getClientAPI().getStatisticsHandler();
                    statisticsHandler.loadModel(profile.getUniqueId(), statisticModel -> {
                        if (statisticModel instanceof ClientStatisticModel clientStatisticModel) {
                            clientStatisticModel.getRoleAllStarsSeasonData().put(StatisticModel.SEASON_CURRENT, new ClientAllStarsStatisticData());
                            statisticsHandler.updateModel(profile.getUniqueId(), clientStatisticModel);
                        }
                    });
                }
                MatchCollection.deleteMatch(allstartMatch.getId()).subscribe();
                MatchHandler.getMatchCache().remove(allstartMatch.getId());
            }
            sender.sendMessage("All Stars Match cleared.");
        }));
    }*/

    @Command(names = "ashost", weight = 1000)
    public void asHost(Player sender, @Param(name = "pseudo", completePlayers = true) String name, @Param(name = "host") int host) {
        ProfileHandler profileHandler = bukkitEngine.getClientAPI().getProfileHandler();

        API.getExecutorService().execute(() -> {
            Profile profile = profileHandler.loadProfile(name);
            if (profile == null) {
                sender.sendMessage(CC.prefix("§cCe profile n'existe pas.", CC.AKIRA_PREFIX));
                return;
            }

            profile.setAsHosts(host);
            profileHandler.saveProfile(profile);
            sender.sendMessage(CC.prefix("Tu as mis §a" + host + "§f hosts à §a" + name + "§f.", CC.AKIRA_PREFIX));
        });
    }

    @Command(names = "resethostcooldown", weight = RankWeight.ADMIN)
    public void resetHostCooldown(Player sender, @Param(name = "pseudo", completePlayers = true) String name) {
        ProfileHandler profileHandler = bukkitEngine.getClientAPI().getProfileHandler();

        API.getExecutorService().execute(() -> {
            Profile profile = profileHandler.loadProfile(name);
            if (profile == null) {
                sender.sendMessage(CC.prefix("§cCe profile n'existe pas.", CC.AKIRA_PREFIX));
                return;
            }

            profile.setCreatedHostTime(-1);
            profileHandler.saveProfile(profile);
            sender.sendMessage(CC.prefix("Tu as reset le cooldown de §a" + name + "§f.", CC.AKIRA_PREFIX));
        });
    }

    @Command(names = "forcelink", weight = RankWeight.ADMIN)
    public void forcelink(CommandSender sender, @Param(name = "joueur") String pseudo, @Param(name = "discord") String discord) {
        ClientProfileHandler profileHandler = bukkitEngine.getClientAPI().getProfileHandler();

        API.getExecutorService().execute(() -> {
            if (profileHandler.getDiscordToUUIDCache().containsKey(discord)) {
                sender.sendMessage(CC.prefix("§cCe discord est déjà lié à un joueur.", CC.AKIRA_PREFIX));
                return;
            }

            Profile profile = profileHandler.loadProfile(pseudo);
            if (profile == null) {
                sender.sendMessage(CC.prefix("§cCe profile n'existe pas.", CC.AKIRA_PREFIX));
                return;
            }

            if (profile.getDiscordId() != null) {
                sender.sendMessage(CC.prefix("§cCe joueur a déjà un discord lié.", CC.AKIRA_PREFIX));
                return;
            }

            profile.setDiscordId(discord);

            profileHandler.getDiscordToUUIDCache().putAsync(discord, profile.getUniqueId());
            profileHandler.saveProfile(profile);
            sender.sendMessage(CC.prefix("Tu as lié §a" + pseudo + "§f à §a" + discord + "§f.", CC.AKIRA_PREFIX));
        });
    }
}
