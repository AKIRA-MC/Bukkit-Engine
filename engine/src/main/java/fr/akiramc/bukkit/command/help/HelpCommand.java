package fr.akiramc.bukkit.command.help;

import com.google.common.base.Strings;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class HelpCommand {
    public static final int ELEMENTS_PER_PAGE = 5;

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

        List<SubCommand> validCommands = this.subCommands.keySet().stream()
                .filter(subCommand -> profile.getRanks().hasPermission(subCommand.weight()))
                .filter(subCommand -> !subCommand.disableHelp())
                .toList();
        int size = validCommands.size();
        List<SubCommand> subCommands = new ArrayList<>(validCommands).subList((page - 1) * ELEMENTS_PER_PAGE, Math.min(page * ELEMENTS_PER_PAGE, size));

        player.sendMessage(getLineWithText(mainCommand.displayName()));

        for (SubCommand subCommand : subCommands) {
            Method method = this.subCommands.get(subCommand);

            String message = " §8» §6/§e" + command + " " + subCommand.names()[0] + "§7" + getParameters(method);
            if (!subCommand.description().equals("")) {
                message += " §8- §f" + subCommand.description();
            }
            player.sendMessage(message);
        }

        TextComponent textComponent = new TextComponent(CC.prefix("§7Page §a" + page + "§8/§a" + getTotalPages(profile) + " §8- "));

        TextComponent previous = new TextComponent();
        if (page == 1) {
            previous.setText("§8[§8§l«§7§l«§8] ");
        } else {
            previous.setText("§8[§6§l«§e§l«§8] ");
            previous.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{
                    new TextComponent("§f§l» §eCliquez-ici pour accéder à la page " + (page - 1))
            }));
            previous.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + command + " help " + (page - 1)));
        }

        TextComponent next = new TextComponent();
        if (page == getTotalPages(profile)) {
            next.setText("§8[§7§l»§8§l»§8]");
        } else {
            next.setText("§8[§e§l»§6§l»§8]");
            next.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{
                    new TextComponent("§6§l» §eCliquez-ici pour accéder à la page " + (page + 1))
            }));
            next.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + command + " help " + (page + 1)));
        }

        player.sendMessage(" ");
        player.spigot().sendMessage(textComponent, previous, next);
        player.sendMessage(getEmptyLine());
    }

    public String getParameters(Method method) {
        StringBuilder stringBuilder = new StringBuilder();
        for (Parameter parameter : method.getParameters()) {
            if (!parameter.isAnnotationPresent(Param.class)) {
                continue;
            }

            Param param = parameter.getAnnotation(Param.class);
            if (param.baseValue().equals("")) {
                stringBuilder.append(" <").append(param.name()).append(">");
            } else {
                stringBuilder.append(" [").append(param.name()).append("]");
            }
        }
        return stringBuilder.toString();
    }

    // legacy lines
    public static String getEmptyLine() {
        String start = Strings.repeat("-", 43 / 2);
        String end = Strings.repeat("-", 43 / 2);

        StringBuilder startBuilder = new StringBuilder("§f§m");
        for (int i = 0; i < start.length(); i++) {
            startBuilder.append(start.charAt(i));
            if (i == start.length() / 3) {
                startBuilder.append("§6§m");
            } else if (i == start.length() / 3 * 2) {
                startBuilder.append("§8§m");
            }
        }

        StringBuilder endBuilder = new StringBuilder("§8§m");
        for (int i = 0; i < end.length(); i++) {
            endBuilder.append(end.charAt(i));
            if (i == end.length() / 3) {
                endBuilder.append("§6§m");
            } else if (i == end.length() / 3 * 2) {
                endBuilder.append("§f§m");
            }
        }

        return startBuilder.toString() + endBuilder;
    }

    public static String getLineWithText(String text) {
        StringBuilder start = new StringBuilder("-+");
        StringBuilder end = new StringBuilder("+-");

        int textLength = text.length();

        for (int i = 0; i < 18 - (textLength / 2); i++) {
            start.append("-");
            end.insert(0, "-");
        }

        if (textLength % 2 == 0) {
            end.insert(0, "-");
        }

        StringBuilder startBuilder = new StringBuilder("§f§m");
        for (int i = 0; i < start.length(); i++) {
            startBuilder.append(start.charAt(i));
            if (i == start.length() / 3) {
                startBuilder.append("§6§m");
            } else if (i == start.length() / 3 * 2) {
                startBuilder.append("§8§m");
            }
        }

        StringBuilder endBuilder = new StringBuilder("§8§m");
        for (int i = 0; i < end.length(); i++) {
            endBuilder.append(end.charAt(i));
            if (i == end.length() / 3) {
                endBuilder.append("§6§m");
            } else if (i == end.length() / 3 * 2) {
                endBuilder.append("§f§m");
            }
        }

        return startBuilder + "§8( §e" + text + " §8)" + endBuilder;
    }
}
