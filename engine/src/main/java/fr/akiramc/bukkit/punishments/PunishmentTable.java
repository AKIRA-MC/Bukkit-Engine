package fr.akiramc.bukkit.punishments;

import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.util.TimeUtil;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Getter
public enum PunishmentTable {

    /**
     * In game punishments
     *
     * @see PunishmentCategory#GAME
     */
    GAME_PLAY(PunishmentCategory.GAME, "Anti-Jeu", Material.BOAT,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d"), TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("2d"), TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d"), TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"), TimeUtil.getDuration("1M"))
    ),
    PERM_ABUSE(PunishmentCategory.GAME, "Abus de Perms", Material.BOOK_AND_QUILL,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("365D"))
    ),
    USE_BUG(PunishmentCategory.GAME, "Abus de Bugs", Material.COMMAND, true),
    EVADING(PunishmentCategory.GAME, "Evading", Material.COMPASS,
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    X_RAY(PunishmentCategory.GAME, "X-Ray", Material.DIAMOND_ORE,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("9M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    CHEAT(PunishmentCategory.GAME, "Triche", Material.DIAMOND_AXE,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3m")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    FORBIDDEN_MOD(PunishmentCategory.GAME, "Mod Interdit", Material.NETHER_STAR,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("9M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    KILL(PunishmentCategory.GAME, "Ghost-Kill & AFK-Kill", Material.GOLD_AXE,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3M")),
                new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("9M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    KILL_AND_PUNCH(PunishmentCategory.GAME, "FreeKill & FreePunch", Material.GOLD_SWORD,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1M"))
    ),
    CAVE_KILL(PunishmentCategory.GAME, "KillCave", Material.OBSIDIAN,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1M"))
    ),
    DISCONNECT(PunishmentCategory.GAME, "Déco, Déco-Combat & AFK", Material.REDSTONE_TORCH_ON,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    SKIN_CAPE_USERNAME(PunishmentCategory.GAME, "Skin, Cape & Pseudo", Material.SKULL_ITEM,
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    SPEC_HELP(PunishmentCategory.GAME, "Spec Help", Material.EYE_OF_ENDER,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("2d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    HOST_RULES(PunishmentCategory.GAME, "Non respect des règles de l'Host", Material.ENCHANTED_BOOK,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("12h"), TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d"), TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d"), TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d"), TimeUtil.getDuration("1M"))
    ),
    ROLE(PunishmentCategory.GAME, "Dévoiler son Rôle", Material.BOOK,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("2d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("5d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1M"))
    ),

    /**
     * In game punishments
     *
     * @see PunishmentCategory#WRITTEN_CHAT
     */
    SPAM_FLOOD(PunishmentCategory.WRITTEN_CHAT, "Spam & Flood", Material.PAPER,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("6h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("12h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("7d"))
    ),
    PUBLICITY(PunishmentCategory.WRITTEN_CHAT, "Publicité", Material.SIGN,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1M")),
            new QuickPunishment(PunishmentType.MUTE, -1L)
    ),
    LINKS(PunishmentCategory.WRITTEN_CHAT, "Liens", Material.BOOK_AND_QUILL,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1M"))
    ),
    PROVOCATION(PunishmentCategory.WRITTEN_CHAT, "Provocation", Material.BOOK,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("12h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("7d"))
    ),
    DISCRIMINATION(PunishmentCategory.WRITTEN_CHAT, "Discrimination", Material.FISHING_ROD,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1M")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1M")),
            new QuickPunishment(PunishmentType.MUTE, -1L)
    ),
    TOXICITY(PunishmentCategory.WRITTEN_CHAT, "Insultes", Material.EXPLOSIVE_MINECART,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("14d"))
    ),
    DOX(PunishmentCategory.WRITTEN_CHAT, "Dox", Material.CAULDRON_ITEM, true),
    STAFF_TOXICITY(PunishmentCategory.WRITTEN_CHAT, "Insultes Staff", Material.BLAZE_ROD,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1M")),
            new QuickPunishment(PunishmentType.MUTE, -1L)
    ),

    /**
     * In game punishments
     *
     * @see PunishmentCategory#VOICE
     */
    TOXICITY_VOICE(PunishmentCategory.VOICE, "Insultes Vocal", Material.RECORD_3,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1M"))
    ),
    STAFF_TOXICITY_VOICE(PunishmentCategory.VOICE, "Insultes Staff Vocal", Material.RECORD_4,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    DOX_VOICE(PunishmentCategory.VOICE, "Dox Vocal", Material.RECORD_5, true),
    PROVOCATIONS_VOICE(PunishmentCategory.VOICE, "Provocations Vocales", Material.RECORD_6,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("12h")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
    ),
    PUBLICITY_VOICE(PunishmentCategory.VOICE, "Publicité Vocales", Material.RECORD_7,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("2d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1M"))
    ),
    SOUND_BOARD_VOICE(PunishmentCategory.VOICE, "SoundBoard", Material.RECORD_8,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("12h")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    DISCRIMINATION_VOICE(PunishmentCategory.VOICE, "Discrimination Vocales", Material.RECORD_9,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"), TimeUtil.getDuration("1M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"), TimeUtil.getDuration("2M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1M"), TimeUtil.getDuration("3M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    );

    private final PunishmentCategory category;
    private final String name;
    private final ItemStack displayItem;
    private final List<QuickPunishment> quickPunishments;
    private boolean disabled = false;

    PunishmentTable(PunishmentCategory category, String name, Material material, QuickPunishment... quickPunishments) {
        this.category = category;
        this.name = name;
        this.displayItem = new ItemStack(material);
        this.quickPunishments = Arrays.asList(quickPunishments);
    }

    PunishmentTable(PunishmentCategory category, String name, Material material, boolean disabled) {
        this.category = category;
        this.name = name;
        this.displayItem = new ItemStack(material);
        this.quickPunishments = Collections.emptyList();
        this.disabled = disabled;
    }
}
