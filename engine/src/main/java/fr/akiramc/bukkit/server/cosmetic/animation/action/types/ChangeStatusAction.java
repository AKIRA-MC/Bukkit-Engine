package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.part.ArmorStandPart;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationCoordinate;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import org.bukkit.Location;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;

public class ChangeStatusAction extends AnimationAction {

    private boolean arms;
    private boolean small;
    private boolean basePlate;
    private boolean invisible;

    private final Map<ArmorStandPart, Vector> parts = new HashMap<>();
    private AnimationCoordinate offset = new AnimationCoordinate();

    public ChangeStatusAction() {
        super(AnimationActionType.CHANGE_STATUS);
    }

    @Override
    public void apply(AnimationEventContext context) {
        if(context.isIndepedant()) return;

        AnimationHolder holder = context.holder();

        holder.setArms(this.arms);
        holder.setSmall(this.small);
        holder.setVisible(!this.invisible);
        holder.setBasePlate(this.basePlate);

        for (Map.Entry<ArmorStandPart, Vector> entry : this.parts.entrySet())
            holder.setVector(entry.getKey(), entry.getValue());

        Location center = context.center();
        center = this.offset.apply(center);
        holder.teleport(center);

        holder.updateMetaData();
    }

    public boolean isArms() {
        return arms;
    }

    public ChangeStatusAction setArms(boolean arms) {
        this.arms = arms;
        return this;
    }

    public boolean isSmall() {
        return small;
    }

    public ChangeStatusAction setSmall(boolean small) {
        this.small = small;
        return this;
    }

    public boolean isBasePlate() {
        return basePlate;
    }

    public ChangeStatusAction setBasePlate(boolean basePlate) {
        this.basePlate = basePlate;
        return this;
    }

    public boolean isInvisible() {
        return invisible;
    }

    public ChangeStatusAction setInvisible(boolean invisible) {
        this.invisible = invisible;
        return this;
    }

    public ChangeStatusAction setPart(ArmorStandPart part, Vector data){
        this.parts.put(part, data);
        return this;
    }

    public Vector getPart(ArmorStandPart part){
        return this.parts.getOrDefault(part, new Vector());
    }

    public Map<ArmorStandPart, Vector> getParts(){
        return this.parts;
    }

    public ChangeStatusAction setDistance(ArmorStandPosition position, double dist){
        this.offset.setDistance(position, dist);
        return this;
    }

    public double getDistance(ArmorStandPosition position){
        return this.offset.getDistance(position);
    }

}
