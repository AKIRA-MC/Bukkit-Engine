package fr.akiramc.bukkit.server.cosmetic.animation.position;

import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationTask;
import org.bukkit.Location;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class AnimationPositionTask implements AnimationTask {

    protected final AnimationHolder holder;
    protected final Supplier<Location> centerProvider;
    private final AnimationPosition phase;

    private final Map<ArmorStandPosition, Progression> progressions = new HashMap<>();
    protected final Map<ArmorStandPosition, Double> previousMoves;

    public AnimationPositionTask(AnimationHolder holder, Map<ArmorStandPosition, Double> previousMoves, Supplier<Location> centerProvider, AnimationPosition animationPosition) {
        this.holder = holder;
        this.centerProvider = centerProvider;
        this.phase = animationPosition;

        this.previousMoves = previousMoves;

        for (ArmorStandPosition position : ArmorStandPosition.values()) {
            if(!animationPosition.hasMove(position)) continue;

            double move = animationPosition.getMove(position);
            this.progressions.put(position, new Progression(position, move, animationPosition.getDelay()));

        }

    }

    @Override
    public boolean isFinished() {

        for (Map.Entry<ArmorStandPosition, Progression> entry : this.progressions.entrySet()){
            boolean isFinished = entry.getValue().progression >= entry.getValue().target;
            if(!isFinished) return false;
        }

        return true;
    }

    @Override
    public void tick() {

        Location center = this.centerProvider.get();

        Location location = center.clone();
        for (Map.Entry<ArmorStandPosition, Double> entry : this.previousMoves.entrySet()) {
            ArmorStandPosition position = entry.getKey();
            double move = entry.getValue();
            location = position.modifyLocation(location, move);
        }

        for (Map.Entry<ArmorStandPosition, Progression> entry : this.progressions.entrySet())
            if (!entry.getValue().isFinished())
                location = entry.getValue().edit(location);

        this.holder.teleport(location);

        //this.armorStand.teleport(location);
        /*((CraftEntity) armorStand).getHandle().setPositionRotation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        Packet<?> packet = new PacketPlayOutEntityTeleport(((CraftEntity) armorStand).getHandle());
        for (Player player : armorStand.getWorld().getPlayers())
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);*/

    }

    @Override
    public AnimationPosition getPhase() {
        return phase;
    }

    private static class Progression {

        private final ArmorStandPosition position;
        private final double target;
        private final double separator;

        private double progression;

        public Progression(ArmorStandPosition position, double target, double delay) {
            this.position = position;
            this.target = target;
            this.separator = target / delay;
        }

        public boolean isFinished(){
            return this.progression >= this.target;
        }

        public Location edit(Location base){
            this.progression += this.separator;
            return position.modifyLocation(base, this.progression);
        }

    }

}
