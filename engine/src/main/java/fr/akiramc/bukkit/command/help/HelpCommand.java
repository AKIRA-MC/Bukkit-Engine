package fr.akiramc.bukkit.command.help;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.EngineCommandHandler;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class HelpCommand {
    public static final int ELEMENTS_PER_PAGE = 6;

    private final MainCommand mainCommand;
    private final Map<SubCommand, Method> subCommands;

    public int getTotalPages(Profile profile) {
        List<SubCommand> validCommands = this.subCommands.keySet().stream()
                .filter(subCommand -> profile.getRanks().hasPermission(subCommand.weight()))
                .filter(subCommand -> !subCommand.disableHelp())
                .toList();

        return (int) Math.ceil((double) validCommands.size() / ELEMENTS_PER_PAGE);
    }

    public void display(Player player, String command, int page) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        int maxPage = getTotalPages(profile);
        if (page < 1 || page > maxPage) {
            page = 1;
        }


        List<SubCommand> validCommands = this.subCommands.keySet().stream()
                .filter(subCommand -> profile.getRanks().hasPermission(subCommand.weight()))
                .filter(subCommand -> !subCommand.disableHelp())
                .sorted((o1, o2) -> {
                    if (o1.priority() == o2.priority()) {
                        return 0;
                    }
                    return o1.priority() - o2.priority();
                })
                .toList();
        int size = validCommands.size();
        List<SubCommand> subCommands = new ArrayList<>(validCommands).subList((page - 1) * ELEMENTS_PER_PAGE,
                Math.min(page * ELEMENTS_PER_PAGE, size));

        EngineCommandHandler commandHandler = BukkitEngine.getInstance().getCommandHandler();
        String nonFixedCommand = commandHandler.getNonFixedMainCommand().get(mainCommand.names()[0]);

        String displayName = nonFixedCommand == null ? mainCommand.displayName() : nonFixedCommand;
        player.sendMessage(CC.translate(player, "help_header", mainCommand.lightColor().toString(), mainCommand.normalColor().toString(),
                mainCommand.darkColor().toString(), displayName));

        for (SubCommand subCommand : subCommands) {
            if (subCommand.description().isEmpty()) {
                continue;
            }

            Method method = this.subCommands.get(subCommand);
            String description = mainCommand.keyDescription() ? CC.translate(player, subCommand.description()) : subCommand.description();

            ChatColor paramColor = mainCommand.lightColor().asBungee() == ChatColor.YELLOW ? ChatColor.AQUA : ChatColor.YELLOW;
            String message = mainCommand.normalColor() + "/§f" + command + " " + mainCommand.lightColor() + subCommand.names()[0] + paramColor + getParameters(method);
            player.sendMessage(CC.translate(player, "help_format", message, description));
        }

        player.sendMessage();
        String footer = CC.translate(player, "help_footer_1", mainCommand.lightColor().toString(), String.valueOf(page), String.valueOf(maxPage));

        ComponentBuilder componentBuilder = new ComponentBuilder(footer);

        if (page == 1) {
            componentBuilder
                    .append(" [").reset().color(ChatColor.DARK_GRAY).bold(false).event((ClickEvent) null).event((HoverEvent) null)
                    .append("«").reset().color(ChatColor.DARK_GRAY).bold(true).event((ClickEvent) null).event((HoverEvent) null)
                    .append("«").reset().color(ChatColor.GRAY).bold(true).event((ClickEvent) null).event((HoverEvent) null)
                    .append("]").reset().color(ChatColor.DARK_GRAY).bold(false).event((ClickEvent) null).event((HoverEvent) null);
        } else {
            HoverEvent previous = new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{
                    new TextComponent("§fPage " + mainCommand.normalColor() + (page - 1))
            });
            ClickEvent clickEvent = new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + command + " help " + (page - 1));

            componentBuilder
                    .append(" [").reset().color(ChatColor.DARK_GRAY).bold(false).event(previous).event(clickEvent)
                    .append("«").reset().color(mainCommand.normalColor().asBungee()).bold(true).event(previous).event(clickEvent)
                    .append("«").reset().color(mainCommand.lightColor().asBungee()).bold(true).event(previous).event(clickEvent)
                    .append("]").reset().color(ChatColor.DARK_GRAY).bold(false).event(previous).event(clickEvent);
        }

        if (page == getTotalPages(profile)) {
            componentBuilder
                    .append(" [").reset().color(ChatColor.DARK_GRAY).bold(false).event((ClickEvent) null).event((HoverEvent) null)
                    .append("»").reset().color(ChatColor.DARK_GRAY).bold(true).event((ClickEvent) null).event((HoverEvent) null)
                    .append("»").reset().color(ChatColor.GRAY).bold(true).event((ClickEvent) null).event((HoverEvent) null)
                    .append("]").reset().color(ChatColor.DARK_GRAY).bold(false).event((ClickEvent) null).event((HoverEvent) null);
        } else {
            HoverEvent next = new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{
                    new TextComponent("§fPage " + mainCommand.normalColor() + (page + 1))
            });
            ClickEvent clickEvent = new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + command + " help " + (page + 1));

            componentBuilder
                    .append(" [").reset().color(ChatColor.DARK_GRAY).bold(false).event(next).event(clickEvent)
                    .append("»").reset().color(mainCommand.normalColor().asBungee()).bold(true).event(next).event(clickEvent)
                    .append("»").reset().color(mainCommand.lightColor().asBungee()).bold(true).event(next).event(clickEvent)
                    .append("]").reset().color(ChatColor.DARK_GRAY).bold(false).event(next).event(clickEvent);
        }

        String footer2 = CC.translate(player, "help_footer_2", mainCommand.lightColor().toString(), mainCommand.normalColor().toString(), command);
        player.spigot().sendMessage(componentBuilder.create());
        player.sendMessage(footer2);
    }

    public String getParameters(Method method) {
        StringBuilder stringBuilder = new StringBuilder();
        for (Parameter parameter : method.getParameters()) {
            if (!parameter.isAnnotationPresent(Param.class)) {
                continue;
            }

            Param param = parameter.getAnnotation(Param.class);
            if (param.baseValue().isEmpty()) {
                stringBuilder.append(" [").append(param.name()).append("]");
            } else {
                stringBuilder.append(" [").append(param.name()).append("]");
            }
        }
        return stringBuilder.toString();
    }
}
