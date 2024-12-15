package fr.akiramc.bukkit.punishments;

import fr.akiramc.shared.punishment.PunishmentType;

public class QuickPunishment {
    private final PunishmentType punishmentType;
    private final long duration;
    private final long extension;

    public QuickPunishment(PunishmentType punishmentType) {
        this.punishmentType = punishmentType;
        this.duration = 0L;
        this.extension = 0L;
    }

    public QuickPunishment(PunishmentType punishmentType, long duration) {
        this.punishmentType = punishmentType;
        this.duration = duration;
        this.extension = 0L;
    }

    public QuickPunishment(PunishmentType punishmentType, long duration, long extension) {
        this.punishmentType = punishmentType;
        this.duration = duration;
        this.extension = extension;
    }

    public PunishmentType getPunishmentType() {
        return punishmentType;
    }

    public long getDuration() {
        return duration;
    }

    public long getExtension() {
        return extension;
    }
}
