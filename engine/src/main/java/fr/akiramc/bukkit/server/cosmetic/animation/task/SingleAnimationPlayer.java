package fr.akiramc.bukkit.server.cosmetic.animation.task;

import fr.akiramc.bukkit.server.cosmetic.animation.Animation;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolderFactory;
import fr.akiramc.bukkit.server.cosmetic.animation.part.AnimationPart;
import fr.akiramc.bukkit.server.cosmetic.animation.part.AnimationPartTaskManager;
import fr.akiramc.bukkit.server.cosmetic.animation.part.ArmorStandPart;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPosition;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPositionTaskManager;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

public class SingleAnimationPlayer implements Runnable {

    private final AnimationPlayer player;
    private final Animation animation;

    private final Supplier<Location> centerProvider;
    private final AnimationHolder holder;
    private final Collection<AnimationTypeManager<?>> managers = new ArrayList<>();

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
            throw new IllegalArgumentException("Holder or holder factory must be provided");

        if(holder == null) {
            this.holder = holderFactory.createAnimationHolder(centerProvider.get());
        } else {
            this.holder = holder;
        }

        /*if(stand == null) {
            Location center = this.centerProvider.get();
            stand = center.getWorld().spawn(center, ArmorStand.class);
        }
        this.stand = stand;
        stand.setGravity(false);*/

        for (ArmorStandPart part : ArmorStandPart.values()) {

            List<AnimationPart> parts = new ArrayList<>();
            for (AnimationPart animationPart : animation.getPartsMoves()) {
                if(!animationPart.hasMove(part)) continue;

                parts.add(animationPart);
            }

            if(parts.isEmpty()) continue;

            AnimationTypeManager<AnimationPart> partManager = new AnimationPartTaskManager(this, this.centerProvider, this.holder, parts, part);
            managers.add(partManager);
        }

        if(!animation.getPosMoves().isEmpty()) {
            //AnimationTypeManager<AnimationPosition> posManager = new AnimationTypeManager<>(stand, animation.getPosMoves(), (as, anim) -> new AnimationPositionTask(as, centerProvider, anim));
            AnimationTypeManager<AnimationPosition> posManager = new AnimationPositionTaskManager(this, this.holder, this.animation, animation.getPosMoves(), this.centerProvider);
            managers.add(posManager);
        }

    }

    @Override
    public void run() {

        for (AnimationTypeManager<?> manager : managers)
            manager.tick();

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
