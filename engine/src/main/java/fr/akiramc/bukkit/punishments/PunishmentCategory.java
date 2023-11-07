package fr.akiramc.bukkit.punishments;

import fr.akiramc.shared.rank.RankWeight;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
@RequiredArgsConstructor
public enum PunishmentCategory {
    GAME("En Jeu", new ItemStack(Material.BOAT), RankWeight.MOD),
    WRITTEN_CHAT("Ecrit", new ItemStack(Material.BOOK_AND_QUILL), RankWeight.MOD_TEST),
    VOICE("Vocal", new ItemStack(Material.RECORD_3), RankWeight.MOD),

    ;

    private final String name;
    private final ItemStack displayItem;
    private final int requiredRank;
}
