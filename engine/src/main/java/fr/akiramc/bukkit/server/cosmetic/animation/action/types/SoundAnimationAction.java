package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import fr.akiramc.bukkit.server.cosmetic.data.SoundData;
import org.bukkit.Location;

public class SoundAnimationAction extends PositionalAnimationAction.PositionalDataAction<SoundData> {

    public static final String TYPE = "sound";

    public SoundAnimationAction() {
        super(SoundData.class);
    }

    public SoundAnimationAction(String id) {
        super(id, SoundData.class);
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
        this.data.play(center);
    }

    @Override
    public SoundAnimationAction setId(String id) {
        return (SoundAnimationAction) super.setId(id);
    }

    @Override
    public SoundAnimationAction setData(SoundData data) {
        return (SoundAnimationAction) super.setData(data);
    }

    @Override
    public SoundAnimationAction setDistance(ArmorStandPosition position, double dist) {
        return (SoundAnimationAction) super.setDistance(position, dist);
    }

    @Override
    public SoundAnimationAction setRelativeAs(boolean relativeAs) {
        return (SoundAnimationAction) super.setRelativeAs(relativeAs);
    }

    @Override
    public String toString() {
        return "SoundAnimationAction{" +
                "data=" + data +
                ", offset=" + offset +
                ", relativeAs=" + relativeAs +
                '}';
    }
}
