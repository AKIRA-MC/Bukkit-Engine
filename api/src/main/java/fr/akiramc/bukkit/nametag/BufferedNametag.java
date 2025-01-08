package fr.akiramc.bukkit.nametag;

/**
 * This class is used to store the nametag data for a player.
 */
public class BufferedNametag {
    private String groupName, prefix, suffix;
    private boolean friendInvisibility;
    private boolean showNametag = false;
    private String playerName;

    /**
     * @param groupName          The name of the group
     * @param prefix             The prefix of the group
     * @param suffix             The suffix of the group
     * @param friendInvisibility
     * @param playerName         The name of the player
     */
    public BufferedNametag(String groupName, String prefix, String suffix, boolean friendInvisibility, String playerName) {
        this.groupName = groupName;
        this.prefix = prefix;
        this.suffix = suffix;
        this.friendInvisibility = friendInvisibility;
        this.playerName = playerName;
    }

    /**
     * @param groupName          The name of the group
     * @param prefix             The prefix of the group
     * @param suffix             The suffix of the group
     * @param friendInvisibility Whether the player should be invisible to friends
     * @param showNametag        Whether the nametag should be shown
     * @param playerName         The name of the player
     */
    public BufferedNametag(String groupName, String prefix, String suffix, boolean friendInvisibility, boolean showNametag, String playerName) {
        this.groupName = groupName;
        this.prefix = prefix;
        this.suffix = suffix;
        this.friendInvisibility = friendInvisibility;
        this.showNametag = showNametag;
        this.playerName = playerName;
    }

    /**
     * Returns the name of the group
     *
     * @return The name of the group
     */
    public String getGroupName() {
        if (groupName.length() > 16) {
            return groupName.substring(0, 16);
        }

        return groupName;
    }

    /**
     * Sets the name of the group
     *
     * @param groupName The name of the group
     */
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    /**
     * Returns the prefix of the group
     *
     * @return The prefix of the group
     */
    public String getPrefix() {
        return prefix;
    }

    /**
     * Sets the prefix of the group
     *
     * @param prefix The prefix of the group
     */
    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    /**
     * Returns the suffix of the group
     *
     * @return The suffix of the group
     */
    public String getSuffix() {
        return suffix;
    }

    /**
     * Sets the suffix of the group
     *
     * @param suffix The suffix of the group
     */
    public void setSuffix(String suffix) {
        this.suffix = suffix;
    }

    /**
     * Returns whether the player is invisible to friends
     *
     * @return Whether the player is invisible to friends
     */
    public boolean isFriendlyInvisible() {
        return friendInvisibility;
    }

    /**
     * Sets whether the player is invisible to friends
     *
     * @param friendlyInvisibility Whether the player is invisible to friends
     */
    public void setFriendlyInvisible(boolean friendlyInvisibility) {
        this.friendInvisibility = friendlyInvisibility;
    }

    /**
     * Returns the name of the player
     *
     * @return The name of the player
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Sets the name of the player
     *
     * @param playerName The name of the player
     */
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    /**
     * Returns whether the nametag should be shown
     *
     * @return Whether the nametag should be shown
     */
    public boolean isShowNametag() {
        return showNametag;
    }

    /**
     * Sets whether the nametag should be shown
     *
     * @param showNametag Whether the nametag should be shown
     */
    public void setShowNametag(boolean showNametag) {
        this.showNametag = showNametag;
    }
}
