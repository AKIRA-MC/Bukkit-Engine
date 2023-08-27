package fr.akiramc.bukkit.command.impl.report;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
public enum ReportType {
    COMBAT("Combat", new ItemStack(Material.DIAMOND_SWORD),
            "§fPour tous les §acheats§f qui ont un",
            "§frapport avec le §acombat§f. Comme une §areach§f,",
            "§fun §akillaura§f ou un §aaimbot§f."
    ),
    MOVEMENT("Mouvements", new ItemStack(Material.FEATHER),
            "§fPour tous les §acheats§f qui ont un",
            "§frapport avec le §amouvement§f. Comme un §afly§f,",
            "§fun §aspeed§f ou un §ajump§f."
    ),
    OTHER_HACKS("Autres", new ItemStack(Material.BARRIER),
            "§fPour tous les §acheats§f qui n'ont pas de",
            "§fcatégorie. Comme un §aautoclick§f,",
            "§fun §aautosteal§f ou un §aautobuild§f."
    ),
    ANTI_GAMEPLAY("Anti-Jeu", new ItemStack(Material.BOAT),
            "§fPour tous les §ajoueurs§f qui jouent",
            "§fcontre le §areglement§f. Comme un §agrief§f,",
            "§fune §atower§f ou du §across-team§f."
    ),
    SPOIL("Dévo", new ItemStack(Material.CHEST),
            "§fPour tous les §ajoueurs §fqui dévoilent",
            "§fdes §ainformations§f sur leur rôle."
    ),
    DISCONNECT_GAME("Déconnexion", new ItemStack(Material.REDSTONE),
            "§fPour tous les §ajoueurs§f qui se déconnectent",
            "§fpendant une partie."
    ),
    AFK("AFK", new ItemStack(Material.WATCH),
            "§fPour tous les §ajoueurs§f qui sont §ainactifs§f",
            "§fpendant une partie."
    ),
    CHAT("Chat", new ItemStack(Material.BOOKSHELF),
            "§fPour signaler un §ajoueur§f qui ne",
            "§frespecte pas les §arègles du chat§f. Comme",
            "§fun §aspam§f, un §aflood§f ou des §ainsultes§f."
    ),
    SKIN("Skin / Pseudo", new ItemStack(Material.NAME_TAG),
            "§fPour signaler un §ajoueur§f qui a un",
            "§askin§f ou un §apseudo§f qui ne respecte",
            "§fpas les §arègles§f."
    ),
    USE_BUG("Utilisation de bug", new ItemStack(Material.BOOK_AND_QUILL),
            "§fPour signaler un §ajoueur§f qui utilise",
            "§fun §abug§f."
    ),
    ;

    private final String name;
    private final ItemStack displayItem;
    private final String[] description;

    ReportType(String name, ItemStack displayItem, String... description) {
        this.name = name;
        this.displayItem = displayItem;
        this.description = description;
    }
}
