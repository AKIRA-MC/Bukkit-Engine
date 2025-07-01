package fr.akiramc.bukkit.server.cosmetic.animation.part;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimationPhase;
import org.bukkit.util.Vector;

import java.util.LinkedHashMap;
import java.util.Map;

public class AnimationPart extends AnimationPhase {

    private final Map<ArmorStandPart, AnimationPartInfo> moves = new LinkedHashMap<>();

    public AnimationPart() {
        super(null);
    }

    public AnimationPart(String id) {
        super(id);
    }

    public static AnimationPartTimeOut timeOut(int timeOut){
        return new AnimationPartTimeOut(timeOut);
    }

    public boolean hasAnyMove(){
        return !this.moves.isEmpty();
    }

    public boolean isMove(AnimationPartInfo partInfo){
        return this.moves.containsValue(partInfo);
    }

    public boolean hasMove(ArmorStandPart part){
        return this.moves.containsKey(part);
    }

    public AnimationPart setMove(ArmorStandPart part, Vector vector, int delay){
        this.moves.put(part, new AnimationPartInfo(vector, delay));
        return this;
    }

    public AnimationPartInfo getMove(ArmorStandPart part){
        return this.moves.get(part);
    }

    @Override
    public AnimationPart setId(String id) {
        return (AnimationPart) super.setId(id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                "moves=" + moves +
                '}';
    }

    public static class AnimationPartInfo {

        private Vector target;
        private int delay;

        public AnimationPartInfo() {
        }

        public AnimationPartInfo(Vector target, int delay) {
            this.target = target;
            this.delay = delay;
        }

        public Vector getTarget() {
            return target;
        }

        public void setTarget(Vector target) {
            this.target = target;
        }

        public int getDelay() {
            return delay;
        }

        public void setDelay(int delay) {
            this.delay = delay;
        }

        @Override
        public String toString() {
            return "AnimationPartInfo{" +
                    "target=" + target +
                    ", delay=" + delay +
                    '}';
        }

    }

}
