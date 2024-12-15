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
public enum  PunishmentTable {

    /**
     * In game punishments
     *
     * @see PunishmentCategory#GAME
     */
    KILL_CAVE(PunishmentCategory.GAME, "kill_cave", Material.DIAMOND_SWORD,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    PERMISSIONS_ABUSE(PunishmentCategory.GAME, "permissions_abuse", Material.EXPLOSIVE_MINECART,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    RELAIS(PunishmentCategory.GAME, "relais", Material.LEASH,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    GROUP_RESPECT(PunishmentCategory.GAME, "group_respect", Material.DIAMOND_CHESTPLATE,
            new QuickPunishment(PunishmentType.WARN),
            new QuickPunishment(PunishmentType.WARN),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d"))
    ),
    X_RAY(PunishmentCategory.GAME, "x_ray", Material.DIAMOND_ORE,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("90d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("180d")),
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    TRICHE(PunishmentCategory.GAME, "triche", Material.DIAMOND_SWORD,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("90d")),
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    RESPECT_RULES(PunishmentCategory.GAME, "respect_rules", Material.COMPASS,
            new QuickPunishment(PunishmentType.WARN),
            new QuickPunishment(PunishmentType.WARN),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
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
    DISCONNECT(PunishmentCategory.GAME, "disconnect", Material.REDSTONE_COMPARATOR,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("2d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d"))
    ),
    INAPPROPRIATE_PSEUDO(PunishmentCategory.GAME, "inappropriate_pseudo", Material.NAME_TAG,
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    INAPPROPRIATE_SKIN(PunishmentCategory.GAME, "inappropriate_skin", Material.LEATHER_CHESTPLATE,
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    SPEC_HELP(PunishmentCategory.GAME, "spec_help", Material.BOOK,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    COMBAT_LOG(PunishmentCategory.GAME, "combat_log", Material.WATCH,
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

    /**
     * Chat punishments
     *
     * @see PunishmentCategory#WRITTEN_CHAT
     */
    HARASSMENT_CHAT(PunishmentCategory.WRITTEN_CHAT, "harassment", Material.PAPER,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3h")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    FLOOD_CHAT(PunishmentCategory.WRITTEN_CHAT, "flood", Material.BUCKET,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("6h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("12h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.MUTE, -1)
    ),
    ADVERTISING_CHAT(PunishmentCategory.WRITTEN_CHAT, "advertising", Material.SIGN,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("7h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("14h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    LINKS_CHAT(PunishmentCategory.WRITTEN_CHAT, "links", Material.FENCE,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("3h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("7h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("14h")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("30d"))
    ),
    PROVOCATION_CHAT(PunishmentCategory.WRITTEN_CHAT, "provocation", Material.FLINT,
            new QuickPunishment(PunishmentType.WARN),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("2d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("3d"))
    ),
    DISCRIMINATION_CHAT(PunishmentCategory.WRITTEN_CHAT, "discrimination", Material.FEATHER,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("30d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("30d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("90d")),
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    INSULTS_CHAT(PunishmentCategory.WRITTEN_CHAT, "insults", Material.BOOK,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("1d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("14d"))
    ),
    STAFF_INSULTS_CHAT(PunishmentCategory.WRITTEN_CHAT, "staff_insults", Material.ENCHANTED_BOOK,
            new QuickPunishment(PunishmentType.MUTE, TimeUtil.getDuration("3d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    SUICIDE_INCITEMENT_CHAT(PunishmentCategory.WRITTEN_CHAT, "suicide_incitement", Material.TNT,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d")),
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    DOXING_CHAT(PunishmentCategory.WRITTEN_CHAT, "doxing", Material.MAP,
            new QuickPunishment(PunishmentType.BAN, -1)
    ),

    /**
     * Voice Chat punishments
     *
     * @see PunishmentCategory#VOICE
     */
    HARASSMENT(PunishmentCategory.VOICE, "harassment", Material.PAPER,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3h")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    ),
    FLOOD(PunishmentCategory.VOICE, "flood", Material.WATER_BUCKET,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("12h")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    DISCRIMINATION(PunishmentCategory.VOICE, "discrimination", Material.FEATHER,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("90d")),
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    RACISM(PunishmentCategory.VOICE, "racism", Material.COAL,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("60d")),
            new QuickPunishment(PunishmentType.BAN, -1)
    ),
    ABUSIVE_BEHAVIOR(PunishmentCategory.VOICE, "abusive_behavior", Material.REDSTONE,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3h")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    PROVOCATION(PunishmentCategory.VOICE, "provocation", Material.FLINT,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("3h")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d"))
    ),
    STAFF_INSULTS(PunishmentCategory.VOICE, "staff_insults", Material.ENCHANTED_BOOK,
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("7d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("14d")),
            new QuickPunishment(PunishmentType.BAN, TimeUtil.getDuration("30d"))
    )
    ;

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
