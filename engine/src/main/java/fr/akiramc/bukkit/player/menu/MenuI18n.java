package fr.akiramc.bukkit.player.menu;

import fr.akiramc.shared.i18n.Translatable;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;

@Data
@NoArgsConstructor
public class MenuI18n implements Translatable {
    private String languageMenuTitle = "Langue";

    private String profileMenuProfileButtonNoGuild = "§cAucune";
    private String profileMenuProfileButtonClickMe = "§6§l» §eClique pour y accéder";
    private List<String> profileMenuProfileButtonLore = Arrays.asList(
            " ",
            "§8┃ Informations:",
            " §8» §7Grade: {rank}",
            " §8» §7Hosts: §3{hosts}",
            " §8» §7AS Hosts: §9{as_hosts} ✍",
            " §8» §7Coins: §e{coins} ⛁",
            " §8» §7Guilde: {guild}",
            " ",
            "§8┃ Connexions:",
            " §8» §7Première: §a{first_join}",
            " §8» §7Dernière: §a{last_join}",
            " §8» §7Temps de jeu: §a{playtime}",
            " "
    );

    private String profileMenuLanguageButtonName = "§6§lLangue";
    private List<String> profileMenuLanguageButtonLore = List.of(
            "§7Permet de modifier la",
            "§blangue §7du serveur",
            " ",
            "§6§l» §eClique pour y accéder"
    );

    @Override
    public String id() {
        return "bukkit_menus";
    }
}
