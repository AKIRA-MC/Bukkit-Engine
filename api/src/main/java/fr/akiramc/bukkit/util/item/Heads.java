package fr.akiramc.bukkit.util.item;

import fr.akiramc.bukkit.BukkitAPI;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public enum Heads {
    NEXT_PAGE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzg2MTg1YjFkNTE" +
            "5YWRlNTg1ZjE4NGMzNGYzZjNlMjBiYjY0MWRlYjg3OWU4MTM3OGU0ZWFmMjA5Mjg3In19fQ==",
            new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 5)),
    PREVIOUS_PAGE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYWQ3M2NmNjZk" +
            "MzFiODNjZDhiODY0NGMxNTk1OGMxYjczYzhkOTczMjNiODAxMTcwYzFkODg2NGJiNmE4NDZkIn19fQ==",
            new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 14)),
    BALLOON_BLUE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjg2OGU2YTVjNG" +
            "E0NDVkNjBhMzA1MGI1YmVjMWQzN2FmMWIyNTk0Mzc0NWQyZDQ3OTgwMGM4NDM2NDg4MDY1YSJ9fX0=",
            new ItemStack(Material.INK_SACK, 1, (short) 12)),
    BALLOON_RED("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTJkZDExZGEwNDI1" +
            "MmY3NmI2OTM0YmMyNjYxMmY1NGYyNjRmMzBlZWQ3NGRmODk5NDEyMDllMTkxYmViYzBhMiJ9fX0=",
            new ItemStack(Material.INK_SACK, 1, (short) 1)),
    BALLOON_ORANGE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTdmMzgxYTIwY" +
            "TljNjQwNDI4MDc3MDcwY2M3YmQ5NWQ2ODg1OTJkMTEwNGNjYmNkNzEzNjQ5YTQ5ZTQxZWJmYiJ9fX0=",
            new ItemStack(Material.INK_SACK, 1, (short) 14)),
    BALLOON_GREEN("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTkwNzkzZjU2Nj" +
            "E2ZjEwMTUwMmRlMWQzNGViMjU0NGY2MDdkOTg5MDBlMzY5OTM2OTI5NTMxOWU2MzBkY2Y2ZCJ9fX0=",
            new ItemStack(Material.INK_SACK, 1, (short) 2)),
    COAL_CHEST("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzY1OGNjYzczNDU1NT" +
            "llOTMyMWY0OWVlMWFmNjc1MjJlNzA4ZGNhODkzMmIwYTcyMWNjMzQxMzA3MzFlYjU5OCJ9fX0=",
            new ItemStack(Material.CHEST)),
    CHEST("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzM5MGVlZGUzODFiYjg0NDd" +
            "mN2Q3MmUxNWI1NjM0NzY4M2UwMmMxN2M5YjhmYzZiZWNkNzI2ZjBhNTJjN2ZjMSJ9fX0=",
            new ItemStack(Material.CHEST)),
    CHEST_MINECART("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNlZDM0MjExZm" +
            "VkNDAxMGE4Yzg1NzI0YTI3ZmE1ZmIyMDVkNjc2ODRiM2RhNTE3YjY4MjEyNzljNmI2NWQzZiJ9fX0=",
            new ItemStack(Material.STORAGE_MINECART)),
    COMMAND_BLOCK("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDBkNWE0ZWJhMTQ" +
            "wY2JiMzRkNDVlNDBkNjJkZDNmN2U2NTg0YjJhYjBiNDE1NWEwYmNjNjAzZDVkNzUwZjc5MyJ9fX0=",
            new ItemStack(Material.COMMAND)),
    COMMAND_BLOCK_GREEN("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDM2NmU2MT" +
            "Q3MmUyNjliZDI5NGExY2YwY2I5ZDg3ZTI3M2Q5NTcxNTFiOThjMjQ2ODI3YmRjZjg3NTZlMWNmYiJ9fX0=",
            new ItemStack(Material.COMMAND)),
    SPECIAL_CHEST("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2UyZWI0NzUxZTNjNT" +
            "BkNTBmZjE2MzUyNTc2NjYzZDhmZWRmZTNlMDRiMmYwYjhhMmFhODAzYjQxOTM2M2NhMSJ9fX0=",
            new ItemStack(Material.ENDER_CHEST)),
    LANTERN("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTYyZGRiZWM4ZmE5ZDMyM" +
            "jhjOTBjZjg3ZTRlN2JjMGE4ZWUyYmNmOGIxYzc3ODk2ZWI5N2YzODMwYTVkNmUifX19",
            new ItemStack(Material.INK_SACK, 1, (short) 12)),
    GEMSTONE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzRiZDkxODZmMDI1NWY0N" +
            "zg4NWVmZTFkN2UxYzdmMTI2MTg4ODUxMGU4ZDE4N2Q3ZmM0NWNkNzU1ODM5YjdkIn19fQ==",
            new ItemStack(Material.EMERALD)),
    LANTERN_YELLOW("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTg0ZjNmODhjZjQ" +
            "yYzJjNjc4NjE0MjUxYTZiN2MwOTRhZDQ4ZWEyMmExZGM2Y2I1NDk1MzgzMjhmODI0YjFiOSJ9fX0=",
            new ItemStack(Material.INK_SACK, 1, (short) 11)),
    SOON("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjcwNWZkOTRhMGM0MzE5MjdmYj" +
            "RlNjM5YjBmY2ZiNDk3MTdlNDEyMjg1YTAyYjQzOWUwMTEyZGEyMmIyZTJlYyJ9fX0=",
            new ItemStack(Material.INK_SACK, 1, (short) 8)),
    DICE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGYxYWVhMDQ3YmNmYzExNzkzO" +
            "ThhYTQ2MDIwNTM5N2RiMDI0NmEyZmM0N2QwMzVlMGU2ZTk3OTIzZmIzY2IxMiJ9fX0=",
            new ItemStack(Material.NETHER_STAR)),
    SETTINGS("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmZmMTczM2JmNGU4ZWU4M" +
            "TA1ZjYwMmQ0NzY3MjU1ODBkOTM1MTI3ZDk4ZjMwYmQyNjQzYzY2ZWM4MjA0NjE5ZiJ9fX0=",
            new ItemStack(Material.NETHER_STAR)),
    LUCKY("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYWM0OTcwZWE5MWFiMDZlY2U1" +
            "OWQ0NWZjZTc2MDRkMjU1NDMxZjJlMDNhNzM3YjIyNjA4MmM0Y2NlMWFjYTFjNCJ9fX0=",
            new ItemStack(Material.GOLD_NUGGET)),
    LANTERN_2("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODdjZjIxY2NiMjFlMmQyOW" +
            "M4MWNjMTVmZThkM2IzZWY5NzFkMTgyZDMyMjRhMjEyOTY0ZGRkYjM2Y2Y0In19fQ==",
            new ItemStack(Material.INK_SACK, 1, (short) 6)),

    RED_MINUS("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGU0YjhiOGQyMzYyYzg2NG" +
            "UwNjIzMDE0ODdkOTRkMzI3MmE2YjU3MGFmYmY4MGMyYzViMTQ4Yzk1NDU3OWQ0NiJ9fX0=",
            new ItemStack(Material.REDSTONE_BLOCK)),
    GREEN_PLUS("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWZmMzE0MzFkNjQ1ODdmZj" +
            "ZlZjk4YzA2NzU4MTA2ODFmOGMxM2JmOTZmNTFkOWNiMDdlZDc4NTJiMmZmZDEifX19",
            new ItemStack(Material.EMERALD_BLOCK)),

    BLUE_ARROW("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTE3ZjM2NjZkM2NlZGZhZT" +
            "U3Nzc4Yzc4MjMwZDQ4MGM3MTlmZDVmNjVmZmEyYWQzMjU1Mzg1ZTQzM2I4NmUifX19",
            new ItemStack(Material.GLOWSTONE_DUST)),
    ORANGE_ARROW("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNmU4YzNjZTJhZWU2Y2Yy" +
            "ZmFhZGU3ZGIzN2JiYWU3M2EzNjYyN2FjMTQ3M2ZlZjc1YjQxMGEwYWY5NzY1OWYifX19",
            new ItemStack(Material.REDSTONE)),

    RED_FORWARD("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYW" +
            "JhZTg5ZTkyYWMzNjI2MzViYTNlOWZiN2MxMmI3ZGRkOWIzOGFkYjExZGY4YWExYWZmM2U1MWFjNDI4YTQifX19",
            new ItemStack(Material.INK_SACK, 1, (short) 1)),

    LIME_PLUS("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjA" +
            "1NmJjMTI0NGZjZmY5OTM0NGYxMmFiYTQyYWMyM2ZlZTZlZjZlMzM1MWQyN2QyNzNjMTU3MjUzMWYifX19",
            new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 5)),
    UHC("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGFiZDcwM2U1Yj" +
            "hjODhkNGIxZmNmYTk0YTkzNmEwZDZhNGY2YWJhNDQ1Njk2NjNkMzM5MWQ0ODgzMjIzYzUifX19",
            new ItemStack(Material.GOLDEN_APPLE)),
    IRON_ORE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzA2Y2U2MD" +
            "Q4ZGNjOGFiNzRlMWJjZGUyOWNlOWVlNjcwOGU2MGQ2M2JlMGE5NTY4ZTBhNDMyZjE1YjM2NDMzYiJ9fX0=",
            new ItemStack(Material.IRON_ORE)),
    GOLD_ORE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDAxZDZkMz" +
            "liZTNmYjUyODJlNGQxN2I0NTE2YzMyYzU3MzJjMjI0ZDYzOGJmZmQwN2VmMjJjY2JlYzlmM2FkZiJ9fX0=",
            new ItemStack(Material.GOLD_ORE)),
    DIAMOND_ORE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjUzMGQ" +
            "5YjAwZDA3NjEyNWRmOWE1YjE3ZjQzNjcwOTg0NDQyY2U1NzM5ZGViZGJkM2M1MzA0MDkyNjA1MmNhNiJ9fX0=",
            new ItemStack(Material.DIAMOND_ORE)),
    VALIDATE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDk5ODBjM" +
            "WQyMTE4MDlhOWI2NTY1MDg4ZjU2YTM4ZjJlZjQ5MTE1YzEwNTRmYTY2MjQ1MTIyZTllZWVkZWNjMiJ9fX0=",
            new ItemStack(Material.INK_SACK, 1, (short) 10)),
    STONE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjIwMjVjMjdiZ" +
            "DFlNTdmMzI1ZGQwNDFmMDM3OGFkYWZiNDIzNGIzZWI4OTlkZWNiYWFkM2MyOTYzOWE1NzllOCJ9fX0=",
            new ItemStack(Material.STONE)),
    OAK_WOOD_O("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDExZGUx" +
            "Y2FkYjJhZGU2MTE0OWU1ZGVkMWJkODg1ZWRmMGRmNjI1OTI1NWIzM2I1ODdhOTZmOTgzYjJhMSJ9fX0=",
            new ItemStack(Material.WOOD, 1, (short) 0)),
    OAK_WOOD_X("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWE2Nzg3" +
            "YmEzMjU2NGU3YzJmM2EwY2U2NDQ5OGVjYmIyM2I4OTg0NWU1YTY2YjVjZWM3NzM2ZjcyOWVkMzcifX19",
            new ItemStack(Material.WOOD, 1, (short) 1)),
    QUARTZ_X("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzkxZDZlZGE4" +
            "M2VkMmMyNGRjZGNjYjFlMzNkZjM2OTRlZWUzOTdhNTcwMTIyNTViZmM1NmEzYzI0NGJjYzQ3NCJ9fX0=",
            new ItemStack(Material.QUARTZ_BLOCK, 1, (short) 1)),

    LIME_DYE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGIzYmNjMWE2Nj" +
            "hmYjMzOTc1MDczNTk2NzQxMjhhNDJjMjZmMzQ0OTc0MTg5ZWMzMjJhMzNkMTMxNjg0MjhlYSJ9fX0=",
            new ItemStack(Material.STAINED_CLAY, 1, (short) 5)),
    ORANGE_DYE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2U0MjNlODM2" +
            "OGMyNTYwZTJmMDVkOTVkMzY5MzgxZWYxZmE0MGI4NTQ2ODc4MWYyMTlkZGVjZWNkZDcwZjRkZSJ9fX0=",
            new ItemStack(Material.STAINED_CLAY, 1, (short) 1)),
    PINK_DYE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmI1YWQ4ZWFkNj" +
            "BjYTg5NWMwZDcwNmNmM2FkMzgxYmUwNTQwZjI4YzUyOTRkMmI2ZTE0NTY3NWM5NjMzMjVjZiJ9fX0=",
            new ItemStack(Material.STAINED_CLAY, 1, (short) 10)),
    RED_DYE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTVkNTNlZjQyOGI" +
            "zNjlmZDVjY2U5NGNlMjA1ZDBkMmQ3YjA5NWZhZDY3NmE5YjM4Mzk3MWVlMTA0OWUzNjdhZCJ9fX0=",
            new ItemStack(Material.STAINED_CLAY, 1, (short) 14)),
    GRAY_DYE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmMzOTA4ZDI5Zj" +
            "IyMmM1NTllYTc2ZGJhN2M2MzE1YWFmMGQxYzQ0YTQ5Y2JhZWY3ZjEwZmYyNmZmOGM4NjJmOCJ9fX0=",
            new ItemStack(Material.STAINED_CLAY, 1, (short) 9)),
    CYAN_DYE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGU3M2E4Njc1ZW" +
            "MxYmUxM2IxOTMyNjI3NTMzMjEyYjFkZWQyYjE3NzNlNTRiMDZlYTQ4OWEzNWQ5NzQ0ZDYxNSJ9fX0=",
            new ItemStack(Material.STAINED_CLAY, 1, (short) 11)),

    SERVER("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTgyMDg2ZDE1NDVhZTg4" +
            "OGFhNzY2ZjhlZDljNjZlNDc1NWI0MmVkM2E3YmU0ZTBjZmEwNjhkN2Y2NzZkNmRmIn19fQ==",
            new ItemStack(Material.COMMAND_MINECART)),

    CROWN("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjJmYWYyYWU0NWViM2JiYz" +
            "QxMDU3MjlkYTE5YjViM2UyZjExMTU5ZGMwZTU3ZDlhMTJmZjk1MzcxYmExODNjZiJ9fX0=",
            new ItemStack(Material.GOLD_HELMET)),
    TROPHY("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTM0YTU5MmE3OTM5N2E4Z" +
            "GYzOTk3YzQzMDkxNjk0ZmMyZmI3NmM4ODNhNzZjY2U4OWYwMjI3ZTVjOWYxZGZlIn19fQ==",
            new ItemStack(Material.GOLD_CHESTPLATE)),

    TANJIRO("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmM3ZjVjMDE5ZDYyZjE1M" +
            "TViMGVjYzUzYTYzYWNiYzcyNTE5OWJkYzRkZTkzMzM4YTIyNDI0OWZmYzBmYzIyNCJ9fX0=",
            new ItemStack(Material.DIAMOND_SWORD)),

    GOLD_CHEST("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODQ0NDk4YTBmZTI3O" +
            "Dk1NmUzZDA0MTM1ZWY0YjEzNDNkMDU0OGE3ZTIwOGM2MWIxZmI2ZjNiNGRiYzI0MGRhOCJ9fX0=",
            new ItemStack(Material.GOLD_INGOT)),

    GOJO("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDNiZmRiNjI0ZDYwMWQwYmZhN" +
            "DZiNDQyZDAzNjkzNGY4NDM3NDRmYmZkZjg1NjNhNzE3MTY1Zjc0ODc1Y2JlMiJ9fX0=",
            new ItemStack(Material.WATCH)),
    SUKUNA("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmUyYWIzZmM5Mjc4NTQ4MTc" +
            "4NTUxOWVlYjJkYmViZDI3OGRhNmYxNzVmNGQyYzg4NWUyZDRhNWNkZWRiNDkwMyJ9fX0=",
            new ItemStack(Material.WATCH)),
    INFO("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDAxYWZlOTczYzU0ODJmZGM3M" +
            "WU2YWExMDY5ODgzM2M3OWM0MzdmMjEzMDhlYTlhMWEwOTU3NDZlYzI3NGEwZiJ9fX0=",
            new ItemStack(Material.PAINTING)),
    YUJI("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGY2NmE5NTFkMDY5Y2Q2ZjM0M" +
            "jMyNjA2NmVkMDI1OWI4Y2ExY2VhZWVlMTdhNDk3YWFlYzQzNTI0YjI2YjVlYSJ9fX0=",
            new ItemStack(Material.DIAMOND_SWORD)),

    LIME_ARROW_LEFT("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjUzNDc0MjNlZTU1Z" +
            "GFhNzkyMzY2OGZjYTg1ODE5ODVmZjUzODlhNDU0MzUzMjFlZmFkNTM3YWYyM2QifX19",
            new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 14)),
    RED_ARROW_RIGHT("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmNmZTg4NDVhOGQ1Z" +
            "TYzNWZiODc3MjhjY2M5Mzg5NWQ0MmI0ZmMyZTZhNTNmMWJhNzhjODQ1MjI1ODIyIn19fQ==",
            new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 5)),

    BLUE_ORNAMENT("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGFmMWJi" +
            "Y2ZmMDJjYzZlZjY1ZTI0OGEwNDI0YzUxZDMzNDg5MDNkNzk3N2JiOGFkMzVkOTQyNzU3Y2Q1YzdiZiJ9fX0=",
            new ItemStack(Material.INK_SACK, 1, (short) 4)),
    RED_ORNAMENT("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWVhNmFmN" +
            "zBlZWVjNmZiMTkwMjJjODFlNTZmZjcyYmNjNWY4ZjBmM2UwODcyMWEyM2UzMGRkMWMxZjllMGNmMiJ9fX0=",
            new ItemStack(Material.INK_SACK, 1, (short) 1)),

    REDSTONE_BLUE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDU5ZTNkYmZjMWQx" +
            "ZWE5NTMzMDExYTBlMGE0YTVmMTgyN2ZjNmJlY2Q3ZjJkOGM4MmI2M2JhN2VjYjgxNDkwMSJ9fX0=",
            new ItemStack(Material.ENDER_PORTAL_FRAME)),
    REDSTONE_PURPLE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzM4NmI0NDhjYmU" +
            "5ZjFkNDE2ZGM1N2Y5YTMwODg1MDg5ODE1YzFmNjcxOGE2NzI1YjkyMTU0MzBjMjIzZWE5ZiJ9fX0=",
            new ItemStack(Material.ENDER_PORTAL_FRAME)),
    LUFFY("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDgwMjY3NWQ5MjVmY2MyMDUwMz" +
            "k3NDMzYzYxMTg4NTkxY2Y3MWIwYTY4ZTJjNWY5ZjQxYzNmNGU5Mjg3NWZlNCJ9fX0=",
            new ItemStack(Material.ITEM_FRAME)),
    KILLUA("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDMwZjQzNWVjYzA5ZDZhNTkwZT" +
            "UyNjFhMzQ0NzZiNGVmNzAyZDlhZGU4NzRmZDViYjNlNDE1Mzc1YzhiMWYyMyJ9fX0=", new ItemStack(Material.ITEM_FRAME)),
    SHANKS("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZWM3NTU1N2RjMzUwYjE4NjkxMjI" +
            "xMDZlMDk2NmZmYTg3MmFhM2I1MWIzZWYzMTU4MjRiNzNhNjZiYmFlNzFjNiJ9fX0=", new ItemStack(Material.ITEM_FRAME)),
    TARGET("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODZmY2FlZmExOTY2OWQ4YmUwMmN" +
            "mNWJhOWE3ZjJjZjZkMjdlNjM2NDEwNDk2ZmZjZmE2MmIwM2RjZWI5ZDM3OCJ9fX0=",
            new ItemStack(Material.NAME_TAG)),
    DEKU("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzljYmVkYTExMmVhODY1ZTdjN2JhM" +
            "jkzMTQ1YTVkNmY3N2EyN2E4YTFjMDY0ZmFmNzAwOWQzZDAyNGE2ZDFiOCJ9fX0=",
            new ItemStack(Material.NETHER_STAR)),
    WORLD_2("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzY5MTk2YjMzMGM2Yjg5NjJmMj" +
            "NhZDU2MjdmYjZlY2NlNDcyZWFmNWM5ZDQ0Zjc5MWY2NzA5YzdkMGY0ZGVjZSJ9fX0=",
            new ItemStack(Material.SLIME_BALL)),

    HOUSE_TOY("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2Y3Y2RlZWZjNmQzN2ZlY2Fi" +
            "Njc2YzU4NGJmNjIwODMyYWFhYzg1Mzc1ZTlmY2JmZjI3MzcyNDkyZDY5ZiJ9fX0=", new ItemStack(Material.INK_SACK, 1, (short) 6)),

    FRANCE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjkwMzM0OWZhNDViZGQ4NzEyNmQ5" +
            "Y2QzYzZjMGFiYmE3ZGJkNmY1NmZiOGQ3ODcwMTg3M2ExZTdjOGVlMzNjZiJ9fX0=",
            new ItemStack(Material.IRON_INGOT)),
    USA("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNhYzk3NzRkYTEyMTcyNDg1MzJjZTE0N" +
            "2Y3ODMxZjY3YTEyZmRjY2ExY2YwY2I0YjM4NDhkZTZiYzk0YjQifX19",
            new ItemStack(Material.GOLD_INGOT)),
    GERMANY("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWU3ODk5YjQ4MDY4NTg2OTdlMjgzZj" +
            "A4NGQ5MTczZmU0ODc4ODY0NTM3NzQ2MjZiMjRiZDhjZmVjYzc3YjNmIn19fQ==",
            new ItemStack(Material.DIAMOND)),

    EARTH("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjE1MWNmZmRhZjMwMzY3MzUzMWE3NjUxYj" +
            "M2NjM3Y2FkOTEyYmE0ODU2NDMxNThlNTQ4ZDU5YjJlYWQ1MDExIn19fQ==",
            new ItemStack(Material.NOTE_BLOCK)),

    MUMBLE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmYzYjFiNjQ0YmZhYmY4ZW" +
            "NlMzhmNjUwNTEzNmQ1NDgyNDllMmE3Yjc0ODlkY2U3YTk4YTgxYWQ4NjI5OWQ3OCJ9fX0=", new ItemStack(Material.JUKEBOX)),

    FIRE_CHARGE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWMyZTlkODM5NWNhY2Q5OTIyOD" +
            "Y5YzE1MzczY2Y3Y2IxNmRhMGE1Y2U1ZjNjNjMyYjE5Y2ViMzkyOWM5YTExIn19fQ==", new ItemStack(Material.FIREBALL)),
    MUZAN("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTU3YmJlMjczODNhMzNjMmZmM2IzYjAw" +
            "ZjQ2MzQ2ZmNjZWM4Zjg0YmE2NDExNGZjN2E3ODAyNTUzN2Q3OGNlMSJ9fX0=", new ItemStack(Material.DIAMOND_SWORD)),

    RYUK("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2RjNj" +
            "cwYzc1ZjkzYWZiYmFiOWQ5YTJhZmUxYzNmNjE3ZTkyMTJkMzRlZTcwNDZjZmUyNjczN2VlYjQ4ZTBiMSJ9fX0=", new ItemStack(Material.COAL, 1, (byte) 1)),

    MOLE("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjhkMmYwYjQyNzMxMjk5ZWU4OTEwMWIz" +
            "ZGFiNzQzOGJiNzBmNGU5MWUwZDg4N2EzMDMzYjNiMDg5YjU4Zjc4NSJ9fX0=", new ItemStack(Material.COAL, 1, (byte) 1)),

    COINS("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmU" +
            "vODRiMzI3MTBjZWE1NjA4NTRlM2ZhYzE5MmYyMGE2MzNmNzI5YWZhMDJkZTRiMDc1ZmVmYjY4MGIzMDE2NThlMCJ9fX0=", new ItemStack(Material.GOLD_BLOCK));

    private final String base;
    private final ItemStack fallback;

    Heads(String base, ItemStack fallback) {
        this.base = base;
        this.fallback = fallback;
    }

    public String getBase() {
        return base;
    }

    public ItemStack getFallback() {
        return fallback;
    }

    public ItemStack createItemStack(@Nullable Player player) {
        return BukkitAPI.getSafeHead(this, player);
    }

    public static Heads fromName(String name) {
        for (Heads head : values()) {
            if (head.name().replace("_", " ").equalsIgnoreCase(name)) {
                return head;
            }
        }
        return null;
    }
}
