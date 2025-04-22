package fr.akiramc.bukkit.staff;

import fr.akiramc.shared.punishment.Punishment;

import java.util.UUID;

public interface StaffHandler {
    String getMuteComponent(UUID playerId, Punishment punishment);

    String getBanComponent(UUID playerId, Punishment punishment);
}
