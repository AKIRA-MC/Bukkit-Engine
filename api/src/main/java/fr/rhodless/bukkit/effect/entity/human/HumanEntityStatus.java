package fr.rhodless.bukkit.effect.entity.human;

public enum HumanEntityStatus {
    HURT(2),
    DIE(3);

    private final int id;

    HumanEntityStatus(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
