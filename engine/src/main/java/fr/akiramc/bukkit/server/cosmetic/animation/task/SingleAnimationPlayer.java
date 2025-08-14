package fr.akiramc.bukkit.server.cosmetic.animation.task;

import fr.akiramc.bukkit.server.cosmetic.animation.Animation;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolderFactory;
import fr.akiramc.bukkit.server.cosmetic.animation.part.AnimationPart;
import fr.akiramc.bukkit.server.cosmetic.animation.part.AnimationPartTaskManager;
import fr.akiramc.bukkit.server.cosmetic.animation.part.ArmorStandPart;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPosition;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPositionTaskManager;
import fr.akiramc.bukkit.server.cosmetic.animation.position.freeze.AnimationPositionFreezeTaskManager;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

public class SingleAnimationPlayer implements Runnable {

    private final AnimationPlayer player;
    private final Animation animation;

    private final AnimationHolder holder;
    private final Collection<AnimationTypeManager<?>> managers = new ArrayList<>(3);

    private final Supplier<Location> centerProvider;

    public SingleAnimationPlayer(AnimationPlayer player, AnimationHolder holder, Animation animation, Supplier<Location> centerProvider) {
        this(player, holder, null, animation, centerProvider);
    }

    public SingleAnimationPlayer(AnimationPlayer player, AnimationHolderFactory holderFactory, Animation animation, Supplier<Location> centerProvider) {
        this(player, null, holderFactory, animation, centerProvider);
    }

    private SingleAnimationPlayer(AnimationPlayer player, AnimationHolder holder, AnimationHolderFactory holderFactory, Animation animation, Supplier<Location> centerProvider) {
        this.player = player;
        this.animation = animation;
        this.centerProvider = centerProvider;

        if(holder == null && holderFactory == null)
            throw new IllegalArgumentException("Holder and holder factory must be provided to be able to create holder");

        Location center = centerProvider.get();
        if(holder == null) {
            this.holder = holderFactory.createAnimationHolder(center);
        } else {
            this.holder = holder;
        }

        for (ArmorStandPart part : ArmorStandPart.values()) {

            List<AnimationPart> parts = new ArrayList<>();
            for (AnimationPart animationPart : animation.getPartsMoves())
                if(animationPart.hasMove(part))
                    parts.add(animationPart);

            if(!parts.isEmpty()){
                AnimationTypeManager<AnimationPart> partManager = new AnimationPartTaskManager(this, centerProvider, this.holder, parts, part);
                managers.add(partManager);
            }

        }

        List<AnimationPosition> pos = new ArrayList<>();
        for (AnimationPosition animationPosition : animation.getPosMoves())
            if(animationPosition.hasAnyMove())
                pos.add(animationPosition);

        AnimationTypeManager<AnimationPosition> posManager;
        if(!pos.isEmpty()) {
            posManager = new AnimationPositionTaskManager(this, this.holder, pos, centerProvider);
        } else {
            posManager = new AnimationPositionFreezeTaskManager(this, this.holder, centerProvider);
        }
        managers.add(posManager);

    }

    @Override
    public void run() {

        for (AnimationTypeManager<?> manager : managers)
            manager.run();

    }

    public void destroy() {
        for (AnimationTypeManager<?> manager : managers)
            manager.destroy();
        this.managers.clear();
    }

    public Location center() {
        return centerProvider.get();
    }

    public AnimationPlayer player() {
        return player;
    }

    public Animation animation() {
        return animation;
    }

    public AnimationHolder holder() {
        return holder;
    }

}
