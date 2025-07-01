package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import fr.akiramc.bukkit.server.cosmetic.util.data.SoundData;
import org.bukkit.Location;

public class PlaySoundAction extends PositionalAction {

    private SoundData soundData;

    public PlaySoundAction() {
        super(AnimationActionType.PLAY_SOUND);
    }

    @Override
    public void apply(AnimationEventContext context) {
        if(this.soundData == null) return;
        if(context.isIndepedant() && this.relativeAs) return;

        Location center = this.position(context);
        this.soundData.play(center);
    }

    public PlaySoundAction setSoundData(SoundData soundData) {
        this.soundData = soundData;
        return this;
    }

    public SoundData getSoundData() {
        return soundData;
    }

    @Override
    public PlaySoundAction setDistance(ArmorStandPosition position, double dist) {
        return (PlaySoundAction) super.setDistance(position, dist);
    }

    @Override
    public PlaySoundAction setRelativeAs(boolean relativeAs) {
        return (PlaySoundAction) super.setRelativeAs(relativeAs);
    }

}
