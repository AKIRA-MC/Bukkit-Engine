package fr.rhodless.bukkit.scoreboard.sidebar;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDisplayScoreboard;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerScoreboardObjective;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerScoreboardObjective.ObjectiveMode;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUpdateScore;
import fr.rhodless.bukkit.scoreboard.team.EngineTeam;
import fr.rhodless.bukkit.util.nms.access.NMS;
import net.kyori.adventure.text.Component;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Optional;

import static com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerScoreboardObjective.RenderType;
import static com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUpdateScore.Action;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class EngineObjective {

    private final static int[] STATE_LENGTH = new int[]{16, 14, 16};

    private final Player player;

    private final String title;

    private final EngineTeam[] teams = new EngineTeam[EngineSidebar.MAX_DISPLAYED_ENTRIES];

    public EngineObjective(Player player, String title) {
        this.player = player;
        this.title = title;
    }

    public void init() {
        WrapperPlayServerScoreboardObjective packet = new WrapperPlayServerScoreboardObjective(
                player.getName(), ObjectiveMode.CREATE, Component.text(title), RenderType.INTEGER);
        NMS.getPlayerAccess().sendPacket(player, packet);
    }

    public void updateTitle(String title) {
        WrapperPlayServerScoreboardObjective packet = new WrapperPlayServerScoreboardObjective(
                player.getName(), ObjectiveMode.UPDATE, Component.text(title), RenderType.INTEGER);
        NMS.getPlayerAccess().sendPacket(player, packet);
    }

    public void setLine(int line, String value) {
        if (line >= 0 && line < EngineSidebar.MAX_DISPLAYED_ENTRIES) {
            EngineTeam team = teams[line];

            String prefix;
            String playerName;
            String suffix;

            String[] parts = getLineParts(value);

            prefix = parts[0].substring(0, Math.min(16, parts[0].length()));
            playerName = ChatColor.values()[line] + parts[1].substring(0, Math.min(14, parts[1].length()));
            suffix = parts[2].substring(0, Math.min(16, parts[2].length()));

            if (team == null) {
                team = new EngineTeam("_" + line);
                team.setPrefix(prefix);
                team.setSuffix(suffix);

                teams[line] = team;

                NMS.getPlayerAccess().sendPacket(player, team.create(playerName));

                WrapperPlayServerUpdateScore packet = new WrapperPlayServerUpdateScore(playerName,
                        Action.CREATE_OR_UPDATE_ITEM, player.getName(), Optional.of(EngineSidebar.MAX_DISPLAYED_ENTRIES - line));
                NMS.getPlayerAccess().sendPacket(player, packet);
                return;
            }

            String oldPrefix = team.getPrefix();
            String oldPlayerName = team.getPlayers().get(0);
            String oldSuffix = team.getSuffix();

            if (!prefix.equals(oldPrefix) || !suffix.equals(oldSuffix)) {
                team.setPrefix(prefix);
                team.setSuffix(suffix);
                NMS.getPlayerAccess().sendPacket(player, team.update());
            }

            if (!playerName.equals(oldPlayerName)) {
                NMS.getPlayerAccess().sendPacket(player, team.removePlayer(oldPlayerName));
                NMS.getPlayerAccess().sendPacket(player, team.addPlayer(playerName));

                WrapperPlayServerUpdateScore removePacket = new WrapperPlayServerUpdateScore(oldPlayerName,
                        Action.REMOVE_ITEM, player.getName(), Optional.empty());
                NMS.getPlayerAccess().sendPacket(player, removePacket);

                WrapperPlayServerUpdateScore addPacket = new WrapperPlayServerUpdateScore(playerName,
                        Action.CREATE_OR_UPDATE_ITEM, player.getName(), Optional.of(EngineSidebar.MAX_DISPLAYED_ENTRIES - line));
                NMS.getPlayerAccess().sendPacket(player, addPacket);
            }
        }
    }

    public void removeLine(int line) {
        EngineTeam team = teams[line];
        if (team != null) {
            WrapperPlayServerUpdateScore wrapper = new WrapperPlayServerUpdateScore(team.getPlayers().get(0),
                    Action.REMOVE_ITEM, player.getName(), Optional.empty());
            NMS.getPlayerAccess().sendPacket(player, wrapper);
            NMS.getPlayerAccess().sendPacket(player, team.destroy());
            teams[line] = null;
        }
    }

    public void display() {
        WrapperPlayServerDisplayScoreboard wrapper = new WrapperPlayServerDisplayScoreboard(1, player.getName());
        NMS.getPlayerAccess().sendPacket(player, wrapper);
    }

    /*
    Private methods
     */
    private String[] getLineParts(String lineContent) {
        if (lineContent.length() <= 14) {
            return new String[]{lineContent, "", ""};
        }

        short currentState = 0;
        String[] result = new String[]{"", "", ""};

        boolean nextIsColor = false;
        boolean isForceJump = false;

        StringBuilder colorsBuffer = new StringBuilder();
        StringBuilder stateBuffer = new StringBuilder();

        String[] valueChars = lineContent.codePoints().mapToObj(cp -> new String(Character.toChars(cp)))
                .toArray(String[]::new);

        for (int index = 0; index < valueChars.length; index++) {
            String currentChar = valueChars[index];
            int currentStateMaxLength = STATE_LENGTH[currentState];
            int estimatedLength = stateBuffer.length();

            // Check buffer length and go to next part if complete
            if (estimatedLength >= currentStateMaxLength || isForceJump) {
                isForceJump = false;
                result[currentState] = stateBuffer.toString();
                stateBuffer.setLength(0);
                stateBuffer.append(colorsBuffer);
                currentState += 1;

                int remainingChars = valueChars.length - index;
                int nextStateEstimatedLength = remainingChars + stateBuffer.length();
                if (currentState == 1 && nextStateEstimatedLength <= 16) {
                    return new String[]{result[0], "", stateBuffer + lineContent.substring(index)};
                }
            }

            // Prevent overflow by exiting loop
            if (currentState > 2) {
                break;
            }

            if (nextIsColor) {
                nextIsColor = false;
                if (isColor(currentChar)) {
                    // Check if the state buffer was populated with old colors
                    if (equalsStringBuilder(stateBuffer, colorsBuffer)) {
                        stateBuffer.setLength(0);
                    }
                    colorsBuffer.setLength(0);
                }
                if (currentChar.equals("r")) {
                    colorsBuffer.setLength(0);
                } else {
                    colorsBuffer.append("§").append(currentChar);
                }
                if (estimatedLength + 2 < currentStateMaxLength) {
                    stateBuffer.append("§").append(currentChar);
                } else {
                    isForceJump = true;
                }
            } else if ("§".equals(currentChar)) {
                nextIsColor = true;
            } else {
                stateBuffer.append(currentChar);
            }
        }

        if (currentState < 3 && stateBuffer.length() >= colorsBuffer.length()) {
            result[currentState] = stateBuffer.toString();
        }

        return result;
    }

    private boolean isColor(String str) {
        char[] valueChars = str.toCharArray();
        if (valueChars.length > 1) {
            return false;
        }
        char c = valueChars[0];
        return (c >= '1' && c <= '9') || (c >= 'a' && c <= 'f');
    }

    private boolean equalsStringBuilder(StringBuilder left, StringBuilder right) {
        int length = left.length();

        if (length != right.length()) {
            return false;
        }

        for (int index = 0; index < length; index++) {
            if (left.charAt(index) != right.charAt(index)) {
                return false;
            }
        }

        return true;
    }
}
