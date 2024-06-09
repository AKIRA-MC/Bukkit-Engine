package fr.akiramc.bukkit.scoreboard.options;

/**
 * This is the scoreboard options.
 */
public interface ScoreboardOptions {
    /**
     * This method returns whether the tab kills are shown.
     *
     * @return Whether the tab kills are shown.
     */
    boolean isShowTabKills();

    /**
     * This method sets whether the tab kills are shown.
     *
     * @param showTabKills Whether the tab kills are shown.
     */
    void setShowTabKills(boolean showTabKills);

    /**
     * This method returns whether the tab health are shown.
     *
     * @return Whether the tab health are shown.
     */
    boolean isShowTabHealth();

    /**
     * This method sets whether the tab health is shown.
     *
     * @param showTabHealth Whether the tab health is shown.
     */
    void setShowTabHealth(boolean showTabHealth);
}
