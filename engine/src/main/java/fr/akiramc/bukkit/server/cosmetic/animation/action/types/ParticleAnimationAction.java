package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import fr.akiramc.bukkit.server.cosmetic.data.ParticleData;
import org.bukkit.Location;

public class ParticleAnimationAction extends PositionalAnimationAction.PositionalDataAction<ParticleData> {

    public static final String TYPE = "particle";

    public ParticleAnimationAction() {
        super(ParticleData.class);
    }

    public ParticleAnimationAction(String id) {
        super(id, ParticleData.class);
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void apply(AnimationEventContext context) {
        if(this.data == null) return;
        if(context.isIndependent() && this.relativeAs) return;

        Location center = this.position(context);
        this.data.spawn(center);
    }

    @Override
    public ParticleAnimationAction setId(String id) {
        return (ParticleAnimationAction) super.setId(id);
    }

    @Override
    public ParticleAnimationAction setData(ParticleData data) {
        return (ParticleAnimationAction) super.setData(data);
    }

    @Override
    public ParticleAnimationAction setDistance(ArmorStandPosition position, double dist) {
        return (ParticleAnimationAction) super.setDistance(position, dist);
    }

    @Override
    public ParticleAnimationAction setRelativeAs(boolean relativeAs) {
        return (ParticleAnimationAction) super.setRelativeAs(relativeAs);
    }

    @Override
    public String toString() {
        return "ParticleAnimationAction{" +
                "data=" + data +
                ", offset=" + offset +
                ", relativeAs=" + relativeAs +
                '}';
    }

}
