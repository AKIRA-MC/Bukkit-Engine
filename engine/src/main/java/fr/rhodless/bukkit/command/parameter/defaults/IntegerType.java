package fr.rhodless.bukkit.command.parameter.defaults;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import fr.rhodless.bukkit.command.parameter.PType;
import fr.rhodless.bukkit.util.chat.CC;

import java.util.ArrayList;
import java.util.List;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class IntegerType implements PType<Integer> {

    @Override
    public Integer transform(CommandSender sender, String source) {
        try {
            return (Integer.parseInt(source));
        } catch (NumberFormatException exception) {
            sender.sendMessage(CC.error("Ce nombre n'est pas valide."));
            return (null);
        }
    }

    @Override
    public List<String> complete(Player sender, String string) {
        return new ArrayList<>();
    }
}
