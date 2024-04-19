package fr.akiramc.bukkit.actionbar;

public class ActionBarValue {
    private final String id;
    private final String name;
    private final String value;
    private final long time;
    private final boolean permanent;

    public ActionBarValue(String id, String name, String value, boolean permanent) {
        this.id = id;
        this.name = name;
        this.value = value;
        this.time = System.currentTimeMillis();
        this.permanent = permanent;
    }

    public ActionBarValue(String id, String name, String value) {
        this(id, name, value, false);
    }

    public ActionBarValue(String id, String value) {
        this(id, "", value, false);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

    public long getTime() {
        return time;
    }

    public boolean isPermanent() {
        return permanent;
    }
}
