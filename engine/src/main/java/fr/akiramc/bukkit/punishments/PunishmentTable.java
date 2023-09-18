package fr.akiramc.bukkit.punishments;

import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.util.TimeUtil;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

@Getter
public enum PunishmentTable {

    /**
     * Abuse category
     *
     * @see PunishmentCategory#OTHER
     */
    REFUSAL_TO_SS(PunishmentCategory.OTHER, "Refus de SS", Material.NETHER_STAR,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("180d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("365d")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    BLACKLIST(PunishmentCategory.OTHER, "Blacklist", Material.BARRIER,
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    GAMEPLAY(PunishmentCategory.OTHER, "Anti-Jeu", Material.BOAT,
            QuickPunishment.createWarnPunishment(),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("21d"))
    ),
    PERM_ABUSE(PunishmentCategory.OTHER, "Abus de perms", Material.BOOKSHELF,
            QuickPunishment.createWarnPunishment(),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("21d"))
    ),
    USE_BUG(PunishmentCategory.OTHER, "Use bug", Material.EXPLOSIVE_MINECART,
            QuickPunishment.createWarnPunishment(),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("21d"))
    ),

    /**
     * Abuse category
     *
     * @see PunishmentCategory#CHEAT
     */
    X_RAY(PunishmentCategory.CHEAT, "X-Ray", Material.DIAMOND_ORE,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    REACH(PunishmentCategory.CHEAT, "Reach", Material.DIAMOND_SWORD,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("6M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    AIM_BOT(PunishmentCategory.CHEAT, "AimBot", Material.BOW,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("6M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    KILL_AURA(PunishmentCategory.CHEAT, "KillAura", Material.GOLD_AXE,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("6M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    SPEED_HACK(PunishmentCategory.CHEAT, "SpeedHack", Material.IRON_BOOTS,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("12M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    FLY(PunishmentCategory.CHEAT, "Fly", Material.FEATHER,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("12M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),

    /**
     * Abuse category
     *
     * @see PunishmentCategory#GAMEPLAY
     */
    FORBIDDEN_MODIFICATIONS(PunishmentCategory.GAMEPLAY, "Modifications interdites", Material.MAP,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("60d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("120d"))
    ),
    GHOST_KILL(PunishmentCategory.GAMEPLAY, "Ghost Kill", Material.IRON_SWORD,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("31d"))
    ),
    AFK_KILL(PunishmentCategory.GAMEPLAY, "AFK Kill", Material.WATCH,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("31d"))
    ),
    FREE_KILL(PunishmentCategory.GAMEPLAY, "Free Kill", Material.FLINT,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("31d"))
    ),
    FREE_PUNCH(PunishmentCategory.GAMEPLAY, "Free Punch", Material.BOW,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("31d"))
    ),
    DISCONNECT(PunishmentCategory.GAMEPLAY, "Déconnexion", Material.WOOD_DOOR,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("2d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
    ),
    DISCONNECT_COMBAT(PunishmentCategory.GAMEPLAY, "Déco-Combat", Material.IRON_DOOR,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("2d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
    ),
    AFK(PunishmentCategory.GAMEPLAY, "AFK", Material.DIRT,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("2d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
    ),
    SKIN(PunishmentCategory.GAMEPLAY, "Skin", Material.BONE,
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    CAPE(PunishmentCategory.GAMEPLAY, "Cape", Material.BANNER,
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    INAPPROPRIATE_USERNAME(PunishmentCategory.GAMEPLAY, "Pseudo Inapproprié", Material.NAME_TAG,
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    SPEC_HELP(PunishmentCategory.GAMEPLAY, "Spec Help", Material.COMPASS,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("2d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
    ),
    HOST_RULES(PunishmentCategory.GAMEPLAY, "Non respect règles de l'Host ", Material.BOOK,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    ITEM_SPOIL(PunishmentCategory.GAMEPLAY, "Dévo Items", Material.NETHER_STAR,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    SPOIL_CLUE(PunishmentCategory.GAMEPLAY, "Dévo Indices", Material.BOOK_AND_QUILL,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),

    /**
     * Abuse category
     *
     * @see PunishmentCategory#TEXT_CHAT
     */
    SPAM_AND_FLOOD(PunishmentCategory.TEXT_CHAT, "Spam / Flood", Material.PAPER,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("6h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1d"))
    ),
    PUBLICITY(PunishmentCategory.TEXT_CHAT, "Publicité", Material.SIGN,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("6h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1d"))
    ),
    LINK(PunishmentCategory.TEXT_CHAT, "Lien", Material.BOOK_AND_QUILL,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("6h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1d"))
    ),
    PROVOKE(PunishmentCategory.TEXT_CHAT, "Provocation", Material.BLAZE_POWDER,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("14d"))
    ),
    DISCRIMINATION(PunishmentCategory.TEXT_CHAT, "Discrimination", Material.BARRIER,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1M")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("3M")),
            new QuickPunishment(PunishmentType.MUTE, -1L)
    ),
    DOX(PunishmentCategory.TEXT_CHAT, "Dox", Material.BOOK,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),

    /**
     * Abuse category
     *
     * @see PunishmentCategory#VOICE_CHAT
     */
    TROLL(PunishmentCategory.VOICE_CHAT, "Troll", Material.BLAZE_ROD,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
    ),
    SPAM(PunishmentCategory.VOICE_CHAT, "Spam", Material.PAPER,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
    ),
    SOUND_BOARD(PunishmentCategory.VOICE_CHAT, "Sound Board", Material.RECORD_3,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
    ),
    PUBLICITY_VOICE(PunishmentCategory.VOICE_CHAT, "Publicité", Material.SIGN,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
    ),
    DISCRIMINATION_VOICE(PunishmentCategory.VOICE_CHAT, "Discrimination", Material.BARRIER,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1M")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),
    INSULT_VOICE(PunishmentCategory.VOICE_CHAT, "Insulte", Material.BLAZE_POWDER,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1w")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3w"))
    ),
    PROVOCATIONS_VOICE(PunishmentCategory.VOICE_CHAT, "Provocation", Material.FISHING_ROD,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1w")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3w"))
    ),
    HARASSMENT_VOICE(PunishmentCategory.VOICE_CHAT, "Harcèlement", Material.RECORD_8,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1w")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3w"))
    ),
    HATE_SPEECH_VOICE(PunishmentCategory.VOICE_CHAT, "Incitation à la haine", Material.LADDER,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("4d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1w")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3w"))
    ),
    PRIVATE_INFORMATION_DIVULGATION_VOICE(PunishmentCategory.VOICE_CHAT, "Divulgation d'informations privées", Material.BOOK,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3M")),
            new QuickPunishment(PunishmentType.BAN, -1L)
    ),

    ;

    private final PunishmentCategory category;
    private final String name;
    private final ItemStack displayItem;
    private final List<QuickPunishment> quickPunishments;

    PunishmentTable(PunishmentCategory category, String name, ItemStack displayItem, QuickPunishment... quickPunishments) {
        this.category = category;
        this.name = name;
        this.displayItem = displayItem;
        this.quickPunishments = Arrays.asList(quickPunishments);
    }

    PunishmentTable(PunishmentCategory category, String name, Material material, QuickPunishment... quickPunishments) {
        this.category = category;
        this.name = name;
        this.displayItem = new ItemStack(material);
        this.quickPunishments = Arrays.asList(quickPunishments);
    }
}
