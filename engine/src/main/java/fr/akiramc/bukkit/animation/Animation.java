package fr.akiramc.bukkit.animation;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@Getter
@AllArgsConstructor
public class Animation {
    private final String name;
    private final double length;
    private final boolean loop;
    private final Map<String, Bone> bones;
}
