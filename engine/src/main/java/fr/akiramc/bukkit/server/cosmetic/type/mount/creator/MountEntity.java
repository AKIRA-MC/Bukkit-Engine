package fr.akiramc.bukkit.server.cosmetic.type.mount.creator;

import fr.akiramc.bukkit.util.YmlSerializable;
import lombok.Builder;
import org.bukkit.configuration.ConfigurationSection;

public interface MountEntity {

    double MAX_HEALTH = 0.5; //0.5;
    double SPEED = 0.15;
    double JUMP = 0.35;
    float STEP_ASSIST = 1.0F;

    void setFlyable(boolean flyable);
    boolean isFlyable();

    void setSneaking(boolean sneaking);
    boolean isSneaking();

    void setSpeed(double speed);
    double getSpeed();

    void setJump(double jump);
    double getJump();

    void setStepAssist(float assist);
    float getStepAssist();

    void setFollowPitch(boolean followPitch);
    boolean isFollowPitch();


    class Config implements MountEntity, YmlSerializable {

        private boolean flyable = false;
        private double speed = SPEED;
        private double jump = JUMP;
        private float stepAssist = STEP_ASSIST;
        private boolean followPitch = true;

        public Config() {
        }

        @Override
        public boolean isFlyable() {
            return flyable;
        }

        @Override
        public void setFlyable(boolean flyable) {
            this.flyable = flyable;
        }

        @Override
        public double getSpeed() {
            return speed;
        }

        @Override
        public void setSpeed(double speed) {
            this.speed = speed;
        }

        @Override
        public double getJump() {
            return jump;
        }

        @Override
        public void setJump(double jump) {
            this.jump = jump;
        }

        @Override
        public float getStepAssist() {
            return stepAssist;
        }

        @Override
        public void setStepAssist(float stepAssist) {
            this.stepAssist = stepAssist;
        }

        @Override
        public boolean isFollowPitch() {
            return followPitch;
        }

        @Override
        public void setFollowPitch(boolean followPitch) {
            this.followPitch = followPitch;
        }

        @Override
        public void loadFromYml(ConfigurationSection section) {
            this.flyable = section.getBoolean("flyable", false);
            this.speed = section.getDouble("speed", SPEED);
            this.jump = section.getDouble("jump", JUMP);
            this.stepAssist = (float) section.getDouble("step-assist", STEP_ASSIST);
            this.followPitch = section.getBoolean("follow-pitch", true);
        }

        @Override
        public void saveToYml(ConfigurationSection section) {
            section.set("flyable", flyable);
            section.set("speed", speed);
            section.set("jump", jump);
            section.set("step-assist", stepAssist);
            section.set("follow-pitch", followPitch);
        }

        @Deprecated
        @Override
        public boolean isSneaking() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void setSneaking(boolean sneaking) {
            throw new UnsupportedOperationException();
        }

    }

}