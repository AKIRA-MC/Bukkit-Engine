package fr.akiramc.bukkit.server.cosmetic.animation;

import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationListener;
import fr.akiramc.bukkit.server.cosmetic.animation.part.AnimationPart;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationCoordinate;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPosition;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Animation implements AnimIdentifiable {

    private String id;
    private AnimationCoordinate offset = new AnimationCoordinate();

    private final List<AnimationPart> partsMoves = new ArrayList<>();
    private final List<AnimationPosition> posMoves = new ArrayList<>();
    private final List<AnimationListener> listeners = new ArrayList<>();

    public Animation() {
    }

    public Animation(String id) {
        this.id = id;
    }

    public Animation registerPartMove(AnimationPart part){
        this.partsMoves.add(part);
        return this;
    }

    public Animation registerPosMove(AnimationPosition pos){
        this.posMoves.add(pos);
        return this;
    }

    public Animation registerListener(AnimationListener listener){
        this.listeners.add(listener);
        return this;
    }

    @Override
    public String getId() {
        return id;
    }

    public Animation setId(String id) {
        this.id = id;
        return this;
    }

    public List<AnimationPart> getPartsMoves() {
        return partsMoves;
    }

    public List<AnimationPosition> getPosMoves() {
        return posMoves;
    }

    public List<AnimationListener> getListeners() {
        return listeners;
    }

    public Animation setOffset(AnimationCoordinate offset) {
        this.offset = offset;
        return this;
    }

    public AnimationCoordinate getOffset() {
        return offset == null ? (offset = new AnimationCoordinate()) : offset;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof Animation animation)) return false;
        return Objects.equals(id, animation.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

}
