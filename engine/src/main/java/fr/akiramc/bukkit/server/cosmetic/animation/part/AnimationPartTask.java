package fr.akiramc.bukkit.server.cosmetic.animation.part;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimationPhase;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationTask;
import org.bukkit.util.Vector;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class AnimationPartTask implements AnimationTask {

    private final AnimationHolder holder;
    private final AnimationPart phase;

    private final ArmorStandPart part;
    private final Vector separator;
    private final Vector target;

    private Vector current;

    public AnimationPartTask(AnimationHolder holder, Vector current, AnimationPart phase, ArmorStandPart part) {
        this.holder = holder;
        this.phase = phase;
        this.part = part;

        this.current = current;
        //Bukkit.broadcastMessage("Normally current is " + current);

        AnimationPart.AnimationPartInfo move = phase.getMove(this.part);
        this.target = move.getTarget();

        this.separator = new Vector(
                (target.getX() - this.current.getX()) / move.getDelay(),
                (target.getY() - this.current.getY()) / move.getDelay(),
                (target.getZ() - this.current.getZ()) / move.getDelay()
        );

    }

    @Override
    public AnimationPhase getPhase() {
        return this.phase;
    }

    @Override
    public boolean isFinished() {
        return round(current.getX()) == round(target.getX()) && round(current.getY()) == round(target.getY()) && round(current.getZ()) == round(target.getZ());
    }

    @Override
    public void tick() {

        Vector next = new Vector(current.getX() + separator.getX(), current.getY() + separator.getY(), current.getZ() + separator.getZ());
        holder.setVector(part, next);

        this.current = next;
    }

    private static double round(double value){
        BigDecimal decimal = new BigDecimal(value);
        decimal = decimal.setScale(2, RoundingMode.HALF_DOWN);
        return decimal.doubleValue();
    }

}
