package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import fr.akiramc.bukkit.server.cosmetic.util.data.ParticleData;
import org.bukkit.Location;

public class PlayParticleAction extends PositionalAction {

    private ParticleData particleData;

    public PlayParticleAction() {
        super(AnimationActionType.PLAY_PARTICLE);
    }

    @Override
    public void apply(AnimationEventContext context) {
        if(this.particleData == null) return;
        if(context.isIndepedant() && this.relativeAs) return;

        Location center = this.position(context);
        this.particleData.spawn(center);

    }

    public ParticleData getParticleData() {
        return particleData;
    }

    public PlayParticleAction setParticleData(ParticleData particleData) {
        this.particleData = particleData;
        return this;
    }

    @Override
    public PlayParticleAction setDistance(ArmorStandPosition position, double dist) {
        return (PlayParticleAction) super.setDistance(position, dist);
    }

    @Override
    public PlayParticleAction setRelativeAs(boolean relativeAs) {
        return (PlayParticleAction) super.setRelativeAs(relativeAs);
    }

}
