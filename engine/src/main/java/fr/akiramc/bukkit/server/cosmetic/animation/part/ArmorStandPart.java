package fr.akiramc.bukkit.server.cosmetic.animation.part;

import org.bukkit.entity.ArmorStand;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

import java.util.function.BiConsumer;
import java.util.function.Function;

public enum ArmorStandPart {

    HEAD(as -> ArmorStandPart.eulerToVector(as.getHeadPose()), (as, v) -> as.setHeadPose(ArmorStandPart.toEuAngle(v))),
    BODY(as -> ArmorStandPart.eulerToVector(as.getBodyPose()), (as, v) -> as.setBodyPose(ArmorStandPart.toEuAngle(v))),
    LEFT_ARM(as -> ArmorStandPart.eulerToVector(as.getLeftArmPose()), (as, v) -> as.setLeftArmPose(ArmorStandPart.toEuAngle(v))),
    RIGHT_ARM(as -> ArmorStandPart.eulerToVector(as.getRightArmPose()), (as, v) -> as.setRightArmPose(ArmorStandPart.toEuAngle(v))),
    LEFT_LEG(as -> ArmorStandPart.eulerToVector(as.getLeftLegPose()), (as, v) -> as.setLeftLegPose(ArmorStandPart.toEuAngle(v))),
    RIGHT_LEG(as -> ArmorStandPart.eulerToVector(as.getRightLegPose()), (as, v) -> as.setRightLegPose(ArmorStandPart.toEuAngle(v)));

    private final Function<ArmorStand, Vector> getter;
    private final BiConsumer<ArmorStand, Vector> setter;

    ArmorStandPart(Function<ArmorStand, Vector> getter, BiConsumer<ArmorStand, Vector> setter) {
        this.getter = getter;
        this.setter = setter;
    }

    private static Vector eulerToVector(EulerAngle angle) {
        return new Vector(Math.toDegrees(angle.getX()), Math.toDegrees(angle.getY()), Math.toDegrees(angle.getZ()));
    }

    private static EulerAngle toEuAngle(Vector vector) {
        return new EulerAngle(Math.toRadians(vector.getX()), Math.toRadians(vector.getY()), Math.toRadians(vector.getZ()));
    }

    public Vector getVector(ArmorStand armorStand){
        return this.getter.apply(armorStand);
    }

    public void setVector(ArmorStand armorStand, Vector Vector){
        this.setter.accept(armorStand, Vector);
    }

}
