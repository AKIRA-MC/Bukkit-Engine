package fr.akiramc.bukkit.server.command;

import com.google.common.util.concurrent.AtomicDouble;
import com.google.gson.JsonObject;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.match.ClientMatch;
import fr.akiramc.shared.match.Match;
import fr.akiramc.shared.match.MatchHandler;
import fr.akiramc.shared.match.MatchType;
import fr.akiramc.shared.match.data.ClientMatchData;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.data.MatchKillData;
import fr.akiramc.shared.match.defaults.MatchUHC;
import fr.akiramc.shared.match.impl.ClientMatchAS;
import fr.akiramc.shared.match.impl.ClientMatchJJK;
import fr.akiramc.shared.match.impl.ClientMatchUHC;
import fr.akiramc.shared.match.profile.defaults.MatchASProfile;
import fr.akiramc.shared.match.profile.defaults.MatchJJKProfile;
import fr.akiramc.shared.match.profile.defaults.MatchRoleProfile;
import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;
import fr.akiramc.shared.match.profile.impl.ClientMatchUHCProfile;
import fr.akiramc.shared.match.win.MatchWinData;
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
import fr.akiramc.shared.statistics.defaults.list.ClientJJKStatisticData;
import fr.akiramc.shared.statistics.model.ClientStatisticModel;
import fr.akiramc.shared.statistics.model.StatisticModel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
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

    public void syncJJKMatchStats(Player sender, Profile profile) {
        MongoHandler mongoHandler = ClientAPI.getInstance().getMongoHandler();
        MatchCollection matchCollection = mongoHandler.getMatchCollection();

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

        AtomicInteger cursedSpiritsKills = new AtomicInteger();
        AtomicInteger extensionsReceived = new AtomicInteger();
        AtomicInteger extensionsGiven = new AtomicInteger();
        AtomicInteger corpsesReported = new AtomicInteger();

        Map<UUID, Integer> playerDeaths = new HashMap<>();
        Map<UUID, Integer> playerKills = new HashMap<>();
        List<RoleStatisticData.RoleInfo> roleInfos = new ArrayList<>();

        matchCollection.findMatches(new ArrayList<>(profileMatch.getMatchIds())).doOnError(Throwable::printStackTrace).subscribe(clientMatchData -> {
            ClientMatch clientMatch = clientMatchData.getMatch();
            if (!(clientMatch instanceof ClientMatchJJK matchJJK)) {
                return;
            }

            MatchJJKProfile matchJJKProfile = matchJJK.getProfile(profile.getUniqueId());
            if (matchJJKProfile == null) {
                return;
            }

            matches.getAndIncrement();
            if (matchJJKProfile.isDead()) {
                deaths.getAndIncrement();
                UUID deathUniqueId = matchJJKProfile.getDeathData().getUniqueId();
                if (deathUniqueId != null) {
                    playerDeaths.put(deathUniqueId, playerDeaths.getOrDefault(deathUniqueId, 0) + 1);
                }
            }

            if (matchJJK.getWinData().getWinners().contains(profile.getUniqueId())) {
                wins.getAndIncrement();
            }

            if (matchJJKProfile.getKills() > highestKills.get()) {
                highestKills.set(matchJJKProfile.getKills());
            }

            for (MatchKillData killData : matchJJKProfile.getKillData()) {
                UUID killUniqueId = killData.getUniqueId();
                if (killUniqueId == null) {
                    continue;
                }
                playerKills.put(killUniqueId, playerKills.getOrDefault(killUniqueId, 0) + 1);
            }

            String campName = matchJJKProfile.getTeamName();
            String roleName = matchJJKProfile.getRoleName().substring(2);

            roleInfos.add(new RoleStatisticData.RoleInfo(campName, roleName));

            damageDealt.addAndGet(matchJJKProfile.getDamageDealt());
            damageTaken.addAndGet(matchJJKProfile.getDamageTaken());

            long duration = matchJJKProfile.isDead() ? matchJJKProfile.getDeathData().getTime() : matchJJK.getDuration();

            if (duration < fastestMatch.get() || fastestMatch.get() == 0) {
                fastestMatch.set(duration);
            }

            if (duration > longestMatch.get()) {
                longestMatch.set(duration);
            }

            cursedSpiritsKills.addAndGet(matchJJKProfile.getCursedSpiritsKills());
            extensionsReceived.addAndGet(matchJJKProfile.getExtensionsReceived());
            extensionsGiven.addAndGet(matchJJKProfile.getExtensionsGiven());
            corpsesReported.addAndGet(matchJJKProfile.getCorpsesReported());

            playTime.addAndGet(duration);
        }, Throwable::printStackTrace, () -> {

            StatisticsHandler statisticsHandler = API.getStatisticsHandler();

            ClientStatisticModel model = (ClientStatisticModel) statisticsHandler.loadModelSync(profile.getUniqueId());
            ClientJJKStatisticData jjkStatisticData = new ClientJJKStatisticData();
            jjkStatisticData.setDeaths(deaths.get());
            jjkStatisticData.setMatches(matches.get());
            jjkStatisticData.setWins(wins.get());
            jjkStatisticData.setHighestKills(highestKills.get());
            jjkStatisticData.setFastestMatch(fastestMatch.get());
            jjkStatisticData.setLongestMatch(longestMatch.get());
            jjkStatisticData.setPlayTime(playTime.get());
            jjkStatisticData.setPlayerDeaths(playerDeaths);
            jjkStatisticData.setPlayerKills(playerKills);
            jjkStatisticData.getRolesList().addAll(roleInfos);
            jjkStatisticData.setDamageDealt(damageDealt.get());
            jjkStatisticData.setDamageTaken(damageTaken.get());

            jjkStatisticData.setCorpsesReported(corpsesReported.get());
            jjkStatisticData.setCursedSpiritsKills(cursedSpiritsKills.get());
            jjkStatisticData.setExtensionsGiven(extensionsGiven.get());
            jjkStatisticData.setExtensionsReceived(extensionsReceived.get());

            model.setRoleJJKData(jjkStatisticData);
            statisticsHandler.updateModel(profile.getUniqueId(), model);
        });
    }

    public void syncASMatchStats(Player sender, Profile profile) {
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

            Map<UUID, Integer> playerDeaths = new HashMap<>();
            Map<UUID, Integer> playerKills = new HashMap<>();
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
                    UUID deathUniqueId = matchASProfile.getDeathData().getUniqueId();
                    if (deathUniqueId != null) {
                        playerDeaths.put(deathUniqueId, playerDeaths.getOrDefault(deathUniqueId, 0) + 1);
                    }
                }

                if (matchAS.getWinData().getWinners().contains(profile.getUniqueId())) {
                    wins.getAndIncrement();
                }

                if (matchASProfile.getKills() > highestKills.get()) {
                    highestKills.set(matchASProfile.getKills());
                }

                for (MatchKillData killData : matchASProfile.getKillData()) {
                    UUID killUniqueId = killData.getUniqueId();
                    if (killUniqueId == null) {
                        continue;
                    }
                    playerKills.put(killUniqueId, playerKills.getOrDefault(killUniqueId, 0) + 1);
                }

                String campName = matchASProfile.getTeamName();
                String roleName = matchASProfile.getRoleName().substring(2);

                roleInfos.add(new RoleStatisticData.RoleInfo(campName, roleName));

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
                allStarsStatisticData.setDamageDealt(damageDealt.get());
                allStarsStatisticData.setDamageTaken(damageTaken.get());
                model.getRoleAllStarsSeasonData().put(StatisticModel.SEASON_CURRENT, allStarsStatisticData);
                statisticsHandler.updateModel(profile.getUniqueId(), model);
            });
        });
    }

    @Command(names = "syncmatchstats", weight = RankWeight.ADMIN, async = true)
    public void syncMatchStats(Player sender, @Param(name = "mode", tabCompleteFlags = {"JJK", "ALL_STARS"}) String mode, @Param(name = "pseudo", completePlayers = true) String name) {
        MongoHandler mongoHandler = ClientAPI.getInstance().getMongoHandler();
        ClientProfileHandler profileHandler = ClientAPI.getInstance().getProfileHandler();

        if (!name.equals("--all")) {
            Profile profile = profileHandler.loadProfile(name);
            if (profile == null) {
                sender.sendMessage(CC.prefix("§cCe profile n'existe pas.", CC.AKIRA_PREFIX));
                return;
            }

            MatchType matchType = MatchType.valueOf(mode);
            if (matchType == null) {
                sender.sendMessage(CC.prefix("§cMode non trouvé.", CC.AKIRA_PREFIX));
                return;
            }

            if (matchType == MatchType.JJK) {
                syncJJKMatchStats(sender, profile);
            } else if (matchType == MatchType.ALL_STARS) {
                syncASMatchStats(sender, profile);
            }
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
                        syncASMatchStats(sender, clientProfile);
                        i.getAndIncrement();
                        if (sender != null) {
                            Title.sendActionBar(sender, "Synced " + i + "/" + count + " - " + clientProfile.getName());
                        }
                    });
                }).run();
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

    @Command(names = "createtestmatch", weight = RankWeight.ADMIN)
    public void createMatch(Player sender, @Param(name = "mode") String mode) {
        MatchHandler matchHandler = API.getMatchHandler();

        MatchType matchType = MatchType.fromName(mode);
        if (matchType == null) {
            sender.sendMessage(CC.prefix("§cMode non trouvé.", CC.AKIRA_PREFIX));
            return;
        }

        MatchData<? extends Match> matchData = matchHandler.createMatch(matchType.getMatchClass());

        if (matchData == null) {
            sender.sendMessage(CC.prefix("§cErreur lors de la création du match.", CC.AKIRA_PREFIX));
            return;
        }

        sender.sendMessage(CC.prefix("§aMatch créé.", CC.AKIRA_PREFIX));

        MatchUHC<MatchUHCProfile, MatchWinData> matchUHC = (MatchUHC<MatchUHCProfile, MatchWinData>) matchData.getMatch();

        matchUHC.setGameName("Test");
        matchUHC.setStartTime(System.currentTimeMillis());
        matchUHC.setEndTime(System.currentTimeMillis() + 1000 * 60 * 60);
        matchUHC.setHostUniqueId(sender.getUniqueId());

        Random random = new Random();

        matchUHC.getWinData().addWinner(sender.getUniqueId());

        MatchUHCProfile uhcProfile = matchUHC.createProfile(sender.getUniqueId());
        if (random.nextBoolean()) {
            uhcProfile.setTeamName("§cTEST");
            matchUHC.getWinData().setTeamName("§cTEST");
        }

        if (uhcProfile instanceof MatchRoleProfile roleProfile && random.nextBoolean()) {
            roleProfile.setRoleName("§cTEST");
        }

        matchUHC.addProfile(uhcProfile);
        matchHandler.saveMatch(matchData);

        Profile profile = API.getProfileHandler().getProfile(sender.getUniqueId());
        if (profile != null) {
            profile.getMatch().addMatchId(matchData.getId());
            API.getProfileHandler().saveProfile(profile);
        }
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
