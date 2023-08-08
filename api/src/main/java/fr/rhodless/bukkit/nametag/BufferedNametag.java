package fr.rhodless.bukkit.nametag;

public class BufferedNametag {
    private String groupName, prefix, suffix;
    private boolean friendInvisibility;
    private boolean showNametag = false;
    private String playerName;

    public BufferedNametag(String groupName, String prefix, String suffix, boolean friendInvisibility, String playerName) {
        this.groupName = groupName;
        this.prefix = prefix;
        this.suffix = suffix;
        this.friendInvisibility = friendInvisibility;
        this.playerName = playerName;
    }

    public BufferedNametag(String groupName, String prefix, String suffix, boolean friendInvisibility, boolean showNametag, String playerName) {
        this.groupName = groupName;
        this.prefix = prefix;
        this.suffix = suffix;
        this.friendInvisibility = friendInvisibility;
        this.showNametag = showNametag;
        this.playerName = playerName;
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

    public boolean isFriendlyInvisible() {
        return friendInvisibility;
    }

    public void setFriendlyInvisible(boolean friendlyInvisibility) {
        this.friendInvisibility = friendlyInvisibility;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public void setShowNametag(boolean showNametag) {
        this.showNametag = showNametag;
    }

    public boolean isShowNametag() {
        return showNametag;
    }
}
