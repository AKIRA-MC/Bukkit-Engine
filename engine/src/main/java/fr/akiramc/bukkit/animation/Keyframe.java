package fr.akiramc.bukkit.animation;

import lombok.Getter;

@Getter
public class Keyframe {
    private final double time;
    private final String x;
    private final String y;
    private final String z;
    private final InterpolationType interpolation;

    public Keyframe(double time, String x, String y, String z, InterpolationType interpolation) {
        this.time = time;
        this.x = x;
        this.y = y;
        this.z = z;
        this.interpolation = interpolation;
    }
}