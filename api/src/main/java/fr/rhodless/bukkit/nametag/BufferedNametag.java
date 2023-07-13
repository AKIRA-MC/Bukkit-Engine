package fr.rhodless.bukkit.nametag;

import org.bukkit.entity.Player;

public class BufferedNametag {
    private String groupName, prefix, suffix;
    private boolean friendlyInvis;
    private Player player;

    public BufferedNametag(String groupName, String prefix, String suffix, boolean friendlyInvis, Player player) {
        this.groupName = groupName;
        this.prefix = prefix;
        this.suffix = suffix;
        this.friendlyInvis = friendlyInvis;
        this.player = player;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public String getSuffix() {
        return suffix;
    }

    public void setSuffix(String suffix) {
        this.suffix = suffix;
    }

    public boolean isFriendlyInvis() {
        return friendlyInvis;
    }

    public void setFriendlyInvis(boolean friendlyInvis) {
        this.friendlyInvis = friendlyInvis;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }
}
