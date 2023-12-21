package fr.akiramc.bukkit.player.disguise;

import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.shared.rank.Rank;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class Disguise {
    private final UUID user;
    private final UUID uuid;
    private String displayName;
    private Skin skin;
    private Rank rank;
}
