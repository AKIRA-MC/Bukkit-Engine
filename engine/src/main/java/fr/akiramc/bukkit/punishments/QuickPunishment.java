package fr.akiramc.bukkit.punishments;

import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;

public class QuickPunishment {
    private final PunishmentType punishmentType;
    private final long duration;

    public QuickPunishment(PunishmentType punishmentType, long duration) {
        this.punishmentType = punishmentType;
        this.duration = duration;
    }

    public PunishmentType getPunishmentType() {
        return punishmentType;
    }

    public long getDuration() {
        return duration;
    }

    public static QuickPunishment createWarnPunishment() {
        return createNonDurationPunishment(PunishmentType.WARN);
    }

    public static QuickPunishment createNonDurationPunishment(PunishmentType punishmentType) {
        return new QuickPunishment(punishmentType, -2L);
    }
}
