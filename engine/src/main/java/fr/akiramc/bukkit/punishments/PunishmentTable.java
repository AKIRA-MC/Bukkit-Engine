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
    PERMISSIONS_ABUSE(PunishmentCategory.GAME, "permissions_abuse", Material.EXPLOSIVE_MINECART,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    USE_BUG(PunishmentCategory.GAME, "use_bug", Material.REDSTONE_COMPARATOR,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    X_RAY(PunishmentCategory.GAME, "x_ray", Material.DIAMOND_ORE,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("90d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("120d")),
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    TRICHE(PunishmentCategory.GAME, "triche", Material.DIAMOND_SWORD,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("90d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("180d")),
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    GHOST_KILL(PunishmentCategory.GAME, "ghost_kill", Material.HOPPER,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    AFK_KILL(PunishmentCategory.GAME, "afk_kill", Material.BED,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    FREE_KILL(PunishmentCategory.GAME, "free_kill", Material.NETHER_BRICK_ITEM,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("5d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("10d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    FREE_PUNCH(PunishmentCategory.GAME, "free_punch", Material.STICK,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("5d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("10d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    KILL_CAVE(PunishmentCategory.GAME, "kill_cave", Material.DIAMOND_SWORD,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    DISCONNECT(PunishmentCategory.GAME, "disconnect", Material.REDSTONE_COMPARATOR,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    COMBAT_LOG(PunishmentCategory.GAME, "combat_log", Material.WATCH,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    SPEC_HELP(PunishmentCategory.GAME, "spec_help", Material.BOOK,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    RESPECT_RULES(PunishmentCategory.GAME, "respect_rules", Material.COMPASS,
            new QuickPunishment(PunishmentType.WARN),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14"))
    ),
    GROUP_RESPECT(PunishmentCategory.GAME, "group_respect", Material.DIAMOND_CHESTPLATE,
            new QuickPunishment(PunishmentType.WARN),
            new QuickPunishment(PunishmentType.WARN),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d"))
    ),
    RELAIS(PunishmentCategory.GAME, "relais", Material.LEASH,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    REVEAL_ROLE(PunishmentCategory.GAME, "reveal_role", Material.BOOK_AND_QUILL,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("5d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("10d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    INAPPROPRIATE_PSEUDO(PunishmentCategory.GAME, "inappropriate_pseudo", Material.NAME_TAG,
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    INAPPROPRIATE_SKIN(PunishmentCategory.GAME, "inappropriate_skin", Material.LEATHER_CHESTPLATE,
            new QuickPunishment(PunishmentType.BAN, -1)
    ),

    /**
     * Chat punishments
     *
     * @see PunishmentCategory#WRITTEN_CHAT
     */
    ODD_BEHAVIOR_CHAT(PunishmentCategory.WRITTEN_CHAT, "odd_behavior_chat", Material.BOOK_AND_QUILL,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("24h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("48h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("72h"))
    ),
    INSULTS_CHAT(PunishmentCategory.WRITTEN_CHAT, "insults_chat", Material.FLINT_AND_STEEL,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("12h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("24h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("48h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("72h"))
    ),
    SUICIDE_ENCOURAGEMENTS_CHAT(PunishmentCategory.WRITTEN_CHAT, "suicide_encouragements_chat", Material.REDSTONE,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d")),
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    STAFF_INSULTS_CHAT(PunishmentCategory.WRITTEN_CHAT, "staff_insults_chat", Material.BOOK,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("48h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("72h")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
    ),
    PROVOCATION_CHAT(PunishmentCategory.WRITTEN_CHAT, "provocation_chat", Material.PAPER,
            new QuickPunishment(PunishmentType.WARN, 0),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("24h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("48h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("72h"))
    ),
    SPAM_CHAT(PunishmentCategory.WRITTEN_CHAT, "spam_chat", Material.WATER_BUCKET,
            new QuickPunishment(PunishmentType.WARN, 0),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("24h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("48h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("72h"))
    ),
    DISCRIMINATION_CHAT(PunishmentCategory.WRITTEN_CHAT, "discrimination_chat", Material.OBSIDIAN,
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    RACISM_CHAT(PunishmentCategory.WRITTEN_CHAT, "racism_chat", Material.BEDROCK,
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    DOX_CHAT(PunishmentCategory.WRITTEN_CHAT, "dox_chat", Material.NETHER_BRICK_ITEM,
            new QuickPunishment(PunishmentType.BAN, -1)
    ),

    /**
     * Voice Chat punishments
     *
     * @see PunishmentCategory#VOICE
     */
    INSULTS(PunishmentCategory.VOICE, "insults", Material.FLINT_AND_STEEL,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    SUICIDE_ENCOURAGEMENTS(PunishmentCategory.VOICE, "suicide_encouragements", Material.REDSTONE,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d")),
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    STAFF_INSULTS(PunishmentCategory.VOICE, "staff_insults", Material.BOOK,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("5d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("10d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    FLOOD(PunishmentCategory.VOICE, "flood", Material.WATER_BUCKET,
            new QuickPunishment(PunishmentType.WARN, 0),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
    ),
    ABUSIVE_DELINK(PunishmentCategory.VOICE, "abusive_delink", Material.STRING,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("5d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    PROVOCATION(PunishmentCategory.VOICE, "provocation", Material.PAPER,
            new QuickPunishment(PunishmentType.WARN, 0),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    DISCRIMINATION(PunishmentCategory.VOICE, "discrimination", Material.OBSIDIAN,
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    RACISM(PunishmentCategory.VOICE, "racism", Material.BEDROCK,
            new QuickPunishment(PunishmentType.BAN, -1)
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
}
