package fr.rhodless.bukkit.effect.entity;

public class EngineFakeEntityTrackerProperties implements FakeEntityTrackerProperties {

    private int randTicks;
    private int visibilityTicks = 20;
    private int viewDistance = 48;

    public int getRandTicks() {
        return randTicks;
    }

    public void setRandTicks(int randTicks) {
        this.randTicks = randTicks;
    }

    @Override
    public int getVisibilityTicks() {
        return visibilityTicks;
    }

    @Override
    public void setVisibilityTicks(int visibilityTicks) {
        this.visibilityTicks = visibilityTicks;
    }

    @Override
    public int getViewDistance() {
        return viewDistance;
    }

    @Override
    public void setViewDistance(int viewDistance) {
        this.viewDistance = viewDistance;
    }
}
