package fr.akiramc.bukkit.animation;

import fr.akiramc.bukkit.util.animation.AnimationUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
@AllArgsConstructor
public class BodyPart {
    private final Map<Double, Keyframe> position = new HashMap<>();
    private final Map<Double, Keyframe> rotation = new HashMap<>();

    public double calculateOffsetX(double time, Map<Double, Keyframe> keyframes) {
        return calculateOffset(time, keyframes, "x");
    }

    public double calculateOffsetY(double time, Map<Double, Keyframe> keyframes) {
        return calculateOffset(time, keyframes, "y");
    }

    public double calculateOffsetZ(double time, Map<Double, Keyframe> keyframes) {
        return calculateOffset(time, keyframes, "z");
    }

    private double calculateOffset(double time, Map<Double, Keyframe> keyframes, String coordinate) {
        Keyframe previous = null;
        Keyframe next = null;

        for (Map.Entry<Double, Keyframe> entry : keyframes.entrySet()) {
            double keyframeTime = entry.getKey();
            if (keyframeTime <= time) {
                previous = entry.getValue();
            }
            if (keyframeTime > time) {
                next = entry.getValue();
                break;
            }
        }

        if (previous != null && next != null) {
            double startValue = AnimationUtils.parseDouble(getExpression(previous, coordinate)).apply(time);
            double endValue = AnimationUtils.parseDouble(getExpression(next, coordinate)).apply(time);

            return previous.getInterpolation().interpolate(
                    time,
                    previous.getTime(),
                    next.getTime(),
                    startValue,
                    endValue
            );
        } else if(previous != null) {
            return AnimationUtils.parseDouble(getExpression(previous, coordinate)).apply(time);
        }

        return 0;
    }

    private String getExpression(Keyframe keyframe, String coordinate) {
        return switch (coordinate) {
            case "x" -> keyframe.getX();
            case "y" -> keyframe.getY();
            case "z" -> keyframe.getZ();
            default -> "";
        };
    }
}