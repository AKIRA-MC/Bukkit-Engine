package fr.akiramc.bukkit.server.command;

import com.google.common.util.concurrent.AtomicDouble;
import com.google.gson.JsonObject;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.parameter.defaults.SoundType;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.injector.gson.reflect.TypeToken;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.match.ClientMatch;
import fr.akiramc.shared.match.ClientMatchHandler;
import fr.akiramc.shared.match.MatchType;
import fr.akiramc.shared.match.data.ClientMatchData;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.data.MatchKillData;
import fr.akiramc.shared.match.defaults.MatchAS;
import fr.akiramc.shared.match.impl.ClientMatchAS;
import fr.akiramc.shared.match.profile.defaults.MatchASProfile;
import fr.akiramc.shared.match.win.defaults.MatchRoleWinData;
import fr.akiramc.shared.mongo.MongoCollection;
import fr.akiramc.shared.mongo.MongoHandler;
import fr.akiramc.shared.mongo.collections.MatchCollection;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.match.ProfileMatch;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.statistics.ClientStatisticsHandler;
import fr.akiramc.shared.statistics.StatisticsHandler;
import fr.akiramc.shared.statistics.defaults.RoleStatisticData;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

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

    public void syncMatchStats(Player sender, Profile profile, boolean log) {
        MongoHandler mongoHandler = ClientAPI.getInstance().getMongoHandler();
        MatchCollection matchCollection = mongoHandler.getMatchCollection();

        API.getExecutorService().execute(() -> {
            ProfileMatch profileMatch = profile.getMatch();

            int count = profileMatch.getMatchIds().size();
            if (count == 0) {
                return;
            }

            AtomicInteger deaths = new AtomicInteger();
            AtomicInteger matches = new AtomicInteger();
            AtomicInteger wins = new AtomicInteger();
            AtomicInteger highestKills = new AtomicInteger();
            AtomicLong fastestMatch = new AtomicLong();
            AtomicLong longestMatch = new AtomicLong();
            AtomicLong playTime = new AtomicLong();

            AtomicDouble damageDealt = new AtomicDouble();
            AtomicDouble damageTaken = new AtomicDouble();

            List<String> playerDeaths = new ArrayList<>();
            List<String> playerKills = new ArrayList<>();
            List<RoleStatisticData.RoleInfo> roleInfos = new ArrayList<>();

            matchCollection.findMatches(new ArrayList<>(profileMatch.getMatchIds())).doOnError(Throwable::printStackTrace).subscribe(clientMatchData -> {
                ClientMatch clientMatch = clientMatchData.getMatch();
                if (!(clientMatch instanceof ClientMatchAS matchAS)) {
                    return;
                }

                MatchASProfile matchASProfile = matchAS.getProfile(profile.getUniqueId());
                if (matchASProfile == null) {
                    return;
                }

                matches.getAndIncrement();
                if (matchASProfile.isDead()) {
                    deaths.getAndIncrement();
                    playerDeaths.add(API.getProfileHandler().getUsername(matchASProfile.getDeathData().getUniqueId()));
                }

                if (matchAS.getWinData().getWinners().contains(profile.getUniqueId())) {
                    wins.getAndIncrement();
                }

                if (matchASProfile.getKills() > highestKills.get()) {
                    highestKills.set(matchASProfile.getKills());
                }

                for (MatchKillData killData : matchASProfile.getKillData()) {
                    playerKills.add(API.getProfileHandler().getUsername(killData.getUniqueId()));
                }

                String campName = matchASProfile.getCampName();
                String roleName = matchASProfile.getRoleName().substring(2);

                RoleStatisticData.RoleInfo roleInfo = new RoleStatisticData.RoleInfo(campName, roleName);
                roleInfos.add(roleInfo);

                damageDealt.addAndGet(matchASProfile.getDamageDealt());
                damageTaken.addAndGet(matchASProfile.getDamageTaken());

                long duration = matchASProfile.isDead() ? matchASProfile.getDeathData().getTime() : matchAS.getDuration();

                if (duration < fastestMatch.get() || fastestMatch.get() == 0) {
                    fastestMatch.set(duration);
                }

                if (duration > longestMatch.get()) {
                    longestMatch.set(duration);
                }


                playTime.addAndGet(duration);
            }, Throwable::printStackTrace, () -> {

                if (log) {
                    sender.sendMessage("Deaths: " + deaths.get());
                    sender.sendMessage("Matches: " + matches.get());
                    sender.sendMessage("Wins: " + wins.get());
                    sender.sendMessage("Highest Kills: " + highestKills.get());
                    sender.sendMessage("Fastest Match: " + fastestMatch.get());
                    sender.sendMessage("Longest Match: " + longestMatch.get());
                    sender.sendMessage("Play Time: " + playTime.get());
                    sender.sendMessage("Damage Dealt: " + damageDealt.get());
                    sender.sendMessage("Damage Taken: " + damageTaken.get());

                }

                StatisticsHandler statisticsHandler = API.getStatisticsHandler();

                ClientStatisticModel model = (ClientStatisticModel) statisticsHandler.loadModelSync(profile.getUniqueId());
                ClientAllStarsStatisticData allStarsStatisticData = new ClientAllStarsStatisticData();
                allStarsStatisticData.setDeaths(deaths.get());
                allStarsStatisticData.setMatches(matches.get());
                allStarsStatisticData.setWins(wins.get());
                allStarsStatisticData.setHighestKills(highestKills.get());
                allStarsStatisticData.setFastestMatch(fastestMatch.get());
                allStarsStatisticData.setLongestMatch(longestMatch.get());
                allStarsStatisticData.setPlayTime(playTime.get());
                allStarsStatisticData.setPlayerDeaths(playerDeaths);
                allStarsStatisticData.setPlayerKills(playerKills);
                allStarsStatisticData.getRolesList().addAll(roleInfos);
                allStarsStatisticData.setDamageDealt((float) damageDealt.get());
                allStarsStatisticData.setDamageTaken((float) damageTaken.get());
                model.getRoleAllStarsSeasonData().put(StatisticModel.SEASON_CURRENT, allStarsStatisticData);
                statisticsHandler.updateModel(profile.getUniqueId(), model);
            });
        });
    }

    @Command(names = "teststats", weight = RankWeight.ADMIN)
    public void test(Player sender, @Param(name = "pseudo", completePlayers = true) String name) {
        Profile profile = API.getProfileHandler().loadProfile(name);

        if (profile == null) {
            sender.sendMessage(CC.prefix("§cCe profile n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        StatisticsHandler statisticsHandler = API.getStatisticsHandler();
        statisticsHandler.loadModel(profile.getUniqueId(), statisticModel -> {
            statisticModel.getRoleAllStarsData(StatisticModel.SEASON_CURRENT).setWins(1000000);
            statisticsHandler.updateModel(profile.getUniqueId(), statisticModel);
        });
    }

    @Command(names = "syncmatchstats", weight = RankWeight.ADMIN)
    public void syncMatchStats(Player sender, @Param(name = "pseudo", baseValue = "--all", completePlayers = true) String name) {
        MongoHandler mongoHandler = ClientAPI.getInstance().getMongoHandler();
        ClientProfileHandler profileHandler = ClientAPI.getInstance().getProfileHandler();

        if (!name.equals("--all")) {
            Profile profile = profileHandler.loadProfile(name);
            if (profile == null) {
                sender.sendMessage(CC.prefix("§cCe profile n'existe pas.", CC.AKIRA_PREFIX));
                return;
            }

            syncMatchStats(sender, profile, true);
            sender.sendMessage(CC.prefix("Synchronisation des statistiques de " + profile.getName() + "...", CC.AKIRA_PREFIX));
            return;
        }

        AtomicInteger i = new AtomicInteger();
        List<UUID> uuids = new ArrayList<>(profileHandler.getNameToUUIDCache().values());
        int count = uuids.size();

        new Scheduler.Builder()
                .addSupplierCanceller(() -> i.get() >= count)
                .asTimerTask(1)
                .asTask(() -> {
                    UUID uuid = uuids.get(i.get());
                    mongoHandler.getProfileCollection().loadProfile(uuid).subscribe(clientProfile -> {
                        syncMatchStats(sender, clientProfile, false);
                        i.getAndIncrement();
                        if (sender != null) {
                            Title.sendActionBar(sender, "Synced " + i + "/" + count + " - " + clientProfile.getName());
                        }
                    });
                })
                .run();
    }

    @Command(names = "createtestmatch", weight = RankWeight.ADMIN)
    public void createTestMatch(Player sender) {
        Profile profile = API.getProfileHandler().getProfile(sender.getUniqueId());

        MatchData<MatchAS> matchData = API.getMatchHandler().createASMatch();
        MatchAS<MatchASProfile, MatchRoleWinData> matchAS = matchData.getMatch();
        MatchASProfile matchASProfile = matchAS.createProfile(sender.getUniqueId());

        matchAS.setHostUniqueId(sender.getUniqueId());

        matchAS.getWinData().setCampName("Test");
        matchAS.getWinData().addAllWinners(new HashSet<>() {{
            add(sender.getUniqueId());
        }});
        matchASProfile.setArrowHit(10);
        matchASProfile.setArrowShot(10);
        matchASProfile.setKills(10);
        matchASProfile.setDamageDealt(10);
        matchASProfile.setDamageTaken(10);
        matchASProfile.setAssists(10);
        matchASProfile.setMinedDiamonds(10);
        matchASProfile.setMinedGold(10);
        matchASProfile.setRoleName("Test");
        matchASProfile.setCampName("Test");

        matchAS.addProfile(matchASProfile);
        profile.getMatch().addMatchId(matchData.getId());
        API.getProfileHandler().saveProfile(profile);
        API.getMatchHandler().saveMatch(matchData);

        sender.sendMessage("Match created with id " + matchData.getId() + ".");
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

    @Command(names = "clearallstarsMatch", weight = RankWeight.ADMIN)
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
    }

    @Command(names = "ashost", weight = RankWeight.ADMIN)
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
}
