package fr.rhodless.bukkit.scoreboard.ip;

import org.bukkit.ChatColor;

/*
 * This file is part of Akira.
 *
 * Copyright © 2018, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class FancyIp {

    private final static String IP_TEXT = "play.akiramc.fr";

    private final static ChatColor MAIN_COLOR = ChatColor.YELLOW;
    private final static ChatColor INTERMEDIATE_COLOR = ChatColor.GRAY;
    private final static ChatColor CENTER_COLOR = ChatColor.WHITE;

    private final static int END_PAUSE_TIME = 1;
    private final static int START_PAUSE_TIME = 60;

    /*
    Internal
     */
    private int counter = -1;

    private boolean reverse = false;
    private boolean secondColor = false;

    public String getIpWithEffect() {
        String domain = new StringBuilder().insert(0, IP_TEXT).toString();

        if (reverse) {
            counter--;
            if (counter < -START_PAUSE_TIME) {
                reverse = false;
                counter = 0;
            }
        } else {
            counter++;
            if (counter > domain.length() + END_PAUSE_TIME) {
                reverse = true;
            }
        }

        if (counter < 0 || counter > domain.length() + 1) {
            if (counter % 5 == 0) {
                secondColor = !secondColor;
            }
            if (counter < -(START_PAUSE_TIME / 2) && secondColor) {
                return MAIN_COLOR + domain;
            }
            return MAIN_COLOR + domain;
        }

        int current = counter - 1;
        char[] charArray = domain.toCharArray();

        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(MAIN_COLOR);

        int position = 0;
        while (position < charArray.length) {
            if (position == current - 1 || position == current + 1) {
                stringBuilder.append(INTERMEDIATE_COLOR);
            }

            if (position == current) {
                stringBuilder.append(CENTER_COLOR);
            }

            stringBuilder.append(charArray[position]);

            if (position == current + 1) {
                stringBuilder.append(MAIN_COLOR);
            }

            ++position;
        }

        return stringBuilder.toString();
    }
}
