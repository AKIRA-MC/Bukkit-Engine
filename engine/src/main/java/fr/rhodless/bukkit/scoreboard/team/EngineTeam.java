package fr.rhodless.bukkit.scoreboard.team;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerTeams;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.*;

import static com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerTeams.*;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
public class EngineTeam {

    private final String name;

    @Setter
    private String displayName = "";

    @Setter
    private String prefix = "";

    @Setter
    private String suffix = "";

    @Setter
    private NamedTextColor color = NamedTextColor.WHITE;

    @Setter
    private NameTagVisibility nameTagVisibility = NameTagVisibility.ALWAYS;

    @Setter
    private OptionData optionData = OptionData.FRIENDLY_FIRE;

    @Setter
    private CollisionRule collisionRule = CollisionRule.NEVER;

    private final List<String> players = new ArrayList<>();

    public EngineTeam(String name) {
        this.name = name;
    }

    public WrapperPlayServerTeams create(String... newPlayers) {
        if (newPlayers != null) {
            players.addAll(Arrays.asList(newPlayers));
        }
        return createPacket(TeamMode.CREATE, players);
    }

    public WrapperPlayServerTeams update() {
        return createPacket(TeamMode.UPDATE, null);
    }

    public WrapperPlayServerTeams addPlayer(String player) {
        players.add(player);
        return createPacket(TeamMode.ADD_ENTITIES, Collections.singletonList(player));
    }

    public WrapperPlayServerTeams removePlayer(String player) {
        players.remove(player);
        return createPacket(TeamMode.REMOVE_ENTITIES, Collections.singletonList(player));
    }

    public WrapperPlayServerTeams destroy() {
        return createPacket(TeamMode.REMOVE, null);
    }

    private WrapperPlayServerTeams createPacket(TeamMode mode, List<String> players) {
        return new WrapperPlayServerTeams(name, mode, Optional.of(new ScoreBoardTeamInfo(
                Component.text(displayName), Component.text(prefix), Component.text(suffix),
                nameTagVisibility, collisionRule, color, optionData
        )), players);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        EngineTeam that = (EngineTeam) o;
        return optionData == that.optionData &&
                collisionRule == that.collisionRule &&
                Objects.equals(color, that.color) &&
                Objects.equals(name, that.name) &&
                Objects.equals(displayName, that.displayName) &&
                Objects.equals(prefix, that.prefix) &&
                Objects.equals(suffix, that.suffix) &&
                Objects.equals(nameTagVisibility, that.nameTagVisibility) &&
                Objects.equals(players, that.players);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, displayName, prefix, suffix, players, color,
                nameTagVisibility, optionData, collisionRule);
    }
}
